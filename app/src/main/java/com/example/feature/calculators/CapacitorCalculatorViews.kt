package com.example.feature.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CalculationState
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.FrequencyUnit
import com.example.domain.model.ResistanceUnit
import com.example.feature.capacitor.CapacitorCalcType
import com.example.feature.capacitor.CapacitorUiState
import com.example.feature.capacitor.CapacitorViewModel
import com.example.ui.components.FormulaProofCard
import com.example.ui.components.SectionCard
import com.example.ui.components.WarningBanner
import com.example.ui.theme.LocalAppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CapacitorCalculatorsContent(
    state: CapacitorUiState,
    viewModel: CapacitorViewModel
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CapacitorCalcType.entries.forEach { type ->
                val label = when (type) {
                    CapacitorCalcType.SERIES -> stringResource(R.string.calc_cap_series)
                    CapacitorCalcType.PARALLEL -> stringResource(R.string.calc_cap_parallel)
                    CapacitorCalcType.RC_TAU -> stringResource(R.string.calc_cap_tau)
                    CapacitorCalcType.RC_FC -> stringResource(R.string.calc_cap_fc)
                    CapacitorCalcType.REACTANCE -> stringResource(R.string.calc_cap_xc)
                    CapacitorCalcType.ENERGY -> stringResource(R.string.calc_cap_energy)
                    CapacitorCalcType.CONVERTER -> stringResource(R.string.calc_cap_convert)
                    CapacitorCalcType.RC_DESIGN -> stringResource(R.string.calc_cap_design)
                }
                FilterChip(
                    selected = state.calcType == type,
                    onClick = { viewModel.selectCalcType(type) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("cap_calc_${type.name.lowercase()}")
                )
            }
        }

        SectionCard {
            when (state.calcType) {
                CapacitorCalcType.SERIES, CapacitorCalcType.PARALLEL -> {
                    OutlinedTextField(
                        value = state.listValuesInput,
                        onValueChange = viewModel::updateListValues,
                        label = { Text(stringResource(R.string.input_values_comma)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("cap_list_input")
                    )
                    CapUnitRow(selected = state.listUnit, onSelect = viewModel::selectListUnit)
                }

                CapacitorCalcType.RC_TAU, CapacitorCalcType.RC_FC -> {
                    ResistanceInputRow(
                        value = state.rInput,
                        unit = state.rUnit,
                        onValueChange = { viewModel.updateR(raw = it) },
                        onUnitChange = { viewModel.updateR(unit = it) }
                    )
                    CapacitanceInputRow(
                        value = state.cInput,
                        unit = state.cUnit,
                        onValueChange = { viewModel.updateC(raw = it) },
                        onUnitChange = { viewModel.updateC(unit = it) }
                    )
                }

                CapacitorCalcType.REACTANCE -> {
                    FrequencyInputRow(
                        label = stringResource(R.string.input_freq),
                        value = state.freqInput,
                        unit = state.freqUnit,
                        onValueChange = { viewModel.updateFreq(raw = it) },
                        onUnitChange = { viewModel.updateFreq(unit = it) }
                    )
                    CapacitanceInputRow(
                        value = state.cInput,
                        unit = state.cUnit,
                        onValueChange = { viewModel.updateC(raw = it) },
                        onUnitChange = { viewModel.updateC(unit = it) }
                    )
                }

                CapacitorCalcType.ENERGY -> {
                    CapacitanceInputRow(
                        value = state.cInput,
                        unit = state.cUnit,
                        onValueChange = { viewModel.updateC(raw = it) },
                        onUnitChange = { viewModel.updateC(unit = it) }
                    )
                    OutlinedTextField(
                        value = state.voltageInput,
                        onValueChange = viewModel::updateVoltage,
                        label = { Text(stringResource(R.string.input_voltage)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("cap_energy_v_input")
                    )
                }

                CapacitorCalcType.CONVERTER -> {
                    CapacitanceInputRow(
                        value = state.cInput,
                        unit = state.cUnit,
                        onValueChange = { viewModel.updateC(raw = it) },
                        onUnitChange = { viewModel.updateC(unit = it) }
                    )
                }

                CapacitorCalcType.RC_DESIGN -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.designSolveForR,
                            onClick = { viewModel.setDesignMode(true) },
                            label = { Text(stringResource(R.string.design_solve_r)) }
                        )
                        FilterChip(
                            selected = !state.designSolveForR,
                            onClick = { viewModel.setDesignMode(false) },
                            label = { Text(stringResource(R.string.design_solve_c)) }
                        )
                    }
                    FrequencyInputRow(
                        label = stringResource(R.string.input_target_fc),
                        value = state.freqInput,
                        unit = state.freqUnit,
                        onValueChange = { viewModel.updateFreq(raw = it) },
                        onUnitChange = { viewModel.updateFreq(unit = it) }
                    )
                    if (state.designSolveForR) {
                        CapacitanceInputRow(
                            value = state.cInput,
                            unit = state.cUnit,
                            onValueChange = { viewModel.updateC(raw = it) },
                            onUnitChange = { viewModel.updateC(unit = it) }
                        )
                    } else {
                        ResistanceInputRow(
                            value = state.rInput,
                            unit = state.rUnit,
                            onValueChange = { viewModel.updateR(raw = it) },
                            onUnitChange = { viewModel.updateR(unit = it) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapUnitRow(selected: CapacitanceUnit, onSelect: (CapacitanceUnit) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(CapacitanceUnit.PF, CapacitanceUnit.NF, CapacitanceUnit.UF, CapacitanceUnit.F).forEach { unit ->
            FilterChip(
                selected = selected == unit,
                onClick = { onSelect(unit) },
                label = { Text(unit.symbol) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CapacitanceInputRow(
    value: String,
    unit: CapacitanceUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (CapacitanceUnit) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("C (${unit.symbol})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("cap_calc_c_input")
        )
        CapUnitRow(selected = unit, onSelect = onUnitChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResistanceInputRow(
    value: String,
    unit: ResistanceUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (ResistanceUnit) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("R (${unit.symbol})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("cap_calc_r_input")
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(ResistanceUnit.OHM, ResistanceUnit.KILO_OHM, ResistanceUnit.MEGA_OHM).forEach { u ->
                FilterChip(
                    selected = unit == u,
                    onClick = { onUnitChange(u) },
                    label = { Text(u.symbol) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrequencyInputRow(
    label: String,
    value: String,
    unit: FrequencyUnit,
    onValueChange: (String) -> Unit,
    onUnitChange: (FrequencyUnit) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("$label (${unit.symbol})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("cap_calc_f_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrequencyUnit.entries.forEach { u ->
                FilterChip(
                    selected = unit == u,
                    onClick = { onUnitChange(u) },
                    label = { Text(u.symbol) }
                )
            }
        }
    }
}
