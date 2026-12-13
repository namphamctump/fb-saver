package vn.nam.fbsaver

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

/** Trạng thái dùng chung giữa Activity, giao diện và dịch vụ tải. */
object AppState {
    /** Link đang mở trong bảng xem trước (null = đóng). */
    val previewUrl = MutableStateFlow<String?>(null)

    /** Link Facebook vừa sao chép, chờ người dùng xác nhận. */
    val clipboardUrl = MutableStateFlow<String?>(null)

    /** Video trình duyệt trong app vừa phát hiện. */
    val detectedUrl = MutableStateFlow<String?>(null)

    /** Địa chỉ trang đang mở trong trình duyệt. */
    val currentUrl = MutableStateFlow("")

    /** Tab đang chọn: 0 Facebook, 1 Đã tải, 2 Cài đặt. */
    val tab = MutableStateFlow(0)

    private val urlRegex = Regex("""https?://[^\s"'<>]+""")
    private val fbRegex = Regex("""(facebook\.com|fb\.watch|fb\.com|fb\.me)""", RegexOption.IGNORE_CASE)
    private val videoPathRegex = Regex(
        """(/videos/|/reel/|/reels/|/watch/?\?|/watch/?$|video\.php|fb\.watch/|/share/v/|/share/r/)""",
        RegexOption.IGNORE_CASE
    )

    fun extractFacebookUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ')') }.firstOrNull { fbRegex.containsMatchIn(it) }
    }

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

    var lastUpdateCheck: Long
        get() = sp.getLong("last_update", 0L)
        set(v) = sp.edit().putLong("last_update", v).apply()

    var lastClipboard: String
        get() = sp.getString("last_clip", "") ?: ""
        set(v) = sp.edit().putString("last_clip", v).apply()
}
