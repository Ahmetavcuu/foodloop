package com.foodloop.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodloop.app.data.CATEGORIES
import com.foodloop.app.data.Product
import com.foodloop.app.scan.parseExpiryDate
import com.foodloop.app.scan.rememberExpiryScanner
import com.foodloop.app.ui.theme.FL
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddProductScreen(
    today: LocalDate,
    premium: Boolean,
    onSave: (Product) -> Unit,
    onBack: () -> Unit,
    onPremiumRequired: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CATEGORIES.first()) }
    var quantityText by remember { mutableStateOf("1") }
    var expiryDate by remember { mutableStateOf<LocalDate?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    var scanMessage by remember { mutableStateOf<String?>(null) }

    val scanner = rememberExpiryScanner { text ->
        val found = text?.let { parseExpiryDate(it, today) }
        scanMessage = when {
            text == null -> null
            found == null -> "Fotoğrafta tarih bulunamadı. Tarihi takvimden seç ya da daha yakından çek."
            else -> "Tarih fotoğraftan okundu: ${found.toTurkish()}. Doğru değilse takvimden düzelt."
        }
        if (found != null) expiryDate = found
    }

    val quantity = quantityText.toIntOrNull() ?: 0
    val canSave = name.isNotBlank() && quantity > 0 && expiryDate != null
    val fieldShape = RoundedCornerShape(12.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FL.Navy,
        unfocusedBorderColor = FL.Line,
        focusedLabelColor = FL.Navy,
        cursorColor = FL.Navy,
        focusedContainerColor = FL.White,
        unfocusedContainerColor = FL.White,
    )

    Scaffold(
        containerColor = FL.Page,
        topBar = { ScreenHeader(title = "Ürün ekle", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ürün adı") },
                placeholder = { Text("Örneğin: Süt", color = FL.Muted) },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            SectionLabel("Kategori")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CATEGORIES.forEach { c ->
                    FilterChip(
                        selected = c == category,
                        onClick = { category = c },
                        label = { Text("${categoryEmoji(c)}  $c") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FL.Navy,
                            selectedLabelColor = FL.White,
                            labelColor = FL.Ink,
                        ),
                    )
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = { new -> quantityText = new.filter { it.isDigit() }.take(3) },
                label = { Text("Adet") },
                singleLine = true,
                shape = fieldShape,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            SectionLabel("Son kullanma tarihi")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (premium) scanner.takePhoto() else onPremiumRequired() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = fieldShape,
                    border = BorderStroke(1.dp, FL.Line),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = FL.White),
                ) { Text(if (premium) "📷  Fotoğraf çek" else "🔒  Fotoğraf çek", color = FL.Navy) }
                OutlinedButton(
                    onClick = { if (premium) scanner.pickPhoto() else onPremiumRequired() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = fieldShape,
                    border = BorderStroke(1.dp, FL.Line),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = FL.White),
                ) { Text(if (premium) "🖼️  Galeriden seç" else "🔒  Galeriden seç", color = FL.Navy) }
            }
            scanMessage?.let { message ->
                Text(message, style = MaterialTheme.typography.bodySmall, color = FL.Muted)
            }
            OutlinedButton(
                onClick = { showPicker = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = fieldShape,
                border = BorderStroke(1.dp, FL.Line),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = FL.White),
            ) {
                Text(
                    expiryDate?.toTurkish() ?: "Takvimden tarih seç",
                    color = if (expiryDate == null) FL.Muted else FL.Ink,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(3, 7, 14, 30).forEach { d ->
                    val date = today.plus(d, DateTimeUnit.DAY)
                    FilterChip(
                        selected = expiryDate == date,
                        onClick = { expiryDate = date },
                        label = { Text("+$d gün") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FL.Navy,
                            selectedLabelColor = FL.White,
                            labelColor = FL.Ink,
                        ),
                    )
                }
            }

            Button(
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FL.Navy, contentColor = FL.White),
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
            ) { Text("Kaydet", fontWeight = FontWeight.Medium) }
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
                }) { Text("Tamam", color = FL.Navy) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("İptal", color = FL.Muted) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = FL.Ink, fontWeight = FontWeight.Medium)
}
