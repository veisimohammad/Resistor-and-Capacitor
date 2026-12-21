package com.example.domain.model

enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean) {
    PERSIAN("fa", "فارسی", true),
    ENGLISH("en", "English", false)
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class ColorPalettePreset {
    PCB_EMERALD,
    BLUEPRINT_COBALT,
    BENCH_AMBER,
    DYNAMIC
}

/** Localized bilingual string pair for domain explanations and educational content. */
data class BilingualText(val en: String, val fa: String) {
    fun get(language: AppLanguage): String = if (language == AppLanguage.PERSIAN) fa else en
}

enum class ResistanceUnit(val symbol: String, val multiplierToOhm: Double) {
    OHM("Ω", 1.0),
    KILO_OHM("kΩ", 1e3),
    MEGA_OHM("MΩ", 1e6),
    MILLI_OHM("mΩ", 1e-3);

    fun toOhms(value: Double): Double = value * multiplierToOhm
    fun fromOhms(ohms: Double): Double = ohms / multiplierToOhm
}

enum class CapacitanceUnit(val symbol: String, val multiplierToPf: Double) {
    PF("pF", 1.0),
    NF("nF", 1e3),
    UF("µF", 1e6),
    MF("mF", 1e9),
    F("F", 1e12);

    fun toPicofarads(value: Double): Double = value * multiplierToPf
    fun fromPicofarads(pf: Double): Double = pf / multiplierToPf
    fun toFarads(value: Double): Double = toPicofarads(value) * 1e-12
}

enum class FrequencyUnit(val symbol: String, val multiplierToHz: Double) {
    HZ("Hz", 1.0),
    KHZ("kHz", 1e3),
    MHZ("MHz", 1e6)
}

enum class ResistorCodeFormat {
    AUTO,
    THREE_DIGIT,
    FOUR_DIGIT,
    EIA_96,
    R_NOTATION,
    ZERO_OHM,
    EXTENDED_KM
}

enum class CapacitorCodeConvention {
    STANDARD_3_DIGIT_PF,
    DECIMAL_R_PF,
    EXPLICIT_UNIT,
    MANUAL_UNMARKED
}

enum class DecodeConfidence {
    HIGH_STANDARD,
    MEDIUM_ALTERNATE,
    AMBIGUOUS,
    MANUFACTURER_SPECIFIC
}

data class EquivalentCode(
    val format: ResistorCodeFormat,
    val code: String,
    val isExact: Boolean,
    val note: BilingualText? = null
)

data class ResistorDecodeSuccess(
    val inputCode: String,
    val resistanceOhms: Double,
    val formattedValue: String,
    val primaryValue: String,
    val primaryUnit: String,
    val fullNumericOhms: String,
    val engineeringNotation: String,
    val detectedFormat: ResistorCodeFormat,
    val formatTitle: BilingualText,
    val decodingMethod: BilingualText,
    val confidence: DecodeConfidence,
    val toleranceNote: BilingualText?,
    val explanationSteps: List<BilingualText>,
    val warnings: List<BilingualText> = emptyList(),
    val alternativeInterpretations: List<BilingualText> = emptyList(),
    val equivalentCodes: List<EquivalentCode> = emptyList()
)

sealed interface ResistorDecodeResult {
    data object Empty : ResistorDecodeResult
    data class Success(val data: ResistorDecodeSuccess) : ResistorDecodeResult
    data class Error(
        val inputCode: String,
        val title: BilingualText,
        val message: BilingualText,
        val hints: List<BilingualText> = emptyList()
    ) : ResistorDecodeResult
}

data class ResistorEncodeResult(
    val inputOhms: Double,
    val formattedInput: String,
    val candidates: List<EquivalentCode>,
    val warnings: List<BilingualText>,
    val nearestE24Ohms: Double?,
    val nearestE96Ohms: Double?
)

data class CapacitorDecodeSuccess(
    val inputMarking: String,
    val capacitancePf: Double,
    val primaryValue: String,
    val primaryUnit: String,
    val formattedPf: String,
    val formattedNf: String,
    val formattedUf: String,
    val formattedF: String,
    val convention: CapacitorCodeConvention,
    val conventionTitle: BilingualText,
    val decodingMethod: BilingualText,
    val confidence: DecodeConfidence,
    val explanationSteps: List<BilingualText>,
    val warnings: List<BilingualText>,
    val toleranceSpec: BilingualText,
    val voltageSpec: BilingualText,
    val dielectricSpec: BilingualText,
    val categorySpec: BilingualText
)

sealed interface CapacitorDecodeResult {
    data object Empty : CapacitorDecodeResult
    data class Success(val data: CapacitorDecodeSuccess) : CapacitorDecodeResult
    data class Error(
        val inputMarking: String,
        val title: BilingualText,
        val message: BilingualText,
        val hints: List<BilingualText> = emptyList()
    ) : CapacitorDecodeResult
}

data class CalculationProof(
    val title: BilingualText,
    val formula: String,
    val inputs: List<Pair<BilingualText, String>>,
    val substitutionSteps: List<String>,
    val primaryResultLabel: BilingualText,
    val primaryResultValue: String,
    val secondaryResults: List<Pair<BilingualText, String>> = emptyList(),
    val notes: List<BilingualText> = emptyList()
)

sealed interface CalculationState {
    data object Idle : CalculationState
    data class Ready(val proof: CalculationProof) : CalculationState
    data class Error(val message: BilingualText) : CalculationState
}

enum class ESeries(val label: String, val standardTolerance: String, val count: Int) {
    E6("E6", "±20%", 6),
    E12("E12", "±10%", 12),
    E24("E24", "±5%", 24),
    E48("E48", "±2%", 48),
    E96("E96", "±1%", 96),
    E192("E192", "±0.5%", 192)
}

data class NearestStandardMatch(
    val series: ESeries,
    val targetOhms: Double,
    val nearestOhms: Double,
    val differenceOhms: Double,
    val percentError: Double,
    val lowerOhms: Double?,
    val upperOhms: Double?
)

data class DielectricInfo(
    val name: String,
    val eiaClass: BilingualText,
    val tempRange: String,
    val capChange: String,
    val stability: BilingualText,
    val typicalUses: BilingualText,
    val cautions: BilingualText
)

data class LearningTopic(
    val id: String,
    val category: LearningCategory,
    val title: BilingualText,
    val summary: BilingualText,
    val keyPoints: List<BilingualText>,
    val formula: String? = null,
    val exampleCode: String? = null,
    val exampleIsResistor: Boolean = true,
    val exampleCaption: BilingualText? = null
)

enum class LearningCategory(val label: BilingualText) {
    RESISTORS(BilingualText("Resistors", "مقاومت‌ها")),
    CAPACITORS(BilingualText("Capacitors", "خازن‌ها")),
    STANDARDS(BilingualText("Standards & Tips", "استانداردها و نکات"))
}

data class RecentLookup(
    val isResistor: Boolean,
    val code: String,
    val formattedValue: String
)
