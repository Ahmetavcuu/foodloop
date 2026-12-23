package com.foodloop.app.reminder

import com.foodloop.app.data.Product
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

class IosReminderScheduler : ReminderScheduler {

    private val center = UNUserNotificationCenter.currentNotificationCenter()

    fun requestPermission() {
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        ) { _, _ -> }
    }

    override fun schedule(product: Product, premium: Boolean) {
        remindersFor(product, premium).forEach { reminder ->
            val content = UNMutableNotificationContent()
            content.setTitle(reminder.title)
            content.setBody(reminder.body)

            val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                reminder.delayMillis / 1000.0,
                false,
            )
            val request = UNNotificationRequest.requestWithIdentifier(reminder.id, content, trigger)
            center.addNotificationRequest(request, null)
        }
    }

    override fun cancel(productId: Long) {
        center.removePendingNotificationRequestsWithIdentifiers(reminderIds(productId))
    }
}
