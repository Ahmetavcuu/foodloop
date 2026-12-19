package com.foodloop.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodloop.app.data.CATEGORIES
import com.foodloop.app.data.Product
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    today: LocalDate,
    onSave: (Product) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CATEGORIES.first()) }
    var quantityText by remember { mutableStateOf("1") }
    var expiryDate by remember { mutableStateOf<LocalDate?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    val quantity = quantityText.toIntOrNull() ?: 0
    val canSave = name.isNotBlank() && quantity > 0 && expiryDate != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ürün ekle") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Geri") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ürün adı (ör. Süt)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CATEGORIES.forEach { c ->
                    FilterChip(
                        selected = c == category,
                        onClick = { category = c },
                        label = { Text(c) },
                    )
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = { new -> quantityText = new.filter { it.isDigit() }.take(3) },
                label = { Text("Adet") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Son kullanma tarihi", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text(expiryDate?.toTurkish() ?: "Tarih seç")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 7, 14, 30).forEach { d ->
                    OutlinedButton(onClick = { expiryDate = today.plus(d, DateTimeUnit.DAY) }) {
                        Text("+$d gün")
                    }
                }
            }

            Button(
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSave(
                        Product(
                            name = name.trim(),
                            category = category,
                            quantity = quantity,
                            purchaseDate = today.toString(),
                            expiryDate = expiryDate!!.toString(),
                        )
                    )
                },
            ) { Text("Kaydet") }
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateToMillis(expiryDate ?: today),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { expiryDate = millisToDate(it) }
                    showPicker = false
                }) { Text("Tamam") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("İptal") } },
        ) {
            DatePicker(state = pickerState)
        }
    }
}
