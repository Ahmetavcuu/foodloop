package com.foodloop.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foodloop.app.ui.theme.FL
import foodloop.shared.generated.resources.Res
import foodloop.shared.generated.resources.foodloop_logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppLogo(size: Dp = 40.dp) {
    Image(
        painter = painterResource(Res.drawable.foodloop_logo),
        contentDescription = "FoodLoop",
        modifier = Modifier.size(size).clip(RoundedCornerShape(size * 0.25f)),
    )
}

@Composable
fun Wordmark() {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = FL.White)) { append("Food") }
            withStyle(SpanStyle(fontWeight = FontWeight.Light, color = FL.White)) { append("Loop") }
        },
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp,
        fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    showLogo: Boolean = false,
    onBack: (() -> Unit)? = null,
    background: Color = FL.Navy,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .padding(start = 12.dp, end = 16.dp, top = 14.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("‹ Geri", color = FL.White) }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        if (showLogo) {
            AppLogo(40.dp)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            if (showLogo) {
                Wordmark()
            } else {
                Text(
                    title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = FL.White,
                )
            }
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    letterSpacing = 0.2.sp,
                    color = FL.OnNavyMuted,
                )
            }
        }
        action?.invoke()
    }
}

@Composable
fun EmojiBadge(emoji: String, size: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(FL.Soft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.45f).sp)
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.08f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    background: Color = FL.White,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(1.dp, FL.Line, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        content()
    }
}
