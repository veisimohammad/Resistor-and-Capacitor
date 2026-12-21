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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EngineeringMonoCapacitorCompact
import com.example.ui.theme.EngineeringMonoCapacitorLarge
import com.example.ui.theme.EngineeringMonoChipCompact
import com.example.ui.theme.EngineeringMonoChipLarge
import com.example.ui.theme.SmdCapacitorBody
import com.example.ui.theme.SmdCapacitorBodyDark
import com.example.ui.theme.SmdCapacitorBodyLight
import com.example.ui.theme.SmdResistorBody
import com.example.ui.theme.SmdResistorBodyHighlight
import com.example.ui.theme.SmdSilkscreenWhite
import com.example.ui.theme.SmdSolderPad
import com.example.ui.theme.SmdSolderPadShadow

/**
 * Top-view illustration of a common rectangular chip resistor.
 * The ceramic/resistive body is dark and the two end terminations wrap
 * around its short ends, as on a real SMD chip resistor.
 */
@Composable
fun SmdResistorPreview(
    marking: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val displayCode = marking.trim().uppercase().ifEmpty { "—" }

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
                    .height(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val bodyW = w * 0.82f
                    val bodyH = h * 0.64f
                    val bodyX = (w - bodyW) / 2f
                    val bodyY = (h - bodyH) / 2f - 2.dp.toPx()
                    val capW = bodyW * 0.19f
                    val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    val lowerOffset = 4.dp.toPx()

                    // Contact shadow and the very small visible lower edge.
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.24f),
                        topLeft = Offset(bodyX + 2.dp.toPx(), bodyY + lowerOffset + 3.dp.toPx()),
                        size = Size(bodyW, bodyH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = Color(0xFF111519),
                        topLeft = Offset(bodyX + 1.dp.toPx(), bodyY + lowerOffset),
                        size = Size(bodyW - 2.dp.toPx(), bodyH - 1.dp.toPx()),
                        cornerRadius = corner
                    )

                    // Dark resistive/ceramic substrate with a restrained satin finish.
                    val bodyBrush = Brush.verticalGradient(
                        colors = listOf(
                            SmdResistorBodyHighlight.copy(alpha = 0.96f),
                            SmdResistorBody,
                            Color(0xFF171B1F)
                        ),
                        startY = bodyY,
                        endY = bodyY + bodyH
                    )
                    drawRoundRect(
                        brush = bodyBrush,
                        topLeft = Offset(bodyX + capW * 0.55f, bodyY),
                        size = Size(bodyW - capW * 1.1f, bodyH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Nickel/tin end terminations, with a brushed-metal highlight.
                    val metalBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF2F4F6),
                            SmdSolderPad,
                            SmdSolderPadShadow,
                            Color(0xFF7D8994),
                            Color(0xFFD5DCE2)
                        ),
                        startY = bodyY,
                        endY = bodyY + bodyH
                    )
                    drawRoundRect(
                        brush = metalBrush,
                        topLeft = Offset(bodyX, bodyY),
                        size = Size(capW, bodyH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = metalBrush,
                        topLeft = Offset(bodyX + bodyW - capW, bodyY),
                        size = Size(capW, bodyH),
                        cornerRadius = corner
                    )

                    // Fine separation lines between the metal caps and the body.
                    val seam = Color(0xFF59636C).copy(alpha = 0.72f)
                    drawLine(
                        seam,
                        Offset(bodyX + capW, bodyY + 4.dp.toPx()),
                        Offset(bodyX + capW, bodyY + bodyH - 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        seam,
                        Offset(bodyX + bodyW - capW, bodyY + 4.dp.toPx()),
                        Offset(bodyX + bodyW - capW, bodyY + bodyH - 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.12f),
                        Offset(bodyX + capW + 3.dp.toPx(), bodyY + 3.dp.toPx()),
                        Offset(bodyX + bodyW - capW - 3.dp.toPx(), bodyY + 3.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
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
                            style = if (code.length <= 4) EngineeringMonoChipLarge else EngineeringMonoChipCompact,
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

/**
 * Top-view illustration of a standard unmarked MLCC (multilayer ceramic chip
 * capacitor). Most ordinary SMD MLCCs have a beige/tan ceramic body and
 * silver end terminations; they do not carry a printed value code.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SmdCapacitorPreview(
    marking: String,
    subtitle: String,
    isUnmarked: Boolean,
    modifier: Modifier = Modifier
) {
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
                    val bodyW = w * 0.80f
                    val bodyH = h * 0.62f
                    val bodyX = (w - bodyW) / 2f
                    val bodyY = (h - bodyH) / 2f - 2.dp.toPx()
                    val capW = bodyW * 0.18f
                    val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())

                    // Soft contact shadow and the dark lower ceramic edge.
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.22f),
                        topLeft = Offset(bodyX + 2.dp.toPx(), bodyY + 6.dp.toPx()),
                        size = Size(bodyW, bodyH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = Color(0xFF76583F),
                        topLeft = Offset(bodyX + 1.dp.toPx(), bodyY + 4.dp.toPx()),
                        size = Size(bodyW - 2.dp.toPx(), bodyH - 1.dp.toPx()),
                        cornerRadius = corner
                    )

                    // Dense ceramic body: warm beige/brown, not glossy plastic.
                    val ceramicBrush = Brush.verticalGradient(
                        colors = listOf(
                            SmdCapacitorBodyLight,
                            SmdCapacitorBody,
                            SmdCapacitorBodyDark
                        ),
                        startY = bodyY,
                        endY = bodyY + bodyH
                    )
                    drawRoundRect(
                        brush = ceramicBrush,
                        topLeft = Offset(bodyX + capW * 0.55f, bodyY),
                        size = Size(bodyW - capW * 1.1f, bodyH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Silver end metallization wrapping around both short ends.
                    val metalBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF2F4F6),
                            SmdSolderPad,
                            SmdSolderPadShadow,
                            Color(0xFF7D8994),
                            Color(0xFFD5DCE2)
                        ),
                        startY = bodyY,
                        endY = bodyY + bodyH
                    )
                    drawRoundRect(
                        brush = metalBrush,
                        topLeft = Offset(bodyX, bodyY),
                        size = Size(capW, bodyH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = metalBrush,
                        topLeft = Offset(bodyX + bodyW - capW, bodyY),
                        size = Size(capW, bodyH),
                        cornerRadius = corner
                    )

                    // Very subtle ceramic surface sheen and termination seams.
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.13f),
                        topLeft = Offset(bodyX + capW + 4.dp.toPx(), bodyY + 3.dp.toPx()),
                        size = Size(bodyW - 2 * capW - 8.dp.toPx(), bodyH * 0.16f),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    val seam = Color(0xFF77614E).copy(alpha = 0.7f)
                    drawLine(
                        seam,
                        Offset(bodyX + capW, bodyY + 4.dp.toPx()),
                        Offset(bodyX + capW, bodyY + bodyH - 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        seam,
                        Offset(bodyX + bodyW - capW, bodyY + 4.dp.toPx()),
                        Offset(bodyX + bodyW - capW, bodyY + bodyH - 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (marking.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        AnimatedContent(
                            targetState = marking.trim().uppercase(),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "capacitor_code_anim"
                        ) { code ->
                            Text(
                                text = code,
                                color = Color(0xFF35271D),
                                style = if (code.length <= 4) EngineeringMonoCapacitorLarge else EngineeringMonoCapacitorCompact,
                                letterSpacing = if (code.length <= 4) 2.sp else 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
