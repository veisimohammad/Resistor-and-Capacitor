package com.example.feature.capacitor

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
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.CapacitorCodeConvention
import com.example.domain.model.CapacitorDecodeResult
import com.example.domain.model.CapacitorDecodeSuccess
import com.example.domain.tables.CapacitorReference
import com.example.feature.calculators.CapacitorCalculatorsContent
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.KeyValueRow
import com.example.ui.components.LtrText
import com.example.ui.components.SectionCard
import com.example.ui.components.SmdCapacitorPreview
import com.example.ui.components.WarningBanner
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.EngineeringMonoLarge
import com.example.ui.theme.EngineeringMonoMedium
import com.example.ui.theme.EngineeringMonoSmall
import com.example.ui.theme.LocalAppLanguage
import kotlinx.coroutines.delay

@Composable
fun CapacitorScreen(
    state: CapacitorUiState,
    viewModel: CapacitorViewModel,
    onRecordRecent: (code: String, formattedValue: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            edgePadding = 16.dp
        ) {
            CapacitorTab.entries.forEach { tab ->
                val title = when (tab) {
                    CapacitorTab.DECODE -> stringResource(R.string.tab_decode)
                    CapacitorTab.SPECS -> stringResource(R.string.tab_specs)
                    CapacitorTab.CALCULATORS -> stringResource(R.string.tab_calculators)
                }
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("cap_tab_${tab.name.lowercase()}")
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
                        CapacitorTab.DECODE -> CapacitorDecoderContent(state, viewModel, onRecordRecent)
                        CapacitorTab.SPECS -> CapacitorSpecsContent()
                        CapacitorTab.CALCULATORS -> CapacitorCalculatorsContent(state, viewModel)
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapacitorDecoderContent(
    state: CapacitorUiState,
    viewModel: CapacitorViewModel,
    onRecordRecent: (String, String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.copied_feedback)
    val keyboardController = LocalSoftwareKeyboardController.current
    val isManual = state.convention == CapacitorCodeConvention.MANUAL_UNMARKED

    val previewSub = when (val res = state.decodeResult) {
        is CapacitorDecodeResult.Success -> "${res.data.conventionTitle.get(lang)} • ${res.data.primaryValue} ${res.data.primaryUnit}"
        is CapacitorDecodeResult.Error -> res.title.get(lang)
        CapacitorDecodeResult.Empty -> if (isManual) stringResource(R.string.cap_unmarked_notice) else stringResource(R.string.empty_decoder_hint)
    }

    val saveDecodedResult: () -> Unit = {
        val success = state.decodeResult as? CapacitorDecodeResult.Success
        if (success != null && success.data.convention != CapacitorCodeConvention.MANUAL_UNMARKED) {
            onRecordRecent(success.data.inputMarking, "${success.data.primaryValue} ${success.data.primaryUnit}")
        }
    }

    LaunchedEffect(state.codeInput, state.decodeResult, state.convention) {
        if (!isManual && state.codeInput.isNotBlank()) {
            delay(1_000)
            saveDecodedResult()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SmdCapacitorPreview(
            marking = if (isManual) "" else state.codeInput,
            subtitle = previewSub,
            isUnmarked = isManual
        )

        WarningBanner(text = stringResource(R.string.cap_unmarked_notice))

        SectionCard {
            Text(
                text = stringResource(R.string.cap_convention_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val convs = listOf(
                    CapacitorCodeConvention.STANDARD_3_DIGIT_PF to R.string.cap_conv_3digit,
                    CapacitorCodeConvention.DECIMAL_R_PF to R.string.cap_conv_r,
                    CapacitorCodeConvention.EXPLICIT_UNIT to R.string.cap_conv_explicit,
                    CapacitorCodeConvention.MANUAL_UNMARKED to R.string.cap_conv_manual
                )
                items(convs) { (conv, labelRes) ->
                    FilterChip(
                        selected = state.convention == conv,
                        onClick = { viewModel.selectConvention(conv) },
                        label = { Text(stringResource(labelRes)) },
                        modifier = Modifier.testTag("cap_conv_${conv.name.lowercase()}")
                    )
                }
            }

            if (isManual) {
                OutlinedTextField(
                    value = state.manualValueInput,
                    onValueChange = viewModel::updateManualValue,
                    label = { Text(stringResource(R.string.cap_manual_label)) },
                    placeholder = { Text(stringResource(R.string.cap_manual_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    trailingIcon = {
                        if (state.manualValueInput.isNotEmpty()) {
                            IconButton(onClick = viewModel::clearInput) {
                                Icon(Icons.Outlined.Clear, stringResource(R.string.action_clear))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("cap_manual_input")
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(CapacitanceUnit.PF, CapacitanceUnit.NF, CapacitanceUnit.UF).forEach { unit ->
                        FilterChip(
                            selected = state.manualUnit == unit,
                            onClick = { viewModel.selectManualUnit(unit) },
                            label = { Text(unit.symbol) }
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CapacitorReference.standardCapacitancesPf.forEach { (label, pf) ->
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.loadStandardManualPf(pf) },
                            label = { LtrText(label, EngineeringMonoSmall) }
                        )
                    }
                }
            } else {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = state.codeInput,
                        onValueChange = viewModel::updateCodeInput,
                        label = { Text(stringResource(R.string.cap_code_label)) },
                        placeholder = { Text(stringResource(R.string.cap_code_hint)) },
                        textStyle = EngineeringMonoMedium,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { saveDecodedResult(); keyboardController?.hide() }),
                        trailingIcon = {
                            if (state.codeInput.isNotEmpty()) {
                                IconButton(
                                    onClick = viewModel::clearInput,
                                    modifier = Modifier.testTag("cap_clear_button")
                                ) {
                                    Icon(Icons.Outlined.Clear, stringResource(R.string.action_clear))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("cap_code_input")
                    )
                }

                if (state.convention == CapacitorCodeConvention.STANDARD_3_DIGIT_PF) {
                    Text(
                        text = stringResource(R.string.examples_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("104", "103", "105", "472", "101", "220", "473").forEach { ex ->
                            FilterChip(
                                selected = state.codeInput.uppercase() == ex,
                                onClick = { viewModel.loadExample(ex) },
                                label = { LtrText(ex, EngineeringMonoSmall) },
                                modifier = Modifier.testTag("cap_example_$ex")
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = state.decodeResult,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "cap_decode_result"
        ) { result ->
            when (result) {
                CapacitorDecodeResult.Empty -> SectionCard {
                    Text(
                        text = stringResource(R.string.empty_decoder_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is CapacitorDecodeResult.Error -> SectionCard(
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
                    Text(text = result.message.get(lang), style = MaterialTheme.typography.bodyMedium)
                    result.hints.forEach { hint ->
                        Text(
                            text = "• ${hint.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is CapacitorDecodeResult.Success -> CapacitorResultCard(
                    data = result.data,
                    onCopy = {
                        copyToClipboard(
                            context,
                            result.data.inputMarking,
                            "${result.data.inputMarking} = ${result.data.primaryValue} ${result.data.primaryUnit} (${result.data.formattedPf} / ${result.data.formattedNf} / ${result.data.formattedUf})",
                            copiedMsg
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun CapacitorResultCard(
    data: CapacitorDecodeSuccess,
    onCopy: () -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LtrText(
                        text = "${data.primaryValue} ${data.primaryUnit}",
                        style = EngineeringMonoLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("cap_decoded_value")
                    )
                    Text(
                        text = data.conventionTitle.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("cap_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_copy),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            ConfidenceBadge(confidence = data.confidence)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            KeyValueRow(label = "pF", value = data.formattedPf)
            KeyValueRow(label = "nF", value = data.formattedNf)
            KeyValueRow(label = "µF", value = data.formattedUf)
            KeyValueRow(label = "F", value = data.formattedF)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            KeyValueRow(
                label = stringResource(R.string.result_method),
                value = data.decodingMethod.get(lang),
                isLtrValue = false
            )
        }

        // Strict non-guessing specification card
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.spec_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = stringResource(R.string.spec_unverified_badge),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            SpecItem(stringResource(R.string.spec_voltage), data.voltageSpec.get(lang))
            SpecItem(stringResource(R.string.spec_tolerance), data.toleranceSpec.get(lang))
            SpecItem(stringResource(R.string.spec_dielectric), data.dielectricSpec.get(lang))
            SpecItem(stringResource(R.string.spec_category), data.categorySpec.get(lang))
        }

        // Step-by-step explanation
        SectionCard {
            Text(
                text = stringResource(R.string.result_steps),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            data.explanationSteps.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. ${step.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        data.warnings.forEach { WarningBanner(text = it.get(lang)) }
    }
}

@Composable
private fun SpecItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CapacitorSpecsContent() {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.dielectrics_title),
            style = MaterialTheme.typography.titleMedium
        )
        CapacitorReference.dielectrics.forEach { info ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LtrText(
                        text = info.name,
                        style = EngineeringMonoMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    LtrText(text = info.capChange, style = EngineeringMonoSmall)
                }
                Text(
                    text = "${info.eiaClass.get(lang)}  •  ${info.tempRange}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = info.stability.get(lang), style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "• ${info.typicalUses.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WarningBanner(text = info.cautions.get(lang))
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.categories_title),
            style = MaterialTheme.typography.titleMedium
        )
        CapacitorReference.categories.forEach { cat ->
            SectionCard {
                Text(
                    text = cat.name.get(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = cat.polarity.get(lang), style = MaterialTheme.typography.labelMedium)
                Text(text = cat.markingNote.get(lang), style = MaterialTheme.typography.bodySmall)
                Text(
                    text = cat.esrNote.get(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.tolerance_codes_title),
            style = MaterialTheme.typography.titleMedium
        )
        SectionCard {
            CapacitorReference.commonToleranceCodes.forEach { tc ->
                KeyValueRow(
                    label = "${tc.code}  —  ${tc.note.get(lang)}",
                    value = tc.tolerance
                )
            }
        }
    }
}
