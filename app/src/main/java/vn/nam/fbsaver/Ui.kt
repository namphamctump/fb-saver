package vn.nam.fbsaver

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.text.format.Formatter
import android.util.Size
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------- Giao diện chung ----------

private val Accent = Color(0xFF4F7DFF)

private val AppDarkColors: ColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A3A6B),
    onPrimaryContainer = Color(0xFFDDE4FF),
    secondaryContainer = Color(0x554F7DFF),
    background = Color(0xFF0E1014),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF0E1014),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF1A1D24),
    onSurfaceVariant = Color(0xFFA3A9B6),
    surfaceContainer = Color(0xFF14171D),
    surfaceContainerHigh = Color(0xFF1A1D24),
    surfaceContainerLow = Color(0xFF14171D),
    outline = Color(0xFF3A3F4B)
)

val DownloadIcon: ImageVector by lazy {
    ImageVector.Builder("download", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12f, 4f); lineTo(12f, 15f)
            moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f)
            moveTo(5f, 20f); lineTo(19f, 20f)
        }
    }.build()
}

@Composable
fun FbSaverRoot(activity: MainActivity) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var dynamic by remember { mutableStateOf(prefs.dynamicColor) }
    val colors = if (dynamic && Build.VERSION.SDK_INT >= 31) dynamicDarkColorScheme(context) else AppDarkColors

    MaterialTheme(colorScheme = colors) {
        val tab by AppState.tab.collectAsState()
        val tasks by Downloader.tasks.collectAsState()
        val previewUrl by AppState.previewUrl.collectAsState()
        val clipUrl by AppState.clipboardUrl.collectAsState()
        val snackbar = remember { SnackbarHostState() }
        val active = tasks.count { it.status == Status.RUNNING || it.status == Status.QUEUED }

        LaunchedEffect(clipUrl) {
            val url = clipUrl ?: return@LaunchedEffect
            val r = snackbar.showSnackbar("Tải video vừa sao chép?", actionLabel = "Tải", withDismissAction = true)
            if (r == SnackbarResult.ActionPerformed) AppState.previewUrl.value = url
            AppState.clipboardUrl.value = null
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    NavigationBarItem(
                        selected = tab == 0, onClick = { AppState.tab.value = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Facebook") }
                    )
                    NavigationBarItem(
                        selected = tab == 1, onClick = { AppState.tab.value = 1 },
                        icon = {
                            BadgedBox(badge = { if (active > 0) Badge { Text("$active") } }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                            }
                        },
                        label = { Text("Đã tải") }
                    )
                    NavigationBarItem(
                        selected = tab == 2, onClick = { AppState.tab.value = 2 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Cài đặt") }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                // Giữ trình duyệt luôn sống để không phải tải lại trang khi đổi tab.
                Box(if (tab == 0) Modifier.fillMaxSize() else Modifier.size(0.dp)) {
                    BrowserScreen(activity)
                }
                when (tab) {
                    1 -> LibraryScreen()
                    2 -> SettingsScreen(activity, dynamic) { dynamic = it; prefs.dynamicColor = it }
                }
            }
        }

        previewUrl?.let { url -> PreviewSheet(url) { AppState.previewUrl.value = null } }
    }
}

// ---------- Tab Facebook: trình duyệt trong app ----------

@Composable
fun BrowserScreen(activity: MainActivity) {
    val detected by AppState.detectedUrl.collectAsState()
    val current by AppState.currentUrl.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) { Icon(DownloadIcon, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("FB Saver", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    current.removePrefix("https://").ifBlank { "m.facebook.com" },
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { AppState.previewUrl.value = AppState.currentUrl.value.ifBlank { null } }) {
                Icon(DownloadIcon, contentDescription = "Tải video trên trang này")
            }
            IconButton(onClick = { activity.webView.reload() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Tải lại trang")
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { _ ->
                    (activity.webView.parent as? ViewGroup)?.removeView(activity.webView)
                    activity.webView
                }
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = detected != null,
                modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
                enter = slideInVertically { it * 2 },
                exit = slideOutVertically { it * 2 }
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF2F4F8),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Đã nhận video đang xem", color = Color(0xFF0E1014), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Bấm Tải để chọn chất lượng", color = Color(0xFF4A505C), fontSize = 12.sp)
                        }
                        IconButton(onClick = { AppState.detectedUrl.value = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Ẩn", tint = Color(0xFF4A505C))
                        }
                        Button(
                            onClick = { AppState.previewUrl.value = detected; AppState.detectedUrl.value = null },
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(DownloadIcon, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tải", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------- Bảng xem trước và chọn chất lượng ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewSheet(url: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var quality by remember { mutableStateOf(prefs.defaultQuality) }
    var rememberChoice by remember { mutableStateOf(prefs.rememberQuality) }
    val ready by Downloader.ready.collectAsState()

    val state by produceState<Result<VideoMeta>?>(null, url) {
        value = runCatching { Downloader.fetchInfo(context, url) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val result = state
            when {
                result == null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(if (ready) "Đang đọc thông tin video…" else "Đang chuẩn bị bộ tải (lần đầu mất vài giây)…")
                    }
                }
                result.isFailure -> {
                    Text("Không đọc được video", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(
                        Downloader.friendlyError(result.exceptionOrNull()!!),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Đóng") }
                }
                else -> {
                    val meta = result.getOrThrow()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(120.dp).height(72.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF2A2F3A))) {
                            AsyncImage(
                                model = meta.thumbnail, contentDescription = null,
                                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                            )
                            if (meta.duration > 0) {
                                Text(
                                    formatDuration(meta.duration * 1000L), fontSize = 11.sp, color = Color.White,
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                                        .background(Color(0x99000000), RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(meta.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                    Text("Chất lượng", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Quality.entries.forEach { q ->
                        val size = when (q) {
                            Quality.HD -> meta.hdSize
                            Quality.SD -> meta.sdSize
                            Quality.AUDIO -> null
                        }
                        QualityRow(q, size, selected = quality == q) { quality = q }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rememberChoice, onCheckedChange = { rememberChoice = it })
                        Text("Nhớ lựa chọn này cho lần sau", fontSize = 14.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp)) { Text("Lướt tiếp") }
                        Button(
                            onClick = {
                                prefs.rememberQuality = rememberChoice
                                if (rememberChoice) prefs.defaultQuality = quality
                                Downloader.enqueue(context, meta, quality)
                                Toast.makeText(context, "Đang tải ở nền, xem ở tab Đã tải", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                            modifier = Modifier.weight(2f).height(52.dp)
                        ) {
                            Icon(DownloadIcon, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tải xuống", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QualityRow(q: Quality, size: Long?, selected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFF232A3D) else Color(0xFF20232B),
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.fillMaxWidth().selectable(selected = selected, onClick = onClick)
    ) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.weight(1f)) {
                Text(q.label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(q.note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (size != null) {
                Text("~" + Formatter.formatShortFileSize(context, size), fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
            }
        }
    }
}

// ---------- Tab Đã tải ----------

@Composable
fun LibraryScreen() {
    val context = LocalContext.current
    val tasks by Downloader.tasks.collectAsState()
    val savedVersion by Downloader.savedVersion.collectAsState()
    var refresh by remember { mutableStateOf(0) }
    val items by produceState(emptyList<SavedItem>(), savedVersion, refresh) {
        value = withContext(Dispatchers.IO) { Downloader.querySaved(context) }
    }
    val scope = rememberCoroutineScope()
    var toDelete by remember { mutableStateOf<SavedItem?>(null) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text("Đã tải", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                val total = items.sumOf { it.size }
                Text(
                    "${items.size} mục · ${Formatter.formatShortFileSize(context, total)} · trong Thư viện ảnh",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        val visibleTasks = tasks.filter { it.status != Status.DONE }
        if (visibleTasks.isNotEmpty()) {
            items(visibleTasks, key = { "t" + it.id }, span = { GridItemSpan(2) }) { t -> TaskCard(t) }
            if (visibleTasks.any { it.status == Status.FAILED || it.status == Status.CANCELED }) {
                item(span = { GridItemSpan(2) }) {
                    TextButton(onClick = { Downloader.clearFinished() }) { Text("Xóa các mục lỗi hoặc đã hủy") }
                }
            }
        }
        if (items.isEmpty() && visibleTasks.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Text(
                    "Chưa có video nào. Mở một video ở tab Facebook rồi bấm Tải, hoặc trong app Facebook bấm Chia sẻ và chọn FB Saver.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
        items(items, key = { it.uri.toString() }) { item ->
            SavedCard(
                item,
                onOpen = {
                    val i = Intent(Intent.ACTION_VIEW).setDataAndType(item.uri, if (item.audio) "audio/*" else "video/*")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    runCatching { context.startActivity(i) }
                },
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
            title = { Text("Xóa video này?") },
            text = { Text(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch(Dispatchers.IO) {
                        runCatching { context.contentResolver.delete(item.uri, null, null) }
                        refresh++
                    }
                    toDelete = null
                }) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Thôi") } }
        )
    }
}

@Composable
private fun TaskCard(t: DownloadTask) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(72.dp).height(48.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A2F3A))) {
                AsyncImage(model = t.thumbnail, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                when (t.status) {
                    Status.QUEUED -> Text("Đang chờ · ${t.quality.label}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Status.RUNNING -> {
                        LinearProgressIndicator(progress = { t.progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
                        Spacer(Modifier.height(4.dp))
                        Text("${(t.progress * 100).toInt()}% · ${t.quality.label}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Status.FAILED -> Text(t.error ?: "Lỗi", fontSize = 12.sp, color = Color(0xFFFF8A80), maxLines = 3)
                    Status.CANCELED -> Text("Đã hủy", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Status.DONE -> Text("Xong", fontSize = 12.sp)
                }
            }
            when (t.status) {
                Status.QUEUED, Status.RUNNING -> IconButton(onClick = { Downloader.cancel(t.id) }) {
                    Icon(Icons.Default.Close, contentDescription = "Hủy tải")
                }
                Status.FAILED -> IconButton(onClick = { AppState.previewUrl.value = t.url }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Thử lại")
                }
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
    val thumb by produceState<Bitmap?>(null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.contentResolver.loadThumbnail(item.uri, Size(480, 270), null) }.getOrNull()
        }
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.combinedClickable(onClick = onOpen, onLongClick = { menu = true })
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).background(Color(0xFF2A2F3A))) {
            thumb?.let {
                Image(it.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            if (item.audio && thumb == null) {
                Text("MP3", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
            }
            if (item.durationMs > 0) {
                Text(
                    formatDuration(item.durationMs), fontSize = 11.sp, color = Color.White,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        .background(Color(0x99000000), RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Row(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.name.substringBeforeLast(" ["), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(Formatter.formatShortFileSize(context, item.size), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.Share, contentDescription = "Tùy chọn") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Chia sẻ") }, leadingIcon = { Icon(Icons.Default.Share, null) }, onClick = { menu = false; onShare() })
                    DropdownMenuItem(text = { Text("Xóa") }, leadingIcon = { Icon(Icons.Default.Delete, null) }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}

// ---------- Tab Cài đặt ----------

@Composable
fun SettingsScreen(activity: MainActivity, dynamic: Boolean, onDynamic: (Boolean) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val scope = rememberCoroutineScope()
    var quality by remember { mutableStateOf(prefs.defaultQuality) }
    var version by remember { mutableStateOf(Downloader.version(context)) }
    var updating by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Cài đặt", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Text("Chất lượng mặc định", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Quality.entries.forEach { q ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = quality == q, onClick = { quality = q; prefs.defaultQuality = q }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = quality == q, onClick = { quality = q; prefs.defaultQuality = q })
                Text(q.label)
            }
        }
        HorizontalDivider()

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Màu theo hình nền máy", fontWeight = FontWeight.SemiBold)
                Text("Material You, Android 12 trở lên", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = dynamic, onCheckedChange = onDynamic)
        }
        HorizontalDivider()

        Column {
            Text("Bộ tải (yt-dlp)", fontWeight = FontWeight.SemiBold)
            Text("Phiên bản $version. Khi tải lỗi do Facebook thay đổi, bấm cập nhật.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(
                enabled = !updating,
                onClick = {
                    updating = true
                    scope.launch {
                        val msg = runCatching { Downloader.updateEngine(context) }.getOrElse { "Không cập nhật được: kiểm tra mạng" }
                        version = Downloader.version(context)
                        updating = false
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                }
            ) { Text(if (updating) "Đang cập nhật…" else "Cập nhật bộ tải") }
        }
        HorizontalDivider()

        OutlinedButton(
            onClick = { confirmLogout = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80))
        ) { Text("Đăng xuất Facebook khỏi FB Saver") }

        Spacer(Modifier.weight(1f))
        Text(
            "FB Saver dùng cá nhân. Chỉ tải video công khai hoặc video bạn có quyền lưu. Phiên đăng nhập Facebook chỉ nằm trên máy này.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Đăng xuất Facebook?") },
            text = { Text("Video đã tải vẫn còn. Lần sau cần đăng nhập lại ở tab Facebook.") },
            confirmButton = { TextButton(onClick = { activity.logoutFacebook(); confirmLogout = false }) { Text("Đăng xuất") } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Thôi") } }
        )
    }
}

fun formatDuration(ms: Long): String {
    val s = ms / 1000
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
}
