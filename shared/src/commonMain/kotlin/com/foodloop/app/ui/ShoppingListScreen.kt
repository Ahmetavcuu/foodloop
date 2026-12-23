package com.foodloop.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foodloop.app.data.Product
import com.foodloop.app.shopping.ShoppingAction
import com.foodloop.app.shopping.ShoppingItem
import com.foodloop.app.shopping.buildShoppingList
import com.foodloop.app.ui.theme.FL
import kotlinx.datetime.LocalDate

@Composable
fun ShoppingListScreen(
    products: List<Product>,
    today: LocalDate,
    onBack: () -> Unit,
) {
    val items = remember(products) { buildShoppingList(products, today) }
    val groups = listOf(
        ShoppingAction.BUY to "Alınacaklar",
        ShoppingAction.BUY_LESS to "Daha az al",
        ShoppingAction.SKIP to "Bu hafta alma",
    )

    Scaffold(
        containerColor = FL.Page,
        topBar = { ScreenHeader(title = "Alışveriş listesi", subtitle = "Son 30 günlük alışkanlıklarına göre", onBack = onBack) },
    ) { padding ->
        if (items.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Henüz öneri yok", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = FL.Ink)
                Text(
                    "Ürünleri \"Tükettim\" ile kapattıkça liste kendiliğinden oluşacak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FL.Muted,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                groups.forEach { (action, title) ->
                    val group = items.filter { it.action == action }
                    if (group.isNotEmpty()) {
                        item {
                            Text(
                                title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FL.Ink,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                            )
                        }
                        items(group) { ShoppingRow(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingRow(item: ShoppingItem) {
    val color = when (item.action) {
        ShoppingAction.BUY -> FL.Green
        ShoppingAction.BUY_LESS -> FL.Amber
        ShoppingAction.SKIP -> FL.Muted
    }
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(categoryEmoji(item.category))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, color = FL.Ink)
                Text(item.reason, style = MaterialTheme.typography.bodySmall, color = FL.Muted)
            }
            if (item.quantity > 0) {
                StatusPill("${item.quantity} adet", color)
            }
        }
    }
}
