package com.foodloop.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.foodloop.app.data.Product
import com.foodloop.app.data.WasteReason
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    products: List<Product>,
    today: LocalDate,
    onAddClick: () -> Unit,
    onConsumed: (Product) -> Unit,
    onWasted: (Product, WasteReason) -> Unit,
    onDelete: (Product) -> Unit,
) {
    var wasteTarget by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("FoodLoop") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) { Text("+ Ürün ekle") }
        },
    ) { padding ->
        if (products.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Henüz ürün yok. Aldığın ilk ürünü ekle!")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { UrgencySummary(products, today) }
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        today = today,
                        onConsumed = { onConsumed(product) },
                        onWasteClick = { wasteTarget = product },
                        onDelete = { onDelete(product) },
                    )
                }
            }
        }
    }

    wasteTarget?.let { product ->
        WasteReasonDialog(
            product = product,
            expired = daysLeft(today, product.expiry) < 0,
            onConfirm = { reason ->
                onWasted(product, reason)
                wasteTarget = null
            },
            onDismiss = { wasteTarget = null },
        )
    }
}

@Composable
private fun UrgencySummary(products: List<Product>, today: LocalDate) {
    val expired = products.count { daysLeft(today, it.expiry) < 0 }
    val urgent = products.count { daysLeft(today, it.expiry) in 0..3 }

    val (text, color) = when {
        expired > 0 -> "$expired ürünün tarihi geçti, $urgent ürün 3 gün içinde bitiyor" to Urgency.EXPIRED.color
        urgent > 0 -> "$urgent ürün 3 gün içinde bitiyor, önce bunları tüket" to Urgency.SOON.color
        else -> "Her şey yolunda, yakında bozulacak ürün yok" to Urgency.SAFE.color
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ProductCard(
    product: Product,
    today: LocalDate,
    onConsumed: () -> Unit,
    onWasteClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val days = daysLeft(today, product.expiry)
    val urgency = urgencyOf(days)

    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(urgency.color)
            )
            Column(Modifier.weight(1f).padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    UrgencyBadge(urgency)
                }
                Text(
                    "${product.category} • ${product.quantity} adet • SKT: ${product.expiry.toTurkish()}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    remainingText(days),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (urgency == Urgency.WEEK || urgency == Urgency.SAFE) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        urgency.color
                    },
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onConsumed, contentPadding = ButtonPadding) { Text("Tükettim") }
                    OutlinedButton(onClick = onWasteClick, contentPadding = ButtonPadding) { Text("Çöpe attım") }
                    TextButton(onClick = onDelete, contentPadding = ButtonPadding) { Text("Sil") }
                }
            }
        }
    }
}

private val ButtonPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

@Composable
private fun UrgencyBadge(urgency: Urgency) {
    val textColor = if (urgency == Urgency.WEEK) Color.Black else Color.White
    Box(
        Modifier
            .background(urgency.color, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(urgency.label, color = textColor, style = MaterialTheme.typography.labelSmall)
    }
}
