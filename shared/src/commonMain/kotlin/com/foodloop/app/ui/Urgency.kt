package com.foodloop.app.ui

import androidx.compose.ui.graphics.Color
import com.foodloop.app.ui.theme.FL

enum class Urgency(val color: Color, val label: String) {
    EXPIRED(FL.Red, "Tarihi geçti"),
    CRITICAL(FL.Red, "Acil"),
    SOON(FL.Amber, "Yakında"),
    WEEK(FL.Yellow, "Bu hafta"),
    SAFE(FL.Green, "Güvende"),
}

fun urgencyOf(daysLeft: Int): Urgency = when {
    daysLeft < 0 -> Urgency.EXPIRED
    daysLeft <= 1 -> Urgency.CRITICAL
    daysLeft <= 3 -> Urgency.SOON
    daysLeft <= 7 -> Urgency.WEEK
    else -> Urgency.SAFE
}
