package com.foodloop.app.reminder

import com.foodloop.app.data.Product
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface ReminderScheduler {
    fun schedule(product: Product)
    fun cancel(productId: Long)
}

data class Reminder(
    val id: String,
    val title: String,
    val body: String,
    val delayMillis: Long,
)

private val REMINDER_TIME = LocalTime(9, 0)

fun reminderIds(productId: Long): List<String> =
    listOf("product-$productId-early", "product-$productId-last")

@OptIn(ExperimentalTime::class)
fun remindersFor(product: Product): List<Reminder> {
    val zone = TimeZone.currentSystemDefault()
    val now = Clock.System.now().toEpochMilliseconds()
    val (earlyId, lastId) = reminderIds(product.id)

    val early = LocalDateTime(product.expiry.minus(2, DateTimeUnit.DAY), REMINDER_TIME)
    val last = LocalDateTime(product.expiry, REMINDER_TIME)

    return listOf(
        Reminder(
            id = earlyId,
            title = "${product.name} bozulmak üzere",
            body = "${product.name} ürününün son kullanma tarihine 2 gün kaldı.",
            delayMillis = early.toInstant(zone).toEpochMilliseconds() - now,
        ),
        Reminder(
            id = lastId,
            title = "${product.name} için son gün",
            body = "${product.name} bugün tüketilmezse çöpe gidecek.",
            delayMillis = last.toInstant(zone).toEpochMilliseconds() - now,
        ),
    ).filter { it.delayMillis > 0 }
}
