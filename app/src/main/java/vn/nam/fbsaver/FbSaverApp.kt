package vn.nam.fbsaver

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class FbSaverApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PROGRESS, "Tiến độ tải", NotificationManager.IMPORTANCE_LOW)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, "Tải xong", NotificationManager.IMPORTANCE_DEFAULT)
        )
        Downloader.init(this)
    }

    companion object {
        const val CHANNEL_PROGRESS = "progress"
        const val CHANNEL_DONE = "done"
    }
}
