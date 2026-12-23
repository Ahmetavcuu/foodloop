package com.foodloop.app.reminder

import com.foodloop.app.data.Product
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface ReminderScheduler {
    fun schedule(product: Product, premium: Boolean)
    fun cancel(productId: Long)
}

data class Reminder(
    val id: String,
    val title: String,
    val body: String,
    val delayMillis: Long,
)

private val REMINDER_TIME = LocalTime(9, 0)

private val PREMIUM_HOURS_DAY_BEFORE = listOf(9, 11, 13, 15, 17, 19, 21)

private val PREMIUM_HOURS_LAST_DAY = listOf(11, 13, 15, 17, 19, 21)

private val PREMIUM_REMINDER_COUNT = PREMIUM_HOURS_DAY_BEFORE.size + PREMIUM_HOURS_LAST_DAY.size

fun reminderIds(productId: Long): List<String> =
    listOf("product-$productId-early", "product-$productId-last") +
        (0 until PREMIUM_REMINDER_COUNT).map { "product-$productId-p$it" }

@OptIn(ExperimentalTime::class)
fun remindersFor(product: Product, premium: Boolean): List<Reminder> {
    val zone = TimeZone.currentSystemDefault()
    val now = Clock.System.now().toEpochMilliseconds()
    fun delayUntil(date: LocalDate, time: LocalTime): Long =
        LocalDateTime(date, time).toInstant(zone).toEpochMilliseconds() - now

    val dayBefore = product.expiry.minus(1, DateTimeUnit.DAY)

    val reminders = mutableListOf(
        Reminder(
            id = "product-${product.id}-early",
            title = "${product.name} bozulmak üzere",
            body = "${product.name} ürününün son kullanma tarihine 2 gün kaldı.",
            delayMillis = delayUntil(product.expiry.minus(2, DateTimeUnit.DAY), REMINDER_TIME),
        ),
        Reminder(
            id = "product-${product.id}-last",
            title = "${product.name} için son gün",
            body = "${product.name} bugün tüketilmezse çöpe gidecek.",
            delayMillis = delayUntil(product.expiry, REMINDER_TIME),
        ),
    )

    if (premium) {
        var index = 0
        PREMIUM_HOURS_DAY_BEFORE.forEach { hour ->
            reminders += Reminder(
                id = "product-${product.id}-p$index",
                title = "${product.name}: yarın son gün",
                body = "${product.name} yarın bozuluyor. Bugün tüketmeyi planla.",
                delayMillis = delayUntil(dayBefore, LocalTime(hour, 0)),
            )
            index++
        }
        PREMIUM_HOURS_LAST_DAY.forEach { hour ->
            reminders += Reminder(
                id = "product-${product.id}-p$index",
                title = "${product.name}: bugün son gün",
                body = "${product.name} bugün tüketilmezse çöpe gidecek.",
                delayMillis = delayUntil(product.expiry, LocalTime(hour, 0)),
            )
            index++
        }
    }

    return reminders.filter { it.delayMillis > 0 }
}
