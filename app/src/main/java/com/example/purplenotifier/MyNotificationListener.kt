package com.example.purplenotifier

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.purplenotifier.data.UserConfigRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class MyNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)
    private lateinit var repository: UserConfigRepository

    override fun onCreate() {
        super.onCreate()
        repository = UserConfigRepository(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""



        if (!packageName.equals("com.ncsoft.community", ignoreCase = true)) return
        if (!text.contains("dead", ignoreCase = true)) return

        scope.launch {
            val config = repository.loadUserConfig()
            val matchedChar = config.characters.firstOrNull { char ->
                char.active && title.contains(char.name, ignoreCase = true)
            }

            if (matchedChar != null) {
                Log.d("PurpleNotifier", "Notification from: $packageName | title=$title | text=$text")

                val message = "${matchedChar.name} has died, check bosses!"
                sendToDiscord(message)
            }
        }
    }

    private fun sendToDiscord(message: String) {
        val webhookUrl = "YOUR_WEBHOOK_URL"
        val json = """{"content": "@here $message"}"""

        Thread {
            try {
                val url = URL(webhookUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                OutputStreamWriter(conn.outputStream).use { it.write(json) }
                conn.inputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}
