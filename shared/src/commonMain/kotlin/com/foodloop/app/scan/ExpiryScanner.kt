package com.foodloop.app.scan

import androidx.compose.runtime.Composable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class ExpiryScanLauncher(
    val takePhoto: () -> Unit,
    val pickPhoto: () -> Unit,
)

@Composable
expect fun rememberExpiryScanner(onText: (String?) -> Unit): ExpiryScanLauncher

private val DAY_MONTH_YEAR = Regex("""(\d{1,2})\s*[./\-]\s*(\d{1,2})\s*[./\-]\s*(\d{4}|\d{2})""")

private val YEAR_MONTH_DAY = Regex("""(\d{4})\s*[./\-]\s*(\d{1,2})\s*[./\-]\s*(\d{1,2})""")

private val MONTH_YEAR = Regex("""(?<![\d./\-])(\d{1,2})\s*[./]\s*(\d{4})(?![\d./\-])""")

fun parseExpiryDate(text: String, today: LocalDate): LocalDate? {
    val cleaned = text
        .replace('O', '0')
        .replace('o', '0')
        .replace(',', '.')

    val candidates = mutableListOf<LocalDate>()

    YEAR_MONTH_DAY.findAll(cleaned).forEach { m ->
        val (y, mo, d) = m.destructured
        dateOrNull(y.toInt(), mo.toInt(), d.toInt())?.let { candidates += it }
    }

    DAY_MONTH_YEAR.findAll(cleaned).forEach { m ->
        val (d, mo, y) = m.destructured
        val year = if (y.length == 2) 2000 + y.toInt() else y.toInt()
        dateOrNull(year, mo.toInt(), d.toInt())?.let { candidates += it }
    }

    if (candidates.isEmpty()) {
        MONTH_YEAR.findAll(cleaned).forEach { m ->
            val (mo, y) = m.destructured
            val firstDay = dateOrNull(y.toInt(), mo.toInt(), 1) ?: return@forEach
            candidates += firstDay.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        }
    }

    val plausible = candidates.filter { it.year in (today.year - 1)..(today.year + 10) }
    return plausible.maxOrNull()
}

private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? =
    runCatching { LocalDate(year, month, day) }.getOrNull()
