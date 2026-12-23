package com.foodloop.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foodloop.app.premium.PREMIUM_FEATURES
import com.foodloop.app.ui.theme.FL

@Composable
fun PremiumScreen(
    premium: Boolean,
    reason: String?,
    onTogglePremium: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = FL.Page,
        topBar = { ScreenHeader(title = "Premium", subtitle = "FoodLoop'un tüm gücü", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (reason != null) {
                SectionCard(background = FL.Amber.copy(alpha = 0.08f)) {
                    Text(reason, style = MaterialTheme.typography.bodyMedium, color = FL.Ink)
                }
            }

            SectionCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("⭐", fontSize = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (premium) "Premium aktif" else "FoodLoop Premium",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FL.Ink,
                    )
                    Text(
                        if (premium) "Tüm özellikler açık." else "Daha az israf için akıllı özellikler.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FL.Muted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            PREMIUM_FEATURES.forEach { feature ->
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBadge(feature.emoji, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(feature.title, style = MaterialTheme.typography.titleMedium, color = FL.Ink)
                            Text(feature.description, style = MaterialTheme.typography.bodySmall, color = FL.Muted)
                        }
                        Text(if (premium) "✓" else "🔒", fontSize = 18.sp, color = if (premium) FL.Green else FL.Muted)
                    }
                }
            }

            if (premium) {
                OutlinedButton(
                    onClick = { onTogglePremium(false) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Premium'u kapat", color = FL.Muted) }
            } else {
                Button(
                    onClick = { onTogglePremium(true) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FL.Navy, contentColor = FL.White),
                ) { Text("Premium'a geç", fontWeight = FontWeight.Medium) }
            }

            Text(
                "Premium'u istediğin zaman bu ekrandan kapatabilirsin.",
                style = MaterialTheme.typography.bodySmall,
                color = FL.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }
}
