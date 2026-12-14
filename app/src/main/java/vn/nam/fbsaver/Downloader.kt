package vn.nam.fbsaver

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class Quality(val label: String, val short: String, val tag: String) {
    HD("HD 720p", "HD", "720p"),
    SD("SD 360p", "SD", "360p"),
    AUDIO("Chỉ âm thanh MP3", "MP3", "Âm thanh")
}

enum class Status { QUEUED, RUNNING, DONE, FAILED, CANCELED }

data class VideoMeta(
    val url: String,
    val title: String,
    val thumbnail: String?,
    val duration: Int,
    val hdSize: Long?,
    val sdSize: Long?
)

data class DownloadTask(
    val id: String,
    val url: String,
    val title: String,
    val thumbnail: String?,
    val quality: Quality,
    val status: Status = Status.QUEUED,
    val progress: Float = 0f,
    val eta: Long = 0,
    val error: String? = null
)

data class SavedItem(
    val uri: Uri,
    val name: String,
    val size: Long,
    val durationMs: Long,
    val dateAdded: Long,
    val audio: Boolean
)

object Downloader {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val ready = MutableStateFlow(false)
    val initError = MutableStateFlow<String?>(null)
    val tasks = MutableStateFlow<List<DownloadTask>>(emptyList())

    /** Tăng mỗi khi có file mới được lưu, để Thư viện tự làm mới. */
    val savedVersion = MutableStateFlow(0)

    fun init(context: Context) {
        val app = context.applicationContext
        scope.launch {
            try {
                YoutubeDL.init(app)
                FFmpeg.init(app)
                ready.value = true
                val prefs = Prefs(app)
                // Tự cập nhật yt-dlp mỗi 3 ngày để theo kịp thay đổi của Facebook và YouTube.
                if (System.currentTimeMillis() - prefs.lastUpdateCheck > 3L * 24 * 3600 * 1000) {
                    runCatching { YoutubeDL.updateYoutubeDL(app) }
                    prefs.lastUpdateCheck = System.currentTimeMillis()
                }
            } catch (e: Throwable) {
                initError.value = e.message ?: e.toString()
            }
        }
    }

    suspend fun awaitReady() {
        ready.first { it }
    }

    fun version(context: Context): String = runCatching { YoutubeDL.version(context) }.getOrNull() ?: "?"

    suspend fun updateEngine(context: Context): String = withContext(Dispatchers.IO) {
        awaitReady()
        val status = YoutubeDL.updateYoutubeDL(context.applicationContext)
        Prefs(context).lastUpdateCheck = System.currentTimeMillis()
        when (status) {
            YoutubeDL.UpdateStatus.DONE -> "Đã cập nhật lên bản ${version(context)}"
            YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> "Đang dùng bản mới nhất (${version(context)})"
            else -> "Không cập nhật được, thử lại sau"
        }
    }

    /** Ghi cookie Facebook của trình duyệt trong app ra file định dạng Netscape cho yt-dlp. */
    private fun writeCookies(context: Context): File? {
        val cm = CookieManager.getInstance()
        val raw = listOf("https://www.facebook.com", "https://m.facebook.com")
            .mapNotNull { cm.getCookie(it) }
            .joinToString("; ")
        if (raw.isBlank()) return null
        val pairs = LinkedHashMap<String, String>()
        raw.split(";").map { it.trim() }.filter { it.contains('=') }.forEach {
            val i = it.indexOf('=')
            pairs[it.substring(0, i)] = it.substring(i + 1)
        }
        val exp = System.currentTimeMillis() / 1000 + 365L * 86400
        val sb = StringBuilder("# Netscape HTTP Cookie File\n")
        pairs.forEach { (k, v) -> sb.append(".facebook.com\tTRUE\t/\tTRUE\t$exp\t$k\t$v\n") }
        val file = File(context.cacheDir, "fb_cookies.txt")
        file.writeText(sb.toString())
        return file
    }

    private fun baseRequest(context: Context, url: String): YoutubeDLRequest {
        val req = YoutubeDLRequest(url)
        req.addOption("--no-playlist")
        // Cookie Facebook chỉ dùng cho link Facebook.
        if (AppState.isFacebook(url)) writeCookies(context)?.let { req.addOption("--cookies", it.absolutePath) }
        return req
    }

    suspend fun fetchInfo(context: Context, url: String): VideoMeta = withContext(Dispatchers.IO) {
        awaitReady()
        val info = YoutubeDL.getInfo(baseRequest(context, url))
        val formats = info.formats.orEmpty()
        fun sizeFor(maxH: Int): Long? = formats
            .filter { it.height in 1..maxH }
            .maxByOrNull { it.height }
            ?.let { if (it.fileSize > 0) it.fileSize else it.fileSizeApproximate }
            ?.takeIf { it > 0 }
        VideoMeta(
            url = url,
            title = info.title?.takeIf { it.isNotBlank() } ?: if (AppState.isYouTube(url)) "Video YouTube" else "Video Facebook",
            thumbnail = info.thumbnail,
            duration = info.duration,
            hdSize = sizeFor(720),
            sdSize = sizeFor(480)
        )
    }

    fun enqueue(context: Context, meta: VideoMeta, quality: Quality) {
        val task = DownloadTask(
            id = UUID.randomUUID().toString().take(8),
            url = meta.url,
            title = meta.title,
            thumbnail = meta.thumbnail,
            quality = quality
        )
        tasks.update { it + task }
        context.startForegroundService(Intent(context, DownloadService::class.java))
    }

    fun nextQueued(): DownloadTask? = tasks.value.firstOrNull { it.status == Status.QUEUED }

    fun cancel(id: String) {
        runCatching { YoutubeDL.destroyProcessById(id) }
        setTask(id) { if (it.status == Status.QUEUED || it.status == Status.RUNNING) it.copy(status = Status.CANCELED) else it }
    }

    fun clearFinished() {
        tasks.update { list -> list.filter { it.status == Status.QUEUED || it.status == Status.RUNNING } }
    }

    private fun setTask(id: String, change: (DownloadTask) -> DownloadTask) {
        tasks.update { list -> list.map { if (it.id == id) change(it) else it } }
    }

    /** Tải một video; gọi từ DownloadService. */
    suspend fun run(context: Context, task: DownloadTask, onProgress: (DownloadTask) -> Unit) = withContext(Dispatchers.IO) {
        awaitReady()
        setTask(task.id) { it.copy(status = Status.RUNNING) }
        val dir = File(context.cacheDir, "dl/${task.id}").apply { deleteRecursively(); mkdirs() }
        try {
            val req = baseRequest(context, task.url)
            req.addOption("--no-mtime")
            req.addOption("-o", dir.absolutePath + "/%(title).60B [%(id)s].%(ext)s")
            when (task.quality) {
                Quality.HD -> {
                    // Ưu tiên H.264 + AAC để mọi máy và app xem video đều mở được.
                    req.addOption("-f", "bv*[height<=720][vcodec^=avc]+ba[ext=m4a]/bv*[height<=720]+ba/b[height<=720]/bv*+ba/b")
                    req.addOption("--merge-output-format", "mp4")
                }
                Quality.SD -> {
                    req.addOption("-f", "bv*[height<=480][vcodec^=avc]+ba[ext=m4a]/bv*[height<=480]+ba/b[height<=480]/wv*+ba/w")
                    req.addOption("--merge-output-format", "mp4")
                }
                Quality.AUDIO -> {
                    req.addOption("-f", "ba/b")
                    req.addOption("-x")
                    req.addOption("--audio-format", "mp3")
                }
            }
            var last = 0L
            YoutubeDL.execute(req, task.id) { progress, eta, _ ->
                val now = System.currentTimeMillis()
                if (now - last > 400) {
                    last = now
                    setTask(task.id) { it.copy(progress = (progress / 100f).coerceIn(0f, 1f), eta = eta) }
                    tasks.value.firstOrNull { it.id == task.id }?.let(onProgress)
                }
            }
            val file = dir.listFiles()
                ?.filter { it.isFile && !it.name.endsWith(".part") && !it.name.endsWith(".ytdl") }
                ?.maxByOrNull { it.length() }
                ?: throw IllegalStateException("Không tìm thấy file đã tải")
            saveToMediaStore(context, file, task.quality == Quality.AUDIO)
            setTask(task.id) { it.copy(status = Status.DONE, progress = 1f) }
            savedVersion.update { it + 1 }
        } catch (e: YoutubeDL.CanceledException) {
            setTask(task.id) { it.copy(status = Status.CANCELED) }
        } catch (e: Throwable) {
            if (tasks.value.firstOrNull { it.id == task.id }?.status != Status.CANCELED) {
                setTask(task.id) { it.copy(status = Status.FAILED, error = friendlyError(e)) }
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    fun friendlyError(e: Throwable): String {
        val m = (e.message ?: e.toString()).lowercase()
        return when {
            "confirm you" in m || "not a bot" in m || "sign in to confirm" in m ->
                "YouTube đang tạm chặn tải tự động. Vào Cài đặt bấm “Cập nhật bộ tải”, đổi mạng (Wi-Fi/4G) rồi thử lại."
            ("age" in m && "restricted" in m) || "inappropriate" in m ->
                "Video YouTube giới hạn độ tuổi, cần đăng nhập nên chưa tải được."
            "members-only" in m || "join this channel" in m -> "Video chỉ dành cho hội viên kênh, không tải được."
            "live event" in m || "premieres in" in m -> "Video đang phát trực tiếp hoặc chưa công chiếu, hãy thử lại sau."
            "login" in m || "private" in m || "cookies" in m || "not available" in m ->
                "Video riêng tư hoặc cần đăng nhập. Hãy đăng nhập Facebook ở tab Facebook rồi thử lại."
            "unsupported url" in m -> "Link này không phải video Facebook hoặc YouTube."
            "unable to download webpage" in m || "network" in m || "timed out" in m ->
                "Mất kết nối mạng, kiểm tra Internet rồi thử lại."
            else -> "Không lấy được video. Thử “Cập nhật bộ tải” trong Cài đặt rồi tải lại."
        }
    }

    private fun saveToMediaStore(context: Context, file: File, audio: Boolean) {
        val resolver = context.contentResolver
        val collection = if (audio)
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        else
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val ext = file.extension.lowercase()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: if (audio) "audio/mpeg" else "video/mp4"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, if (audio) "Music/FBSaver" else "Movies/FBSaver")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: throw IllegalStateException("Không ghi được vào bộ nhớ")
        resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }

    fun querySaved(context: Context): List<SavedItem> {
        val result = mutableListOf<SavedItem>()
        val sources = listOf(
            Triple(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), "Movies/FBSaver%", false),
            Triple(MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), "Music/FBSaver%", true)
        )
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.DATE_ADDED
        )
        for ((collection, path, audio) in sources) {
            runCatching {
                context.contentResolver.query(
                    collection, projection,
                    "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?", arrayOf(path),
                    "${MediaStore.MediaColumns.DATE_ADDED} DESC"
                )?.use { c ->
                    while (c.moveToNext()) {
                        result += SavedItem(
                            uri = ContentUris.withAppendedId(collection, c.getLong(0)),
                            name = c.getString(1) ?: "",
                            size = c.getLong(2),
                            durationMs = c.getLong(3),
                            dateAdded = c.getLong(4),
                            audio = audio
                        )
                    }
                }
            }
        }
        return result.sortedByDescending { it.dateAdded }
    }
}
