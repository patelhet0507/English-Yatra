package com.example.core

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private const val SERVICE_TAG = "YatraMessagingService"

class YatraMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(SERVICE_TAG, "FCM token refreshed.")
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        val appContext = applicationContext
        serviceScope.launch {
            PushNotificationManager.syncTokenAndTopics(
                context = appContext,
                uid = uid,
                overrideToken = token
            )
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        val title = remoteMessage.notification?.title
            ?: data[PushExtras.TITLE]
            ?: "English Yatra"
        val body = remoteMessage.notification?.body
            ?: data[PushExtras.BODY]
            ?: "Tap to explore the latest update."

        val enrichedData = data.toMutableMap().apply {
            putIfAbsent(PushExtras.TITLE, title)
            putIfAbsent(PushExtras.BODY, body)
        }
        PushNotificationManager.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            data = enrichedData,
            messageId = remoteMessage.messageId
        )
    }
}
