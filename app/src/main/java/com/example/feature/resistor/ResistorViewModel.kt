package com.example.feature.resistor

import androidx.lifecycle.ViewModel
import com.example.domain.calculator.ResistorCalculators
import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.CalculationState
import com.example.domain.model.BilingualText
import com.example.domain.model.ESeries
import com.example.domain.model.NearestStandardMatch
import com.example.domain.model.ResistanceUnit
import com.example.domain.model.ResistorCodeFormat
import com.example.domain.model.ResistorDecodeResult
import com.example.domain.model.ResistorEncodeResult
import com.example.domain.resistor.SmdResistorDecoder
import com.example.domain.resistor.SmdResistorEncoder
import com.example.domain.tables.ESeriesTable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ResistorTab { DECODE, ENCODE, CALCULATORS, E_SERIES }
enum class ResistorCalcType { SERIES, PARALLEL, OHMS_LAW, DIVIDER }

data class ResistorUiState(
    val selectedTab: ResistorTab = ResistorTab.DECODE,
    val codeInput: String = "103",
    val forcedFormat: ResistorCodeFormat = ResistorCodeFormat.AUTO,
    val decodeResult: ResistorDecodeResult = SmdResistorDecoder.decode("103"),
    // Encoder state
    val encodeValueInput: String = "4.7",
    val encodeUnit: ResistanceUnit = ResistanceUnit.KILO_OHM,
    val encodeFormat: ResistorCodeFormat = ResistorCodeFormat.AUTO,
    val encodeResult: ResistorEncodeResult? = SmdResistorEncoder.encode(4700.0),
    // Calculator state
    val calcType: ResistorCalcType = ResistorCalcType.OHMS_LAW,
    val listValuesInput: String = "10; 10; 4.7",
    val listUnit: ResistanceUnit = ResistanceUnit.KILO_OHM,
    val ohmVoltage: String = "5",
    val ohmCurrentMa: String = "",
    val ohmResistance: String = "330",
    val ohmPowerW: String = "",
    val divVin: String = "5",
    val divR1: String = "10000",
    val divR2: String = "10000",
    val calcState: CalculationState = ResistorCalculators.ohmsLaw(5.0, null, 330.0, null),
    // E-Series state
    val selectedSeries: ESeries = ESeries.E24,
    val seriesTargetInput: String = "4800",
    val nearestMatch: NearestStandardMatch? = ESeriesTable.findNearest(4800.0, ESeries.E24)
)

class ResistorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResistorUiState())
    val uiState: StateFlow<ResistorUiState> = _uiState.asStateFlow()

    fun selectTab(tab: ResistorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateCodeInput(input: String) {
        val sanitized = input.take(10)
        _uiState.update { state ->
            state.copy(
                codeInput = sanitized,
                decodeResult = SmdResistorDecoder.decode(sanitized, state.forcedFormat)
            )
        }
    }

    fun selectFormat(format: ResistorCodeFormat) {
        _uiState.update { state ->
            state.copy(
                forcedFormat = format,
                decodeResult = SmdResistorDecoder.decode(state.codeInput, format)
            )
        }
    }

    fun loadExample(code: String) {
        _uiState.update { state ->
            state.copy(
                selectedTab = ResistorTab.DECODE,
                forcedFormat = ResistorCodeFormat.AUTO,
                codeInput = code,
                decodeResult = SmdResistorDecoder.decode(code, ResistorCodeFormat.AUTO)
            )
        }
    }

    fun clearCode() {
        _uiState.update { state ->
            state.copy(codeInput = "", decodeResult = ResistorDecodeResult.Empty)
        }
    }

    // Encoder
    fun updateEncodeInput(raw: String) {
        _uiState.update { state ->
            val ohms = EngineeringFormatter.parseDoubleInput(raw)?.let { state.encodeUnit.toOhms(it) }
            state.copy(
                encodeValueInput = raw.take(14),
                encodeResult = ohms?.let { SmdResistorEncoder.encode(it, state.encodeFormat) }
            )
        }
    }

    fun selectEncodeUnit(unit: ResistanceUnit) {
        _uiState.update { state ->
            val ohms = EngineeringFormatter.parseDoubleInput(state.encodeValueInput)?.let { unit.toOhms(it) }
            state.copy(
                encodeUnit = unit,
                encodeResult = ohms?.let { SmdResistorEncoder.encode(it, state.encodeFormat) }
            )
        }
    }

    fun selectEncodeFormat(format: ResistorCodeFormat) {
        _uiState.update { state ->
            val ohms = EngineeringFormatter.parseDoubleInput(state.encodeValueInput)?.let { state.encodeUnit.toOhms(it) }
            state.copy(
                encodeFormat = format,
                encodeResult = ohms?.let { SmdResistorEncoder.encode(it, format) }
            )
        }
    }

    // Calculators
    fun selectCalcType(type: ResistorCalcType) {
        _uiState.update { it.copy(calcType = type) }
        recalculate()
    }

    fun openQuickTool(type: ResistorCalcType) {
        _uiState.update { it.copy(selectedTab = ResistorTab.CALCULATORS, calcType = type) }
        recalculate()
    }

    fun updateListValues(raw: String) {
        _uiState.update { it.copy(listValuesInput = raw) }
        recalculate()
    }

    fun selectListUnit(unit: ResistanceUnit) {
        _uiState.update { it.copy(listUnit = unit) }
        recalculate()
    }

    fun updateOhmFields(
        voltage: String? = null,
        currentMa: String? = null,
        resistance: String? = null,
        powerW: String? = null
    ) {
        _uiState.update {
            it.copy(
                ohmVoltage = voltage ?: it.ohmVoltage,
                ohmCurrentMa = currentMa ?: it.ohmCurrentMa,
                ohmResistance = resistance ?: it.ohmResistance,
                ohmPowerW = powerW ?: it.ohmPowerW
            )
        }
        recalculate()
    }

    fun clearOhmFields() {
        _uiState.update {
            it.copy(
                ohmVoltage = "",
                ohmCurrentMa = "",
                ohmResistance = "",
                ohmPowerW = "",
                calcState = CalculationState.Idle
            )
        }
    }

    fun updateDividerFields(
        vin: String? = null,
        r1: String? = null,
        r2: String? = null
    ) {
        _uiState.update {
            it.copy(
                divVin = vin ?: it.divVin,
                divR1 = r1 ?: it.divR1,
                divR2 = r2 ?: it.divR2
            )
        }
        recalculate()
    }

    private fun recalculate() {
        _uiState.update { state ->
            val result = when (state.calcType) {
                ResistorCalcType.SERIES -> {
                    val values = EngineeringFormatter.parseNumberList(state.listValuesInput)
                    when {
                        state.listValuesInput.isBlank() -> CalculationState.Idle
                        values.isEmpty() -> CalculationState.Error(
                            BilingualText("Invalid list: use semicolons between values and a dot or comma for decimals.", "فهرست نامعتبر است: مقادیر را با نقطه‌ویرگول جدا کنید و برای اعشار از نقطه یا ویرگول استفاده کنید.")
                        )
                        else -> ResistorCalculators.seriesResistance(values, state.listUnit)
                    }
                }
                ResistorCalcType.PARALLEL -> {
                    val values = EngineeringFormatter.parseNumberList(state.listValuesInput)
                    when {
                        state.listValuesInput.isBlank() -> CalculationState.Idle
                        values.isEmpty() -> CalculationState.Error(
                            BilingualText("Invalid list: use semicolons between values and a dot or comma for decimals.", "فهرست نامعتبر است: مقادیر را با نقطه‌ویرگول جدا کنید و برای اعشار از نقطه یا ویرگول استفاده کنید.")
                        )
                        else -> ResistorCalculators.parallelResistance(values, state.listUnit)
                    }
                }
                ResistorCalcType.OHMS_LAW -> {
                    val v = EngineeringFormatter.parseDoubleInput(state.ohmVoltage)
                    val i = EngineeringFormatter.parseDoubleInput(state.ohmCurrentMa)?.let { it / 1000.0 }
                    val r = EngineeringFormatter.parseDoubleInput(state.ohmResistance)
                    val p = EngineeringFormatter.parseDoubleInput(state.ohmPowerW)
                    ResistorCalculators.ohmsLaw(v, i, r, p)
                }
                ResistorCalcType.DIVIDER -> {
                    val vin = EngineeringFormatter.parseDoubleInput(state.divVin)
                    val r1 = EngineeringFormatter.parseDoubleInput(state.divR1)
                    val r2 = EngineeringFormatter.parseDoubleInput(state.divR2)
                    if (vin != null && r1 != null && r2 != null) {
                        ResistorCalculators.voltageDivider(vin, r1, r2)
                    } else {
                        CalculationState.Idle
                    }
                }
            }
            state.copy(calcState = result)
        }
    }

    // E-Series
    fun selectESeries(series: ESeries) {
        _uiState.update { state ->
            val target = EngineeringFormatter.parseDoubleInput(state.seriesTargetInput)
            state.copy(
                selectedSeries = series,
                nearestMatch = target?.let { ESeriesTable.findNearest(it, series) }
            )
        }
    }

    fun updateSeriesTarget(raw: String) {
        _uiState.update { state ->
            val target = EngineeringFormatter.parseDoubleInput(raw)
            state.copy(
                seriesTargetInput = raw.take(14),
                nearestMatch = target?.let { ESeriesTable.findNearest(it, state.selectedSeries) }
            )
        }
    }
}
