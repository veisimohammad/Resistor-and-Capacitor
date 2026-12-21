package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SmdCapacitorBody
import com.example.ui.theme.SmdCapacitorBodyDark
import com.example.ui.theme.SmdCapacitorBodyLight
import com.example.ui.theme.SmdResistorBody
import com.example.ui.theme.SmdResistorBodyHighlight
import com.example.ui.theme.SmdSilkscreenWhite
import com.example.ui.theme.SmdSolderPad
import com.example.ui.theme.SmdSolderPadShadow

@Composable
fun SmdResistorPreview(
    marking: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val displayCode = marking.trim().uppercase().ifEmpty { "—" }
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val traceColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val centerY = h / 2f

                    // Subtle PCB alignment grid lines
                    val step = 18.dp.toPx()
                    var x = step
                    while (x < w) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                        x += step
                    }

                    // Copper trace leads
                    drawLine(
                        color = traceColor,
                        start = Offset(0f, centerY),
                        end = Offset(w, centerY),
                        strokeWidth = 6.dp.toPx()
                    )

                    val bodyW = w * 0.68f
                    val bodyH = h * 0.72f
                    val bodyX = (w - bodyW) / 2f
                    val bodyY = (h - bodyH) / 2f
                    val padW = bodyW * 0.16f
                    val radius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                    // Shadow under chip
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.18f),
                        topLeft = Offset(bodyX + 2.dp.toPx(), bodyY + 5.dp.toPx()),
                        size = Size(bodyW, bodyH),
                        cornerRadius = radius
                    )

                    // Left & right metallic solder pads
                    val padBrush = Brush.verticalGradient(
                        listOf(SmdSolderPad, SmdSolderPadShadow, SmdSolderPad)
                    )
                    drawRoundRect(
                        brush = padBrush,
                        topLeft = Offset(bodyX, bodyY),
                        size = Size(padW + 8.dp.toPx(), bodyH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        brush = padBrush,
                        topLeft = Offset(bodyX + bodyW - padW - 8.dp.toPx(), bodyY),
                        size = Size(padW + 8.dp.toPx(), bodyH),
                        cornerRadius = radius
                    )

                    // Matte black epoxy resistor body
                    val bodyBrush = Brush.verticalGradient(
                        listOf(SmdResistorBodyHighlight, SmdResistorBody, SmdResistorBody)
                    )
                    drawRoundRect(
                        brush = bodyBrush,
                        topLeft = Offset(bodyX + padW, bodyY),
                        size = Size(bodyW - 2 * padW, bodyH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    AnimatedContent(
                        targetState = displayCode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "resistor_code_anim"
                    ) { code ->
                        Text(
                            text = code,
                            color = SmdSilkscreenWhite,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (code.length <= 4) 30.sp else 22.sp,
                            letterSpacing = if (code.length <= 4) 4.sp else 1.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SmdCapacitorPreview(
    marking: String,
    subtitle: String,
    isUnmarked: Boolean,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val traceColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
    val displayLabel = when {
        isUnmarked -> ""
        marking.isBlank() -> ""
        else -> marking.trim().uppercase()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val centerY = h / 2f

                    val step = 18.dp.toPx()
                    var x = step
                    while (x < w) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                        x += step
                    }

                    drawLine(
                        color = traceColor,
                        start = Offset(0f, centerY),
                        end = Offset(w, centerY),
                        strokeWidth = 6.dp.toPx()
                    )

                    val bodyW = w * 0.64f
                    val bodyH = h * 0.66f
                    val bodyX = (w - bodyW) / 2f
                    val bodyY = (h - bodyH) / 2f
                    val padW = bodyW * 0.17f
                    val radius = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.18f),
                        topLeft = Offset(bodyX + 2.dp.toPx(), bodyY + 5.dp.toPx()),
                        size = Size(bodyW, bodyH),
                        cornerRadius = radius
                    )

                    // End metallization caps
                    val padBrush = Brush.verticalGradient(
                        listOf(SmdSolderPad, SmdSolderPadShadow, SmdSolderPad)
                    )
                    drawRoundRect(
                        brush = padBrush,
                        topLeft = Offset(bodyX, bodyY),
                        size = Size(padW + 10.dp.toPx(), bodyH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        brush = padBrush,
                        topLeft = Offset(bodyX + bodyW - padW - 10.dp.toPx(), bodyY),
                        size = Size(padW + 10.dp.toPx(), bodyH),
                        cornerRadius = radius
                    )

                    // Warm ceramic MLCC body
                    val capBrush = Brush.verticalGradient(
                        listOf(SmdCapacitorBodyLight, SmdCapacitorBody, SmdCapacitorBodyDark)
                    )
                    drawRoundRect(
                        brush = capBrush,
                        topLeft = Offset(bodyX + padW, bodyY),
                        size = Size(bodyW - 2 * padW, bodyH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Ceramic glossy highlight strip
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.2f),
                        topLeft = Offset(bodyX + padW + 6.dp.toPx(), bodyY + 7.dp.toPx()),
                        size = Size(bodyW - 2 * padW - 12.dp.toPx(), bodyH * 0.2f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                if (displayLabel.isNotEmpty()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = displayLabel,
                            color = SmdSilkscreenWhite,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (displayLabel.length <= 4) 26.sp else 18.sp,
                            letterSpacing = if (displayLabel.length <= 4) 3.sp else 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
