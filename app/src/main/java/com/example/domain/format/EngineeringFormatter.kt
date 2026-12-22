package com.example.domain.format

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * Deterministic, locale-neutral engineering number formatter so SI values and
 * formulas always render with standard Western digits and decimal points even
 * inside Persian RTL screens.
 */
object EngineeringFormatter {

    fun formatCleanNumber(value: Double, maxDecimals: Int = 4): String {
        if (!value.isFinite()) return "—"
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value)
            .setScale(maxDecimals, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return bd.toPlainString()
    }

    fun formatSignificant(value: Double, sigDigits: Int = 4): String {
        if (!value.isFinite()) return "—"
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value)
            .round(MathContext(sigDigits, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        return bd.toPlainString()
    }

    fun formatFullOhms(ohms: Double): String {
        if (!ohms.isFinite()) return "—"
        if (ohms == 0.0) return "0 Ω"
        val bd = BigDecimal.valueOf(ohms)
            .setScale(6, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return "${bd.toPlainString()} Ω"
    }

    fun splitResistance(ohms: Double): Pair<String, String> {
        if (!ohms.isFinite()) return "—" to "Ω"
        val absVal = abs(ohms)
        return when {
            absVal == 0.0 -> "0" to "Ω"
            absVal >= 1e6 -> formatSignificant(ohms / 1e6, 5) to "MΩ"
            absVal >= 1e3 -> formatSignificant(ohms / 1e3, 5) to "kΩ"
            absVal < 1.0 && absVal >= 1e-4 -> formatSignificant(ohms * 1e3, 5) to "mΩ"
            else -> formatSignificant(ohms, 5) to "Ω"
        }
    }

    fun formatResistance(ohms: Double): String {
        val (value, unit) = splitResistance(ohms)
        return "$value $unit"
    }

    fun splitCapacitanceFromPf(pf: Double): Pair<String, String> {
        if (!pf.isFinite()) return "—" to "pF"
        val absPf = abs(pf)
        return when {
            absPf == 0.0 -> "0" to "pF"
            absPf >= 1e9 -> formatSignificant(pf / 1e9, 5) to "mF"
            absPf >= 1e6 -> formatSignificant(pf / 1e6, 5) to "µF"
            absPf >= 1e3 -> formatSignificant(pf / 1e3, 5) to "nF"
            else -> formatSignificant(pf, 5) to "pF"
        }
    }

    fun formatCapacitanceFromPf(pf: Double): String {
        val (value, unit) = splitCapacitanceFromPf(pf)
        return "$value $unit"
    }

    fun formatFrequency(hz: Double): String {
        if (!hz.isFinite()) return "—"
        val absHz = abs(hz)
        return when {
            absHz >= 1e9 -> "${formatSignificant(hz / 1e9, 4)} GHz"
            absHz >= 1e6 -> "${formatSignificant(hz / 1e6, 4)} MHz"
            absHz >= 1e3 -> "${formatSignificant(hz / 1e3, 4)} kHz"
            else -> "${formatSignificant(hz, 4)} Hz"
        }
    }

    fun formatTime(seconds: Double): String {
        if (!seconds.isFinite()) return "—"
        val absS = abs(seconds)
        return when {
            absS >= 1.0 -> "${formatSignificant(seconds, 4)} s"
            absS >= 1e-3 -> "${formatSignificant(seconds * 1e3, 4)} ms"
            absS >= 1e-6 -> "${formatSignificant(seconds * 1e6, 4)} µs"
            absS >= 1e-9 -> "${formatSignificant(seconds * 1e9, 4)} ns"
            else -> "${formatSignificant(seconds * 1e12, 4)} ps"
        }
    }

    fun formatCurrent(amps: Double): String {
        if (!amps.isFinite()) return "—"
        val absA = abs(amps)
        return when {
            absA == 0.0 -> "0 A"
            absA >= 1.0 -> "${formatSignificant(amps, 4)} A"
            absA >= 1e-3 -> "${formatSignificant(amps * 1e3, 4)} mA"
            absA >= 1e-6 -> "${formatSignificant(amps * 1e6, 4)} µA"
            else -> "${formatSignificant(amps * 1e9, 4)} nA"
        }
    }

    fun formatVoltage(volts: Double): String {
        if (!volts.isFinite()) return "—"
        val absV = abs(volts)
        return when {
            absV == 0.0 -> "0 V"
            absV >= 1e3 -> "${formatSignificant(volts / 1e3, 4)} kV"
            absV >= 1.0 -> "${formatSignificant(volts, 4)} V"
            absV >= 1e-3 -> "${formatSignificant(volts * 1e3, 4)} mV"
            else -> "${formatSignificant(volts * 1e6, 4)} µV"
        }
    }

    fun formatPower(watts: Double): String {
        if (!watts.isFinite()) return "—"
        val absW = abs(watts)
        return when {
            absW == 0.0 -> "0 W"
            absW >= 1.0 -> "${formatSignificant(watts, 4)} W"
            absW >= 1e-3 -> "${formatSignificant(watts * 1e3, 4)} mW"
            absW >= 1e-6 -> "${formatSignificant(watts * 1e6, 4)} µW"
            else -> "${formatSignificant(watts * 1e9, 4)} nW"
        }
    }

    fun formatEnergy(joules: Double): String {
        if (!joules.isFinite()) return "—"
        val absJ = abs(joules)
        return when {
            absJ == 0.0 -> "0 J"
            absJ >= 1.0 -> "${formatSignificant(joules, 4)} J"
            absJ >= 1e-3 -> "${formatSignificant(joules * 1e3, 4)} mJ"
            absJ >= 1e-6 -> "${formatSignificant(joules * 1e6, 4)} µJ"
            absJ >= 1e-9 -> "${formatSignificant(joules * 1e9, 4)} nJ"
            else -> "${formatSignificant(joules * 1e12, 4)} pJ"
        }
    }

    fun formatCharge(coulombs: Double): String {
        if (!coulombs.isFinite()) return "—"
        val absC = abs(coulombs)
        return when {
            absC == 0.0 -> "0 C"
            absC >= 1.0 -> "${formatSignificant(coulombs, 4)} C"
            absC >= 1e-3 -> "${formatSignificant(coulombs * 1e3, 4)} mC"
            absC >= 1e-6 -> "${formatSignificant(coulombs * 1e6, 4)} µC"
            absC >= 1e-9 -> "${formatSignificant(coulombs * 1e9, 4)} nC"
            else -> "${formatSignificant(coulombs * 1e12, 4)} pC"
        }
    }

    fun formatEngineeringNotation(value: Double, unit: String): String {
        if (!value.isFinite()) return "—"
        if (value == 0.0) return "0 $unit"
        val log = floor(log10(abs(value))).toInt()
        val engExp = floor(log / 3.0).toInt() * 3
        val mantissa = value / 10.0.pow(engExp)
        val mantissaStr = formatSignificant(mantissa, 4)
        return if (engExp == 0) {
            "$mantissaStr $unit"
        } else {
            "$mantissaStr × 10^$engExp $unit"
        }
    }

    fun formatScientific(value: Double, unit: String): String {
        if (!value.isFinite()) return "—"
        if (value == 0.0) return "0 $unit"
        return String.format(Locale.US, "%.3e %s", value, unit)
    }

    /** Parse user numeric input accepting Persian/Arabic-Indic digits and decimal comma. */
    fun parseDoubleInput(raw: String): Double? {
        val normalized = normalizeDigits(raw.trim()).replace('\u066B', '.').replace(',', '.')
        if (normalized.isEmpty()) return null
        return normalized.toDoubleOrNull()
    }

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u06F0'..'\u06F9' -> sb.append(('0' + (ch - '\u06F0')))
                in '\u0660'..'\u0669' -> sb.append(('0' + (ch - '\u0660')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Parses a list using semicolon or whitespace as item separators.
     * A comma is a decimal separator, never a list separator (e.g. 4,7 = 4.7).
     * Any malformed token invalidates the entire list instead of being silently dropped.
     */
    fun parseNumberList(raw: String): List<Double> {
        val normalized = normalizeDigits(raw).replace('\u066B', '.')
        val tokens = normalized.trim()
            .split(Regex("[;؛\\s]+"))
            .filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val values = tokens.map { token ->
            if (token.count { it == ',' } > 1) return emptyList()
            token.replace(',', '.').toDoubleOrNull()
                ?.takeIf { it.isFinite() }
                ?: return emptyList()
        }
        return values
    }
}
