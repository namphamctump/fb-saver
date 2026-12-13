package vn.nam.fbsaver

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    lateinit var webView: WebView
        private set

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = createWebView()
        if (savedInstanceState == null) webView.loadUrl(HOME_URL)
        handleIntent(intent)

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    AppState.previewUrl.value != null -> AppState.previewUrl.value = null
                    AppState.tab.value != 0 -> AppState.tab.value = 0
                    webView.canGoBack() -> webView.goBack()
                    else -> finish()
                }
            }
        })

        setContent { FbSaverRoot(this) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_LIBRARY, false)) AppState.tab.value = 1
        if (intent.action == Intent.ACTION_SEND) {
            val url = AppState.extractFacebookUrl(intent.getStringExtra(Intent.EXTRA_TEXT))
            if (url != null) AppState.previewUrl.value = url
        }
    }

    /** Android chỉ cho đọc bộ nhớ tạm khi app đang hiển thị, nên kiểm tra lúc cửa sổ được focus. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        val cm = getSystemService(ClipboardManager::class.java)
        val text = runCatching { cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() }.getOrNull()
        val url = AppState.extractFacebookUrl(text) ?: return
        val prefs = Prefs(this)
        if (url != prefs.lastClipboard && AppState.previewUrl.value == null) {
            prefs.lastClipboard = url
            AppState.clipboardUrl.value = url
        }
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
    }

    fun logoutFacebook() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        webView.clearCache(true)
        webView.loadUrl(HOME_URL)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(): WebView {
        val main = Handler(Looper.getMainLooper())
        return WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            // Bỏ dấu hiệu WebView để Facebook hiển thị như trình duyệt Chrome trên điện thoại.
            settings.userAgentString = settings.userAgentString
                .replace("; wv", "")
                .replace(Regex("""Version/\d+\.\d+ """), "")
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            setBackgroundColor(0xFF0E1014.toInt())

            addJavascriptInterface(object {
                @JavascriptInterface
                fun onVideo(url: String?, duration: Int) {
                    if (url.isNullOrBlank()) return
                    main.post { AppState.detectedUrl.value = url }
                }
            }, "FBSaverBridge")

            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                    AppState.currentUrl.value = url
                    if (AppState.looksLikeVideo(url)) AppState.detectedUrl.value = url
                }

                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript(DETECT_JS, null)
                    CookieManager.getInstance().flush()
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val scheme = uri.scheme ?: return true
                    if (scheme != "http" && scheme != "https") return true // bỏ qua fb://, intent://
                    val host = uri.host ?: return false
                    val inside = listOf("facebook.com", "fbcdn.net", "fb.watch", "fb.com", "fb.me", "messenger.com")
                        .any { host == it || host.endsWith(".$it") }
                    if (inside) return false
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    return true
                }
            }
        }
    }

    companion object {
        const val HOME_URL = "https://m.facebook.com/"
        const val EXTRA_OPEN_LIBRARY = "open_library"

        /** Lắng nghe sự kiện phát video trong trang, tìm link của bài chứa video và báo về app. */
        val DETECT_JS = """
            (function(){
              if (window.__fbsaver) return; window.__fbsaver = true;
              var re = /\/(videos|reel|reels|watch|share\/v|share\/r)\/|\/watch\/?\?|video\.php|fb\.watch/;
              function fromStore(el){
                var s = el.getAttribute && el.getAttribute('data-store');
                if (!s) return null;
                var m = s.match(/"videoID"\s*:\s*"?(\d+)/);
                return m ? 'https://www.facebook.com/watch/?v=' + m[1] : null;
              }
              function linkFor(v){
                var el = v;
                for (var i = 0; i < 25 && el; i++) {
                  var st = fromStore(el); if (st) return st;
                  if (el.querySelectorAll) {
                    var as = el.querySelectorAll('a[href]');
                    for (var j = 0; j < as.length; j++) { if (re.test(as[j].href)) return as[j].href; }
                  }
                  el = el.parentElement;
                }
                return location.href;
              }
              document.addEventListener('play', function(e){
                var v = e.target;
                if (!v || v.tagName !== 'VIDEO') return;
                try { FBSaverBridge.onVideo(linkFor(v), Math.round(v.duration || 0)); } catch (err) {}
              }, true);
            })();
        """.trimIndent()
    }
}
