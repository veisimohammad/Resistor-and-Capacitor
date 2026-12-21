package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CalculationProof
import com.example.domain.model.DecodeConfidence
import com.example.ui.theme.EngineeringMonoLarge
import com.example.ui.theme.EngineeringMonoMedium
import com.example.ui.theme.EngineeringMonoSmall
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalSemanticColors

/** Forces LTR direction so codes, SI units, and equations never invert inside RTL Persian screens. */
@Composable
fun LtrText(
    text: String,
    style: TextStyle = EngineeringMonoMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
            modifier = modifier
        )
    }
}

fun copyToClipboard(context: Context, label: String, text: String, feedback: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = border,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun ConfidenceBadge(confidence: DecodeConfidence, modifier: Modifier = Modifier) {
    val semantics = LocalSemanticColors.current
    val (bg, fg, icon, labelRes) = when (confidence) {
        DecodeConfidence.HIGH_STANDARD -> Quad(
            semantics.successContainer,
            semantics.successContent,
            Icons.Outlined.CheckCircle,
            R.string.conf_high
        )
        DecodeConfidence.MEDIUM_ALTERNATE -> Quad(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Outlined.Info,
            R.string.conf_alternate
        )
        DecodeConfidence.AMBIGUOUS -> Quad(
            semantics.warningContainer,
            semantics.warningContent,
            Icons.Outlined.HelpOutline,
            R.string.conf_ambiguous
        )
        DecodeConfidence.MANUFACTURER_SPECIFIC -> Quad(
            semantics.warningContainer,
            semantics.warningContent,
            Icons.Outlined.WarningAmber,
            R.string.conf_manufacturer
        )
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun WarningBanner(text: String, modifier: Modifier = Modifier) {
    val semantics = LocalSemanticColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = semantics.warningContainer,
        border = BorderStroke(1.dp, semantics.warningContent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = semantics.warningContent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    isLtrValue: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        if (isLtrValue) {
            LtrText(
                text = value,
                style = EngineeringMonoSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FormulaProofCard(proof: CalculationProof, modifier: Modifier = Modifier) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.copied_feedback)

    SectionCard(
        modifier = modifier.testTag("calc_proof_card"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proof.primaryResultLabel.get(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                LtrText(
                    text = proof.primaryResultValue,
                    style = EngineeringMonoLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = { copyToClipboard(context, proof.title.en, proof.primaryResultValue, copiedMsg) },
                modifier = Modifier.testTag("copy_calc_result_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (proof.secondaryResults.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            proof.secondaryResults.forEach { (lbl, value) ->
                KeyValueRow(label = lbl.get(lang), value = value, isLtrValue = true)
            }
        }

        // Formula box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.calc_formula),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LtrText(
                    text = proof.formula,
                    style = EngineeringMonoMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (proof.inputs.isNotEmpty()) {
            Text(
                text = stringResource(R.string.calc_inputs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            proof.inputs.forEach { (lbl, valStr) ->
                KeyValueRow(label = lbl.get(lang), value = valStr, isLtrValue = true)
            }
        }

        if (proof.substitutionSteps.isNotEmpty()) {
            Text(
                text = stringResource(R.string.calc_substitution),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                proof.substitutionSteps.forEachIndexed { i, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        LtrText(
                            text = "${i + 1}.",
                            style = EngineeringMonoSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LtrText(
                            text = step,
                            style = EngineeringMonoSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        proof.notes.forEach { note ->
            WarningBanner(text = note.get(lang))
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
