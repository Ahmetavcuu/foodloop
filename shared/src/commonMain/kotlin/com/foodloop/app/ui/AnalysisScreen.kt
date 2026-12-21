package com.foodloop.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodloop.app.analysis.AnalysisReport
import com.foodloop.app.analysis.Period
import com.foodloop.app.analysis.Ranked
import com.foodloop.app.analysis.analyze
import com.foodloop.app.data.Product
import com.foodloop.app.ui.theme.FL
import kotlinx.datetime.LocalDate

@Composable
fun AnalysisScreen(
    products: List<Product>,
    today: LocalDate,
    onBack: () -> Unit,
) {
    var period by remember { mutableStateOf(Period.WEEK) }
    val report = remember(products, period) { analyze(products, today, period) }

    Scaffold(
        containerColor = FL.Page,
        topBar = { ScreenHeader(title = "Analiz", subtitle = "İsraf alışkanlıkların", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Period.entries.forEach { p ->
                    FilterChip(
                        selected = p == period,
                        onClick = { period = p },
                        label = { Text(p.label) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FL.Navy,
                            selectedLabelColor = FL.White,
                            labelColor = FL.Ink,
                        ),
                    )
                }
            }

            SummaryRow(report)

            if (!report.isEmpty) {
                RankedSection("En çok çöpe giden", report.mostWasted, FL.Red, "Bu dönemde çöpe giden ürün yok.")
                RankedSection("En çok tüketilen", report.mostConsumed, FL.Green, "Bu dönemde tüketilen ürün yok.")
                RankedSection(
                    title = "Çöpe gitme nedenleri",
                    items = report.reasons.map { (reason, amount) -> Ranked(reason.label, amount) },
                    color = FL.Navy,
                    emptyText = "Bu dönemde çöpe giden ürün yok.",
                )
                RankedSection(
                    title = "Kategoriye göre israf",
                    items = report.wastedByCategory.map { Ranked("${categoryEmoji(it.name)}  ${it.name}", it.amount) },
                    color = FL.Navy,
                    emptyText = "Bu dönemde çöpe giden ürün yok.",
                )
            }

            TipsSection(report.tips)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryRow(report: AnalysisReport) {
    SectionCard {
        Row(Modifier.fillMaxWidth()) {
            Stat("${report.consumedAmount}", "Tüketilen", FL.Ink, Modifier.weight(1f))
            Stat("${report.wastedAmount}", "Çöpe giden", if (report.wastedAmount > 0) FL.Red else FL.Ink, Modifier.weight(1f))
            Stat("%${report.wasteRate}", "İsraf oranı", FL.Navy, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = FL.Muted)
    }
}

@Composable
private fun RankedSection(title: String, items: List<Ranked>, color: Color, emptyText: String) {
    SectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = FL.Ink)
            if (items.isEmpty()) {
                Text(emptyText, style = MaterialTheme.typography.bodySmall, color = FL.Muted)
            } else {
                val max = items.maxOf { it.amount }.coerceAtLeast(1)
                items.forEach { BarRow(it, max, color) }
            }
        }
    }
}

@Composable
private fun BarRow(item: Ranked, max: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(item.name, style = MaterialTheme.typography.bodyMedium, color = FL.Ink, modifier = Modifier.weight(1f))
            Text("${item.amount} adet", style = MaterialTheme.typography.bodyMedium, color = FL.Muted)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(FL.Soft, RoundedCornerShape(4.dp))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(item.amount.toFloat() / max)
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun TipsSection(tips: List<String>) {
    SectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Öneriler", style = MaterialTheme.typography.titleMedium, color = FL.Ink)
            tips.forEach { tip ->
                Row {
                    Box(
                        Modifier
                            .padding(top = 8.dp)
                            .width(6.dp)
                            .height(6.dp)
                            .background(FL.Navy, RoundedCornerShape(3.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(tip, style = MaterialTheme.typography.bodyMedium, color = FL.Ink)
                }
            }
        }
    }
}
