package com.foodloop.app.analysis

import com.foodloop.app.data.Product
import com.foodloop.app.data.ProductStatus
import com.foodloop.app.data.WasteReason
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

enum class Period(val days: Int, val label: String, val previousLabel: String) {
    WEEK(7, "Haftalık", "geçen hafta"),
    MONTH(30, "Aylık", "geçen ay"),
}

data class Ranked(val name: String, val amount: Int)

data class AnalysisReport(
    val consumedAmount: Int,
    val wastedAmount: Int,
    val wasteRate: Int,
    val previousWasteRate: Int?,
    val mostWasted: List<Ranked>,
    val mostConsumed: List<Ranked>,
    val reasons: List<Pair<WasteReason, Int>>,
    val wastedByCategory: List<Ranked>,
    val tips: List<String>,
) {
    val isEmpty: Boolean get() = consumedAmount + wastedAmount == 0
}

fun analyze(products: List<Product>, today: LocalDate, period: Period): AnalysisReport {
    val start = today.minus(period.days - 1, DateTimeUnit.DAY)
    val previousEnd = start.minus(1, DateTimeUnit.DAY)
    val previousStart = previousEnd.minus(period.days - 1, DateTimeUnit.DAY)

    val current = closedBetween(products, start, today)
    val previous = closedBetween(products, previousStart, previousEnd)

    val wasted = current.filter { it.status == ProductStatus.WASTED.name }
    val consumed = current.filter { it.status == ProductStatus.CONSUMED.name }

    val wastedAmount = wasted.sumOf { it.quantity }
    val consumedAmount = consumed.sumOf { it.quantity }

    val reasons = wasted
        .groupBy { reasonOf(it) }
        .mapValues { (_, items) -> items.sumOf { it.quantity } }
        .toList()
        .sortedByDescending { it.second }

    val report = AnalysisReport(
        consumedAmount = consumedAmount,
        wastedAmount = wastedAmount,
        wasteRate = rateOf(current) ?: 0,
        previousWasteRate = rateOf(previous),
        mostWasted = rank(wasted) { it.name.trim() },
        mostConsumed = rank(consumed) { it.name.trim() },
        reasons = reasons,
        wastedByCategory = rank(wasted) { it.category },
        tips = emptyList(),
    )
    return report.copy(tips = buildTips(report, wasted, period))
}

private fun closedBetween(products: List<Product>, from: LocalDate, to: LocalDate): List<Product> =
    products.filter { product ->
        val closed = product.closedDate?.let { LocalDate.parse(it) }
        closed != null && closed >= from && closed <= to
    }

private fun rateOf(items: List<Product>): Int? {
    val total = items.sumOf { it.quantity }
    if (total == 0) return null
    val wasted = items.filter { it.status == ProductStatus.WASTED.name }.sumOf { it.quantity }
    return wasted * 100 / total
}

private fun rank(items: List<Product>, key: (Product) -> String): List<Ranked> =
    items
        .groupBy(key)
        .map { (name, group) -> Ranked(name, group.sumOf { it.quantity }) }
        .sortedByDescending { it.amount }
        .take(3)

private fun reasonOf(product: Product): WasteReason =
    product.wasteReason
        ?.let { name -> WasteReason.entries.firstOrNull { it.name == name } }
        ?: WasteReason.TARIHI_GECTI

private fun buildTips(report: AnalysisReport, wasted: List<Product>, period: Period): List<String> {
    if (report.isEmpty) {
        return listOf("Analiz için ürünleri ana ekranda \"Tükettim\" veya \"Çöpe attım\" ile kapat.")
    }

    val tips = mutableListOf<String>()

    wasted
        .filter { reasonOf(it) == WasteReason.FAZLA_ALDIM }
        .groupBy { it.name.trim() }
        .filter { (_, items) -> items.sumOf { it.quantity } >= 2 }
        .keys
        .forEach { name -> tips += "$name ürününü fazla alıyorsun. Bir sonraki alışverişte daha az ya da daha küçük paket al." }

    val reasonAmount = report.reasons.toMap()

    if ((reasonAmount[WasteReason.UNUTTUM] ?: 0) >= 2) {
        tips += "Unutulan ürünler çok. Ana ekrandaki turuncu ve kırmızı ürünleri her gün kontrol et, buzdolabında bunları öne koy."
    }
    if ((reasonAmount[WasteReason.TARIHI_GECTI] ?: 0) >= 2) {
        tips += "Tarihi geçen ürünler çok. Markette son kullanma tarihi uzun olanları seç, evde önce eski ürünleri tüket."
    }
    if ((reasonAmount[WasteReason.BOZULDU] ?: 0) >= 2) {
        tips += "Bozulan ürünler çok. Saklama koşullarını kontrol et; sebze ve meyveleri ayrı, et ürünlerini en soğuk rafta sakla."
    }

    val disliked = wasted.filter { reasonOf(it) == WasteReason.BEGENMEDIM }.map { it.name.trim() }.distinct()
    if (disliked.isNotEmpty()) {
        tips += "Beğenmediğin ürünleri alışveriş listenden çıkar: ${disliked.joinToString()}."
    }

    report.wastedByCategory.firstOrNull()?.let { top ->
        if (top.amount >= 3) {
            tips += "En çok israf ${top.name} kategorisinde. Bu kategoride haftalık alışverişi azaltmayı dene."
        }
    }

    if (report.wasteRate >= 30) {
        tips += "İsraf oranın %${report.wasteRate}. Alışverişe çıkmadan önce evde ne olduğuna bakıp liste yap."
    }

    report.previousWasteRate?.let { previous ->
        when {
            report.wasteRate < previous ->
                tips += "Harika! İsraf oranın ${period.previousLabel} %$previous idi, şimdi %${report.wasteRate}."
            report.wasteRate > previous ->
                tips += "İsraf oranın ${period.previousLabel} %$previous idi, şimdi %${report.wasteRate}. Biraz daha dikkat!"
        }
    }

    report.mostConsumed.firstOrNull()?.let { top ->
        tips += "En çok tükettiğin ürün ${top.name}. Bu ürünü düzenli alabilirsin, israf riski düşük."
    }

    if (report.wastedAmount == 0) {
        tips += "Bu dönemde hiçbir ürün çöpe gitmedi, böyle devam!"
    }

    return tips
}
