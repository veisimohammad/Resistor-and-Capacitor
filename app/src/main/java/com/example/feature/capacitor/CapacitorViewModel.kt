package com.example.feature.capacitor

import androidx.lifecycle.ViewModel
import com.example.domain.calculator.CapacitorCalculators
import com.example.domain.capacitor.SmdCapacitorDecoder
import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.CalculationState
import com.example.domain.model.BilingualText
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.CapacitorCodeConvention
import com.example.domain.model.CapacitorDecodeResult
import com.example.domain.model.FrequencyUnit
import com.example.domain.model.ResistanceUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class CapacitorTab { DECODE, SPECS, CALCULATORS }
enum class CapacitorCalcType {
    SERIES, PARALLEL, RC_TAU, RC_FC, REACTANCE, ENERGY, CONVERTER, RC_DESIGN
}

data class CapacitorUiState(
    val selectedTab: CapacitorTab = CapacitorTab.DECODE,
    val convention: CapacitorCodeConvention = CapacitorCodeConvention.STANDARD_3_DIGIT_PF,
    val codeInput: String = "104",
    val manualValueInput: String = "100",
    val manualUnit: CapacitanceUnit = CapacitanceUnit.NF,
    val decodeResult: CapacitorDecodeResult = SmdCapacitorDecoder.decodeMarking(
        "104",
        CapacitorCodeConvention.STANDARD_3_DIGIT_PF
    ),
    // Calculator state
    val calcType: CapacitorCalcType = CapacitorCalcType.RC_FC,
    val listValuesInput: String = "100; 100; 47",
    val listUnit: CapacitanceUnit = CapacitanceUnit.NF,
    val rInput: String = "10",
    val rUnit: ResistanceUnit = ResistanceUnit.KILO_OHM,
    val cInput: String = "100",
    val cUnit: CapacitanceUnit = CapacitanceUnit.NF,
    val freqInput: String = "1",
    val freqUnit: FrequencyUnit = FrequencyUnit.KHZ,
    val voltageInput: String = "5",
    val designSolveForR: Boolean = true,
    val calcState: CalculationState = CapacitorCalculators.rcCutoffFrequency(10_000.0, 100e-9)
)

class CapacitorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CapacitorUiState())
    val uiState: StateFlow<CapacitorUiState> = _uiState.asStateFlow()

    fun selectTab(tab: CapacitorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectConvention(convention: CapacitorCodeConvention) {
        _uiState.update { state ->
            val result = if (convention == CapacitorCodeConvention.MANUAL_UNMARKED) {
                SmdCapacitorDecoder.fromManualEntry(state.manualValueInput, state.manualUnit)
            } else {
                SmdCapacitorDecoder.decodeMarking(state.codeInput, convention)
            }
            state.copy(convention = convention, decodeResult = result)
        }
    }

    fun updateCodeInput(raw: String) {
        val sanitized = raw.take(12)
        _uiState.update { state ->
            state.copy(
                codeInput = sanitized,
                decodeResult = SmdCapacitorDecoder.decodeMarking(sanitized, state.convention)
            )
        }
    }

    fun updateManualValue(raw: String) {
        val sanitized = raw.take(14)
        _uiState.update { state ->
            state.copy(
                manualValueInput = sanitized,
                decodeResult = SmdCapacitorDecoder.fromManualEntry(sanitized, state.manualUnit)
            )
        }
    }

    fun selectManualUnit(unit: CapacitanceUnit) {
        _uiState.update { state ->
            state.copy(
                manualUnit = unit,
                decodeResult = SmdCapacitorDecoder.fromManualEntry(state.manualValueInput, unit)
            )
        }
    }

    fun loadStandardManualPf(pf: Double) {
        val (value, unit) = when {
            pf >= 1e6 -> (pf / 1e6) to CapacitanceUnit.UF
            pf >= 1e3 -> (pf / 1e3) to CapacitanceUnit.NF
            else -> pf to CapacitanceUnit.PF
        }
        val text = EngineeringFormatter.formatCleanNumber(value, 4)
        _uiState.update {
            it.copy(
                convention = CapacitorCodeConvention.MANUAL_UNMARKED,
                manualValueInput = text,
                manualUnit = unit,
                decodeResult = SmdCapacitorDecoder.fromManualEntry(text, unit)
            )
        }
    }

    fun loadExample(code: String) {
        _uiState.update {
            it.copy(
                selectedTab = CapacitorTab.DECODE,
                convention = CapacitorCodeConvention.STANDARD_3_DIGIT_PF,
                codeInput = code,
                decodeResult = SmdCapacitorDecoder.decodeMarking(
                    code,
                    CapacitorCodeConvention.STANDARD_3_DIGIT_PF
                )
            )
        }
    }

    fun clearInput() {
        _uiState.update { state ->
            if (state.convention == CapacitorCodeConvention.MANUAL_UNMARKED) {
                state.copy(manualValueInput = "", decodeResult = CapacitorDecodeResult.Empty)
            } else {
                state.copy(codeInput = "", decodeResult = CapacitorDecodeResult.Empty)
            }
        }
    }

    // Calculators
    fun selectCalcType(type: CapacitorCalcType) {
        _uiState.update { it.copy(calcType = type) }
        recalculate()
    }

    fun openQuickTool(type: CapacitorCalcType) {
        _uiState.update { it.copy(selectedTab = CapacitorTab.CALCULATORS, calcType = type) }
        recalculate()
    }

    fun updateListValues(raw: String) {
        _uiState.update { it.copy(listValuesInput = raw) }
        recalculate()
    }

    fun selectListUnit(unit: CapacitanceUnit) {
        _uiState.update { it.copy(listUnit = unit) }
        recalculate()
    }

    fun updateR(raw: String? = null, unit: ResistanceUnit? = null) {
        _uiState.update {
            it.copy(rInput = raw ?: it.rInput, rUnit = unit ?: it.rUnit)
        }
        recalculate()
    }

    fun updateC(raw: String? = null, unit: CapacitanceUnit? = null) {
        _uiState.update {
            it.copy(cInput = raw ?: it.cInput, cUnit = unit ?: it.cUnit)
        }
        recalculate()
    }

    fun updateFreq(raw: String? = null, unit: FrequencyUnit? = null) {
        _uiState.update {
            it.copy(freqInput = raw ?: it.freqInput, freqUnit = unit ?: it.freqUnit)
        }
        recalculate()
    }

    fun updateVoltage(raw: String) {
        _uiState.update { it.copy(voltageInput = raw) }
        recalculate()
    }

    fun setDesignMode(solveForR: Boolean) {
        _uiState.update { it.copy(designSolveForR = solveForR) }
        recalculate()
    }

    private fun recalculate() {
        _uiState.update { state ->
            val rOhms = EngineeringFormatter.parseDoubleInput(state.rInput)?.let { state.rUnit.toOhms(it) }
            val cVal = EngineeringFormatter.parseDoubleInput(state.cInput)
            val cFarads = cVal?.let { state.cUnit.toFarads(it) }
            val freqHz = EngineeringFormatter.parseDoubleInput(state.freqInput)?.let { it * state.freqUnit.multiplierToHz }
            val voltage = EngineeringFormatter.parseDoubleInput(state.voltageInput)

            val result = when (state.calcType) {
                CapacitorCalcType.SERIES -> {
                    val values = EngineeringFormatter.parseNumberList(state.listValuesInput)
                    when {
                        state.listValuesInput.isBlank() -> CalculationState.Idle
                        values.isEmpty() -> CalculationState.Error(
                            BilingualText("Invalid list: use semicolons between values and a dot or comma for decimals.", "فهرست نامعتبر است: مقادیر را با نقطه‌ویرگول جدا کنید و برای اعشار از نقطه یا ویرگول استفاده کنید.")
                        )
                        else -> CapacitorCalculators.seriesCapacitance(values, state.listUnit)
                    }
                }
                CapacitorCalcType.PARALLEL -> {
                    val values = EngineeringFormatter.parseNumberList(state.listValuesInput)
                    when {
                        state.listValuesInput.isBlank() -> CalculationState.Idle
                        values.isEmpty() -> CalculationState.Error(
                            BilingualText("Invalid list: use semicolons between values and a dot or comma for decimals.", "فهرست نامعتبر است: مقادیر را با نقطه‌ویرگول جدا کنید و برای اعشار از نقطه یا ویرگول استفاده کنید.")
                        )
                        else -> CapacitorCalculators.parallelCapacitance(values, state.listUnit)
                    }
                }
                CapacitorCalcType.RC_TAU -> if (rOhms != null && cFarads != null) {
                    CapacitorCalculators.rcTimeConstant(rOhms, cFarads)
                } else {
                    CalculationState.Idle
                }
                CapacitorCalcType.RC_FC -> if (rOhms != null && cFarads != null) {
                    CapacitorCalculators.rcCutoffFrequency(rOhms, cFarads)
                } else {
                    CalculationState.Idle
                }
                CapacitorCalcType.REACTANCE -> if (freqHz != null && cFarads != null) {
                    CapacitorCalculators.capacitiveReactance(freqHz, cFarads)
                } else {
                    CalculationState.Idle
                }
                CapacitorCalcType.ENERGY -> if (cFarads != null && voltage != null) {
                    CapacitorCalculators.storedEnergy(cFarads, voltage)
                } else {
                    CalculationState.Idle
                }
                CapacitorCalcType.CONVERTER -> if (cVal != null) {
                    CapacitorCalculators.unitConverter(cVal, state.cUnit)
                } else {
                    CalculationState.Idle
                }
                CapacitorCalcType.RC_DESIGN -> if (freqHz != null) {
                    if (state.designSolveForR) {
                        CapacitorCalculators.rcDesign(freqHz, knownR = null, knownCFarads = cFarads)
                    } else {
                        CapacitorCalculators.rcDesign(freqHz, knownR = rOhms, knownCFarads = null)
                    }
                } else {
                    CalculationState.Idle
                }
            }
            state.copy(calcState = result)
        }
    }
}
