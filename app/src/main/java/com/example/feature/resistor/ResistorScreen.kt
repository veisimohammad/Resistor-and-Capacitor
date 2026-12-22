package com.example.feature.resistor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.ESeries
import com.example.domain.model.ResistanceUnit
import com.example.domain.model.ResistorCodeFormat
import com.example.domain.model.ResistorDecodeResult
import com.example.domain.model.ResistorDecodeSuccess
import com.example.domain.tables.ESeriesTable
import com.example.feature.calculators.ResistorCalculatorsContent
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LtrText
import com.example.ui.components.SectionCard
import com.example.ui.components.SmdResistorPreview
import com.example.ui.components.WarningBanner
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.EngineeringMonoLarge
import com.example.ui.theme.EngineeringMonoMedium
import com.example.ui.theme.EngineeringMonoSmall
import com.example.ui.theme.LocalAppLanguage
import kotlinx.coroutines.delay

@Composable
fun ResistorScreen(
    state: ResistorUiState,
    viewModel: ResistorViewModel,
    onRecordRecent: (code: String, formattedValue: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            edgePadding = 16.dp
        ) {
            ResistorTab.entries.forEach { tab ->
                val title = when (tab) {
                    ResistorTab.DECODE -> stringResource(R.string.tab_decode)
                    ResistorTab.ENCODE -> stringResource(R.string.tab_encode)
                    ResistorTab.CALCULATORS -> stringResource(R.string.tab_calculators)
                    ResistorTab.E_SERIES -> stringResource(R.string.tab_tables)
                }
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("res_tab_${tab.name.lowercase()}")
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    when (state.selectedTab) {
                        ResistorTab.DECODE -> ResistorDecoderContent(state, viewModel, onRecordRecent)
                        ResistorTab.ENCODE -> ResistorEncoderContent(state, viewModel)
                        ResistorTab.CALCULATORS -> ResistorCalculatorsContent(state, viewModel)
                        ResistorTab.E_SERIES -> ESeriesContent(state, viewModel)
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResistorDecoderContent(
    state: ResistorUiState,
    viewModel: ResistorViewModel,
    onRecordRecent: (String, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.copied_feedback)
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.codeInput, state.decodeResult) {
        if (state.codeInput.isNotBlank()) {
            delay(1_000)
            (state.decodeResult as? ResistorDecodeResult.Success)?.let { success ->
                onRecordRecent(success.data.inputCode, success.data.formattedValue)
            }
        }
    }

    val previewSub = when (val res = state.decodeResult) {
        is ResistorDecodeResult.Success -> "${res.data.formatTitle.get(lang)} • ${res.data.formattedValue}"
        is ResistorDecodeResult.Error -> res.title.get(lang)
        ResistorDecodeResult.Empty -> stringResource(R.string.empty_decoder_hint)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SmdResistorPreview(marking = state.codeInput, subtitle = previewSub)

        SectionCard {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = state.codeInput,
                    onValueChange = viewModel::updateCodeInput,
                    label = { Text(stringResource(R.string.resistor_code_label)) },
                    placeholder = { Text(stringResource(R.string.resistor_code_hint)) },
                    textStyle = EngineeringMonoMedium,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            (state.decodeResult as? ResistorDecodeResult.Success)?.let { success ->
                                onRecordRecent(success.data.inputCode, success.data.formattedValue)
                            }
                            keyboardController?.hide()
                        }
                    ),
                    trailingIcon = {
                        if (state.codeInput.isNotEmpty()) {
                            IconButton(
                                onClick = viewModel::clearCode,
                                modifier = Modifier.testTag("resistor_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = stringResource(R.string.action_clear)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resistor_code_input")
                )
            }

            Text(
                text = stringResource(R.string.format_selector_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val formats = listOf(
                    ResistorCodeFormat.AUTO to R.string.format_auto,
                    ResistorCodeFormat.THREE_DIGIT to R.string.format_3digit,
                    ResistorCodeFormat.FOUR_DIGIT to R.string.format_4digit,
                    ResistorCodeFormat.EIA_96 to R.string.format_eia96,
                    ResistorCodeFormat.R_NOTATION to R.string.format_r,
                    ResistorCodeFormat.ZERO_OHM to R.string.format_zero
                )
                items(formats) { (fmt, labelRes) ->
                    FilterChip(
                        selected = state.forcedFormat == fmt,
                        onClick = { viewModel.selectFormat(fmt) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.examples_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("103", "472", "220", "1002", "4701", "01C", "68X", "4R7", "0R0").forEach { ex ->
                    FilterChip(
                        selected = state.codeInput.uppercase() == ex,
                        onClick = { viewModel.loadExample(ex) },
                        label = { LtrText(ex, EngineeringMonoSmall) },
                        modifier = Modifier.testTag("res_example_$ex")
                    )
                }
            }
        }

        AnimatedContent(
            targetState = state.decodeResult,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "resistor_decode_result"
        ) { result ->
            when (result) {
                ResistorDecodeResult.Empty -> SectionCard {
                    Text(
                        text = stringResource(R.string.empty_decoder_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is ResistorDecodeResult.Error -> SectionCard(
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = result.title.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        text = result.message.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    result.hints.forEach { hint ->
                        Text(
                            text = "• ${hint.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is ResistorDecodeResult.Success -> ResistorResultCard(
                    data = result.data,
                    onCopy = {
                        copyToClipboard(
                            context,
                            result.data.inputCode,
                            "${result.data.inputCode} = ${result.data.formattedValue} (${result.data.fullNumericOhms})",
                            copiedMsg
                        )
                    },
                    onTapEquivalent = { viewModel.loadExample(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResistorResultCard(
    data: ResistorDecodeSuccess,
    onCopy: () -> Unit,
    onTapEquivalent: (String) -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LtrText(
                        text = data.formattedValue,
                        style = EngineeringMonoLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("resistor_decoded_value")
                    )
                    Text(
                        text = data.formatTitle.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("resistor_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            ConfidenceBadge(confidence = data.confidence)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            KeyValueRow(
                label = stringResource(R.string.result_full_value),
                value = data.fullNumericOhms
            )
            KeyValueRow(
                label = stringResource(R.string.result_eng_notation),
                value = data.engineeringNotation
            )
            KeyValueRow(
                label = stringResource(R.string.result_method),
                value = data.decodingMethod.get(lang),
                isLtrValue = false
            )

            data.toleranceNote?.let { note ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text(
                    text = "${stringResource(R.string.result_tolerance)}: ${note.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Step-by-step explanation
        SectionCard {
            Text(
                text = stringResource(R.string.result_steps),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            data.explanationSteps.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. ${step.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        data.warnings.forEach { warning ->
            WarningBanner(text = warning.get(lang))
        }

        if (data.alternativeInterpretations.isNotEmpty()) {
            SectionCard {
                Text(
                    text = stringResource(R.string.result_alternatives),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
                data.alternativeInterpretations.forEach { alt ->
                    Text(
                        text = "• ${alt.get(lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (data.equivalentCodes.isNotEmpty()) {
            SectionCard {
                Text(
                    text = stringResource(R.string.result_equivalents),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    data.equivalentCodes.forEach { eq ->
                        Surface(
                            onClick = { onTapEquivalent(eq.code) },
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                LtrText(
                                    text = eq.code,
                                    style = EngineeringMonoMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = eq.format.name.replace('_', ' ') + if (eq.isExact) "" else " ≈",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResistorEncoderContent(
    state: ResistorUiState,
    viewModel: ResistorViewModel
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard {
            OutlinedTextField(
                value = state.encodeValueInput,
                onValueChange = viewModel::updateEncodeInput,
                label = { Text(stringResource(R.string.encoder_value_label)) },
                placeholder = { Text(stringResource(R.string.encoder_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("resistor_encode_input")
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(ResistanceUnit.OHM, ResistanceUnit.KILO_OHM, ResistanceUnit.MEGA_OHM).forEach { unit ->
                    FilterChip(
                        selected = state.encodeUnit == unit,
                        onClick = { viewModel.selectEncodeUnit(unit) },
                        label = { Text(unit.symbol) }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ResistorCodeFormat.AUTO to R.string.format_auto,
                    ResistorCodeFormat.THREE_DIGIT to R.string.format_3digit,
                    ResistorCodeFormat.FOUR_DIGIT to R.string.format_4digit,
                    ResistorCodeFormat.EIA_96 to R.string.format_eia96
                ).forEach { (fmt, res) ->
                    FilterChip(
                        selected = state.encodeFormat == fmt,
                        onClick = { viewModel.selectEncodeFormat(fmt) },
                        label = { Text(stringResource(res)) }
                    )
                }
            }
        }

        state.encodeResult?.let { enc ->
            SectionCard {
                KeyValueRow(
                    label = stringResource(R.string.encoder_value_label),
                    value = enc.formattedInput
                )
                enc.nearestE24Ohms?.let {
                    KeyValueRow(
                        label = stringResource(R.string.nearest_e24),
                        value = EngineeringFormatter.formatResistance(it)
                    )
                }
                enc.nearestE96Ohms?.let {
                    KeyValueRow(
                        label = stringResource(R.string.nearest_e96),
                        value = EngineeringFormatter.formatResistance(it)
                    )
                }
                HorizontalDivider()
                enc.candidates.forEach { eq ->
                    Surface(
                        onClick = { viewModel.loadExample(eq.code) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = eq.format.name.replace('_', ' '),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                eq.note?.let {
                                    Text(
                                        text = it.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            LtrText(
                                text = eq.code,
                                style = EngineeringMonoLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            enc.warnings.forEach { w -> WarningBanner(text = w.get(lang)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ESeriesContent(
    state: ResistorUiState,
    viewModel: ResistorViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ESeries.entries.forEach { series ->
                FilterChip(
                    selected = state.selectedSeries == series,
                    onClick = { viewModel.selectESeries(series) },
                    label = { Text("${series.label} (${series.standardTolerance})") }
                )
            }
        }

        SectionCard {
            OutlinedTextField(
                value = state.seriesTargetInput,
                onValueChange = viewModel::updateSeriesTarget,
                label = { Text(stringResource(R.string.e_series_search_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("eseries_target_input")
            )
            state.nearestMatch?.let { match ->
                HorizontalDivider()
                KeyValueRow(
                    label = "${match.series.label} Nearest",
                    value = EngineeringFormatter.formatResistance(match.nearestOhms)
                )
                KeyValueRow(
                    label = "Error",
                    value = "${EngineeringFormatter.formatCleanNumber(match.percentError, 2)}%"
                )
                match.lowerOhms?.let {
                    KeyValueRow(label = "Lower", value = EngineeringFormatter.formatResistance(it))
                }
                match.upperOhms?.let {
                    KeyValueRow(label = "Upper", value = EngineeringFormatter.formatResistance(it))
                }
            }
        }

        SectionCard {
            Text(
                text = "${stringResource(R.string.e_series_table_title)} (${state.selectedSeries.label} — ${state.selectedSeries.count})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            val values = ESeriesTable.valuesFor(state.selectedSeries)
            values.chunked(6).forEach { rowVals ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowVals.forEach { v ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LtrText(
                                    text = EngineeringFormatter.formatCleanNumber(v, 2),
                                    style = EngineeringMonoSmall
                                )
                            }
                        }
                    }
                    repeat(6 - rowVals.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
