package com.tarekakish.academy.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tarekakish.academy.data.Catalog
import com.tarekakish.academy.util.isOnline
import com.tarekakish.academy.util.openExternal
import com.tarekakish.academy.util.shareText

/**
 * قارئ المقالات والمختبرات التفاعلية والألعاب (WebView كامل الصلاحيات).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ReaderScreen(
    url: String,
    title: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val startUrl = url
    val holder = remember { arrayOfNulls<WebView>(1) }
    var progress by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    // إيقاف جافاسكربت والصوت عند مغادرة التطبيق لتوفير البطارية
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> holder[0]?.onPause()
                Lifecycle.Event.ON_RESUME -> holder[0]?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler {
        val webView = holder[0]
        if (webView != null && webView.canGoBack()) webView.goBack() else onBack()
    }

    /** الصفحة الحالية (رابط وعنوان) للمشاركة والنسخ. */
    fun currentPage(): Pair<String, String> {
        val webView = holder[0]
        val current = webView?.url
        return if (webView != null && current != null && Catalog.isInternalUrl(current)) {
            current to (webView.title?.takeIf { it.isNotBlank() } ?: title)
        } else {
            url to title
        }
    }

    fun retry() {
        val webView = holder[0] ?: return
        failed = false
        webView.settings.cacheMode =
            if (isOnline(context)) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        webView.loadUrl(url)
    }

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = title, onBack = onBack) {
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "المفضلة"
                )
            }
            IconButton(onClick = {
                val (pageUrl, pageTitle) = currentPage()
                shareText(context, "$pageTitle\n$pageUrl")
            }) {
                Icon(Icons.Filled.Share, contentDescription = "مشاركة الرابط")
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "المزيد")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("تحديث الصفحة") },
                        onClick = {
                            menuOpen = false
                            retry()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("نسخ الرابط") },
                        onClick = {
                            menuOpen = false
                            clipboard.setText(AnnotatedString(currentPage().first))
                            Toast.makeText(context, "تم نسخ الرابط", Toast.LENGTH_SHORT).show()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("فتح في المتصفح") },
                        onClick = {
                            menuOpen = false
                            openExternal(context, currentPage().first)
                        }
                    )
                }
            }
        }

        Box(Modifier.weight(1f)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.parseColor("#0B1120"))

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadsImagesAutomatically = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                            mediaPlaybackRequiresUserGesture = false
                            javaScriptCanOpenWindowsAutomatically = false
                            allowFileAccess = false
                            allowContentAccess = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            cacheMode = if (isOnline(ctx)) {
                                WebSettings.LOAD_DEFAULT
                            } else {
                                WebSettings.LOAD_CACHE_ELSE_NETWORK
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                if (request == null || !request.isForMainFrame) return false
                                val uri = request.url
                                val scheme = uri.scheme.orEmpty()
                                val host = uri.host.orEmpty()
                                return when {
                                    (scheme == "http" || scheme == "https") && Catalog.isInternalHost(host) -> false
                                    scheme == "about" || scheme == "blob" || scheme == "data" || scheme == "javascript" -> false
                                    else -> {
                                        openExternal(ctx, uri.toString())
                                        true
                                    }
                                }
                            }

                            override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                                failed = false
                                view?.evaluateJavascript(WebCss.injectionScript, null)
                            }

                            override fun onPageFinished(view: WebView?, pageUrl: String?) {
                                view?.evaluateJavascript(WebCss.injectionScript, null)
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) failed = true
                            }
                        }

                        holder[0] = this
                        loadUrl(startUrl)
                    }
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                    holder[0] = null
                }
            )

            if (progress in 1..99 && !failed) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    color = AppColors.Gold,
                    trackColor = AppColors.Border
                )
            }

            if (failed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppColors.Bg),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        emoji = "📡",
                        title = "تعذّر تحميل الصفحة",
                        message = "تأكد من اتصالك بالإنترنت ثم حاول مرة أخرى",
                        actionText = "إعادة المحاولة",
                        onAction = { retry() }
                    )
                }
            }
        }
    }
}
