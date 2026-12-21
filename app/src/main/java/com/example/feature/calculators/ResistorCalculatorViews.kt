package com.example.feature.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CalculationState
import com.example.domain.model.ResistanceUnit
import com.example.feature.resistor.ResistorCalcType
import com.example.feature.resistor.ResistorUiState
import com.example.feature.resistor.ResistorViewModel
import com.example.ui.components.FormulaProofCard
import com.example.ui.components.SectionCard
import com.example.ui.components.WarningBanner
import com.example.ui.theme.LocalAppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResistorCalculatorsContent(
    state: ResistorUiState,
    viewModel: ResistorViewModel
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ResistorCalcType.entries.forEach { type ->
                val label = when (type) {
                    ResistorCalcType.SERIES -> stringResource(R.string.calc_res_series)
                    ResistorCalcType.PARALLEL -> stringResource(R.string.calc_res_parallel)
                    ResistorCalcType.OHMS_LAW -> stringResource(R.string.calc_res_ohm)
                    ResistorCalcType.DIVIDER -> stringResource(R.string.calc_res_divider)
                }
                FilterChip(
                    selected = state.calcType == type,
                    onClick = { viewModel.selectCalcType(type) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("res_calc_${type.name.lowercase()}")
                )
            }
        }

        SectionCard {
            when (state.calcType) {
                ResistorCalcType.SERIES, ResistorCalcType.PARALLEL -> {
                    OutlinedTextField(
                        value = state.listValuesInput,
                        onValueChange = viewModel::updateListValues,
                        label = { Text(stringResource(R.string.input_values_comma)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("res_list_input")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ResistanceUnit.OHM,
                            ResistanceUnit.KILO_OHM,
                            ResistanceUnit.MEGA_OHM
                        ).forEach { unit ->
                            FilterChip(
                                selected = state.listUnit == unit,
                                onClick = { viewModel.selectListUnit(unit) },
                                label = { Text(unit.symbol) }
                            )
                        }
                    }
                }

                ResistorCalcType.OHMS_LAW -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ohm_helper),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::clearOhmFields) {
                            Text(stringResource(R.string.action_clear))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.ohmVoltage,
                            onValueChange = { viewModel.updateOhmFields(voltage = it) },
                            label = { Text(stringResource(R.string.input_voltage)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("ohm_v_input")
                        )
                        OutlinedTextField(
                            value = state.ohmCurrentMa,
                            onValueChange = { viewModel.updateOhmFields(currentMa = it) },
                            label = { Text(stringResource(R.string.input_current)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("ohm_i_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.ohmResistance,
                            onValueChange = { viewModel.updateOhmFields(resistance = it) },
                            label = { Text(stringResource(R.string.input_resistance)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("ohm_r_input")
                        )
                        OutlinedTextField(
                            value = state.ohmPowerW,
                            onValueChange = { viewModel.updateOhmFields(powerW = it) },
                            label = { Text(stringResource(R.string.input_power)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("ohm_p_input")
                        )
                    }
                }

                ResistorCalcType.DIVIDER -> {
                    OutlinedTextField(
                        value = state.divVin,
                        onValueChange = { viewModel.updateDividerFields(vin = it) },
                        label = { Text(stringResource(R.string.input_vin)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("div_vin_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = state.divR1,
                            onValueChange = { viewModel.updateDividerFields(r1 = it) },
                            label = { Text(stringResource(R.string.input_r1)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("div_r1_input")
                        )
                        OutlinedTextField(
                            value = state.divR2,
                            onValueChange = { viewModel.updateDividerFields(r2 = it) },
                            label = { Text(stringResource(R.string.input_r2)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("div_r2_input")
                        )
                    }
                }
            }
        }

        when (val result = state.calcState) {
            CalculationState.Idle -> Unit
            is CalculationState.Error -> WarningBanner(text = result.message.get(lang))
            is CalculationState.Ready -> FormulaProofCard(proof = result.proof)
        }
    }
}
