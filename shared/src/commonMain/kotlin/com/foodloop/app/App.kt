package com.foodloop.app

import com.foodloop.app.ui.theme.FoodLoopTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.foodloop.app.data.ProductRepository
import com.foodloop.app.ui.AddProductScreen
import com.foodloop.app.ui.AnalysisScreen
import com.foodloop.app.ui.ProductListScreen
import com.foodloop.app.ui.today
import kotlinx.coroutines.launch

private enum class Screen { LIST, ADD, ANALYSIS }

@Composable
fun App(repository: ProductRepository) {
    FoodLoopTheme {
        val products by repository.activeProducts.collectAsState(initial = emptyList())
        val allProducts by repository.allProducts.collectAsState(initial = emptyList())
        val scope = rememberCoroutineScope()
        var screen by remember { mutableStateOf(Screen.LIST) }
        val today = remember { today() }

        when (screen) {
            Screen.LIST -> ProductListScreen(
                products = products,
                today = today,
                onAddClick = { screen = Screen.ADD },
                onAnalysisClick = { screen = Screen.ANALYSIS },
                onConsumed = { p -> scope.launch { repository.markConsumed(p, today) } },
                onWasted = { p, reason -> scope.launch { repository.markWasted(p, reason, today) } },
                onDelete = { p -> scope.launch { repository.delete(p) } },
            )

            Screen.ADD -> AddProductScreen(
                today = today,
                onBack = { screen = Screen.LIST },
                onSave = { p ->
                    scope.launch { repository.add(p) }
                    screen = Screen.LIST
                },
            )

            Screen.ANALYSIS -> AnalysisScreen(
                products = allProducts,
                today = today,
                onBack = { screen = Screen.LIST },
            )
        }
    }
}
