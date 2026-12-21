package com.example.domain.calculator

import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.BilingualText
import com.example.domain.model.CalculationProof
import com.example.domain.model.CalculationState
import com.example.domain.model.ESeries
import com.example.domain.model.ResistanceUnit
import com.example.domain.tables.ESeriesTable
import kotlin.math.sqrt

object ResistorCalculators {

    fun seriesResistance(values: List<Double>, unit: ResistanceUnit): CalculationState {
        if (values.isEmpty()) return CalculationState.Idle
        if (values.any { !it.isFinite() || it < 0.0 }) {
            return CalculationState.Error(
                BilingualText("All resistor values must be non-negative numbers.", "تمام مقادیر مقاومت باید اعداد نامنفی باشند.")
            )
        }
        val ohmsList = values.map { unit.toOhms(it) }
        val totalOhms = ohmsList.sum()
        val expr = values.joinToString(" + ") { "${EngineeringFormatter.formatCleanNumber(it, 4)} ${unit.symbol}" }
        val nearest = ESeriesTable.findNearest(totalOhms, ESeries.E24)

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Series Equivalent Resistance", "مقاومت معادل سری"),
                formula = "R_eq = R₁ + R₂ + ... + Rₙ",
                inputs = values.mapIndexed { idx, v ->
                    BilingualText("R${idx + 1}", "R${idx + 1}") to "${EngineeringFormatter.formatCleanNumber(v, 4)} ${unit.symbol}"
                },
                substitutionSteps = listOf(
                    "R_eq = $expr",
                    "R_eq = ${EngineeringFormatter.formatFullOhms(totalOhms)}"
                ),
                primaryResultLabel = BilingualText("Equivalent Resistance", "مقاومت معادل"),
                primaryResultValue = EngineeringFormatter.formatResistance(totalOhms),
                secondaryResults = listOfNotNull(
                    BilingualText("Full Value", "مقدار کامل") to EngineeringFormatter.formatFullOhms(totalOhms),
                    nearest?.let {
                        BilingualText("Nearest E24", "نزدیک‌ترین E24") to EngineeringFormatter.formatResistance(it.nearestOhms)
                    }
                )
            )
        )
    }

    fun parallelResistance(values: List<Double>, unit: ResistanceUnit): CalculationState {
        if (values.isEmpty()) return CalculationState.Idle
        if (values.any { !it.isFinite() || it <= 0.0 }) {
            return CalculationState.Error(
                BilingualText(
                    "Parallel resistor values must be strictly greater than zero.",
                    "مقادیر مقاومت در اتصال موازی باید بزرگ‌تر از صفر باشند."
                )
            )
        }
        val ohmsList = values.map { unit.toOhms(it) }
        val invSum = ohmsList.sumOf { 1.0 / it }
        val totalOhms = 1.0 / invSum
        val invTerms = ohmsList.joinToString(" + ") { "1/${EngineeringFormatter.formatResistance(it)}" }
        val nearest = ESeriesTable.findNearest(totalOhms, ESeries.E96)

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Parallel Equivalent Resistance", "مقاومت معادل موازی"),
                formula = "1 / R_eq = 1/R₁ + 1/R₂ + ... + 1/Rₙ",
                inputs = values.mapIndexed { idx, v ->
                    BilingualText("R${idx + 1}", "R${idx + 1}") to "${EngineeringFormatter.formatCleanNumber(v, 4)} ${unit.symbol}"
                },
                substitutionSteps = listOf(
                    "1 / R_eq = $invTerms",
                    "1 / R_eq = ${EngineeringFormatter.formatSignificant(invSum, 5)} S",
                    "R_eq = 1 / ${EngineeringFormatter.formatSignificant(invSum, 5)} = ${EngineeringFormatter.formatFullOhms(totalOhms)}"
                ),
                primaryResultLabel = BilingualText("Equivalent Resistance", "مقاومت معادل"),
                primaryResultValue = EngineeringFormatter.formatResistance(totalOhms),
                secondaryResults = listOfNotNull(
                    BilingualText("Full Value", "مقدار کامل") to EngineeringFormatter.formatFullOhms(totalOhms),
                    nearest?.let {
                        BilingualText("Nearest E96", "نزدیک‌ترین E96") to EngineeringFormatter.formatResistance(it.nearestOhms)
                    }
                )
            )
        )
    }

    /** Solve Ohm's law & power from any 2 known positive quantities among (V, I, R, P). */
    fun ohmsLaw(
        voltage: Double?,
        currentA: Double?,
        resistanceOhms: Double?,
        powerW: Double?
    ): CalculationState {
        val providedCount = listOf(voltage, currentA, resistanceOhms, powerW).count { it != null }
        if (providedCount < 2) return CalculationState.Idle
        if (providedCount > 2) {
            return CalculationState.Error(
                BilingualText(
                    "Enter exactly 2 known values (leave the other 2 empty).",
                    "دقیقاً ۲ مقدار معلوم را وارد کنید و ۲ فیلد دیگر را خالی بگذارید."
                )
            )
        }
        if (listOfNotNull(voltage, currentA, resistanceOhms, powerW).any { !it.isFinite() || it <= 0.0 }) {
            return CalculationState.Error(
                BilingualText("Entered values must be positive non-zero numbers.", "مقادیر واردشده باید مثبت و بزرگ‌تر از صفر باشند.")
            )
        }

        val v: Double
        val i: Double
        val r: Double
        val p: Double
        val formula: String
        val steps: List<String>

        when {
            voltage != null && currentA != null -> {
                v = voltage; i = currentA; r = v / i; p = v * i
                formula = "R = V / I  |  P = V × I"
                steps = listOf(
                    "R = ${EngineeringFormatter.formatVoltage(v)} / ${EngineeringFormatter.formatCurrent(i)} = ${EngineeringFormatter.formatResistance(r)}",
                    "P = ${EngineeringFormatter.formatVoltage(v)} × ${EngineeringFormatter.formatCurrent(i)} = ${EngineeringFormatter.formatPower(p)}"
                )
            }
            voltage != null && resistanceOhms != null -> {
                v = voltage; r = resistanceOhms; i = v / r; p = (v * v) / r
                formula = "I = V / R  |  P = V² / R"
                steps = listOf(
                    "I = ${EngineeringFormatter.formatVoltage(v)} / ${EngineeringFormatter.formatResistance(r)} = ${EngineeringFormatter.formatCurrent(i)}",
                    "P = (${EngineeringFormatter.formatCleanNumber(v, 4)})² / ${EngineeringFormatter.formatCleanNumber(r, 4)} = ${EngineeringFormatter.formatPower(p)}"
                )
            }
            voltage != null && powerW != null -> {
                v = voltage; p = powerW; i = p / v; r = (v * v) / p
                formula = "I = P / V  |  R = V² / P"
                steps = listOf(
                    "I = ${EngineeringFormatter.formatPower(p)} / ${EngineeringFormatter.formatVoltage(v)} = ${EngineeringFormatter.formatCurrent(i)}",
                    "R = (${EngineeringFormatter.formatCleanNumber(v, 4)})² / ${EngineeringFormatter.formatCleanNumber(p, 4)} = ${EngineeringFormatter.formatResistance(r)}"
                )
            }
            currentA != null && resistanceOhms != null -> {
                i = currentA; r = resistanceOhms; v = i * r; p = i * i * r
                formula = "V = I × R  |  P = I² × R"
                steps = listOf(
                    "V = ${EngineeringFormatter.formatCurrent(i)} × ${EngineeringFormatter.formatResistance(r)} = ${EngineeringFormatter.formatVoltage(v)}",
                    "P = (${EngineeringFormatter.formatCleanNumber(i, 6)})² × ${EngineeringFormatter.formatCleanNumber(r, 4)} = ${EngineeringFormatter.formatPower(p)}"
                )
            }
            currentA != null && powerW != null -> {
                i = currentA; p = powerW; v = p / i; r = p / (i * i)
                formula = "V = P / I  |  R = P / I²"
                steps = listOf(
                    "V = ${EngineeringFormatter.formatPower(p)} / ${EngineeringFormatter.formatCurrent(i)} = ${EngineeringFormatter.formatVoltage(v)}",
                    "R = ${EngineeringFormatter.formatPower(p)} / (${EngineeringFormatter.formatCleanNumber(i, 6)})² = ${EngineeringFormatter.formatResistance(r)}"
                )
            }
            resistanceOhms != null && powerW != null -> {
                r = resistanceOhms; p = powerW; v = sqrt(p * r); i = sqrt(p / r)
                formula = "V = √(P × R)  |  I = √(P / R)"
                steps = listOf(
                    "V = √(${EngineeringFormatter.formatCleanNumber(p, 4)} × ${EngineeringFormatter.formatCleanNumber(r, 4)}) = ${EngineeringFormatter.formatVoltage(v)}",
                    "I = √(${EngineeringFormatter.formatCleanNumber(p, 4)} / ${EngineeringFormatter.formatCleanNumber(r, 4)}) = ${EngineeringFormatter.formatCurrent(i)}"
                )
            }
            else -> return CalculationState.Idle
        }

        val packageNote = suggestSmdPowerPackage(p)

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Ohm's Law & Power Solution", "حل قانون اهم و توان"),
                formula = formula,
                inputs = listOfNotNull(
                    voltage?.let { BilingualText("Voltage (V)", "ولتاژ (V)") to EngineeringFormatter.formatVoltage(it) },
                    currentA?.let { BilingualText("Current (I)", "جریان (I)") to EngineeringFormatter.formatCurrent(it) },
                    resistanceOhms?.let { BilingualText("Resistance (R)", "مقاومت (R)") to EngineeringFormatter.formatResistance(it) },
                    powerW?.let { BilingualText("Power (P)", "توان (P)") to EngineeringFormatter.formatPower(it) }
                ),
                substitutionSteps = steps,
                primaryResultLabel = BilingualText("Power Dissipation", "توان تلفاتی"),
                primaryResultValue = EngineeringFormatter.formatPower(p),
                secondaryResults = listOf(
                    BilingualText("Voltage (V)", "ولتاژ (V)") to EngineeringFormatter.formatVoltage(v),
                    BilingualText("Current (I)", "جریان (I)") to EngineeringFormatter.formatCurrent(i),
                    BilingualText("Resistance (R)", "مقاومت (R)") to EngineeringFormatter.formatResistance(r)
                ),
                notes = listOf(packageNote)
            )
        )
    }

    fun voltageDivider(vIn: Double, r1Ohms: Double, r2Ohms: Double): CalculationState {
        if (!vIn.isFinite() || !r1Ohms.isFinite() || !r2Ohms.isFinite()) {
            return CalculationState.Error(BilingualText("Enter valid numeric values.", "اعداد معتبر وارد کنید."))
        }
        if (r1Ohms <= 0.0 || r2Ohms <= 0.0) {
            return CalculationState.Error(
                BilingualText("Both R1 and R2 must be greater than zero.", "مقادیر R1 و R2 باید بزرگ‌تر از صفر باشند.")
            )
        }
        val totalR = r1Ohms + r2Ohms
        val ratio = r2Ohms / totalR
        val vOut = vIn * ratio
        val current = vIn / totalR
        val pR1 = current * current * r1Ohms
        val pR2 = current * current * r2Ohms

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Unloaded Voltage Divider", "مقسم ولتاژ بدون بار"),
                formula = "V_out = V_in × R₂ / (R₁ + R₂)",
                inputs = listOf(
                    BilingualText("V_in", "V_in") to EngineeringFormatter.formatVoltage(vIn),
                    BilingualText("R₁ (top)", "R₁ (بالایی)") to EngineeringFormatter.formatResistance(r1Ohms),
                    BilingualText("R₂ (bottom)", "R₂ (پایینی)") to EngineeringFormatter.formatResistance(r2Ohms)
                ),
                substitutionSteps = listOf(
                    "R_total = ${EngineeringFormatter.formatResistance(r1Ohms)} + ${EngineeringFormatter.formatResistance(r2Ohms)} = ${EngineeringFormatter.formatResistance(totalR)}",
                    "V_out = ${EngineeringFormatter.formatVoltage(vIn)} × (${EngineeringFormatter.formatCleanNumber(r2Ohms, 3)} / ${EngineeringFormatter.formatCleanNumber(totalR, 3)}) = ${EngineeringFormatter.formatVoltage(vOut)}",
                    "I_div = ${EngineeringFormatter.formatVoltage(vIn)} / ${EngineeringFormatter.formatResistance(totalR)} = ${EngineeringFormatter.formatCurrent(current)}"
                ),
                primaryResultLabel = BilingualText("Output Voltage (V_out)", "ولتاژ خروجی (V_out)"),
                primaryResultValue = EngineeringFormatter.formatVoltage(vOut),
                secondaryResults = listOf(
                    BilingualText("Divider Ratio", "نسبت تقسیم") to EngineeringFormatter.formatSignificant(ratio, 4),
                    BilingualText("Quiescent Current", "جریان شاخه") to EngineeringFormatter.formatCurrent(current),
                    BilingualText("Power R₁ / R₂", "توان R₁ / R₂") to "${EngineeringFormatter.formatPower(pR1)} / ${EngineeringFormatter.formatPower(pR2)}"
                ),
                notes = listOf(
                    BilingualText(
                        "Assumes no load connected across R₂. Keep any load resistance ≥ 10× R₂ to avoid voltage sag.",
                        "با فرض نبود بار متصل به R₂ محاسبه شده است؛ برای جلوگیری از افت ولتاژ، مقاومت بار باید حداقل ۱۰ برابر R₂ باشد."
                    )
                )
            )
        )
    }

    /** Suggests typical SMD package wattage with a 2× thermal derating guideline. */
    private fun suggestSmdPowerPackage(watts: Double): BilingualText {
        val recommended = watts * 2.0
        val suggestion = when {
            recommended <= 0.05 -> "0201 (50 mW)"
            recommended <= 0.0625 -> "0402 (62.5 mW)"
            recommended <= 0.1 -> "0603 (100 mW)"
            recommended <= 0.125 -> "0805 (125 mW)"
            recommended <= 0.25 -> "1206 (250 mW)"
            recommended <= 0.5 -> "1210 / 2010 (0.5 W)"
            recommended <= 1.0 -> "2512 (1 W)"
            else -> "High-power / parallel array"
        }
        return BilingualText(
            "Derating guideline (2× margin → ${EngineeringFormatter.formatPower(recommended)}): typical package ≥ $suggestion. Always check manufacturer thermal specs.",
            "راهنمای ضریب اطمینان ۲ برابر (${EngineeringFormatter.formatPower(recommended)}): پکیج رایج پیشنهادی ≥ $suggestion. همیشه دیتاشیت حرارتی سازنده را بررسی کنید."
        )
    }
}
