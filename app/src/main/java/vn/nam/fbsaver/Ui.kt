package vn.nam.fbsaver

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.text.format.DateUtils
import android.text.format.Formatter
import android.util.Size
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ===================== Màu và chủ đề =====================

private val Brand = Color(0xFF2F6BFF)
private val BrandDeep = Color(0xFF5B3BFF)
private val BrandGradient = Brush.linearGradient(listOf(Brand, BrandDeep))

private val LightColors: ColorScheme = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4ECFF),
    onPrimaryContainer = Color(0xFF0B2A7A),
    secondaryContainer = Color(0xFFE4ECFF),
    onSecondaryContainer = Color(0xFF0B2A7A),
    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF111318),
    surface = Color(0xFFF5F6FA),
    onSurface = Color(0xFF111318),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEEF0F5),
    surfaceVariant = Color(0xFFEEF0F5),
    onSurfaceVariant = Color(0xFF5B6475),
    outline = Color(0xFFD5D9E2),
    outlineVariant = Color(0xFFE6E9EF),
    error = Color(0xFFD93025)
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF7C9DFF),
    onPrimary = Color(0xFF07123A),
    primaryContainer = Color(0xFF22325F),
    onPrimaryContainer = Color(0xFFDDE5FF),
    secondaryContainer = Color(0xFF22325F),
    onSecondaryContainer = Color(0xFFDDE5FF),
    background = Color(0xFF0F1115),
    onBackground = Color(0xFFF1F3F7),
    surface = Color(0xFF0F1115),
    onSurface = Color(0xFFF1F3F7),
    surfaceContainerLowest = Color(0xFF171A21),
    surfaceContainerLow = Color(0xFF171A21),
    surfaceContainer = Color(0xFF171A21),
    surfaceContainerHigh = Color(0xFF1F232C),
    surfaceVariant = Color(0xFF1F232C),
    onSurfaceVariant = Color(0xFFA3AAB8),
    outline = Color(0xFF353A45),
    outlineVariant = Color(0xFF262A33),
    error = Color(0xFFFF8A80)
)

private val CardShape = RoundedCornerShape(20.dp)

@Composable
private fun Card2(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Surface(
        modifier = if (onClick != null) modifier.clip(CardShape).clickable(onClick = onClick) else modifier,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

@Composable
private fun SectionTitle(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun IconBubble(icon: ImageVector, tint: Color, bg: Color, size: Int = 44) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(14.dp)).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size / 2).dp))
    }
}

// ===================== Gốc ứng dụng =====================

@Composable
fun FbSaverRoot(activity: MainActivity) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var themeMode by remember { mutableIntStateOf(prefs.themeMode) }
    var dynamic by remember { mutableStateOf(prefs.dynamicColor) }
    val dark = when (themeMode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    val colors = when {
        dynamic && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }

    MaterialTheme(colorScheme = colors) {
        val tab by AppState.tab.collectAsState()
        val browserOpen by AppState.browserOpen.collectAsState()
        val tasks by Downloader.tasks.collectAsState()
        val previewUrl by AppState.previewUrl.collectAsState()
        val clipUrl by AppState.clipboardUrl.collectAsState()
        val snackbar = remember { SnackbarHostState() }
        val active = tasks.count { it.status == Status.RUNNING || it.status == Status.QUEUED }

        LaunchedEffect(clipUrl) {
            val url = clipUrl ?: return@LaunchedEffect
            val r = snackbar.showSnackbar("Có link video vừa sao chép", actionLabel = "Tải ngay", withDismissAction = true)
            if (r == SnackbarResult.ActionPerformed) AppState.previewUrl.value = url
            AppState.clipboardUrl.value = null
        }

        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
                        val itemColors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                        NavigationBarItem(
                            selected = tab == 0, onClick = { AppState.tab.value = 0 }, colors = itemColors,
                            icon = { Icon(AppIcons.Home, null) }, label = { Text("Trang chủ") }
                        )
                        NavigationBarItem(
                            selected = tab == 1, onClick = { AppState.tab.value = 1 }, colors = itemColors,
                            icon = {
                                BadgedBox(badge = { if (active > 0) Badge { Text("$active") } }) { Icon(AppIcons.Library, null) }
                            },
                            label = { Text("Đã tải") }
                        )
                        NavigationBarItem(
                            selected = tab == 2, onClick = { AppState.tab.value = 2 }, colors = itemColors,
                            icon = { Icon(AppIcons.Settings, null) }, label = { Text("Cài đặt") }
                        )
                    }
                }
            ) { padding ->
                Box(Modifier.padding(padding).fillMaxSize()) {
                    when (tab) {
                        0 -> HomeScreen(activity)
                        1 -> LibraryScreen()
                        else -> SettingsScreen(
                            activity, themeMode, dynamic,
                            onTheme = { themeMode = it; prefs.themeMode = it },
                            onDynamic = { dynamic = it; prefs.dynamicColor = it }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = browserOpen,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                BrowserScreen(activity)
            }
        }

        previewUrl?.let { url -> PreviewSheet(url) { AppState.previewUrl.value = null } }
    }
}

// ===================== Trang chủ =====================

@Composable
fun HomeScreen(activity: MainActivity) {
    val context = LocalContext.current
    var link by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }
    val tasks by Downloader.tasks.collectAsState()
    val savedVersion by Downloader.savedVersion.collectAsState()
    val recent by produceState(emptyList<SavedItem>(), savedVersion) {
        value = withContext(Dispatchers.IO) { Downloader.querySaved(context).take(8) }
    }
    val running = tasks.filter { it.status == Status.RUNNING || it.status == Status.QUEUED }
    val validLink = AppState.extractVideoUrl(link)

    fun submit() {
        val url = AppState.extractVideoUrl(link)
        if (url == null) {
            Toast.makeText(context, "Link chưa đúng. Hãy dán link video Facebook hoặc YouTube.", Toast.LENGTH_SHORT).show()
        } else {
            AppState.previewUrl.value = url
            link = ""
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(BrandGradient), contentAlignment = Alignment.Center) {
                Icon(AppIcons.Download, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("FB Saver", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Lưu video Facebook, YouTube về máy", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Thẻ chính: dán link
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(BrandGradient).padding(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Dán link video", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Sao chép link video Facebook hoặc YouTube rồi dán vào đây.",
                    color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp
                )
                TextField(
                    value = link,
                    onValueChange = { link = it },
                    singleLine = true,
                    placeholder = { Text("Link Facebook hoặc YouTube", maxLines = 1) },
                    leadingIcon = { Icon(AppIcons.Link, null, tint = Color(0xFF5B6475)) },
                    trailingIcon = {
                        if (link.isEmpty()) {
                            TextButton(onClick = {
                                val clip = activity.readClipboardUrl()
                                if (clip != null) link = clip
                                else Toast.makeText(context, "Bộ nhớ tạm chưa có link video", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(AppIcons.Paste, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Dán")
                            }
                        } else {
                            IconButton(onClick = { link = "" }) { Icon(AppIcons.Close, "Xóa link", tint = Color(0xFF5B6475)) }
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                        focusedTextColor = Color(0xFF111318), unfocusedTextColor = Color(0xFF111318),
                        focusedPlaceholderColor = Color(0xFF8A92A3), unfocusedPlaceholderColor = Color(0xFF8A92A3),
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Brand
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { submit() },
                    enabled = validLink != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White, contentColor = Brand,
                        disabledContainerColor = Color.White.copy(alpha = 0.35f), disabledContentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(AppIcons.Download, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tải video", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Đang tải
        running.firstOrNull()?.let { t ->
            Card2(onClick = { AppState.tab.value = 1 }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { if (t.status == Status.RUNNING) t.progress else 0f },
                            modifier = Modifier.size(44.dp), strokeWidth = 4.dp,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text("${(t.progress * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Đang tải" + if (running.size > 1) " (${running.size} video)" else "", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text(t.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        SectionTitle("Cách khác để tải")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card2(Modifier.weight(1f), onClick = { activity.obtainWebView(); AppState.browserOpen.value = true }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBubble(AppIcons.Globe, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                    Text("Lướt Facebook", fontWeight = FontWeight.Bold)
                    Text("Mở video là có nút Tải", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Card2(Modifier.weight(1f), onClick = { showGuide = true }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBubble(AppIcons.Share, Color(0xFF0E9F6E), Color(0x220E9F6E))
                    Text("Từ app khác", fontWeight = FontWeight.Bold)
                    Text("Facebook, YouTube: Chia sẻ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        SectionTitle("Tải gần đây", if (recent.isNotEmpty()) "Xem tất cả" else null) { AppState.tab.value = 1 }
        if (recent.isEmpty()) {
            Card2(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    IconBubble(AppIcons.Library, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant, 52)
                    Spacer(Modifier.height(10.dp))
                    Text("Chưa có video nào", fontWeight = FontWeight.SemiBold)
                    Text("Video bạn tải sẽ hiện ở đây", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recent, key = { it.uri.toString() }) { item ->
                    Column(Modifier.width(160.dp).clip(RoundedCornerShape(16.dp)).clickable { openItem(context, item) }) {
                        Thumb(item, Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(RoundedCornerShape(16.dp)))
                        Text(
                            cleanName(item.name), fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                        )
                    }
                }
            }
        }
        Text(
            COPYRIGHT, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Spacer(Modifier.height(12.dp))
    }

    if (showGuide) ShareGuideSheet { showGuide = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareGuideSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Tải từ app Facebook, YouTube", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            listOf(
                "Mở video trong app Facebook hoặc YouTube.",
                "Bấm nút Chia sẻ dưới video (YouTube: nút Chia sẻ; Facebook: nút Chia sẻ hoặc dấu ba chấm).",
                "Chọn “Thêm” rồi chọn FB Saver. Nếu không thấy, chọn “Sao chép liên kết” rồi mở FB Saver."
            ).forEachIndexed { i, s ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(s, fontSize = 15.sp, modifier = Modifier.padding(top = 3.dp))
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Đã hiểu") }
        }
    }
}

// ===================== Trình duyệt Facebook =====================

@Composable
fun BrowserScreen(activity: MainActivity) {
    val detected by AppState.detectedUrl.collectAsState()
    val current by AppState.currentUrl.collectAsState()
    val progress by AppState.loadProgress.collectAsState()
    val error by AppState.loadError.collectAsState()
    val blank by AppState.pageBlank.collectAsState()
    val pulse by animateFloatAsState(if (detected != null) 1f else 0.9f, label = "fab")

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                val wv = activity.webView
                if (wv != null && wv.canGoBack()) wv.goBack() else AppState.browserOpen.value = false
            }) { Icon(AppIcons.Back, "Quay lại") }
            Column(Modifier.weight(1f)) {
                Text("Facebook", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    current.removePrefix("https://").removePrefix("www.").ifBlank { "facebook.com" },
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { activity.reload() }) { Icon(AppIcons.Refresh, "Tải lại") }
            IconButton(onClick = { AppState.browserOpen.value = false }) { Icon(AppIcons.Close, "Đóng") }
        }
        Box(Modifier.fillMaxWidth().height(2.dp)) {
            if (progress in 1..99) {
                LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxSize(), trackColor = Color.Transparent)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().background(Color.White)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { _ ->
                    val wv = activity.obtainWebView()
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv
                }
            )

            if (progress < 60 && error == null && current.isBlank()) {
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("Đang mở Facebook…", fontWeight = FontWeight.SemiBold)
                    Text("Mạng chậm có thể mất vài giây", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (error != null || blank) {
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    IconBubble(AppIcons.Alert, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.error.copy(alpha = 0.12f), 64)
                    Spacer(Modifier.height(16.dp))
                    Text(if (blank) "Trang Facebook chưa hiện" else "Không mở được Facebook", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        error ?: "Facebook không hiển thị nội dung ở chế độ này. Bấm “Mở cách khác” để thử phiên bản còn lại.",
                        textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { activity.switchSite() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                        Text("Mở cách khác")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { activity.reload() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                        Text("Thử lại")
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = detected != null,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExtendedFloatingActionButton(
                        onClick = { AppState.previewUrl.value = detected; AppState.detectedUrl.value = null },
                        containerColor = Brand, contentColor = Color.White,
                        shape = RoundedCornerShape(28.dp),
                        icon = { Icon(AppIcons.Download, null) },
                        text = { Text("Tải video này", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                        modifier = Modifier.scale(pulse)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = CircleShape, color = Color(0xCC111318), modifier = Modifier.size(40.dp)) {
                        IconButton(onClick = { AppState.detectedUrl.value = null }) {
                            Icon(AppIcons.Close, "Ẩn", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ===================== Bảng chọn chất lượng =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewSheet(url: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quality by remember { mutableStateOf(prefs.defaultQuality) }
    val ready by Downloader.ready.collectAsState()
    var attempt by remember { mutableIntStateOf(0) }

    val state by produceState<Result<VideoMeta>?>(null, url, attempt) {
        value = null
        value = runCatching { Downloader.fetchInfo(context, url) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val result = state
            when {
                result == null -> {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(if (ready) "Đang đọc thông tin video…" else "Đang chuẩn bị bộ tải (lần đầu mất vài giây)…", fontSize = 14.sp)
                        }
                    }
                }
                result.isFailure -> {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        IconBubble(AppIcons.Alert, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.error.copy(alpha = 0.12f), 60)
                        Spacer(Modifier.height(12.dp))
                        Text("Không đọc được video", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(Downloader.friendlyError(result.exceptionOrNull()!!), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Đóng") }
                        Button(onClick = { attempt++ }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(16.dp)) { Text("Thử lại") }
                    }
                }
                else -> {
                    val meta = result.getOrThrow()
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(18.dp)).background(Color(0xFF1F232C))) {
                        AsyncImage(model = meta.thumbnail, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        if (meta.duration > 0) {
                            Text(
                                formatDuration(meta.duration * 1000L), fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                                    .background(Color(0xB3000000), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(meta.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Quality.entries.forEach { q ->
                            val size = when (q) { Quality.HD -> meta.hdSize; Quality.SD -> meta.sdSize; Quality.AUDIO -> null }
                            QualityCard(q, size, quality == q, Modifier.weight(1f)) { quality = q }
                        }
                    }
                    Button(
                        onClick = {
                            prefs.defaultQuality = quality
                            Downloader.enqueue(context, meta, quality)
                            Toast.makeText(context, "Đang tải ở nền. Xem tiến độ ở tab Đã tải.", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(AppIcons.Download, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tải xuống · ${quality.short}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QualityCard(q: Quality, size: Long?, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) cs.primaryContainer else cs.surfaceVariant)
            .border(2.dp, if (selected) cs.primary else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(if (q == Quality.AUDIO) AppIcons.Music else AppIcons.Play, null, tint = if (selected) cs.primary else cs.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Text(q.short, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (selected) cs.onPrimaryContainer else cs.onSurface)
        Text(
            if (size != null) "~" + Formatter.formatShortFileSize(context, size) else q.tag,
            fontSize = 11.5.sp, color = cs.onSurfaceVariant, maxLines = 1
        )
    }
}

// ===================== Thư viện =====================

private fun openItem(context: android.content.Context, item: SavedItem) {
    val i = Intent(Intent.ACTION_VIEW).setDataAndType(item.uri, if (item.audio) "audio/*" else "video/*")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { context.startActivity(i) }
}

private fun cleanName(name: String): String = name.substringBeforeLast(" [").substringBeforeLast('.').ifBlank { name }

@Composable
private fun Thumb(item: SavedItem, modifier: Modifier) {
    val context = LocalContext.current
    val thumb by produceState<Bitmap?>(null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.contentResolver.loadThumbnail(item.uri, Size(480, 300), null) }.getOrNull()
        }
    }
    Box(modifier.background(if (item.audio) Color(0xFF3B2F7A) else Color(0xFF1F232C)), contentAlignment = Alignment.Center) {
        val t = thumb
        if (t != null) {
            Image(t.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Icon(if (item.audio) AppIcons.Music else AppIcons.Play, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(28.dp))
        }
        if (item.durationMs > 0) {
            Text(
                formatDuration(item.durationMs), fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                    .background(Color(0xB3000000), RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun LibraryScreen() {
    val context = LocalContext.current
    val tasks by Downloader.tasks.collectAsState()
    val savedVersion by Downloader.savedVersion.collectAsState()
    var refresh by remember { mutableIntStateOf(0) }
    var filter by remember { mutableIntStateOf(0) }
    val all by produceState(emptyList<SavedItem>(), savedVersion, refresh) {
        value = withContext(Dispatchers.IO) { Downloader.querySaved(context) }
    }
    val items = when (filter) { 1 -> all.filter { !it.audio }; 2 -> all.filter { it.audio }; else -> all }
    val scope = rememberCoroutineScope()
    var toDelete by remember { mutableStateOf<SavedItem?>(null) }
    val visibleTasks = tasks.filter { it.status != Status.DONE }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(Modifier.padding(top = 16.dp)) {
                Text("Đã tải", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${all.size} mục · ${Formatter.formatShortFileSize(context, all.sumOf { it.size })} · lưu trong Thư viện ảnh",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tất cả", "Video", "Âm thanh").forEachIndexed { i, label ->
                        FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(label) }, shape = RoundedCornerShape(12.dp))
                    }
                }
            }
        }
        if (visibleTasks.isNotEmpty()) {
            items(visibleTasks, key = { "t" + it.id }, span = { GridItemSpan(2) }) { t -> TaskRow(t) }
            if (visibleTasks.any { it.status == Status.FAILED || it.status == Status.CANCELED }) {
                item(span = { GridItemSpan(2) }) {
                    TextButton(onClick = { Downloader.clearFinished() }) { Text("Dọn các mục lỗi hoặc đã hủy") }
                }
            }
        }
        if (items.isEmpty() && visibleTasks.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    IconBubble(AppIcons.Library, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, 72)
                    Spacer(Modifier.height(16.dp))
                    Text("Chưa có gì ở đây", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Dán link video ở Trang chủ để bắt đầu.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { AppState.tab.value = 0 }, shape = RoundedCornerShape(14.dp)) { Text("Về Trang chủ") }
                }
            }
        }
        items(items, key = { it.uri.toString() }) { item ->
            SavedCard(
                item,
                onOpen = { openItem(context, item) },
                onShare = {
                    val i = Intent(Intent.ACTION_SEND).setType(if (item.audio) "audio/*" else "video/*")
                        .putExtra(Intent.EXTRA_STREAM, item.uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(Intent.createChooser(i, "Chia sẻ"))
                },
                onDelete = { toDelete = item }
            )
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Xóa khỏi máy?") },
            text = { Text("“${cleanName(item.name)}” sẽ bị xóa khỏi Thư viện ảnh.", maxLines = 3, overflow = TextOverflow.Ellipsis) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch(Dispatchers.IO) {
                        runCatching { context.contentResolver.delete(item.uri, null, null) }
                        refresh++
                    }
                    toDelete = null
                }) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Thôi") } }
        )
    }
}

@Composable
private fun TaskRow(t: DownloadTask) {
    Card2(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(80.dp).aspectRatio(16f / 10f).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1F232C))) {
                AsyncImage(model = t.thumbnail, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                when (t.status) {
                    Status.QUEUED -> Text("Đang chờ · ${t.quality.short}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Status.RUNNING -> {
                        LinearProgressIndicator(
                            progress = { t.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        val eta = if (t.eta > 0) " · còn ${DateUtils.formatElapsedTime(t.eta)}" else ""
                        Text("${(t.progress * 100).toInt()}% · ${t.quality.short}$eta", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Status.FAILED -> Text(t.error ?: "Lỗi", fontSize = 12.sp, color = MaterialTheme.colorScheme.error, maxLines = 3)
                    Status.CANCELED -> Text("Đã hủy", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Status.DONE -> Text("Xong", fontSize = 12.sp)
                }
            }
            when (t.status) {
                Status.QUEUED, Status.RUNNING -> IconButton(onClick = { Downloader.cancel(t.id) }) { Icon(AppIcons.Close, "Hủy tải") }
                Status.FAILED -> IconButton(onClick = { AppState.previewUrl.value = t.url }) { Icon(AppIcons.Refresh, "Thử lại") }
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SavedCard(item: SavedItem, onOpen: () -> Unit, onShare: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Column(Modifier.clip(RoundedCornerShape(16.dp)).combinedClickable(onClick = onOpen, onLongClick = { menu = true })) {
        Thumb(item, Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(RoundedCornerShape(16.dp)))
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(start = 2.dp)) {
                Text(cleanName(item.name), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(Formatter.formatShortFileSize(context, item.size), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(36.dp)) { Icon(AppIcons.More, "Tùy chọn", modifier = Modifier.size(20.dp)) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Mở") }, leadingIcon = { Icon(AppIcons.Play, null) }, onClick = { menu = false; onOpen() })
                    DropdownMenuItem(text = { Text("Chia sẻ") }, leadingIcon = { Icon(AppIcons.Share, null) }, onClick = { menu = false; onShare() })
                    DropdownMenuItem(text = { Text("Xóa") }, leadingIcon = { Icon(AppIcons.Trash, null) }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}

// ===================== Cài đặt =====================

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String?, onClick: (() -> Unit)?, trailing: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBubble(icon, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, 40)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            if (subtitle != null) Text(subtitle, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}

@Composable
fun SettingsScreen(activity: MainActivity, themeMode: Int, dynamic: Boolean, onTheme: (Int) -> Unit, onDynamic: (Boolean) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val scope = rememberCoroutineScope()
    var quality by remember { mutableStateOf(prefs.defaultQuality) }
    var version by remember { mutableStateOf(Downloader.version(context)) }
    var updating by remember { mutableStateOf(false) }
    var dialog by remember { mutableIntStateOf(0) } // 1 chất lượng, 2 giao diện, 3 đăng xuất
    val themeNames = listOf("Theo hệ thống", "Sáng", "Tối")
    val appVersion = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Cài đặt", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))

        Card2(Modifier.fillMaxWidth()) {
            Column {
                SettingRow(AppIcons.Play, "Chất lượng mặc định", quality.label, { dialog = 1 })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                SettingRow(AppIcons.Sparkle, "Giao diện", themeNames[themeMode], { dialog = 2 })
                if (Build.VERSION.SDK_INT >= 31) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                    SettingRow(AppIcons.Phone, "Màu theo hình nền", "Material You", { onDynamic(!dynamic) }) {
                        Switch(checked = dynamic, onCheckedChange = onDynamic)
                    }
                }
            }
        }

        Card2(Modifier.fillMaxWidth()) {
            Column {
                SettingRow(
                    AppIcons.Refresh, "Cập nhật bộ tải",
                    if (updating) "Đang cập nhật…" else "Phiên bản $version · bấm khi tải bị lỗi",
                    if (updating) null else {
                        {
                            updating = true
                            scope.launch {
                                val msg = runCatching { Downloader.updateEngine(context) }.getOrElse { "Không cập nhật được, kiểm tra mạng" }
                                version = Downloader.version(context)
                                updating = false
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) { if (updating) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                SettingRow(AppIcons.Globe, "Đổi cách mở Facebook", "Dùng khi trang Facebook bị trắng", {
                    activity.switchSite()
                    Toast.makeText(context, "Đã đổi. Mở lại Lướt Facebook để thử.", Toast.LENGTH_SHORT).show()
                })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 70.dp))
                SettingRow(AppIcons.Close, "Đăng xuất Facebook", "Xóa phiên đăng nhập trong FB Saver", { dialog = 3 })
            }
        }

        Text(
            "FB Saver $appVersion · dùng cá nhân. Tải được video Facebook và YouTube. Chỉ tải video công khai hoặc video bạn có quyền lưu. Phiên đăng nhập Facebook chỉ nằm trên máy này.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Text(
            COPYRIGHT, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
    }

    when (dialog) {
        1 -> ChoiceDialog("Chất lượng mặc định", Quality.entries.map { it.label }, quality.ordinal, { dialog = 0 }) {
            quality = Quality.entries[it]; prefs.defaultQuality = quality; dialog = 0
        }
        2 -> ChoiceDialog("Giao diện", themeNames, themeMode, { dialog = 0 }) { onTheme(it); dialog = 0 }
        3 -> AlertDialog(
            onDismissRequest = { dialog = 0 },
            title = { Text("Đăng xuất Facebook?") },
            text = { Text("Video đã tải vẫn còn. Lần sau cần đăng nhập lại khi lướt Facebook.") },
            confirmButton = { TextButton(onClick = { activity.logoutFacebook(); dialog = 0 }) { Text("Đăng xuất", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { dialog = 0 }) { Text("Thôi") } }
        )
    }
}

@Composable
private fun ChoiceDialog(title: String, options: List<String>, selected: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEachIndexed { i, o ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onPick(i) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = i == selected, onClick = { onPick(i) })
                        Text(o, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } }
    )
}

const val COPYRIGHT = "Bản quyền thuộc về ThS. Phạm Trần Nam - CV CTUMP"

fun formatDuration(ms: Long): String {
    val s = ms / 1000
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
}
