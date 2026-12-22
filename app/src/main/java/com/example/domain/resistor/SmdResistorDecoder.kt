package com.example.domain.resistor

import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.BilingualText
import com.example.domain.model.DecodeConfidence
import com.example.domain.model.ResistorCodeFormat
import com.example.domain.model.ResistorDecodeResult
import com.example.domain.model.ResistorDecodeSuccess
import com.example.domain.tables.Eia96Table
import kotlin.math.pow

/**
 * Engineering-grade SMD resistor code decoder.
 * Supports:
 * - Zero-ohm jumpers (0, 00, 000, 0000, 0R0)
 * - 3-digit EIA standard (e.g., 103 = 10 kΩ, 472 = 4.7 kΩ, 220 = 22 Ω)
 * - 4-digit precision standard (e.g., 1002 = 10 kΩ, 4701 = 4.7 kΩ, 2200 = 220 Ω)
 * - Complete EIA-96 table (01–96 + Z, Y/R, X/S, A, B/H, C, D, E, F)
 * - Decimal R-notation (e.g., 4R7 = 4.7 Ω, R47 = 0.47 Ω, 0R22 = 0.22 Ω, 4R70 = 4.7 Ω)
 * - Extended K/M markings (e.g., 1K5 = 1.5 kΩ, 2M2 = 2.2 MΩ) with manufacturer-specific flag
 */
object SmdResistorDecoder {

    private val zeroOhmRegex = Regex("^0+$")
    private val threeDigitRegex = Regex("^[0-9]{3}$")
    private val fourDigitRegex = Regex("^[0-9]{4}$")
    private val eia96Regex = Regex("^(0[1-9]|[1-8][0-9]|9[0-6])([ZYXABCDEFRSH])$")
    private val rNotationRegex = Regex("^[0-9]*R[0-9]*$")
    private val kmNotationRegex = Regex("^[0-9]*[KM][0-9]*$")

    fun decode(
        rawInput: String,
        forcedFormat: ResistorCodeFormat = ResistorCodeFormat.AUTO
    ): ResistorDecodeResult {
        val casePreserved = EngineeringFormatter.normalizeDigits(rawInput)
            .trim()
            .replace(" ", "")
        if (casePreserved.isEmpty()) return ResistorDecodeResult.Empty

        // Lowercase m is the milli-ohm decimal marker; uppercase M remains mega-ohm.
        if (casePreserved.contains('m')) {
            if (casePreserved.matches(Regex("^[0-9]+m[0-9]+$")) &&
                (forcedFormat == ResistorCodeFormat.AUTO || forcedFormat == ResistorCodeFormat.EXTENDED_KM)
            ) {
                return decodeMilliOhmNotation(casePreserved)
            }
            return ResistorDecodeResult.Error(
                inputCode = casePreserved,
                title = BilingualText("Invalid milli-ohm notation", "فرمت میلی‌اهم نامعتبر"),
                message = BilingualText(
                    "Use lowercase m only between digits, for example 4m7. Uppercase M means mega-ohms.",
                    "حرف m کوچک فقط باید بین دو رقم باشد؛ مانند 4m7. حرف M بزرگ به معنی مگااهم است."
                )
            )
        }

        val cleaned = casePreserved.uppercase()

        // Check for illegal characters early
        if (!cleaned.all { it.isLetterOrDigit() || it == '.' }) {
            return ResistorDecodeResult.Error(
                inputCode = cleaned,
                title = BilingualText("Invalid Characters", "نویسه نامعتبر"),
                message = BilingualText(
                    "SMD resistor codes use digits (0–9) and standard letters (R, K, M, or EIA-96 multipliers). Symbols like '${cleaned.first { !it.isLetterOrDigit() && it != '.' }}' are not valid.",
                    "کد مقاومت SMD فقط شامل ارقام (0–9) و حروف استاندارد (R، K، M یا ضریب‌های EIA-96) است."
                ),
                hints = listOf(
                    BilingualText("Use R instead of a decimal point, e.g., 4R7 for 4.7 Ω.", "به جای ممیز از حرف R استفاده کنید؛ مثلاً 4R7 برای 4.7 Ω.")
                )
            )
        }

        if (cleaned.contains('.')) {
            return ResistorDecodeResult.Error(
                inputCode = cleaned,
                title = BilingualText("Decimal Point Not Used in SMD Codes", "ممیز در کد SMD استفاده نمی‌شود"),
                message = BilingualText(
                    "Physical SMD resistor markings use 'R' as the decimal separator instead of '.'.",
                    "روی مقاومت‌های SMD واقعی، به جای نقطه اعشار از حرف R استفاده می‌شود."
                ),
                hints = listOf(
                    BilingualText(
                        "Try '${cleaned.replace('.', 'R')}' instead.",
                        "مثلاً '${cleaned.replace('.', 'R')}' را وارد کنید."
                    )
                )
            )
        }

        return when (forcedFormat) {
            ResistorCodeFormat.ZERO_OHM -> decodeZeroOhm(cleaned)
            ResistorCodeFormat.THREE_DIGIT -> decodeThreeDigit(cleaned)
            ResistorCodeFormat.FOUR_DIGIT -> decodeFourDigit(cleaned)
            ResistorCodeFormat.EIA_96 -> decodeEia96(cleaned)
            ResistorCodeFormat.R_NOTATION -> decodeRNotation(cleaned)
            ResistorCodeFormat.EXTENDED_KM -> decodeKmNotation(cleaned)
            ResistorCodeFormat.AUTO -> decodeAuto(cleaned)
        }
    }

    private fun decodeAuto(code: String): ResistorDecodeResult {
        if (zeroOhmRegex.matches(code)) {
            return decodeZeroOhm(code)
        }
        // Check 0R0 / 0R00 zero-ohm markings
        if (code.matches(Regex("^0+R0+$"))) {
            return decodeZeroOhm(code)
        }
        if (eia96Regex.matches(code)) {
            return decodeEia96(code)
        }
        if (rNotationRegex.matches(code) && code != "R") {
            return decodeRNotation(code)
        }
        if (kmNotationRegex.matches(code) && code != "K" && code != "M") {
            return decodeKmNotation(code)
        }
        if (threeDigitRegex.matches(code)) {
            return decodeThreeDigit(code)
        }
        if (fourDigitRegex.matches(code)) {
            return decodeFourDigit(code)
        }

        // Provide targeted diagnostic errors
        if (code.matches(Regex("^[0-9]{2}[A-Z]$"))) {
            val digits = code.substring(0, 2)
            val letter = code[2]
            val digitsInt = digits.toIntOrNull() ?: -1
            val message = when {
                digitsInt !in 1..96 -> BilingualText(
                    "EIA-96 numeric code '$digits' is out of range. Valid codes are 01 through 96.",
                    "کد عددی EIA-96 یعنی '$digits' خارج از محدوده است. کدهای معتبر از 01 تا 96 هستند."
                )
                !Eia96Table.multipliers.containsKey(letter) -> BilingualText(
                    "'$letter' is not a valid EIA-96 multiplier letter. Valid letters: Z, Y/R, X/S, A, B/H, C, D, E, F.",
                    "حرف '$letter' ضریب معتبر EIA-96 نیست. حروف معتبر: Z, Y/R, X/S, A, B/H, C, D, E, F."
                )
                else -> BilingualText(
                    "Unrecognized EIA-96 marking '$code'.",
                    "کد EIA-96 '$code' شناسایی نشد."
                )
            }
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid EIA-96 Code", "کد EIA-96 نامعتبر"),
                message = message,
                hints = listOf(
                    BilingualText("Example valid EIA-96 codes: 01C (10 kΩ), 68X (49.9 Ω), 47B (3.01 kΩ).", "نمونه کدهای معتبر EIA-96: 01C (10 kΩ)، 68X (49.9 Ω)، 47B (3.01 kΩ).")
                )
            )
        }

        return ResistorDecodeResult.Error(
            inputCode = code,
            title = BilingualText("Unrecognized Resistor Code", "کد مقاومت شناسایی نشد"),
            message = BilingualText(
                "Could not match '$code' to a standard 3-digit, 4-digit, EIA-96, R-notation, or zero-ohm SMD resistor format.",
                "کد '$code' با هیچ‌یک از فرمت‌های استاندارد ۳ رقمی، ۴ رقمی، EIA-96، علامت R یا صفر اهم مطابقت ندارد."
            ),
            hints = listOf(
                BilingualText("3-digit examples: 103 (10 kΩ), 472 (4.7 kΩ), 220 (22 Ω)", "مثال ۳ رقمی: 103، 472، 220"),
                BilingualText("4-digit examples: 1002 (10 kΩ), 4701 (4.7 kΩ)", "مثال ۴ رقمی: 1002، 4701"),
                BilingualText("EIA-96 & R examples: 01C (10 kΩ), 4R7 (4.7 Ω), 0R0 (0 Ω)", "مثال EIA-96 و R: 01C، 4R7، 0R0")
            )
        )
    }

    private fun decodeZeroOhm(code: String): ResistorDecodeResult {
        if (!zeroOhmRegex.matches(code) && !code.matches(Regex("^0+R0+$"))) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Not a Zero-Ohm Code", "کد صفر اهم نیست"),
                message = BilingualText(
                    "Zero-ohm jumpers are marked with zeros only (0, 00, 000, 0000) or 0R0.",
                    "مقاومت‌های جامپر صفر اهم فقط با صفر (0، 00، 000، 0000) یا 0R0 مشخص می‌شوند."
                )
            )
        }
        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = 0.0,
                format = ResistorCodeFormat.ZERO_OHM,
                formatTitle = BilingualText("Zero-Ohm Jumper", "جامپر صفر اهم"),
                method = BilingualText("Direct zero-ohm link marking", "مارکینگ مستقیم اتصال کوتاه (جامپر)"),
                confidence = DecodeConfidence.HIGH_STANDARD,
                toleranceNote = BilingualText(
                    "Actual max resistance is typically ≤ 50 mΩ (verify datasheet for current rating).",
                    "مقاومت واقعی معمولاً کمتر یا مساوی ۵۰ میلی‌اهم است (حداکثر جریان را از دیتاشیت بررسی کنید)."
                ),
                steps = listOf(
                    BilingualText(
                        "The marking '$code' identifies a zero-ohm jumper resistor used for PCB routing bridges or configuration links.",
                        "مارکینگ '$code' نشان‌دهنده مقاومت جامپر صفر اهم برای پل زدن مسیرها یا انتخاب تنظیمات روی برد PCB است."
                    ),
                    BilingualText("Nominal resistance = 0 Ω", "مقاومت نامی = 0 Ω")
                ),
                warnings = listOf(
                    BilingualText(
                        "Current rating depends on package size (e.g., 0603, 0805, 1206) and manufacturer — never assume it from the code.",
                        "جریان مجاز به سایز پکیج (مثل 0603 یا 0805) و سازنده بستگی دارد و از روی کد قابل تشخیص نیست."
                    )
                )
            )
        )
    }

    private fun decodeThreeDigit(code: String): ResistorDecodeResult {
        if (!threeDigitRegex.matches(code)) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid 3-Digit Format", "فرمت ۳ رقمی نامعتبر"),
                message = BilingualText(
                    "Three-digit resistor codes require exactly 3 numeric digits (e.g., 103, 472, 220).",
                    "کد ۳ رقمی باید دقیقاً شامل ۳ رقم عددی باشد (مثل 103، 472، 220)."
                )
            )
        }
        val sig = code.substring(0, 2).toInt()
        val exp = code[2].digitToInt()
        val ohms = sig * 10.0.pow(exp)
        val warnings = mutableListOf<BilingualText>()
        val alternatives = mutableListOf<BilingualText>()
        var confidence = DecodeConfidence.HIGH_STANDARD

        if (code == "000") {
            return decodeZeroOhm(code)
        }
        if (code.startsWith("0")) {
            confidence = DecodeConfidence.AMBIGUOUS
            warnings.add(
                BilingualText(
                    "Leading zero in a 3-digit code is uncommon; check whether a decimal 'R' or package character was missed.",
                    "صفر ابتدایی در کد ۳ رقمی غیرمعمول است؛ بررسی کنید آیا حرف R یا بخشی از مارکینگ پاک نشده باشد."
                )
            )
        }
        if (sig in 10..99 && exp == 0) {
            alternatives.add(
                BilingualText(
                    "Last digit '0' means ×10⁰ = ×1, NOT adding zero after multiplication: $sig × 1 = $sig Ω.",
                    "رقم آخر «0» یعنی ضرب در ۱۰ به توان صفر (×1): $sig × 1 = $sig Ω."
                )
            )
        }
        if (exp >= 7) {
            warnings.add(
                BilingualText(
                    "Unusually high multiplier (10^$exp). Double-check the marking and verify if this is actually an SMD capacitor or proprietary part.",
                    "ضریب بسیار بزرگ (10^$exp) غیرعادی است. مطمئن شوید قطعه واقعاً مقاومت باشد."
                )
            )
        }

        val multStr = EngineeringFormatter.formatCleanNumber(10.0.pow(exp), 0)
        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.THREE_DIGIT,
                formatTitle = BilingualText("3-Digit Standard Code", "کد استاندارد ۳ رقمی"),
                method = BilingualText("AB × 10^C Ω (EIA / IEC 60062)", "AB × 10^C اهم (استاندارد EIA / IEC 60062)"),
                confidence = confidence,
                toleranceNote = BilingualText(
                    "Typically ±5% (E24) or ±1% depending on manufacturer — tolerance is NOT encoded in 3-digit markings.",
                    "معمولاً ±۵٪ یا ±۱٪ بسته به سازنده — تلرانس در کد ۳ رقمی درج نمی‌شود."
                ),
                steps = listOf(
                    BilingualText("First 2 digits (significant figures): $sig", "دو رقم اول (ارقام بامعنا): $sig"),
                    BilingualText("Third digit (exponent / number of zeros): $exp → ×10^$exp = ×$multStr", "رقم سوم (توان / تعداد صفرها): $exp ← ×10^$exp = ×$multStr"),
                    BilingualText("Calculation: $sig × $multStr = ${EngineeringFormatter.formatFullOhms(ohms)}", "محاسبه: $sig × $multStr = ${EngineeringFormatter.formatFullOhms(ohms)}"),
                    BilingualText("Engineering format: ${EngineeringFormatter.formatResistance(ohms)}", "فرمت مهندسی: ${EngineeringFormatter.formatResistance(ohms)}")
                ),
                warnings = warnings,
                alternativeInterpretations = alternatives
            )
        )
    }

    private fun decodeFourDigit(code: String): ResistorDecodeResult {
        if (!fourDigitRegex.matches(code)) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid 4-Digit Format", "فرمت ۴ رقمی نامعتبر"),
                message = BilingualText(
                    "Four-digit resistor codes require exactly 4 numeric digits (e.g., 1002, 4701, 2200).",
                    "کد ۴ رقمی باید دقیقاً شامل ۴ رقم عددی باشد (مثل 1002، 4701، 2200)."
                )
            )
        }
        if (code == "0000") {
            return decodeZeroOhm(code)
        }
        val sig = code.substring(0, 3).toInt()
        val exp = code[3].digitToInt()
        val ohms = sig * 10.0.pow(exp)
        val warnings = mutableListOf<BilingualText>()
        var confidence = DecodeConfidence.HIGH_STANDARD

        if (code.startsWith("0")) {
            confidence = DecodeConfidence.AMBIGUOUS
            warnings.add(
                BilingualText(
                    "Leading zero in a 4-digit code is uncommon; verify the orientation and whether it is a precision R-code.",
                    "صفر ابتدایی در کد ۴ رقمی غیرمعمول است؛ جهت خواندن قطعه را دوباره بررسی کنید."
                )
            )
        }
        if (exp >= 7) {
            warnings.add(
                BilingualText(
                    "Very high multiplier (10^$exp). Verify part datasheet.",
                    "ضریب بسیار بزرگ (10^$exp) است؛ دیتاشیت قطعه را بررسی کنید."
                )
            )
        }

        val multStr = EngineeringFormatter.formatCleanNumber(10.0.pow(exp), 0)
        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.FOUR_DIGIT,
                formatTitle = BilingualText("4-Digit Precision Code", "کد دقیق ۴ رقمی"),
                method = BilingualText("ABC × 10^D Ω (EIA / IEC 60062)", "ABC × 10^D اهم (استاندارد EIA / IEC 60062)"),
                confidence = confidence,
                toleranceNote = BilingualText(
                    "Commonly used for ±1% or ±0.5% resistors — verify exact tolerance from reel/datasheet.",
                    "معمولاً برای مقاومت‌های ±۱٪ یا ±۰.۵٪ استفاده می‌شود — تلرانس دقیق را از دیتاشیت تأیید کنید."
                ),
                steps = listOf(
                    BilingualText("First 3 digits (significant figures): $sig", "سه رقم اول (ارقام بامعنا): $sig"),
                    BilingualText("Fourth digit (exponent / number of zeros): $exp → ×10^$exp = ×$multStr", "رقم چهارم (توان / تعداد صفرها): $exp ← ×10^$exp = ×$multStr"),
                    BilingualText("Calculation: $sig × $multStr = ${EngineeringFormatter.formatFullOhms(ohms)}", "محاسبه: $sig × $multStr = ${EngineeringFormatter.formatFullOhms(ohms)}"),
                    BilingualText("Engineering format: ${EngineeringFormatter.formatResistance(ohms)}", "فرمت مهندسی: ${EngineeringFormatter.formatResistance(ohms)}")
                ),
                warnings = warnings
            )
        )
    }

    private fun decodeEia96(code: String): ResistorDecodeResult {
        if (!eia96Regex.matches(code)) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid EIA-96 Code", "کد EIA-96 نامعتبر"),
                message = BilingualText(
                    "EIA-96 codes require two digits (01–96) followed by a valid multiplier letter (Z, Y/R, X/S, A, B/H, C, D, E, F).",
                    "کد EIA-96 شامل دو رقم (01 تا 96) و یک حرف ضریب معتبر (Z, Y/R, X/S, A, B/H, C, D, E, F) است."
                )
            )
        }
        val indexStr = code.substring(0, 2)
        val letter = code[2]
        val base = Eia96Table.baseValues[indexStr]!!
        val multEntry = Eia96Table.multipliers[letter]!!
        val ohms = base * multEntry.factor

        val warnings = mutableListOf<BilingualText>()
        val alternatives = mutableListOf<BilingualText>()
        var confidence = DecodeConfidence.HIGH_STANDARD

        if (multEntry.isAlternate) {
            confidence = DecodeConfidence.MEDIUM_ALTERNATE
            val canonical = when (letter) {
                'R' -> 'Y'
                'S' -> 'X'
                'H' -> 'B'
                else -> letter
            }
            warnings.add(
                BilingualText(
                    "Multiplier letter '$letter' is an alternate/legacy symbol equivalent to '$canonical'. Verify orientation carefully.",
                    "حرف ضریب '$letter' یک نماد جایگزین/قدیمی معادل '$canonical' است. جهت خواندن مارکینگ را با دقت بررسی کنید."
                )
            )
        }

        // A two-digit code ending in R is valid EIA-96, but can be confused
        // with an integer-ohm R-decimal marking (e.g. 10R = 10 Ω).
        if (letter == 'R') {
            warnings.add(
                BilingualText(
                    "Ambiguous marking: '$code' is decoded as EIA-96 (${EngineeringFormatter.formatResistance(ohms)}). If you mean ${indexStr.toInt()} Ω, enter '${indexStr}R0'.",
                    "مارکینگ مبهم است: '$code' به‌صورت EIA-96 و برابر با ${EngineeringFormatter.formatResistance(ohms)} تفسیر شده است. اگر منظورتان ${indexStr.toInt()} اهم است، '${indexStr}R0' وارد کنید."
                )
            )
        }

        // Flag famous upside-down ambiguity (e.g., 01C upside down? No, 68X vs X89, 18C, 06A vs 90?)
        if (code == "96B" || code == "68X") {
            alternatives.add(
                BilingualText(
                    "Tip: Verify orientation on small 0603 packages before soldering.",
                    "نکته: در پکیج‌های کوچک 0603 جهت خواندن کد را قبل از لحیم‌کاری بررسی کنید."
                )
            )
        }
        if (indexStr == "01" && letter == 'R') {
            confidence = DecodeConfidence.AMBIGUOUS
            alternatives.add(
                BilingualText(
                    "Could also be inspected for upside-down or R-decimal marking if manufacturer does not follow EIA-96.",
                    "در صورت استفاده نشدن از استاندارد EIA-96، احتمال مارکینگ‌های غیرمعمول دیگر را بررسی کنید."
                )
            )
        }

        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.EIA_96,
                formatTitle = BilingualText("EIA-96 Precision Code (E96)", "کد دقیق EIA-96 (سری E96)"),
                method = BilingualText("Lookup($indexStr) × Multiplier($letter) Ω", "جدول($indexStr) × ضریب($letter) اهم"),
                confidence = confidence,
                toleranceNote = BilingualText(
                    "EIA-96 markings are defined for ±1% E96 series resistors.",
                    "کدگذاری EIA-96 مخصوص مقاومت‌های سری E96 با تلرانس ±۱٪ است."
                ),
                steps = listOf(
                    BilingualText("EIA-96 index '$indexStr' → Base value = $base (from IEC 60063 E96 table)", "اندیس EIA-96 یعنی '$indexStr' ← مقدار پایه = $base (از جدول IEC 60063 E96)"),
                    BilingualText("Multiplier letter '$letter' → ${multEntry.display}", "حرف ضریب '$letter' ← ${multEntry.display}"),
                    BilingualText("Calculation: $base × ${EngineeringFormatter.formatCleanNumber(multEntry.factor, 3)} = ${EngineeringFormatter.formatFullOhms(ohms)}", "محاسبه: $base × ${EngineeringFormatter.formatCleanNumber(multEntry.factor, 3)} = ${EngineeringFormatter.formatFullOhms(ohms)}"),
                    BilingualText("Engineering format: ${EngineeringFormatter.formatResistance(ohms)}", "فرمت مهندسی: ${EngineeringFormatter.formatResistance(ohms)}")
                ),
                warnings = warnings,
                alternativeInterpretations = alternatives
            )
        )
    }

    private fun decodeRNotation(code: String): ResistorDecodeResult {
        if (!rNotationRegex.matches(code) || code == "R" || code.count { it == 'R' } != 1) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid R-Notation", "فرمت اعشاری R نامعتبر"),
                message = BilingualText(
                    "R-notation uses a single 'R' as the decimal point (e.g., 4R7 = 4.7 Ω, R47 = 0.47 Ω, 0R22 = 0.22 Ω).",
                    "در علامت‌گذاری با R فقط از یک حرف R به عنوان نقطه اعشار استفاده می‌شود (مثل 4R7 = 4.7 Ω)."
                )
            )
        }
        val numericStr = code.replace('R', '.')
            .let { if (it.startsWith('.')) "0$it" else it }
            .let { if (it.endsWith('.')) "${it}0" else it }

        val ohms = numericStr.toDoubleOrNull()
            ?: return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Cannot Parse R-Notation", "خطا در تحلیل کد R"),
                message = BilingualText("'$code' could not be converted to a valid decimal resistance.", "کد '$code' به عدد اعشاری معتبر تبدیل نشد.")
            )

        if (ohms == 0.0) return decodeZeroOhm(code)

        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.R_NOTATION,
                formatTitle = BilingualText("R-Decimal Marking", "مارکینگ اعشاری با R"),
                method = BilingualText("Replace 'R' with decimal point (Ω)", "جایگزینی حرف R با نقطه اعشار (اهم)"),
                confidence = DecodeConfidence.HIGH_STANDARD,
                toleranceNote = BilingualText(
                    "Common for values < 10 Ω (or < 100 Ω in 4-char codes). Tolerance is not specified by 'R'.",
                    "برای مقادیر زیر ۱۰ اهم (یا زیر ۱۰۰ اهم در کد ۴ کاراکتری) رایج است؛ تلرانس را مشخص نمی‌کند."
                ),
                steps = listOf(
                    BilingualText("Replace 'R' with a decimal point: '$code' → $numericStr", "جایگزینی R با ممیز: '$code' ← $numericStr"),
                    BilingualText("Base unit is Ohms (Ω): ${EngineeringFormatter.formatFullOhms(ohms)}", "واحد پایه اهم (Ω) است: ${EngineeringFormatter.formatFullOhms(ohms)}")
                )
            )
        )
    }

    private fun decodeMilliOhmNotation(code: String): ResistorDecodeResult {
        val numericStr = code.replace('m', '.')
        val valueInMilliOhms = numericStr.toDoubleOrNull()
            ?: return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid Milli-ohm Notation", "فرمت میلی‌اهم نامعتبر"),
                message = BilingualText("Could not parse '$code'.", "تحلیل '$code' ممکن نیست.")
            )
        val ohms = valueInMilliOhms / 1000.0
        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.EXTENDED_KM,
                formatTitle = BilingualText("Milli-ohm Decimal Notation", "مارکینگ اعشاری میلی‌اهم"),
                method = BilingualText("Lowercase 'm' marks the decimal point in mΩ", "حرف کوچک 'm' ممیز را در واحد mΩ مشخص می‌کند"),
                confidence = DecodeConfidence.MANUFACTURER_SPECIFIC,
                toleranceNote = BilingualText(
                    "Lowercase m is interpreted as milli-ohm; verify the component marking convention.",
                    "حرف کوچک m به‌عنوان میلی‌اهم تفسیر شده است؛ قرارداد مارکینگ قطعه را بررسی کنید."
                ),
                steps = listOf(
                    BilingualText("Replace lowercase 'm' with a decimal point: $numericStr mΩ", "جایگزینی 'm' کوچک با ممیز: $numericStr mΩ"),
                    BilingualText("Convert milli-ohms to ohms: ${EngineeringFormatter.formatFullOhms(ohms)}", "تبدیل میلی‌اهم به اهم: ${EngineeringFormatter.formatFullOhms(ohms)}")
                )
            )
        )
    }

    private fun decodeKmNotation(code: String): ResistorDecodeResult {
        if (!kmNotationRegex.matches(code) || code.count { it == 'K' || it == 'M' } != 1) {
            return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Invalid K/M Notation", "فرمت K/M نامعتبر"),
                message = BilingualText(
                    "Extended K/M notation uses one 'K' (kΩ) or 'M' (MΩ) as the decimal point (e.g., 1K5 = 1.5 kΩ, 2M2 = 2.2 MΩ).",
                    "در علامت‌گذاری K/M از یک حرف K (کیلواهم) یا M (مگااهم) به عنوان نقطه اعشار استفاده می‌شود (مثل 1K5 یا 2M2)."
                )
            )
        }
        val letter = if (code.contains('K')) 'K' else 'M'
        val factor = if (letter == 'K') 1e3 else 1e6
        val unitLabel = if (letter == 'K') "kΩ" else "MΩ"
        val numericStr = code.replace(letter, '.')
            .let { if (it.startsWith('.')) "0$it" else it }
            .let { if (it.endsWith('.')) "${it}0" else it }

        val valueInUnit = numericStr.toDoubleOrNull()
            ?: return ResistorDecodeResult.Error(
                inputCode = code,
                title = BilingualText("Cannot Parse K/M Code", "خطا در تحلیل کد K/M"),
                message = BilingualText("'$code' could not be parsed.", "تحلیل کد '$code' ممکن نبود.")
            )
        val ohms = valueInUnit * factor

        return ResistorDecodeResult.Success(
            buildSuccess(
                code = code,
                ohms = ohms,
                format = ResistorCodeFormat.EXTENDED_KM,
                formatTitle = BilingualText("Extended K/M Decimal Notation", "مارکینگ اعشاری K/M (غیرجهانی)"),
                method = BilingualText("Replace '$letter' with decimal point ($unitLabel)", "جایگزینی '$letter' با نقطه اعشار ($unitLabel)"),
                confidence = DecodeConfidence.MANUFACTURER_SPECIFIC,
                toleranceNote = BilingualText(
                    "Often seen in schematics, power resistors, or certain manufacturers — verify with datasheet.",
                    "اغلب در شماتیک‌ها، مقاومت‌های قدرتی یا برخی سازندگان دیده می‌شود — با دیتاشیت تأیید کنید."
                ),
                steps = listOf(
                    BilingualText("Replace '$letter' with a decimal point: $numericStr $unitLabel", "جایگزینی '$letter' با ممیز: $numericStr $unitLabel"),
                    BilingualText("Multiply by 10^${if (letter == 'K') 3 else 6}: ${EngineeringFormatter.formatFullOhms(ohms)}", "ضرب در 10^${if (letter == 'K') 3 else 6}: ${EngineeringFormatter.formatFullOhms(ohms)}")
                ),
                warnings = listOf(
                    BilingualText(
                        "K/M markings are not universal EIA-96 SMD chip codes; confirm the component category and manufacturer datasheet.",
                        "کدهای K/M مارکینگ جهانی مقاومت‌های تراشه‌ای SMD نیستند؛ نوع قطعه و دیتاشیت سازنده را بررسی کنید."
                    )
                )
            )
        )
    }

    private fun buildSuccess(
        code: String,
        ohms: Double,
        format: ResistorCodeFormat,
        formatTitle: BilingualText,
        method: BilingualText,
        confidence: DecodeConfidence,
        toleranceNote: BilingualText?,
        steps: List<BilingualText>,
        warnings: List<BilingualText> = emptyList(),
        alternativeInterpretations: List<BilingualText> = emptyList()
    ): ResistorDecodeSuccess {
        val (primaryVal, primaryUnit) = EngineeringFormatter.splitResistance(ohms)
        return ResistorDecodeSuccess(
            inputCode = code,
            resistanceOhms = ohms,
            formattedValue = "$primaryVal $primaryUnit",
            primaryValue = primaryVal,
            primaryUnit = primaryUnit,
            fullNumericOhms = EngineeringFormatter.formatFullOhms(ohms),
            engineeringNotation = EngineeringFormatter.formatEngineeringNotation(ohms, "Ω"),
            detectedFormat = format,
            formatTitle = formatTitle,
            decodingMethod = method,
            confidence = confidence,
            toleranceNote = toleranceNote,
            explanationSteps = steps,
            warnings = warnings,
            alternativeInterpretations = alternativeInterpretations,
            equivalentCodes = SmdResistorEncoder.findEquivalents(ohms, format)
        )
    }
}
