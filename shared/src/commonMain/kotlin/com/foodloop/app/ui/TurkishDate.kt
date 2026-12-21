package com.foodloop.app.ui

import kotlinx.datetime.LocalDate

private val MONTHS = listOf(
    "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
    "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık",
)

private val DAYS = listOf(
    "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar",
)

fun LocalDate.toTurkishLong(): String =
    "$day ${MONTHS[month.ordinal]}, ${DAYS[dayOfWeek.ordinal]}"
