package com.example.domain.tables

import com.example.domain.model.BilingualText
import com.example.domain.model.DielectricInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningTopic

object CapacitorReference {

    val standardCapacitancesPf: List<Pair<String, Double>> = listOf(
        "10 pF" to 10.0,
        "22 pF" to 22.0,
        "100 pF" to 100.0,
        "1 nF" to 1_000.0,
        "4.7 nF" to 4_700.0,
        "10 nF" to 10_000.0,
        "100 nF" to 100_000.0,
        "1 µF" to 1_000_000.0,
        "10 µF" to 10_000_000.0,
        "22 µF" to 22_000_000.0
    )

    val dielectrics: List<DielectricInfo> = listOf(
        DielectricInfo(
            name = "C0G / NP0",
            eiaClass = BilingualText("Class I (Ultra-stable)", "کلاس I (فوق‌العاده پایدار)"),
            tempRange = "-55 °C to +125 °C",
            capChange = "±30 ppm/°C",
            stability = BilingualText(
                "Zero DC bias drift, negligible aging, very low loss (high Q).",
                "بدون افت ظرفیت در بایاس DC، پیری ناچیز و تلفات بسیار کم (کیفیت Q بالا)."
            ),
            typicalUses = BilingualText(
                "Oscillators, crystal load caps, RF matching, precision filters, audio signal paths.",
                "اسیلاتورها، خازن کریستال، تطبیق امپدانس RF، فیلترهای دقیق و مسیرهای صوتی."
            ),
            cautions = BilingualText(
                "Limited maximum capacitance for a given package size; higher cost per µF.",
                "حداکثر ظرفیت در سایزهای کوچک محدودتر است و قیمت بالاتری دارد."
            )
        ),
        DielectricInfo(
            name = "X7R",
            eiaClass = BilingualText("Class II (Stable general purpose)", "کلاس II (عمومی پایدار)"),
            tempRange = "-55 °C to +125 °C",
            capChange = "±15%",
            stability = BilingualText(
                "Moderate DC bias effect (capacitance drops near rated voltage) and slight aging.",
                "کاهش متوسط ظرفیت در ولتاژ بایاس DC نزدیک به ولتاژ نامی و کمی پدیده پیری."
            ),
            typicalUses = BilingualText(
                "Power supply decoupling, IC bypass (e.g., 100 nF), timing, coupling, industrial circuits.",
                "دکوپلینگ تغذیه، بای‌پس آی‌سی‌ها (مثل 100 nF)، تایمینگ و مدارهای صنعتی."
            ),
            cautions = BilingualText(
                "Derate voltage generously (e.g., use 16 V–25 V part on a 5 V rail if low loss of capacitance matters).",
                "حاشیه اطمینان ولتاژ مناسب در نظر بگیرید چون ظرفیت واقعی با اعمال ولتاژ DC کاهش می‌یابد."
            )
        ),
        DielectricInfo(
            name = "X5R",
            eiaClass = BilingualText("Class II (High volumetric density)", "کلاس II (چگالی ظرفیت بالا)"),
            tempRange = "-55 °C to +85 °C",
            capChange = "±15%",
            stability = BilingualText(
                "Stronger DC bias loss in small packages compared to larger X7R parts.",
                "افت ظرفیت محسوس‌تر با بایاس DC در پکیج‌های کوچک نسبت به X7R بزرگ‌تر."
            ),
            typicalUses = BilingualText(
                "Compact bulk decoupling (1 µF – 47 µF), smartphones, DC-DC converter outputs.",
                "دکوپلینگ با ظرفیت بالا در فضای کم (۱ تا ۴۷ میکروفاراد) و خروجی مبدل‌های DC-DC."
            ),
            cautions = BilingualText(
                "Lower max operating temperature (+85 °C); always check manufacturer DC-bias curve.",
                "حداکثر دمای کاری کمتر (+۸۵ درجه)؛ همیشه منحنی DC-bias سازنده را بررسی کنید."
            )
        ),
        DielectricInfo(
            name = "Y5V",
            eiaClass = BilingualText("Class II / III (Legacy high-K)", "کلاس II/III (قدیمی و با تغییر زیاد)"),
            tempRange = "-30 °C to +85 °C",
            capChange = "+22% / -82%",
            stability = BilingualText(
                "Severe capacitance drop with temperature and DC voltage.",
                "افت شدید ظرفیت با تغییر دما و اعمال ولتاژ DC."
            ),
            typicalUses = BilingualText(
                "Non-critical bulk filtering only where exact value is unimportant.",
                "فقط برای فیلترینگ غیرحساس که مقدار دقیق ظرفیت اهمیتی ندارد."
            ),
            cautions = BilingualText(
                "Avoid in precision filters, timing circuits, or modern decoupling designs (prefer X7R/X5R).",
                "در فیلترهای دقیق، تایمینگ و طراحی‌های مدرن استفاده نکنید (X7R یا X5R ترجیح داده می‌شود)."
            )
        )
    )

    data class CategoryInfo(
        val name: BilingualText,
        val polarity: BilingualText,
        val markingNote: BilingualText,
        val esrNote: BilingualText
    )

    val categories: List<CategoryInfo> = listOf(
        CategoryInfo(
            name = BilingualText("Ceramic (MLCC)", "سرامیکی (MLCC)"),
            polarity = BilingualText("Non-polarized", "بدون قطب (غیرپلاریزه)"),
            markingNote = BilingualText(
                "Usually unmarked in 0201–1206 packages. Never assume voltage or dielectric from appearance.",
                "در سایزهای 0201 تا 1206 معمولاً هیچ مارکینگی ندارند. رنگ بدنه نشان‌دهنده ولتاژ یا دی‌الکتریک نیست."
            ),
            esrNote = BilingualText("Very low ESR & ESL", "مقاومت سری معادل (ESR) و اندوکتانس بسیار کم")
        ),
        CategoryInfo(
            name = BilingualText("Tantalum (SMD)", "تانتالیوم (SMD)"),
            polarity = BilingualText("Polarized (bar = + ANODE!)", "قطبی (نوار رنگی = قطب مثبت +)"),
            markingNote = BilingualText(
                "Often shows capacitance in µF + letter voltage code (e.g., 106A = 10 µF, 10 V). Reversed polarity can fail catastrophically.",
                "اغلب ظرفیت بر حسب µF و حرف ولتاژ را نشان می‌دهد. برعکس بستن قطب‌ها خطر سوختن شدید دارد."
            ),
            esrNote = BilingualText("Moderate ESR (higher stability than electrolytic)", "ESR متوسط و پایداری خوب در دما")
        ),
        CategoryInfo(
            name = BilingualText("Aluminum Electrolytic (SMD)", "الکترولیت آلومینیومی (SMD)"),
            polarity = BilingualText("Polarized (black stripe = − CATHODE)", "قطبی (نوار مشکی = قطب منفی −)"),
            markingNote = BilingualText(
                "Cylindrical metal can printed with capacitance (µF) and voltage rating (e.g., 100 / 16V).",
                "بدنه فلزی استوانه‌ای با چاپ مستقیم ظرفیت (µF) و ولتاژ نامی (مثل 100 / 16V)."
            ),
            esrNote = BilingualText("Higher ESR, limited lifespan at high temperature", "ESR بالاتر و طول عمر محدود در دمای بالا")
        )
    )

    data class ToleranceCode(val code: String, val tolerance: String, val note: BilingualText)

    val commonToleranceCodes: List<ToleranceCode> = listOf(
        ToleranceCode("C", "±0.25 pF", BilingualText("For < 10 pF MLCCs", "مخصوص مقادیر زیر ۱۰ پیکوفاراد")),
        ToleranceCode("D", "±0.5 pF", BilingualText("For < 10 pF MLCCs", "مخصوص مقادیر زیر ۱۰ پیکوفاراد")),
        ToleranceCode("F", "±1%", BilingualText("Precision C0G / film", "دقیق C0G یا فیلم")),
        ToleranceCode("G", "±2%", BilingualText("Precision C0G", "دقیق C0G")),
        ToleranceCode("J", "±5%", BilingualText("Common C0G / NP0", "رایج در C0G / NP0")),
        ToleranceCode("K", "±10%", BilingualText("Standard X7R / X5R", "استاندارد X7R / X5R")),
        ToleranceCode("M", "±20%", BilingualText("Bulk X5R / electrolytic", "رایج در ظرفیت‌های بالا / الکترولیت")),
        ToleranceCode("Z", "+80% / -20%", BilingualText("Y5V / general bypass", "معمولاً Y5V / بای‌پس ساده"))
    )

    val learningTopics: List<LearningTopic> = listOf(
        LearningTopic(
            id = "res_3_4",
            category = LearningCategory.RESISTORS,
            title = BilingualText(
                "3-Digit vs. 4-Digit SMD Resistor Codes",
                "تفاوت کدهای ۳ رقمی و ۴ رقمی مقاومت SMD"
            ),
            summary = BilingualText(
                "Both systems place significant digits first and a power-of-10 exponent last. 4-digit codes add one extra significant digit for 1% precision parts.",
                "در هر دو سیستم، ارقام اول بامعنا هستند و رقم آخر توان ۱۰ (تعداد صفرها) است. کد ۴ رقمی یک رقم دقیق‌تر برای مقاومت‌های دقیق اضافه می‌کند."
            ),
            keyPoints = listOf(
                BilingualText("3-digit: AB × 10^C Ω → 103 = 10 × 10³ = 10 kΩ, 472 = 4.7 kΩ, 220 = 22 Ω.", "۳ رقمی: AB × 10^C اهم ← 103 = 10 kΩ، 472 = 4.7 kΩ، 220 = 22 Ω."),
                BilingualText("4-digit: ABC × 10^D Ω → 1002 = 100 × 10² = 10 kΩ, 4701 = 4.7 kΩ, 2200 = 220 Ω.", "۴ رقمی: ABC × 10^D اهم ← 1002 = 10 kΩ، 4701 = 4.7 kΩ، 2200 = 220 Ω."),
                BilingualText("Remember: a final '0' multiplies by 1 (10⁰ = 1), it does NOT append a zero!", "یادتان باشد: رقم آخر «0» یعنی ضرب در ۱، نه اضافه کردن صفر!")
            ),
            formula = "R = significant × 10^(exponent) Ω",
            exampleCode = "4701",
            exampleIsResistor = true,
            exampleCaption = BilingualText("Try 4701 → 4.7 kΩ in decoder", "امتحان کد 4701 در دیکودر")
        ),
        LearningTopic(
            id = "res_eia96",
            category = LearningCategory.RESISTORS,
            title = BilingualText("EIA-96 Precision Resistor Decoding", "کدگذاری دقیق EIA-96"),
            summary = BilingualText(
                "Tiny 0603 1% resistors only fit 3 characters, so EIA-96 replaces 3 significant digits with a 2-digit index (01–96) plus a multiplier letter.",
                "روی مقاومت‌های کوچک 0603 با تلرانس ۱٪ فقط ۳ کاراکتر جا می‌شود؛ بنابراین EIA-96 از اندیس دو رقمی (01 تا 96) و یک حرف ضریب استفاده می‌کند."
            ),
            keyPoints = listOf(
                BilingualText("01 = 100, 30 = 200, 47 = 301, 68 = 499, 85 = 750, 96 = 976.", "نمونه‌ها: 01=100، 30=200، 47=301، 68=499، 85=750، 96=976."),
                BilingualText("Multipliers: Z=0.001, Y/R=0.01, X/S=0.1, A=1, B/H=10, C=100, D=1k, E=10k, F=100k.", "ضریب‌ها: Z=0.001، Y/R=0.01، X/S=0.1، A=1، B/H=10، C=100، D=1k، E=10k، F=100k."),
                BilingualText("Example: 01C = 100 × 100 = 10 kΩ (±1%).", "مثال: 01C = 100 × 100 = 10 kΩ (±۱٪).")
            ),
            formula = "R = Table(XX) × Multiplier(Letter) Ω",
            exampleCode = "01C",
            exampleIsResistor = true,
            exampleCaption = BilingualText("Try 01C → 10 kΩ in decoder", "امتحان کد 01C در دیکودر")
        ),
        LearningTopic(
            id = "res_r_zero",
            category = LearningCategory.RESISTORS,
            title = BilingualText("R-Notation & Zero-Ohm Jumpers", "علامت‌گذاری با R و جامپر صفر اهم"),
            summary = BilingualText(
                "For low resistances (< 10 Ω or < 100 Ω) the letter 'R' replaces the decimal point. Zero-ohm links use 0, 00, 000, or 0R0.",
                "برای مقادیر کم، حرف R جایگزین نقطه اعشار می‌شود و جامپرهای صفر اهم با 0، 00، 000 یا 0R0 مشخص می‌شوند."
            ),
            keyPoints = listOf(
                BilingualText("4R7 = 4.7 Ω, R47 = 0.47 Ω, 0R22 = 0.22 Ω, 4R70 = 4.70 Ω.", "مثال‌ها: 4R7 = 4.7 Ω، R47 = 0.47 Ω، 0R22 = 0.22 Ω."),
                BilingualText("000 and 0R0 are jumper links (actual resistance typically < 50 mΩ).", "کدهای 000 و 0R0 مقاومت جامپر هستند (مقاومت واقعی معمولاً زیر ۵۰ میلی‌اهم).")
            ),
            exampleCode = "4R7",
            exampleIsResistor = true,
            exampleCaption = BilingualText("Try 4R7 → 4.7 Ω in decoder", "امتحان کد 4R7 در دیکودر")
        ),
        LearningTopic(
            id = "cap_codes",
            category = LearningCategory.CAPACITORS,
            title = BilingualText("Reading SMD Capacitor Codes & Unmarked MLCCs", "خواندن کد خازن SMD و خازن‌های بدون مارکینگ"),
            summary = BilingualText(
                "Three-digit capacitor codes always use picofarads (pF) as the base unit. However, most small ceramic MLCCs carry NO printed marking at all.",
                "کدهای ۳ رقمی خازن همیشه بر پایه پیکوفاراد (pF) هستند. اما اکثر خازن‌های سرامیکی کوچک هیچ مارکینگی روی بدنه ندارند."
            ),
            keyPoints = listOf(
                BilingualText("104 = 10 × 10⁴ pF = 100 000 pF = 100 nF = 0.1 µF.", "104 = 10 × 10⁴ pF = 100 nF = 0.1 µF."),
                BilingualText("103 = 10 nF | 105 = 1 µF | 472 = 4.7 nF | 101 = 100 pF.", "103 = 10 nF | 105 = 1 µF | 472 = 4.7 nF | 101 = 100 pF."),
                BilingualText("Never guess voltage rating, tolerance, or dielectric from a bare ceramic chip!", "هرگز ولتاژ، تلرانس یا دی‌الکتریک را از ظاهر یا کد ۳ رقمی حدس نزنید!")
            ),
            formula = "C = AB × 10^C pF",
            exampleCode = "104",
            exampleIsResistor = false,
            exampleCaption = BilingualText("Try 104 → 100 nF in decoder", "امتحان کد 104 در دیکودر")
        ),
        LearningTopic(
            id = "cap_units",
            category = LearningCategory.CAPACITORS,
            title = BilingualText("pF, nF, and µF Conversion Shortcuts", "تبدیل سریع pF، nF و µF"),
            summary = BilingualText(
                "Each engineering step multiplies or divides by exactly 1,000 (10³).",
                "هر پله مهندسی ظرفیت دقیقاً مضرب ۱٬۰۰۰ (10³) است."
            ),
            keyPoints = listOf(
                BilingualText("1 nF = 1,000 pF", "1 nF = 1,000 pF"),
                BilingualText("1 µF = 1,000 nF = 1,000,000 pF", "1 µF = 1,000 nF = 1,000,000 pF"),
                BilingualText("Quick trick for 3-digit codes: ending in 2 → nF (472 = 4.7 nF); ending in 4 → 100s of nF (104 = 100 nF); ending in 5 → µF (105 = 1 µF).", "ترفند سریع: رقم سوم ۲ ← نانوفاراد؛ رقم ۴ ← صدنانوفاراد؛ رقم ۵ ← میکروفاراد.")
            ),
            formula = "pF ÷ 1000 → nF ÷ 1000 → µF"
        ),
        LearningTopic(
            id = "cap_dielectrics",
            category = LearningCategory.CAPACITORS,
            title = BilingualText("Dielectric Characteristics (C0G vs X7R vs X5R vs Y5V)", "ویژگی دی‌الکتریک‌ها (C0G در برابر X7R، X5R و Y5V)"),
            summary = BilingualText(
                "The ceramic dielectric decides stability over temperature, DC bias voltage, aging, and audio microphonics.",
                "نوع دی‌الکتریک پایداری ظرفیت در برابر دما، ولتاژ DC، پیری و اثر میکروفونیک را تعیین می‌کند."
            ),
            keyPoints = listOf(
                BilingualText("C0G/NP0: ultra-stable (±30 ppm/°C) for RF, oscillators, and precision filters.", "C0G/NP0: فوق‌العاده پایدار برای RF، اسیلاتور و فیلتر دقیق."),
                BilingualText("X7R: ±15% up to 125 °C — the workhorse for 100 nF IC decoupling.", "X7R: پایداری ±۱۵٪ تا ۱۲۵ درجه — گزینه استاندارد برای دکوپلینگ آی‌سی."),
                BilingualText("X5R: high density up to 85 °C; check DC-bias derating.", "X5R: ظرفیت بالا تا ۸۵ درجه؛ افت ظرفیت در ولتاژ بالا را بررسی کنید."),
                BilingualText("Y5V: drops up to 82% — avoid in timing or precision circuits.", "Y5V: افت تا ۸۲٪ — در مدارهای دقیق استفاده نکنید.")
            )
        ),
        LearningTopic(
            id = "mistakes",
            category = LearningCategory.STANDARDS,
            title = BilingualText("Common Identification Mistakes", "اشتباهات رایج در شناسایی قطعات SMD"),
            summary = BilingualText(
                "Avoid the most frequent bench pitfalls when decoding tiny parts under magnification.",
                "از اشتباهات رایج هنگام خواندن قطعات کوچک زیر لوپ یا میکروسکوپ جلوگیری کنید."
            ),
            keyPoints = listOf(
                BilingualText("Reading '100' as 100 Ω instead of 10 Ω (10 × 10⁰).", "خواندن کد 100 به صورت ۱۰۰ اهم به جای ۱۰ اهم!"),
                BilingualText("Mixing up resistor & capacitor systems: '103' is 10 kΩ on a resistor, 10 nF on a capacitor.", "اشتباه گرفتن سیستم مقاومت و خازن: 103 روی مقاومت یعنی 10 kΩ و روی خازن یعنی 10 nF."),
                BilingualText("Assuming MLCC body color equals capacitance or voltage rating.", "فرض کردن اینکه رنگ بدنه خازن سرامیکی مشخص‌کننده ولتاژ یا ظرفیت است."),
                BilingualText("Reversing polarity on SMD tantalum caps (stripe is POSITIVE +, unlike diodes/electrolytics!).", "برعکس بستن خازن تانتالیوم (خط رنگی آن قطب مثبت است، برعکس دیود و الکترولیت!).")
            )
        ),
        LearningTopic(
            id = "practical_apps",
            category = LearningCategory.STANDARDS,
            title = BilingualText("Practical Resistor & Capacitor Applications", "کاربردهای عملی مقاومت و خازن"),
            summary = BilingualText(
                "How standard SMD values appear across real microcontroller and power boards.",
                "مقادیر رایج SMD چگونه در بردهای میکروکنترلری و منابع تغذیه به کار می‌روند."
            ),
            keyPoints = listOf(
                BilingualText("10 kΩ (103 / 1002 / 01C): standard pull-up / pull-down resistor for reset and GPIO pins.", "10 kΩ (103 / 1002 / 01C): مقاومت پول‌آپ / پول‌داون استاندارد پایه‌های ریست و GPIO."),
                BilingualText("4.7 kΩ (472): classic I²C bus pull-up at 100–400 kHz.", "4.7 kΩ (472): پول‌آپ کلاسیک باس I²C."),
                BilingualText("100 nF (104): mandatory decoupling capacitor close to every IC VCC/GND pair.", "100 nF (104): خازن دکوپلینگ ضروری نزدیک هر پایه تغذیه آی‌سی."),
                BilingualText("10 Ω–100 Ω + 10 nF–100 nF: RC low-pass filter or gate-drive damping network.", "ترکیب RC برای فیلتر پایین‌گذر و حذف نویز.")
            )
        )
    )
}
