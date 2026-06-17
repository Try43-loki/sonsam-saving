package com.example.sonam_saving.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.sonam_saving.R
import com.example.sonam_saving.di.ServiceLocator
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

const val PUSH_CHANNEL_ID = "sonsam_push"
const val PUSH_CHANNEL_NAME = "Sonsam Saving"

class SonsamMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch {
            val jwt = ServiceLocator.tokenStore.getToken().first()
            if (!jwt.isNullOrBlank()) {
                ServiceLocator.pushRepository.registerToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: "Sonsam Saving"
        val body = data["message"] ?: message.notification?.body ?: ""
        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        ensureChannel(this)
        val notification = NotificationCompat.Builder(this, PUSH_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(this).notify(Random.nextInt(), notification)
    }

    companion object {
        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                if (manager.getNotificationChannel(PUSH_CHANNEL_ID) == null) {
                    manager.createNotificationChannel(
                        NotificationChannel(
                            PUSH_CHANNEL_ID,
                            PUSH_CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_HIGH
                        ).apply { description = "Transfers, low balance, and monthly reports" }
                    )
                }
            }
        }
    }
}
