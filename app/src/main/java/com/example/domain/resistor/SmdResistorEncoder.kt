package com.example.domain.resistor

import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.BilingualText
import com.example.domain.model.ESeries
import com.example.domain.model.EquivalentCode
import com.example.domain.model.ResistorCodeFormat
import com.example.domain.model.ResistorEncodeResult
import com.example.domain.tables.ESeriesTable
import com.example.domain.tables.Eia96Table
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

object SmdResistorEncoder {

    private const val EXACT_TOLERANCE = 1e-6

    fun encode(
        ohms: Double,
        selectedFormat: ResistorCodeFormat = ResistorCodeFormat.AUTO
    ): ResistorEncodeResult {
        if (!ohms.isFinite() || ohms < 0.0) {
            return ResistorEncodeResult(
                inputOhms = ohms,
                formattedInput = "—",
                candidates = emptyList(),
                warnings = listOf(
                    BilingualText(
                        "Enter a non-negative finite resistance value.",
                        "مقدار مقاومت باید عددی نامنفی و معتبر باشد."
                    )
                ),
                nearestE24Ohms = null,
                nearestE96Ohms = null
            )
        }

        val candidates = mutableListOf<EquivalentCode>()
        val warnings = mutableListOf<BilingualText>()

        if (ohms == 0.0) {
            candidates.add(
                EquivalentCode(
                    format = ResistorCodeFormat.ZERO_OHM,
                    code = "000",
                    isExact = true,
                    note = BilingualText("Standard 0 Ω jumper marking (also 0, 00, 0000, 0R0)", "مارکینگ استاندارد جامپر صفر اهم (یا 0، 00، 0000، 0R0)")
                )
            )
            candidates.add(
                EquivalentCode(
                    format = ResistorCodeFormat.R_NOTATION,
                    code = "0R0",
                    isExact = true
                )
            )
            return ResistorEncodeResult(
                inputOhms = 0.0,
                formattedInput = "0 Ω",
                candidates = candidates,
                warnings = emptyList(),
                nearestE24Ohms = null,
                nearestE96Ohms = null
            )
        }

        val threeDigit = encodeThreeDigit(ohms)
        val fourDigit = encodeFourDigit(ohms)
        val eia96 = encodeEia96(ohms)

        val includeAll = selectedFormat == ResistorCodeFormat.AUTO
        if (includeAll || selectedFormat == ResistorCodeFormat.THREE_DIGIT || selectedFormat == ResistorCodeFormat.R_NOTATION) {
            if (threeDigit != null) {
                candidates.add(threeDigit)
                if (!threeDigit.isExact) {
                    warnings.add(
                        BilingualText(
                            "Exact 3-digit representation unavailable; ${threeDigit.code} is the nearest approximation.",
                            "کد ۳ رقمی دقیق وجود ندارد؛ ${threeDigit.code} نزدیک‌ترین تقریب است."
                        )
                    )
                }
            } else if (!includeAll) {
                warnings.add(
                    BilingualText(
                        "Value is outside the standard 3-digit coding range.",
                        "مقدار خارج از بازه استاندارد کدگذاری ۳ رقمی است."
                    )
                )
            }
        }

        if (includeAll || selectedFormat == ResistorCodeFormat.FOUR_DIGIT) {
            if (fourDigit != null) {
                candidates.add(fourDigit)
                if (!fourDigit.isExact) {
                    warnings.add(
                        BilingualText(
                            "Exact 4-digit representation unavailable; ${fourDigit.code} is the nearest approximation.",
                            "کد ۴ رقمی دقیق وجود ندارد؛ ${fourDigit.code} نزدیک‌ترین تقریب است."
                        )
                    )
                }
            } else if (!includeAll) {
                warnings.add(
                    BilingualText(
                        "Value is outside the standard 4-digit coding range.",
                        "مقدار خارج از بازه استاندارد کدگذاری ۴ رقمی است."
                    )
                )
            }
        }

        if (includeAll || selectedFormat == ResistorCodeFormat.EIA_96) {
            if (eia96 != null) {
                candidates.add(eia96)
            } else {
                warnings.add(
                    BilingualText(
                        "Not an exact E96 (1%) standard value — no valid EIA-96 code exists.",
                        "این مقدار دقیقاً در سری استاندارد E96 (۱٪) نیست؛ بنابراین کد EIA-96 معتبری ندارد."
                    )
                )
            }
        }

        val nearestE24 = ESeriesTable.findNearest(ohms, ESeries.E24)?.nearestOhms
        val nearestE96 = ESeriesTable.findNearest(ohms, ESeries.E96)?.nearestOhms

        if (candidates.isEmpty()) {
            warnings.add(
                BilingualText(
                    "Try selecting Auto mode or adjusting the resistance value.",
                    "حالت خودکار را انتخاب کنید یا مقدار مقاومت را بررسی نمایید."
                )
            )
        }

        return ResistorEncodeResult(
            inputOhms = ohms,
            formattedInput = EngineeringFormatter.formatResistance(ohms),
            candidates = candidates,
            warnings = warnings,
            nearestE24Ohms = nearestE24,
            nearestE96Ohms = nearestE96
        )
    }

    /** Generates equivalent codes excluding [excludeFormat] for display inside decode results. */
    fun findEquivalents(ohms: Double, excludeFormat: ResistorCodeFormat): List<EquivalentCode> {
        if (ohms <= 0.0 || !ohms.isFinite()) return emptyList()
        val list = mutableListOf<EquivalentCode>()
        if (excludeFormat != ResistorCodeFormat.THREE_DIGIT && excludeFormat != ResistorCodeFormat.R_NOTATION) {
            encodeThreeDigit(ohms)?.let { list.add(it) }
        }
        if (excludeFormat != ResistorCodeFormat.FOUR_DIGIT) {
            encodeFourDigit(ohms)?.let { list.add(it) }
        }
        if (excludeFormat != ResistorCodeFormat.EIA_96) {
            encodeEia96(ohms)?.let { list.add(it) }
        }
        return list
    }

    fun encodeThreeDigit(ohms: Double): EquivalentCode? {
        if (ohms <= 0.0 || !ohms.isFinite()) return null
        if (ohms < 10.0) {
            // R-notation is standard below 10 Ω
            if (ohms < 0.01) return null
            val rCode = formatRNotation(ohms, maxDecimals = 2)
            val parsed = parseRNotationValue(rCode)
            val isExact = parsed != null && isClose(parsed, ohms)
            return EquivalentCode(
                format = ResistorCodeFormat.R_NOTATION,
                code = rCode,
                isExact = isExact,
                note = BilingualText("R-notation (standard for < 10 Ω)", "علامت‌گذاری با R (استاندارد زیر ۱۰ اهم)")
            )
        }
        val exp = floor(log10(ohms)).toInt() - 1
        if (exp !in 0..9) return null
        val mantissa = ohms / 10.0.pow(exp)
        var sig = mantissa.roundToInt()
        var adjExp = exp
        if (sig == 100) {
            sig = 10
            adjExp += 1
        }
        if (adjExp !in 0..9 || sig !in 10..99) return null
        val decoded = sig * 10.0.pow(adjExp)
        val exact = isClose(decoded, ohms)
        return EquivalentCode(
            format = ResistorCodeFormat.THREE_DIGIT,
            code = "$sig$adjExp",
            isExact = exact,
            note = if (exact) null else BilingualText(
                "≈ ${EngineeringFormatter.formatResistance(decoded)}",
                "≈ ${EngineeringFormatter.formatResistance(decoded)}"
            )
        )
    }

    fun encodeFourDigit(ohms: Double): EquivalentCode? {
        if (ohms <= 0.0 || !ohms.isFinite()) return null
        if (ohms < 100.0) {
            if (ohms < 0.001) return null
            val rCode = formatRNotation(ohms, maxDecimals = 3)
            val parsed = parseRNotationValue(rCode)
            val exact = parsed != null && isClose(parsed, ohms)
            return EquivalentCode(
                format = ResistorCodeFormat.R_NOTATION,
                code = rCode,
                isExact = exact,
                note = BilingualText("Decimal R-notation (< 100 Ω precision)", "علامت‌گذاری اعشاری با R (دقت بالا زیر ۱۰۰ اهم)")
            )
        }
        val exp = floor(log10(ohms)).toInt() - 2
        if (exp !in 0..9) return null
        val mantissa = ohms / 10.0.pow(exp)
        var sig = mantissa.roundToInt()
        var adjExp = exp
        if (sig == 1000) {
            sig = 100
            adjExp += 1
        }
        if (adjExp !in 0..9 || sig !in 100..999) return null
        val decoded = sig * 10.0.pow(adjExp)
        val exact = isClose(decoded, ohms)
        return EquivalentCode(
            format = ResistorCodeFormat.FOUR_DIGIT,
            code = "$sig$adjExp",
            isExact = exact,
            note = if (exact) null else BilingualText(
                "≈ ${EngineeringFormatter.formatResistance(decoded)}",
                "≈ ${EngineeringFormatter.formatResistance(decoded)}"
            )
        )
    }

    fun encodeEia96(ohms: Double): EquivalentCode? {
        if (ohms <= 0.0 || !ohms.isFinite()) return null
        for ((letter, mult) in Eia96Table.canonicalMultipliers) {
            val baseCandidate = ohms / mult
            if (baseCandidate in 99.9..976.1) {
                val rounded = baseCandidate.roundToInt()
                val code = Eia96Table.valueToCode[rounded]
                if (code != null && isClose(rounded * mult, ohms)) {
                    return EquivalentCode(
                        format = ResistorCodeFormat.EIA_96,
                        code = "$code$letter",
                        isExact = true,
                        note = BilingualText("EIA-96 (±1% E96 standard)", "استاندارد EIA-96 (تلرانس ±۱٪)")
                    )
                }
            }
        }
        return null
    }

    private fun formatRNotation(ohms: Double, maxDecimals: Int): String {
        val text = EngineeringFormatter.formatCleanNumber(ohms, maxDecimals)
        return if (text.contains('.')) {
            text.replace('.', 'R')
        } else {
            if (text.length >= 2) "${text}R0" else "${text}R"
        }
    }

    private fun parseRNotationValue(code: String): Double? {
        return code.replace('R', '.').toDoubleOrNull()
    }

    private fun isClose(a: Double, b: Double): Boolean {
        val denom = maxOf(abs(a), abs(b), 1.0)
        return abs(a - b) / denom <= EXACT_TOLERANCE
    }
}
