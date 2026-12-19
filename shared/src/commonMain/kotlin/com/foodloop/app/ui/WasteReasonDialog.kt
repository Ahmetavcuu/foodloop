package com.foodloop.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.foodloop.app.data.Product
import com.foodloop.app.data.WasteReason

@Composable
fun WasteReasonDialog(
    product: Product,
    expired: Boolean,
    onConfirm: (WasteReason) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember {
        mutableStateOf(if (expired) WasteReason.TARIHI_GECTI else WasteReason.FAZLA_ALDIM)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${product.name} neden çöpe gidiyor?") },
        text = {
            Column {
                WasteReason.entries.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = reason == selected, onClick = { selected = reason }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = reason == selected, onClick = { selected = reason })
                        Text(reason.label)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(selected) }) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
