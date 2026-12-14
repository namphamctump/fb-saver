package vn.nam.fbsaver

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Bộ biểu tượng nét mảnh dùng thống nhất trong app. */
object AppIcons {
    private fun stroke(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach {
                addPath(
                    pathData = addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()

    val Download by lazy { stroke("download", "M12 3v12", "M7 10l5 5 5-5", "M5 21h14") }
    val Home by lazy { stroke("home", "M3 10.5L12 3l9 7.5", "M5 9v11a1 1 0 0 0 1 1h4v-6h4v6h4a1 1 0 0 0 1-1V9") }
    val Library by lazy { stroke("library", "M6 4h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M10 8.5l5 3.5-5 3.5z") }
    val Settings by lazy { stroke("settings", "M4 7h10", "M18 7h2", "M4 17h2", "M10 17h10", "M16 5v4", "M8 15v4") }
    val Link by lazy { stroke("link", "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71", "M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71") }
    val Paste by lazy { stroke("paste", "M9 3h6v4H9z", "M15 5h2a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h2") }
    val Globe by lazy { stroke("globe", "M12 21a9 9 0 1 0 0-18a9 9 0 0 0 0 18z", "M3 12h18", "M12 3c2.5 2.7 3.8 5.7 3.8 9s-1.3 6.3-3.8 9", "M12 3c-2.5 2.7-3.8 5.7-3.8 9s1.3 6.3 3.8 9") }
    val Share by lazy { stroke("share", "M4 12v7a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-7", "M16 6l-4-4-4 4", "M12 2v13") }
    val Close by lazy { stroke("close", "M18 6L6 18", "M6 6l12 12") }
    val Back by lazy { stroke("back", "M15 18l-6-6 6-6") }
    val Refresh by lazy { stroke("refresh", "M20 12a8 8 0 1 1-2.34-5.66", "M20 4v5h-5") }
    val Trash by lazy { stroke("trash", "M3 6h18", "M8 6V4h8v2", "M19 6l-1 14H6L5 6") }
    val Music by lazy { stroke("music", "M9 18V5l12-2v13", "M6 21a3 3 0 1 0 0-6a3 3 0 0 0 0 6z", "M18 19a3 3 0 1 0 0-6a3 3 0 0 0 0 6z") }
    val Play by lazy { stroke("play", "M7 4l13 8-13 8z") }
    val Alert by lazy { stroke("alert", "M12 21a9 9 0 1 0 0-18a9 9 0 0 0 0 18z", "M12 8v5", "M12 16.5v.01") }
    val Check by lazy { stroke("check", "M5 12l5 5L20 7") }
    val More by lazy { stroke("more", "M12 5v.01", "M12 12v.01", "M12 19v.01") }
    val Phone by lazy { stroke("phone", "M8 2h8a2 2 0 0 1 2 2v16a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z", "M11 18h2") }
    val Sparkle by lazy { stroke("sparkle", "M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8z") }
}
