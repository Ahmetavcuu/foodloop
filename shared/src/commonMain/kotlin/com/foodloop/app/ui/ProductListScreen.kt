package com.foodloop.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foodloop.app.data.Product
import com.foodloop.app.data.WasteReason
import com.foodloop.app.premium.FREE_PRODUCT_LIMIT
import com.foodloop.app.ui.theme.FL
import kotlinx.datetime.LocalDate

private val ButtonPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)

@Composable
fun ProductListScreen(
    products: List<Product>,
    today: LocalDate,
    premium: Boolean,
    onAddClick: () -> Unit,
    onAnalysisClick: () -> Unit,
    onShoppingClick: () -> Unit,
    onPremiumClick: () -> Unit,
    onConsumed: (Product) -> Unit,
    onWasted: (Product, WasteReason) -> Unit,
    onDelete: (Product) -> Unit,
) {
    var wasteTarget by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        containerColor = FL.Page,
        topBar = {
            ScreenHeader(
                title = "FoodLoop",
                subtitle = today.toTurkishLong(),
                showLogo = true,
                action = {
                    Button(
                        onClick = onAnalysisClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = FL.White, contentColor = FL.Navy),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    ) { Text("Analiz", fontWeight = FontWeight.Medium) }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = FL.Navy,
                contentColor = FL.White,
                shape = RoundedCornerShape(16.dp),
            ) { Text("+  Ürün ekle", fontWeight = FontWeight.Medium) }
        },
    ) { padding ->
        if (products.isEmpty()) {
            Box(
                Modifier.fillMaxSize().padding(padding).padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Mutfağın şimdilik boş",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp,
                        color = FL.Ink,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Aldığın ürünleri ekle, son kullanma tarihlerini senin yerine takip edelim.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FL.Muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(24.dp))
                    QuickActions(premium, onShoppingClick, onPremiumClick)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item { Summary(products, today) }
                item { QuickActions(premium, onShoppingClick, onPremiumClick) }
                item {
                    Row(
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Ürünlerim",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            color = FL.Ink,
                            modifier = Modifier.weight(1f),
                        )
                        if (!premium) {
                            Text(
                                "${products.size} / $FREE_PRODUCT_LIMIT",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (products.size >= FREE_PRODUCT_LIMIT) FL.Red else FL.Muted,
                            )
                        }
                    }
                }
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
private fun QuickActions(
    premium: Boolean,
    onShoppingClick: () -> Unit,
    onPremiumClick: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionCard(modifier = Modifier.weight(1f).clickable(onClick = onShoppingClick)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🛒", fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Alışveriş", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = FL.Ink)
                    Text(if (premium) "Önerileri gör" else "🔒 Premium", style = MaterialTheme.typography.labelSmall, color = FL.Muted)
                }
            }
        }
        SectionCard(modifier = Modifier.weight(1f).clickable(onClick = onPremiumClick)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⭐", fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Premium", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = FL.Ink)
                    Text(if (premium) "Aktif" else "Özellikleri gör", style = MaterialTheme.typography.labelSmall, color = if (premium) FL.Green else FL.Muted)
                }
            }
        }
    }
}

@Composable
private fun Summary(products: List<Product>, today: LocalDate) {
    val expired = products.count { daysLeft(today, it.expiry) < 0 }
    val soon = products.count { daysLeft(today, it.expiry) in 0..3 }

    SectionCard {
        Row(Modifier.fillMaxWidth()) {
            SummaryItem("${products.size}", "Toplam", FL.Ink, Modifier.weight(1f))
            SummaryItem("$soon", "3 gün içinde", if (soon > 0) FL.Amber else FL.Ink, Modifier.weight(1f))
            SummaryItem("$expired", "Tarihi geçen", if (expired > 0) FL.Red else FL.Ink, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryItem(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = FL.Muted)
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

    SectionCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(categoryEmoji(product.category))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium, color = FL.Ink)
                    Text(
                        "${product.category} · ${product.quantity} adet · ${product.expiry.toTurkish()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FL.Muted,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(remainingText(days), urgency.color)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDelete, contentPadding = ButtonPadding) {
                    Text("Sil", color = FL.Muted)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConsumed,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FL.Navy, contentColor = FL.White),
                    contentPadding = ButtonPadding,
                ) { Text("Tükettim") }
                OutlinedButton(
                    onClick = onWasteClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FL.Line),
                    contentPadding = ButtonPadding,
                ) { Text("Çöpe attım", color = FL.Ink) }
            }
        }
    }
}
