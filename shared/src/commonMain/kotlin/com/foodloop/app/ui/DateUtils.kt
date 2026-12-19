package com.foodloop.app.ui

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private const val DAY_MS = 86_400_000L

@OptIn(ExperimentalTime::class)
fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

fun millisToDate(millis: Long): LocalDate =
    LocalDate(1970, 1, 1).plus((millis / DAY_MS).toInt(), DateTimeUnit.DAY)

fun dateToMillis(date: LocalDate): Long = date.toEpochDays() * DAY_MS

fun daysLeft(today: LocalDate, expiry: LocalDate): Int = today.daysUntil(expiry)

fun remainingText(days: Int): String = when {
    days < 0 -> "${-days} gün önce geçti"
    days == 0 -> "Bugün son gün"
    days == 1 -> "Yarın son gün"
    else -> "$days gün kaldı"
}

fun LocalDate.toTurkish(): String =
    "${day.toString().padStart(2, '0')}.${month.ordinal.plus(1).toString().padStart(2, '0')}.$year"
