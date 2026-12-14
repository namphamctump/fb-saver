package vn.nam.fbsaver

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

/** Trạng thái dùng chung giữa Activity, giao diện và dịch vụ tải. */
object AppState {
    /** Link đang mở trong bảng xem trước (null = đóng). */
    val previewUrl = MutableStateFlow<String?>(null)

    /** Link video (Facebook hoặc YouTube) vừa sao chép, chờ người dùng xác nhận. */
    val clipboardUrl = MutableStateFlow<String?>(null)

    /** Video trình duyệt trong app vừa phát hiện. */
    val detectedUrl = MutableStateFlow<String?>(null)

    /** Địa chỉ trang đang mở trong trình duyệt. */
    val currentUrl = MutableStateFlow("")

    /** Tab đang chọn: 0 Trang chủ, 1 Đã tải, 2 Cài đặt. */
    val tab = MutableStateFlow(0)

    /** Trình duyệt Facebook đang mở toàn màn hình. */
    val browserOpen = MutableStateFlow(false)

    /** Tiến độ tải trang 0..100. */
    val loadProgress = MutableStateFlow(0)

    /** Lỗi tải trang chính (null = không lỗi). */
    val loadError = MutableStateFlow<String?>(null)

    /** Trang đã tải xong nhưng không có nội dung (trắng). */
    val pageBlank = MutableStateFlow(false)

    private val urlRegex = Regex("""https?://[^\s"'<>]+""")
    private val fbRegex = Regex("""(facebook\.com|fb\.watch|fb\.com|fb\.me)""", RegexOption.IGNORE_CASE)
    private val ytRegex = Regex("""(youtube\.com|youtu\.be|youtube-nocookie\.com)""", RegexOption.IGNORE_CASE)
    private val videoPathRegex = Regex(
        """(/videos/|/reel/|/reels/|/watch/?\?|/watch/?$|video\.php|fb\.watch/|/share/v/|/share/r/)""",
        RegexOption.IGNORE_CASE
    )

    /** Lấy link video Facebook hoặc YouTube đầu tiên trong đoạn chữ. */
    fun extractVideoUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ')') }
            .firstOrNull { fbRegex.containsMatchIn(it) || ytRegex.containsMatchIn(it) }
    }

    fun isYouTube(url: String): Boolean = ytRegex.containsMatchIn(url)
    fun isFacebook(url: String): Boolean = fbRegex.containsMatchIn(url)

    fun looksLikeVideo(url: String): Boolean = fbRegex.containsMatchIn(url) && videoPathRegex.containsMatchIn(url)
}

/** Cài đặt đơn giản lưu bằng SharedPreferences. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("fbsaver", Context.MODE_PRIVATE)

    var defaultQuality: Quality
        get() = runCatching { Quality.valueOf(sp.getString("quality", Quality.HD.name)!!) }.getOrDefault(Quality.HD)
        set(v) = sp.edit().putString("quality", v.name).apply()

    var rememberQuality: Boolean
        get() = sp.getBoolean("remember", true)
        set(v) = sp.edit().putBoolean("remember", v).apply()

    var dynamicColor: Boolean
        get() = sp.getBoolean("dynamic", false)
        set(v) = sp.edit().putBoolean("dynamic", v).apply()

    /** 0 theo hệ thống, 1 sáng, 2 tối. */
    var themeMode: Int
        get() = sp.getInt("theme", 0)
        set(v) = sp.edit().putInt("theme", v).apply()

    /** 0: www.facebook.com, 1: m.facebook.com với nhận diện trình duyệt gốc. */
    var siteMode: Int
        get() = sp.getInt("site", 0)
        set(v) = sp.edit().putInt("site", v).apply()

    var lastUpdateCheck: Long
        get() = sp.getLong("last_update", 0L)
        set(v) = sp.edit().putLong("last_update", v).apply()

    var lastClipboard: String
        get() = sp.getString("last_clip", "") ?: ""
        set(v) = sp.edit().putString("last_clip", v).apply()
}
