package vn.nam.fbsaver

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Dịch vụ chạy nền: tải lần lượt các video trong hàng đợi, hiện tiến độ trên thông báo. */
class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_PROGRESS, progressNotification("Đang chuẩn bị tải…", null), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        if (!running) {
            running = true
            scope.launch {
                var done = 0
                var failed = 0
                while (true) {
                    val task = Downloader.nextQueued() ?: break
                    nm().notify(NOTIF_PROGRESS, progressNotification(task.title, 0f))
                    Downloader.run(this@DownloadService, task) { t ->
                        nm().notify(NOTIF_PROGRESS, progressNotification(t.title, t.progress))
                    }
                    when (Downloader.tasks.value.firstOrNull { it.id == task.id }?.status) {
                        Status.DONE -> done++
                        Status.FAILED -> failed++
                        else -> {}
                    }
                }
                running = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                if (done + failed > 0) {
                    val text = buildString {
                        if (done > 0) append("Đã lưu $done video vào Thư viện")
                        if (failed > 0) { if (done > 0) append(" · "); append("$failed video lỗi") }
                    }
                    nm().notify(NOTIF_DONE, doneNotification(text))
                }
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun nm() = getSystemService(NotificationManager::class.java)

    private fun openAppIntent(): PendingIntent {
        val i = Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN_LIBRARY, true)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(this, 1, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun progressNotification(title: String, progress: Float?): Notification {
        val b = Notification.Builder(this, FbSaverApp.CHANNEL_PROGRESS)
            .setSmallIcon(R.drawable.ic_stat_download)
            .setContentTitle(title)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent())
        if (progress == null) {
            b.setProgress(0, 0, true)
        } else {
            val pct = (progress * 100).toInt()
            b.setContentText("Đang tải $pct%")
            b.setProgress(100, pct, pct == 0)
        }
        return b.build()
    }

    private fun doneNotification(text: String): Notification =
        Notification.Builder(this, FbSaverApp.CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_stat_download)
            .setContentTitle("FB Saver")
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()

    companion object {
        const val NOTIF_PROGRESS = 1
        const val NOTIF_DONE = 2
    }
}
