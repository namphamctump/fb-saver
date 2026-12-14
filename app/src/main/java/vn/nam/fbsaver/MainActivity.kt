package vn.nam.fbsaver

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    var webView: WebView? = null
        private set

    private var stockUserAgent: String = ""
    private val main = Handler(Looper.getMainLooper())
    private var blankCheck: Runnable? = null

    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIntent(intent)

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val wv = webView
                when {
                    AppState.previewUrl.value != null -> AppState.previewUrl.value = null
                    AppState.browserOpen.value && wv != null && wv.canGoBack() -> wv.goBack()
                    AppState.browserOpen.value -> AppState.browserOpen.value = false
                    AppState.tab.value != 0 -> AppState.tab.value = 0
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
        if (intent.getBooleanExtra(EXTRA_OPEN_LIBRARY, false)) {
            AppState.browserOpen.value = false
            AppState.tab.value = 1
        }
        if (intent.action == Intent.ACTION_SEND) {
            val url = AppState.extractFacebookUrl(intent.getStringExtra(Intent.EXTRA_TEXT))
            if (url != null) AppState.previewUrl.value = url
        }
    }

    /** Android chỉ cho đọc bộ nhớ tạm khi app đang hiển thị, nên kiểm tra lúc cửa sổ được focus. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        val url = readClipboardUrl() ?: return
        val prefs = Prefs(this)
        if (url != prefs.lastClipboard && AppState.previewUrl.value == null) {
            prefs.lastClipboard = url
            AppState.clipboardUrl.value = url
        }
    }

    fun readClipboardUrl(): String? {
        val cm = getSystemService(ClipboardManager::class.java)
        val text = runCatching { cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() }.getOrNull()
        return AppState.extractFacebookUrl(text)
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
    }

    /** Trình duyệt chỉ được tạo khi người dùng mở Facebook lần đầu. */
    fun obtainWebView(): WebView {
        webView?.let { return it }
        val wv = createWebView()
        webView = wv
        loadHome()
        return wv
    }

    fun homeUrl(): String = if (Prefs(this).siteMode == 1) "https://m.facebook.com/" else "https://www.facebook.com/"

    fun loadHome() {
        val wv = webView ?: return
        applyUserAgent(wv)
        AppState.loadError.value = null
        AppState.pageBlank.value = false
        wv.loadUrl(homeUrl())
    }

    fun reload() {
        val wv = webView ?: return
        AppState.loadError.value = null
        AppState.pageBlank.value = false
        if (wv.url.isNullOrBlank() || wv.url == "about:blank") loadHome() else wv.reload()
    }

    /** Đổi giữa hai cách mở Facebook khi một cách bị trang trắng. */
    fun switchSite() {
        val prefs = Prefs(this)
        prefs.siteMode = if (prefs.siteMode == 1) 0 else 1
        loadHome()
    }

    fun logoutFacebook() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        webView?.clearCache(true)
        loadHome()
    }

    private fun applyUserAgent(wv: WebView) {
        wv.settings.userAgentString = if (Prefs(this).siteMode == 1) {
            stockUserAgent
        } else {
            // Bỏ dấu hiệu WebView để Facebook hiển thị như Chrome trên điện thoại.
            stockUserAgent.replace("; wv", "").replace(Regex("""Version/\d+\.\d+ """), "")
        }
    }

    private fun scheduleBlankCheck(view: WebView) {
        blankCheck?.let { main.removeCallbacks(it) }
        val r = Runnable {
            view.evaluateJavascript("(function(){var b=document.body;return b?(b.innerText||'').trim().length+document.images.length:0})()") { v ->
                val n = v?.trim('"')?.toIntOrNull() ?: 0
                AppState.pageBlank.value = n < 5 && AppState.loadError.value == null
            }
        }
        blankCheck = r
        main.postDelayed(r, 7000)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(): WebView {
        return WebView(this).apply {
            stockUserAgent = settings.userAgentString
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.setSupportZoom(false)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            setBackgroundColor(android.graphics.Color.WHITE)

            addJavascriptInterface(object {
                @JavascriptInterface
                fun onVideo(url: String?, duration: Int) {
                    if (url.isNullOrBlank()) return
                    main.post { AppState.detectedUrl.value = url }
                }
            }, "FBSaverBridge")

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    AppState.loadProgress.value = newProgress
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                    AppState.pageBlank.value = false
                }

                override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                    AppState.currentUrl.value = url
                    if (AppState.looksLikeVideo(url)) AppState.detectedUrl.value = url
                }

                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript(DETECT_JS, null)
                    CookieManager.getInstance().flush()
                    scheduleBlankCheck(view)
                }

                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame) {
                        AppState.loadError.value = when (error.errorCode) {
                            ERROR_HOST_LOOKUP, ERROR_CONNECT, ERROR_TIMEOUT -> "Không có kết nối mạng hoặc mạng quá chậm."
                            else -> "Lỗi khi mở trang (${error.description})."
                        }
                    }
                }

                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                    if (request.isForMainFrame && errorResponse.statusCode >= 500) {
                        AppState.loadError.value = "Facebook đang bận (mã ${errorResponse.statusCode}). Thử lại sau ít phút."
                    }
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    // Trình hiển thị bị dừng: tạo lại trình duyệt ở lần mở sau.
                    if (webView === view) webView = null
                    AppState.browserOpen.value = false
                    view.destroy()
                    return true
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val scheme = uri.scheme ?: return true
                    if (scheme != "http" && scheme != "https") return true // bỏ qua fb://, intent://
                    val host = uri.host ?: return false
                    val inside = listOf("facebook.com", "fbcdn.net", "fb.watch", "fb.com", "fb.me", "messenger.com", "fbsbx.com")
                        .any { host == it || host.endsWith(".$it") }
                    if (inside) return false
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    return true
                }
            }
        }
    }

    companion object {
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
