package com.foodloop.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.foodloop.app.data.ProductRepository
import com.foodloop.app.premium.FREE_PRODUCT_LIMIT
import com.foodloop.app.ui.AddProductScreen
import com.foodloop.app.ui.AnalysisScreen
import com.foodloop.app.ui.PremiumScreen
import com.foodloop.app.ui.ProductListScreen
import com.foodloop.app.ui.ShoppingListScreen
import com.foodloop.app.ui.theme.FoodLoopTheme
import com.foodloop.app.ui.today
import kotlinx.coroutines.launch

private enum class Screen { LIST, ADD, ANALYSIS, SHOPPING, PREMIUM }

private const val LIMIT_MESSAGE =
    "Ücretsiz sürümde en fazla $FREE_PRODUCT_LIMIT ürün ekleyebilirsin. Daha fazlası için Premium'a geç."

private const val PHOTO_MESSAGE = "Fotoğraftan son kullanma tarihi okuma Premium'a özel."

private const val SHOPPING_MESSAGE = "Alışveriş listesi önerisi Premium'a özel."

@Composable
fun App(repository: ProductRepository) {
    FoodLoopTheme {
        val products by repository.activeProducts.collectAsState(initial = emptyList())
        val allProducts by repository.allProducts.collectAsState(initial = emptyList())
        val premium by repository.premium.collectAsState()
        val scope = rememberCoroutineScope()
        var screen by remember { mutableStateOf(Screen.LIST) }
        var premiumReason by remember { mutableStateOf<String?>(null) }
        val today = remember { today() }

        fun openPremium(reason: String?) {
            premiumReason = reason
            screen = Screen.PREMIUM
        }

        when (screen) {
            Screen.LIST -> ProductListScreen(
                products = products,
                today = today,
                premium = premium,
                onAddClick = {
                    if (premium || products.size < FREE_PRODUCT_LIMIT) screen = Screen.ADD
                    else openPremium(LIMIT_MESSAGE)
                },
                onAnalysisClick = { screen = Screen.ANALYSIS },
                onShoppingClick = {
                    if (premium) screen = Screen.SHOPPING else openPremium(SHOPPING_MESSAGE)
                },
                onPremiumClick = { openPremium(null) },
                onConsumed = { p -> scope.launch { repository.markConsumed(p, today) } },
                onWasted = { p, reason -> scope.launch { repository.markWasted(p, reason, today) } },
                onDelete = { p -> scope.launch { repository.delete(p) } },
            )

            Screen.ADD -> AddProductScreen(
                today = today,
                premium = premium,
                onBack = { screen = Screen.LIST },
                onPremiumRequired = { openPremium(PHOTO_MESSAGE) },
                onSave = { p ->
                    scope.launch {
                        val added = repository.add(p)
                        screen = if (added) Screen.LIST else Screen.PREMIUM
                        if (!added) premiumReason = LIMIT_MESSAGE
                    }
                },
            )

            Screen.ANALYSIS -> AnalysisScreen(
                products = allProducts,
                today = today,
                onBack = { screen = Screen.LIST },
            )

            Screen.SHOPPING -> ShoppingListScreen(
                products = allProducts,
                today = today,
                onBack = { screen = Screen.LIST },
            )

            Screen.PREMIUM -> PremiumScreen(
                premium = premium,
                reason = if (premium) null else premiumReason,
                onTogglePremium = { enabled -> scope.launch { repository.setPremium(enabled) } },
                onBack = { screen = Screen.LIST },
            )
        }
    }
}
