package com.foodloop.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodloop.app.data.Product
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    products: List<Product>,
    today: LocalDate,
    onAddClick: () -> Unit,
    onDelete: (Product) -> Unit,
) {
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(products, key = { it.id }) { product ->
                    ProductCard(product, today, onDelete)
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, today: LocalDate, onDelete: (Product) -> Unit) {
    val days = daysLeft(today, product.expiry)
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${product.category} • ${product.quantity} adet • SKT: ${product.expiry.toTurkish()}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(remainingText(days), style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = { onDelete(product) }) { Text("Sil") }
        }
    }
}
