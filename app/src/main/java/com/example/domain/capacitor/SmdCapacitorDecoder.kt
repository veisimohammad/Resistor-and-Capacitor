package com.example.domain.capacitor

import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.BilingualText
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.CapacitorCodeConvention
import com.example.domain.model.CapacitorDecodeResult
import com.example.domain.model.CapacitorDecodeSuccess
import com.example.domain.model.DecodeConfidence
import kotlin.math.pow

/**
 * Dedicated SMD capacitor decoder — strictly separated from resistor logic.
 * Enforces a non-guessing policy: voltage rating, tolerance, and dielectric type
 * are never fabricated from numerical markings alone.
 */
object SmdCapacitorDecoder {

    private val threeDigitRegex = Regex("^[0-9]{3}$")
    private val rNotationRegex = Regex("^[0-9]*R[0-9]*$")
    private val explicitUnitRegex = Regex("^([0-9]+(?:\\.[0-9]+)?)(PF|NF|UF|µF|MF|F|P|N|U|µ)$")
    private val engineeringUnitNotationRegex = Regex("^([0-9]+)([UN])([0-9]+)$")

    private val unknownVoltage = BilingualText(
        "Unknown — not encoded in capacitance markings (verify datasheet / packaging)",
        "نامشخص — ولتاژ مجاز در کد ظرفیت درج نمی‌شود (دیتاشیت یا بسته‌بندی را بررسی کنید)"
    )
    private val unknownTolerance = BilingualText(
        "Unknown — requires manufacturer part number or LCR measurement",
        "نامشخص — نیازمند پارت‌نامبر سازنده یا اندازه‌گیری با LCRمتر است"
    )
    private val unknownDielectric = BilingualText(
        "Unknown — cannot be determined from 3-digit or R markings",
        "نامشخص — از روی کد ۳ رقمی یا R قابل تشخیص نیست"
    )
    private val ceramicCaution = BilingualText(
        "Ceramic MLCC / Film / Electrolytic (confirm physical package and datasheet)",
        "سرامیکی MLCC / فیلم / الکترولیت (نوع بدنه و دیتاشیت را تأیید کنید)"
    )

    fun decodeMarking(
        rawInput: String,
        convention: CapacitorCodeConvention
    ): CapacitorDecodeResult {
        val cleaned = EngineeringFormatter.normalizeDigits(rawInput)
            .trim()
            .replace(" ", "")
            .uppercase()

        if (cleaned.isEmpty()) return CapacitorDecodeResult.Empty

        return when (convention) {
            CapacitorCodeConvention.STANDARD_3_DIGIT_PF -> decodeThreeDigitPf(cleaned)
            CapacitorCodeConvention.DECIMAL_R_PF -> decodeDecimalRPf(cleaned)
            CapacitorCodeConvention.EXPLICIT_UNIT -> decodeExplicitUnit(cleaned)
            CapacitorCodeConvention.MANUAL_UNMARKED -> CapacitorDecodeResult.Error(
                inputMarking = cleaned,
                title = BilingualText("Manual Entry Mode Selected", "حالت ورود دستی فعال است"),
                message = BilingualText(
                    "Use the capacitance value field and unit selector for unmarked SMD ceramic capacitors.",
                    "برای خازن‌های سرامیکی بدون مارکینگ از بخش ورود دستی مقدار و انتخاب واحد استفاده کنید."
                )
            )
        }
    }

    fun fromManualEntry(
        rawValue: String,
        unit: CapacitanceUnit
    ): CapacitorDecodeResult {
        val parsed = EngineeringFormatter.parseDoubleInput(rawValue)
            ?: return if (rawValue.isBlank()) {
                CapacitorDecodeResult.Empty
            } else {
                CapacitorDecodeResult.Error(
                    inputMarking = rawValue,
                    title = BilingualText("Invalid Capacitance Value", "مقدار ظرفیت نامعتبر"),
                    message = BilingualText(
                        "Enter a valid positive number (e.g., 100, 4.7, 22).",
                        "یک عدد مثبت معتبر وارد کنید (مثلاً 100، 4.7 یا 22)."
                    )
                )
            }

        if (!parsed.isFinite() || parsed <= 0.0) {
            return CapacitorDecodeResult.Error(
                inputMarking = rawValue,
                title = BilingualText("Value Must Be Greater Than Zero", "مقدار باید بزرگ‌تر از صفر باشد"),
                message = BilingualText(
                    "Capacitance must be a positive non-zero value.",
                    "ظرفیت خازن باید عددی مثبت و بزرگ‌تر از صفر باشد."
                )
            )
        }

        val pf = unit.toPicofarads(parsed)
        return CapacitorDecodeResult.Success(
            buildSuccess(
                marking = "${EngineeringFormatter.formatCleanNumber(parsed, 6)} ${unit.symbol}",
                pf = pf,
                convention = CapacitorCodeConvention.MANUAL_UNMARKED,
                conventionTitle = BilingualText("Manual Entry (Unmarked Capacitor)", "ورود دستی (خازن بدون مارکینگ)"),
                method = BilingualText("Direct unit conversion from ${unit.symbol} to pF, nF, µF, F", "تبدیل مستقیم واحد از ${unit.symbol} به pF، nF، µF و F"),
                confidence = DecodeConfidence.HIGH_STANDARD,
                steps = listOf(
                    BilingualText("Entered value: ${EngineeringFormatter.formatCleanNumber(parsed, 6)} ${unit.symbol}", "مقدار واردشده: ${EngineeringFormatter.formatCleanNumber(parsed, 6)} ${unit.symbol}"),
                    BilingualText("Converted to picofarads: ${EngineeringFormatter.formatSignificant(pf, 6)} pF", "تبدیل به پیکوفاراد: ${EngineeringFormatter.formatSignificant(pf, 6)} pF"),
                    BilingualText("1 nF = 1 000 pF  |  1 µF = 1 000 nF = 1 000 000 pF", "1 nF = 1 000 pF  |  1 µF = 1 000 nF = 1 000 000 pF")
                ),
                warnings = listOf(
                    BilingualText(
                        "Most miniature SMD ceramic capacitors (0201, 0402, 0603, 0805) are completely unmarked — confirm capacitance with an LCR meter, reel label, or PCB BOM.",
                        "اغلب خازن‌های سرامیکی SMD کوچک (0201، 0402، 0603، 0805) هیچ مارکینگی ندارند — ظرفیت را با LCRمتر، لیبل ریل یا BOM برد تأیید کنید."
                    ),
                    BilingualText(
                        "Voltage rating, dielectric (C0G/X7R/X5R), and tolerance cannot be assumed without reliable documentation.",
                        "ولتاژ مجاز، دی‌الکتریک و تلرانس بدون مستندات معتبر نباید حدس زده شوند."
                    )
                )
            )
        )
    }

    private fun decodeThreeDigitPf(code: String): CapacitorDecodeResult {
        if (!threeDigitRegex.matches(code)) {
            val hint = if (code.contains('R')) {
                BilingualText(
                    "Code contains 'R' — switch convention to 'Decimal R-Notation (pF)' if supported by the manufacturer datasheet.",
                    "این کد شامل حرف R است — در صورت پشتیبانی دیتاشیت سازنده، روش کدگذاری را به «اعشاری با R» تغییر دهید."
                )
            } else {
                BilingualText("Examples: 104 (100 nF), 103 (10 nF), 105 (1 µF), 472 (4.7 nF), 100 (10 pF).", "نمونه‌ها: 104 (100 nF)، 103 (10 nF)، 105 (1 µF)، 472 (4.7 nF)، 100 (10 pF).")
            }
            return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid 3-Digit Capacitance Code", "کد ظرفیت ۳ رقمی نامعتبر"),
                message = BilingualText(
                    "Standard 3-digit capacitance codes consist of exactly 3 numeric digits with a base unit of picofarads (pF).",
                    "کد ظرفیت ۳ رقمی استاندارد دقیقاً شامل ۳ رقم عددی با واحد پایه پیکوفاراد (pF) است."
                ),
                hints = listOf(hint)
            )
        }

        val sig = code.substring(0, 2).toInt()
        val exp = code[2].digitToInt()

        if (sig == 0) {
            return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid Leading Zeros", "صفرهای ابتدایی نامعتبر"),
                message = BilingualText(
                    "'$code' decodes to 0 pF, which is not a valid capacitance marking.",
                    "کد '$code' معادل ۰ پیکوفاراد است که یک مارکینگ خازن معتبر محسوب نمی‌شود."
                )
            )
        }

        val warnings = mutableListOf(
            BilingualText(
                "3-digit codes specify nominal capacitance in pF ONLY — they do NOT indicate rated voltage, tolerance, or dielectric type.",
                "کد ۳ رقمی فقط ظرفیت نامی را بر حسب pF نشان می‌دهد و بیانگر ولتاژ مجاز، تلرانس یا نوع دی‌الکتریک نیست."
            ),
            BilingualText(
                "Do not apply this rule blindly to proprietary manufacturer markings (e.g., tantalum polarity/voltage letters or 2-character EIA-198 MLCC codes).",
                "این قانون را برای کدهای اختصاصی سازندگان (مثل خازن‌های تانتالیوم یا کدهای ۲ کاراکتری EIA-198) اعمال نکنید."
            )
        )

        var confidence = DecodeConfidence.HIGH_STANDARD
        if (exp == 8 || exp == 9) {
            confidence = DecodeConfidence.AMBIGUOUS
            warnings.add(
                BilingualText(
                    "Exponent '$exp' is uncommon in standard 3-digit pF markings (in some conventions 8 = ×0.01 and 9 = ×0.1). Confirm with the manufacturer datasheet!",
                    "توان '$exp' در کدگذاری ۳ رقمی رایج نیست (در برخی استانداردها 8=×0.01 و 9=×0.1 است). حتماً با دیتاشیت سازنده تطبیق دهید!"
                )
            )
        }

        val mult = when (exp) {
            8 -> 0.01
            9 -> 0.1
            else -> 10.0.pow(exp)
        }
        val pf = sig * mult
        val multStr = EngineeringFormatter.formatCleanNumber(mult, 4)

        return CapacitorDecodeResult.Success(
            buildSuccess(
                marking = code,
                pf = pf,
                convention = CapacitorCodeConvention.STANDARD_3_DIGIT_PF,
                conventionTitle = BilingualText("Standard 3-Digit Code (pF Base)", "کد استاندارد ۳ رقمی (پایه pF)"),
                method = BilingualText("AB × exponent multiplier pF (EIA / IEC 60062)", "AB × ضریب توان پیکوفاراد (استاندارد EIA / IEC 60062)"),
                confidence = confidence,
                steps = listOf(
                    BilingualText("First 2 digits (significant figures): $sig", "دو رقم اول (ارقام بامعنا): $sig"),
                    BilingualText("Third digit (exponent): $exp → multiplier ×$multStr", "رقم سوم (توان): $exp ← ضریب ×$multStr"),
                    BilingualText("Base calculation (pF): $sig × $multStr = ${EngineeringFormatter.formatSignificant(pf, 6)} pF", "محاسبه پایه (pF): $sig × $multStr = ${EngineeringFormatter.formatSignificant(pf, 6)} pF"),
                    BilingualText("Unit conversion: ${EngineeringFormatter.formatSignificant(pf / 1e3, 6)} nF  =  ${EngineeringFormatter.formatSignificant(pf / 1e6, 6)} µF", "تبدیل واحد: ${EngineeringFormatter.formatSignificant(pf / 1e3, 6)} nF  =  ${EngineeringFormatter.formatSignificant(pf / 1e6, 6)} µF")
                ),
                warnings = warnings
            )
        )
    }

    private fun decodeDecimalRPf(code: String): CapacitorDecodeResult {
        if (!rNotationRegex.matches(code) || code == "R" || code.count { it == 'R' } != 1) {
            return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid R-Notation Capacitance", "فرمت اعشاری R نامعتبر"),
                message = BilingualText(
                    "Use a single 'R' as the decimal point for picofarad values (e.g., 4R7 = 4.7 pF, 0R5 = 0.5 pF).",
                    "برای مقادیر پیکوفاراد از یک حرف R به عنوان ممیز استفاده کنید (مثلاً 4R7 = 4.7 pF)."
                )
            )
        }
        val numericStr = code.replace('R', '.')
            .let { if (it.startsWith('.')) "0$it" else it }
            .let { if (it.endsWith('.')) "${it}0" else it }

        val pf = numericStr.toDoubleOrNull()
        if (pf == null || pf <= 0.0) {
            return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid Decimal Value", "مقدار اعشاری نامعتبر"),
                message = BilingualText("'$code' must represent a positive capacitance.", "کد '$code' باید نشان‌دهنده یک ظرفیت مثبت باشد.")
            )
        }

        return CapacitorDecodeResult.Success(
            buildSuccess(
                marking = code,
                pf = pf,
                convention = CapacitorCodeConvention.DECIMAL_R_PF,
                conventionTitle = BilingualText("Decimal R-Notation (pF Base)", "مارکینگ اعشاری با R (پایه pF)"),
                method = BilingualText("Replace 'R' with decimal point (pF) — convention-dependent", "جایگزینی R با ممیز (بر حسب pF) — وابسته به استاندارد سازنده"),
                confidence = DecodeConfidence.MEDIUM_ALTERNATE,
                steps = listOf(
                    BilingualText("Replace 'R' with decimal point: '$code' → $numericStr", "جایگزینی R با ممیز: '$code' ← $numericStr"),
                    BilingualText("Assuming pF base unit: ${EngineeringFormatter.formatSignificant(pf, 6)} pF", "با فرض واحد پایه pF: ${EngineeringFormatter.formatSignificant(pf, 6)} pF")
                ),
                warnings = listOf(
                    BilingualText(
                        "Only interpret 'R' as decimal pF when the manufacturer datasheet confirms this convention (some manufacturers use µF for tantalum or electrolytic caps).",
                        "تنها زمانی R را به عنوان ممیز پیکوفاراد تفسیر کنید که دیتاشیت سازنده این روش را تأیید کند (در برخی تانتالیوم‌ها یا الکترولیت‌ها پایه µF است)."
                    ),
                    BilingualText(
                        "Never treat '4R7' on a resistor and a capacitor as the same physical quantity — unit depends on component type.",
                        "کد مشابه مثل 4R7 روی مقاومت (اهم) و خازن (پیکوفاراد) معنای متفاوتی دارد."
                    )
                )
            )
        )
    }

    private fun decodeExplicitUnit(code: String): CapacitorDecodeResult {
        val normalized = code.replace('µ', 'U')
        val engineeringNotation = engineeringUnitNotationRegex.matchEntire(normalized)
            ?.let { "${it.groupValues[1]}.${it.groupValues[3]}${it.groupValues[2]}" }
        val match = explicitUnitRegex.matchEntire(engineeringNotation ?: normalized)
            ?: return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid Unit Marking", "مارکینگ واحد نامعتبر"),
                message = BilingualText(
                    "Enter a number followed by pF, nF, µF, p, n, or u (e.g., 100n, 4.7uF, 22pF).",
                    "یک عدد همراه با واحد pF، nF، µF، p، n یا u وارد کنید (مثلاً 100n یا 4.7uF)."
                )
            )
        val num = match.groupValues[1].toDoubleOrNull()
        val unitToken = match.groupValues[2]
        val unit = when (unitToken) {
            "P", "PF" -> CapacitanceUnit.PF
            "N", "NF" -> CapacitanceUnit.NF
            "U", "UF", "µ", "µF" -> CapacitanceUnit.UF
            "MF" -> CapacitanceUnit.MF
            "F" -> CapacitanceUnit.F
            else -> CapacitanceUnit.PF
        }
        if (num == null || num <= 0.0) {
            return CapacitorDecodeResult.Error(
                inputMarking = code,
                title = BilingualText("Invalid Numeric Value", "عدد نامعتبر"),
                message = BilingualText("Capacitance must be positive.", "مقدار ظرفیت باید مثبت باشد.")
            )
        }
        val pf = unit.toPicofarads(num)
        return CapacitorDecodeResult.Success(
            buildSuccess(
                marking = code,
                pf = pf,
                convention = CapacitorCodeConvention.EXPLICIT_UNIT,
                conventionTitle = BilingualText("Explicit Unit Marking", "مارکینگ با واحد صریح"),
                method = BilingualText("Read value directly in ${unit.symbol}", "خواندن مستقیم مقدار بر حسب ${unit.symbol}"),
                confidence = DecodeConfidence.HIGH_STANDARD,
                steps = listOf(
                    BilingualText("Detected numeric value: ${EngineeringFormatter.formatCleanNumber(num, 6)}", "مقدار عددی شناسایی‌شده: ${EngineeringFormatter.formatCleanNumber(num, 6)}"),
                    BilingualText("Detected unit suffix '$unitToken' → ${unit.symbol}", "پسوند واحد '$unitToken' ← ${unit.symbol}"),
                    BilingualText("Base value: ${EngineeringFormatter.formatSignificant(pf, 6)} pF", "مقدار پایه: ${EngineeringFormatter.formatSignificant(pf, 6)} pF")
                ),
                warnings = listOf(
                    BilingualText(
                        "Voltage, tolerance, and dielectric remain unverified unless printed separately on the package or confirmed via datasheet.",
                        "ولتاژ، تلرانس و دی‌الکتریک بدون چاپ جداگانه روی بدنه یا دیتاشیت تأییدنشده باقی می‌مانند."
                    )
                )
            )
        )
    }

    private fun buildSuccess(
        marking: String,
        pf: Double,
        convention: CapacitorCodeConvention,
        conventionTitle: BilingualText,
        method: BilingualText,
        confidence: DecodeConfidence,
        steps: List<BilingualText>,
        warnings: List<BilingualText>
    ): CapacitorDecodeSuccess {
        val (pVal, pUnit) = EngineeringFormatter.splitCapacitanceFromPf(pf)
        val nf = pf / 1e3
        val uf = pf / 1e6
        val farads = pf * 1e-12
        return CapacitorDecodeSuccess(
            inputMarking = marking,
            capacitancePf = pf,
            primaryValue = pVal,
            primaryUnit = pUnit,
            formattedPf = "${EngineeringFormatter.formatSignificant(pf, 6)} pF",
            formattedNf = "${EngineeringFormatter.formatSignificant(nf, 6)} nF",
            formattedUf = "${EngineeringFormatter.formatSignificant(uf, 6)} µF",
            formattedF = EngineeringFormatter.formatScientific(farads, "F"),
            convention = convention,
            conventionTitle = conventionTitle,
            decodingMethod = method,
            confidence = confidence,
            explanationSteps = steps,
            warnings = warnings,
            toleranceSpec = unknownTolerance,
            voltageSpec = unknownVoltage,
            dielectricSpec = unknownDielectric,
            categorySpec = ceramicCaution
        )
    }
}
