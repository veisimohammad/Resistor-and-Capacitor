package com.example.domain.calculator

import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.BilingualText
import com.example.domain.model.CalculationProof
import com.example.domain.model.CalculationState
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.ESeries
import com.example.domain.tables.ESeriesTable
import kotlin.math.PI

object CapacitorCalculators {

    fun parallelCapacitance(values: List<Double>, unit: CapacitanceUnit): CalculationState {
        if (values.isEmpty()) return CalculationState.Idle
        if (values.any { !it.isFinite() || it <= 0.0 }) {
            return CalculationState.Error(
                BilingualText("All capacitor values must be positive.", "تمام مقادیر خازن باید مثبت باشند.")
            )
        }
        val pfList = values.map { unit.toPicofarads(it) }
        val totalPf = pfList.sum()
        val expr = values.joinToString(" + ") { "${EngineeringFormatter.formatCleanNumber(it, 4)} ${unit.symbol}" }

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Parallel Equivalent Capacitance", "ظرفیت معادل موازی"),
                formula = "C_eq = C₁ + C₂ + ... + Cₙ",
                inputs = values.mapIndexed { idx, v ->
                    BilingualText("C${idx + 1}", "C${idx + 1}") to "${EngineeringFormatter.formatCleanNumber(v, 4)} ${unit.symbol}"
                },
                substitutionSteps = listOf(
                    "C_eq = $expr",
                    "C_eq = ${EngineeringFormatter.formatCapacitanceFromPf(totalPf)}"
                ),
                primaryResultLabel = BilingualText("Equivalent Capacitance", "ظرفیت معادل"),
                primaryResultValue = EngineeringFormatter.formatCapacitanceFromPf(totalPf),
                secondaryResults = listOf(
                    BilingualText("In pF", "بر حسب pF") to "${EngineeringFormatter.formatSignificant(totalPf, 6)} pF",
                    BilingualText("In nF", "بر حسب nF") to "${EngineeringFormatter.formatSignificant(totalPf / 1e3, 6)} nF",
                    BilingualText("In µF", "بر حسب µF") to "${EngineeringFormatter.formatSignificant(totalPf / 1e6, 6)} µF"
                ),
                notes = listOf(
                    BilingualText(
                        "Parallel voltage rating equals the LOWEST rated voltage among the connected capacitors.",
                        "ولتاژ مجاز ترکیب موازی برابر با کمترین ولتاژ نامی در میان خازن‌ها است."
                    )
                )
            )
        )
    }

    fun seriesCapacitance(values: List<Double>, unit: CapacitanceUnit): CalculationState {
        if (values.isEmpty()) return CalculationState.Idle
        if (values.any { !it.isFinite() || it <= 0.0 }) {
            return CalculationState.Error(
                BilingualText("All capacitor values must be positive.", "تمام مقادیر خازن باید مثبت باشند.")
            )
        }
        val pfList = values.map { unit.toPicofarads(it) }
        val invSum = pfList.sumOf { 1.0 / it }
        val totalPf = 1.0 / invSum
        val terms = pfList.joinToString(" + ") { "1/${EngineeringFormatter.formatCapacitanceFromPf(it)}" }

        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Series Equivalent Capacitance", "ظرفیت معادل سری"),
                formula = "1 / C_eq = 1/C₁ + 1/C₂ + ... + 1/Cₙ",
                inputs = values.mapIndexed { idx, v ->
                    BilingualText("C${idx + 1}", "C${idx + 1}") to "${EngineeringFormatter.formatCleanNumber(v, 4)} ${unit.symbol}"
                },
                substitutionSteps = listOf(
                    "1 / C_eq = $terms",
                    "C_eq = ${EngineeringFormatter.formatCapacitanceFromPf(totalPf)}"
                ),
                primaryResultLabel = BilingualText("Equivalent Capacitance", "ظرفیت معادل"),
                primaryResultValue = EngineeringFormatter.formatCapacitanceFromPf(totalPf),
                secondaryResults = listOf(
                    BilingualText("In pF", "بر حسب pF") to "${EngineeringFormatter.formatSignificant(totalPf, 6)} pF",
                    BilingualText("In nF", "بر حسب nF") to "${EngineeringFormatter.formatSignificant(totalPf / 1e3, 6)} nF",
                    BilingualText("In µF", "بر حسب µF") to "${EngineeringFormatter.formatSignificant(totalPf / 1e6, 6)} µF"
                ),
                notes = listOf(
                    BilingualText(
                        "Series capacitance is always smaller than the smallest individual capacitor.",
                        "ظرفیت معادل سری همیشه از کوچک‌ترین خازن مدار کمتر است."
                    )
                )
            )
        )
    }

    fun rcTimeConstant(rOhms: Double, cFarads: Double): CalculationState {
        if (!rOhms.isFinite() || !cFarads.isFinite() || rOhms <= 0.0 || cFarads <= 0.0) {
            return CalculationState.Error(
                BilingualText("R and C must both be greater than zero.", "مقادیر R و C باید بزرگ‌تر از صفر باشند.")
            )
        }
        val tau = rOhms * cFarads
        val fc = 1.0 / (2.0 * PI * tau)
        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("RC Time Constant", "ثابت زمانی RC"),
                formula = "τ = R × C",
                inputs = listOf(
                    BilingualText("Resistance (R)", "مقاومت (R)") to EngineeringFormatter.formatResistance(rOhms),
                    BilingualText("Capacitance (C)", "ظرفیت (C)") to EngineeringFormatter.formatCapacitanceFromPf(cFarads * 1e12)
                ),
                substitutionSteps = listOf(
                    "τ = ${EngineeringFormatter.formatScientific(rOhms, "Ω")} × ${EngineeringFormatter.formatScientific(cFarads, "F")}",
                    "τ = ${EngineeringFormatter.formatTime(tau)}",
                    "5τ ≈ ${EngineeringFormatter.formatTime(5.0 * tau)} (99.3% charge/discharge)"
                ),
                primaryResultLabel = BilingualText("Time Constant (τ)", "ثابت زمانی (τ)"),
                primaryResultValue = EngineeringFormatter.formatTime(tau),
                secondaryResults = listOf(
                    BilingualText("5τ (99.3%)", "5τ (۹۹.۳٪)") to EngineeringFormatter.formatTime(5.0 * tau),
                    BilingualText("1τ (63.2%)", "1τ (۶۳.۲٪)") to EngineeringFormatter.formatTime(tau),
                    BilingualText("Equivalent f_c", "فرکانس قطع معادل") to EngineeringFormatter.formatFrequency(fc)
                )
            )
        )
    }

    fun rcCutoffFrequency(rOhms: Double, cFarads: Double): CalculationState {
        if (!rOhms.isFinite() || !cFarads.isFinite() || rOhms <= 0.0 || cFarads <= 0.0) {
            return CalculationState.Error(
                BilingualText("R and C must both be greater than zero.", "مقادیر R و C باید بزرگ‌تر از صفر باشند.")
            )
        }
        val fc = 1.0 / (2.0 * PI * rOhms * cFarads)
        val tau = rOhms * cFarads
        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("RC Filter Cutoff Frequency (−3 dB)", "فرکانس قطع فیلتر RC (۳− دسی‌بل)"),
                formula = "f_c = 1 / (2π × R × C)",
                inputs = listOf(
                    BilingualText("Resistance (R)", "مقاومت (R)") to EngineeringFormatter.formatResistance(rOhms),
                    BilingualText("Capacitance (C)", "ظرفیت (C)") to EngineeringFormatter.formatCapacitanceFromPf(cFarads * 1e12)
                ),
                substitutionSteps = listOf(
                    "2π × R × C = ${EngineeringFormatter.formatSignificant(2.0 * PI * tau, 5)} s",
                    "f_c = 1 / (${EngineeringFormatter.formatScientific(2.0 * PI * tau, "s")})",
                    "f_c = ${EngineeringFormatter.formatFrequency(fc)}"
                ),
                primaryResultLabel = BilingualText("Cutoff Frequency (f_c)", "فرکانس قطع (f_c)"),
                primaryResultValue = EngineeringFormatter.formatFrequency(fc),
                secondaryResults = listOf(
                    BilingualText("Time Constant (τ)", "ثابت زمانی (τ)") to EngineeringFormatter.formatTime(tau),
                    BilingualText("Angular Freq (ω_c)", "فرکانس زاویه‌ای") to "${EngineeringFormatter.formatSignificant(1.0 / tau, 4)} rad/s"
                )
            )
        )
    }

    fun capacitiveReactance(frequencyHz: Double, cFarads: Double): CalculationState {
        if (!frequencyHz.isFinite() || !cFarads.isFinite() || frequencyHz <= 0.0 || cFarads <= 0.0) {
            return CalculationState.Error(
                BilingualText("Frequency and capacitance must be greater than zero.", "فرکانس و ظرفیت باید بزرگ‌تر از صفر باشند.")
            )
        }
        val xc = 1.0 / (2.0 * PI * frequencyHz * cFarads)
        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Capacitive Reactance", "راکتانس خازنی"),
                formula = "X_C = 1 / (2π × f × C)",
                inputs = listOf(
                    BilingualText("Frequency (f)", "فرکانس (f)") to EngineeringFormatter.formatFrequency(frequencyHz),
                    BilingualText("Capacitance (C)", "ظرفیت (C)") to EngineeringFormatter.formatCapacitanceFromPf(cFarads * 1e12)
                ),
                substitutionSteps = listOf(
                    "2π × f × C = ${EngineeringFormatter.formatScientific(2.0 * PI * frequencyHz * cFarads, "S")}",
                    "X_C = 1 / (${EngineeringFormatter.formatScientific(2.0 * PI * frequencyHz * cFarads, "S")})",
                    "X_C = ${EngineeringFormatter.formatResistance(xc)}"
                ),
                primaryResultLabel = BilingualText("Reactance (X_C)", "راکتانس (X_C)"),
                primaryResultValue = EngineeringFormatter.formatResistance(xc),
                secondaryResults = listOf(
                    BilingualText("Full Value", "مقدار کامل") to EngineeringFormatter.formatFullOhms(xc),
                    BilingualText("Phase Shift", "اختلاف فاز") to "−90° (I leads V)"
                )
            )
        )
    }

    fun storedEnergy(cFarads: Double, voltageV: Double): CalculationState {
        if (!cFarads.isFinite() || !voltageV.isFinite() || cFarads <= 0.0 || voltageV < 0.0) {
            return CalculationState.Error(
                BilingualText("Capacitance must be positive and voltage non-negative.", "ظرفیت باید مثبت و ولتاژ نامنفی باشد.")
            )
        }
        val energyJ = 0.5 * cFarads * voltageV * voltageV
        val chargeC = cFarads * voltageV
        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Capacitor Stored Energy & Charge", "انرژی و بار ذخیره‌شده در خازن"),
                formula = "E = ½ × C × V²  |  Q = C × V",
                inputs = listOf(
                    BilingualText("Capacitance (C)", "ظرفیت (C)") to EngineeringFormatter.formatCapacitanceFromPf(cFarads * 1e12),
                    BilingualText("Voltage (V)", "ولتاژ (V)") to EngineeringFormatter.formatVoltage(voltageV)
                ),
                substitutionSteps = listOf(
                    "E = 0.5 × ${EngineeringFormatter.formatScientific(cFarads, "F")} × (${EngineeringFormatter.formatCleanNumber(voltageV, 4)} V)²",
                    "E = ${EngineeringFormatter.formatEnergy(energyJ)}",
                    "Q = ${EngineeringFormatter.formatScientific(cFarads, "F")} × ${EngineeringFormatter.formatCleanNumber(voltageV, 4)} V = ${EngineeringFormatter.formatCharge(chargeC)}"
                ),
                primaryResultLabel = BilingualText("Stored Energy (E)", "انرژی ذخیره‌شده (E)"),
                primaryResultValue = EngineeringFormatter.formatEnergy(energyJ),
                secondaryResults = listOf(
                    BilingualText("Stored Charge (Q)", "بار ذخیره‌شده (Q)") to EngineeringFormatter.formatCharge(chargeC)
                )
            )
        )
    }

    fun unitConverter(value: Double, unit: CapacitanceUnit): CalculationState {
        if (!value.isFinite() || value < 0.0) {
            return CalculationState.Error(
                BilingualText("Enter a non-negative capacitance value.", "مقدار ظرفیت باید نامنفی باشد.")
            )
        }
        val pf = unit.toPicofarads(value)
        return CalculationState.Ready(
            CalculationProof(
                title = BilingualText("Capacitance Unit Conversion", "تبدیل واحد ظرفیت خازن"),
                formula = "1 µF = 1 000 nF = 1 000 000 pF",
                inputs = listOf(
                    BilingualText("Input", "ورودی") to "${EngineeringFormatter.formatCleanNumber(value, 6)} ${unit.symbol}"
                ),
                substitutionSteps = listOf(
                    "pF = ${EngineeringFormatter.formatSignificant(pf, 7)} pF",
                    "nF = ${EngineeringFormatter.formatSignificant(pf / 1e3, 7)} nF",
                    "µF = ${EngineeringFormatter.formatSignificant(pf / 1e6, 7)} µF"
                ),
                primaryResultLabel = BilingualText("Auto-Scaled", "نمایش مهندسی"),
                primaryResultValue = EngineeringFormatter.formatCapacitanceFromPf(pf),
                secondaryResults = listOf(
                    BilingualText("pF", "pF") to "${EngineeringFormatter.formatSignificant(pf, 7)} pF",
                    BilingualText("nF", "nF") to "${EngineeringFormatter.formatSignificant(pf / 1e3, 7)} nF",
                    BilingualText("µF", "µF") to "${EngineeringFormatter.formatSignificant(pf / 1e6, 7)} µF",
                    BilingualText("F", "F") to EngineeringFormatter.formatScientific(pf * 1e-12, "F")
                )
            )
        )
    }

    /**
     * Design helper: given target cutoff frequency f_c and a chosen C (solve for R)
     * OR a chosen R (solve for C).
     */
    fun rcDesign(
        targetFcHz: Double,
        knownR: Double?,
        knownCFarads: Double?
    ): CalculationState {
        if (!targetFcHz.isFinite() || targetFcHz <= 0.0) {
            return CalculationState.Error(
                BilingualText("Target cutoff frequency must be greater than zero.", "فرکانس قطع هدف باید بزرگ‌تر از صفر باشد.")
            )
        }
        return when {
            knownCFarads != null && knownCFarads > 0.0 -> {
                val r = 1.0 / (2.0 * PI * targetFcHz * knownCFarads)
                val nearestE24 = ESeriesTable.findNearest(r, ESeries.E24)
                val nearestE96 = ESeriesTable.findNearest(r, ESeries.E96)
                val actualFcE24 = nearestE24?.let { 1.0 / (2.0 * PI * it.nearestOhms * knownCFarads) }
                CalculationState.Ready(
                    CalculationProof(
                        title = BilingualText("RC Filter Design — Solve for R", "طراحی فیلتر RC — محاسبه R"),
                        formula = "R = 1 / (2π × f_c × C)",
                        inputs = listOf(
                            BilingualText("Target f_c", "f_c هدف") to EngineeringFormatter.formatFrequency(targetFcHz),
                            BilingualText("Chosen C", "C انتخابی") to EngineeringFormatter.formatCapacitanceFromPf(knownCFarads * 1e12)
                        ),
                        substitutionSteps = listOf(
                            "R = 1 / (2π × ${EngineeringFormatter.formatFrequency(targetFcHz)} × ${EngineeringFormatter.formatCapacitanceFromPf(knownCFarads * 1e12)})",
                            "R = ${EngineeringFormatter.formatResistance(r)}"
                        ),
                        primaryResultLabel = BilingualText("Required Resistor (R)", "مقاومت موردنیاز (R)"),
                        primaryResultValue = EngineeringFormatter.formatResistance(r),
                        secondaryResults = listOfNotNull(
                            nearestE24?.let {
                                BilingualText("Nearest E24", "نزدیک‌ترین E24") to EngineeringFormatter.formatResistance(it.nearestOhms)
                            },
                            actualFcE24?.let {
                                BilingualText("f_c with E24", "f_c با E24") to EngineeringFormatter.formatFrequency(it)
                            },
                            nearestE96?.let {
                                BilingualText("Nearest E96", "نزدیک‌ترین E96") to EngineeringFormatter.formatResistance(it.nearestOhms)
                            }
                        )
                    )
                )
            }
            knownR != null && knownR > 0.0 -> {
                val cFarads = 1.0 / (2.0 * PI * targetFcHz * knownR)
                val cPf = cFarads * 1e12
                CalculationState.Ready(
                    CalculationProof(
                        title = BilingualText("RC Filter Design — Solve for C", "طراحی فیلتر RC — محاسبه C"),
                        formula = "C = 1 / (2π × f_c × R)",
                        inputs = listOf(
                            BilingualText("Target f_c", "f_c هدف") to EngineeringFormatter.formatFrequency(targetFcHz),
                            BilingualText("Chosen R", "R انتخابی") to EngineeringFormatter.formatResistance(knownR)
                        ),
                        substitutionSteps = listOf(
                            "C = 1 / (2π × ${EngineeringFormatter.formatFrequency(targetFcHz)} × ${EngineeringFormatter.formatResistance(knownR)})",
                            "C = ${EngineeringFormatter.formatCapacitanceFromPf(cPf)}"
                        ),
                        primaryResultLabel = BilingualText("Required Capacitor (C)", "خازن موردنیاز (C)"),
                        primaryResultValue = EngineeringFormatter.formatCapacitanceFromPf(cPf),
                        secondaryResults = listOf(
                            BilingualText("In nF", "بر حسب nF") to "${EngineeringFormatter.formatSignificant(cPf / 1e3, 5)} nF",
                            BilingualText("In µF", "بر حسب µF") to "${EngineeringFormatter.formatSignificant(cPf / 1e6, 5)} µF"
                        )
                    )
                )
            }
            else -> CalculationState.Error(
                BilingualText("Provide either a known R or a known C value.", "یکی از مقادیر R یا C را وارد کنید.")
            )
        }
    }
}
