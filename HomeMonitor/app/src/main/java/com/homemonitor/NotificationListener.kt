package com.homemonitor

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * NotificationListener
 *
 * Receives notifications while notification access is granted and stores them
 * in [NotificationStore] so the /notifications command can show the last
 * 48 hours of notifications.
 */
class NotificationListener : NotificationListenerService() {

    companion object {
        private const val TAG = "NotificationListener"
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            activeNotifications?.forEach { record(it) }
        } catch (e: Exception) {
            Log.w(TAG, "onListenerConnected failed: ${e.message}")
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        record(sbn)
    }

    private fun record(sbn: StatusBarNotification) {
        try {
            if (sbn.packageName == packageName) return
            val extras = sbn.notification?.extras ?: return

            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val text  = (
                extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            )?.toString().orEmpty()

            if (title.isBlank() && text.isBlank()) return

            val appName = try {
                val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
                packageManager.getApplicationLabel(ai).toString()
            } catch (_: Exception) {
                sbn.packageName
            }

            NotificationStore.add(
                context      = this,
                pkg          = sbn.packageName,
                app          = appName,
                title        = title,
                text         = text,
                timeMs       = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.w(TAG, "record failed: ${e.message}")
        }
    }
}
