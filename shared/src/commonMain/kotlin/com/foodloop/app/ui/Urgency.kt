package com.foodloop.app.ui

import androidx.compose.ui.graphics.Color

enum class Urgency(val color: Color, val label: String) {
    EXPIRED(Color(0xFFB71C1C), "Tarihi geçti"),
    CRITICAL(Color(0xFFE53935), "Acil"),
    SOON(Color(0xFFFB8C00), "Yakında"),
    WEEK(Color(0xFFFDD835), "Bu hafta"),
    SAFE(Color(0xFF43A047), "Güvende"),
}

fun urgencyOf(daysLeft: Int): Urgency = when {
    daysLeft < 0 -> Urgency.EXPIRED
    daysLeft <= 1 -> Urgency.CRITICAL
    daysLeft <= 3 -> Urgency.SOON
    daysLeft <= 7 -> Urgency.WEEK
    else -> Urgency.SAFE
}
