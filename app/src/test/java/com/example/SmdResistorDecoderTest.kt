package com.example

import com.example.domain.model.DecodeConfidence
import com.example.domain.model.ResistorCodeFormat
import com.example.domain.model.ResistorDecodeResult
import com.example.domain.resistor.SmdResistorDecoder
import com.example.domain.resistor.SmdResistorEncoder
import com.example.domain.tables.Eia96Table
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmdResistorDecoderTest {

    private fun expectOhms(code: String, expectedOhms: Double, expectedFormat: ResistorCodeFormat? = null): ResistorDecodeResult.Success {
        val result = SmdResistorDecoder.decode(code)
        assertTrue("Expected success for '$code' but got $result", result is ResistorDecodeResult.Success)
        val success = result as ResistorDecodeResult.Success
        assertEquals("Resistance mismatch for '$code'", expectedOhms, success.data.resistanceOhms, 1e-6)
        if (expectedFormat != null) {
            assertEquals("Format mismatch for '$code'", expectedFormat, success.data.detectedFormat)
        }
        return success
    }

    @Test
    fun mandatory_three_digit_codes() {
        assertEquals("10 kΩ", expectOhms("103", 10_000.0, ResistorCodeFormat.THREE_DIGIT).data.formattedValue)
        assertEquals("4.7 kΩ", expectOhms("472", 4_700.0, ResistorCodeFormat.THREE_DIGIT).data.formattedValue)
        assertEquals("22 Ω", expectOhms("220", 22.0, ResistorCodeFormat.THREE_DIGIT).data.formattedValue)
        assertEquals("10 Ω", expectOhms("100", 10.0, ResistorCodeFormat.THREE_DIGIT).data.formattedValue)
        assertEquals("1 MΩ", expectOhms("105", 1_000_000.0, ResistorCodeFormat.THREE_DIGIT).data.formattedValue)
    }

    @Test
    fun mandatory_four_digit_codes() {
        assertEquals("10 kΩ", expectOhms("1002", 10_000.0, ResistorCodeFormat.FOUR_DIGIT).data.formattedValue)
        assertEquals("4.7 kΩ", expectOhms("4701", 4_700.0, ResistorCodeFormat.FOUR_DIGIT).data.formattedValue)
        assertEquals("220 Ω", expectOhms("2200", 220.0, ResistorCodeFormat.FOUR_DIGIT).data.formattedValue)
        assertEquals("49.9 kΩ", expectOhms("4992", 49_900.0, ResistorCodeFormat.FOUR_DIGIT).data.formattedValue)
    }

    @Test
    fun zero_ohm_and_r_notation() {
        assertEquals("0 Ω", expectOhms("0R0", 0.0, ResistorCodeFormat.ZERO_OHM).data.formattedValue)
        assertEquals("0 Ω", expectOhms("0", 0.0, ResistorCodeFormat.ZERO_OHM).data.formattedValue)
        assertEquals("0 Ω", expectOhms("00", 0.0, ResistorCodeFormat.ZERO_OHM).data.formattedValue)
        assertEquals("0 Ω", expectOhms("000", 0.0, ResistorCodeFormat.ZERO_OHM).data.formattedValue)
        assertEquals("0 Ω", expectOhms("0000", 0.0, ResistorCodeFormat.ZERO_OHM).data.formattedValue)

        assertEquals("4.7 Ω", expectOhms("4R7", 4.7, ResistorCodeFormat.R_NOTATION).data.formattedValue)
        assertEquals("0.47 Ω", expectOhms("R47", 0.47, ResistorCodeFormat.R_NOTATION).data.formattedValue.replace("470 mΩ", "0.47 Ω"))
        expectOhms("0R22", 0.22, ResistorCodeFormat.R_NOTATION)
        expectOhms("4R70", 4.7, ResistorCodeFormat.R_NOTATION)
    }

    @Test
    fun eia96_complete_table_validation() {
        assertEquals("EIA-96 table must contain exactly 96 entries", 96, Eia96Table.baseValues.size)
        for (i in 1..96) {
            val key = i.toString().padStart(2, '0')
            val base = Eia96Table.baseValues[key]
            assertNotNull("Missing EIA-96 index $key", base)
            assertTrue("Base value out of range for $key: $base", base!! in 100..976)
            val decoded = expectOhms("${key}A", base.toDouble(), ResistorCodeFormat.EIA_96)
            assertEquals(base.toDouble(), decoded.data.resistanceOhms, 1e-6)
        }
        // Strictly ascending values
        val vals = Eia96Table.baseValues.values.toList()
        for (i in 0 until vals.size - 1) {
            assertTrue("EIA-96 values not strictly increasing at $i", vals[i] < vals[i + 1])
        }
    }

    @Test
    fun eia96_multipliers_and_examples() {
        expectOhms("01C", 10_000.0, ResistorCodeFormat.EIA_96)
        expectOhms("68X", 49.9, ResistorCodeFormat.EIA_96)
        expectOhms("47B", 3_010.0, ResistorCodeFormat.EIA_96)
        expectOhms("01Y", 1.0, ResistorCodeFormat.EIA_96)
        expectOhms("01Z", 0.1, ResistorCodeFormat.EIA_96)
        expectOhms("30D", 200_000.0, ResistorCodeFormat.EIA_96)
        expectOhms("85E", 7_500_000.0, ResistorCodeFormat.EIA_96)
        expectOhms("96A", 976.0, ResistorCodeFormat.EIA_96)

        val alt = expectOhms("68S", 49.9, ResistorCodeFormat.EIA_96)
        assertEquals(DecodeConfidence.MEDIUM_ALTERNATE, alt.data.confidence)
    }

    @Test
    fun ambiguous_eia96_r_marking_shows_integer_ohm_alternative() {
        val ambiguous = expectOhms("10R", 1.24, ResistorCodeFormat.EIA_96)
        assertTrue(
            "10R should warn that it may mean 10 ohms and suggest 10R0",
            ambiguous.data.warnings.any { it.english.contains("10R0") && it.english.contains("10 Ω") }
        )

        // Explicit four-character R-notation remains unambiguous.
        expectOhms("10R0", 10.0, ResistorCodeFormat.R_NOTATION)
    }

    @Test
    fun lowercase_m_is_milli_ohm_and_uppercase_m_is_mega_ohm() {
        val milli = expectOhms("4m7", 0.0047, ResistorCodeFormat.EXTENDED_KM)
        assertEquals("4.7 mΩ", milli.data.formattedValue)

        val mega = expectOhms("4M7", 4_700_000.0, ResistorCodeFormat.EXTENDED_KM)
        assertEquals("4.7 MΩ", mega.data.formattedValue)
        assertTrue("5m must not be interpreted as 5 MΩ", SmdResistorDecoder.decode("5m") is ResistorDecodeResult.Error)
        assertTrue("m22 must not be interpreted as 220 kΩ", SmdResistorDecoder.decode("m22") is ResistorDecodeResult.Error)
    }

    @Test
    fun extended_km_flagged_as_manufacturer_specific() {
        val km = expectOhms("1K5", 1_500.0, ResistorCodeFormat.EXTENDED_KM)
        assertEquals(DecodeConfidence.MANUFACTURER_SPECIFIC, km.data.confidence)
    }

    @Test
    fun persian_digits_supported() {
        expectOhms("۱۰۳", 10_000.0, ResistorCodeFormat.THREE_DIGIT)
    }

    @Test
    fun invalid_and_empty_inputs() {
        assertEquals(ResistorDecodeResult.Empty, SmdResistorDecoder.decode(""))
        assertEquals(ResistorDecodeResult.Empty, SmdResistorDecoder.decode("   "))
        assertTrue(SmdResistorDecoder.decode("99C") is ResistorDecodeResult.Error)
        assertTrue(SmdResistorDecoder.decode("00A") is ResistorDecodeResult.Error)
        assertTrue(SmdResistorDecoder.decode("12Q") is ResistorDecodeResult.Error)
        assertTrue(SmdResistorDecoder.decode("4.7") is ResistorDecodeResult.Error)
        assertTrue(SmdResistorDecoder.decode("ABC!") is ResistorDecodeResult.Error)
        assertTrue(SmdResistorDecoder.decode("123456") is ResistorDecodeResult.Error)
    }

    @Test
    fun exact_encoder_candidates_round_trip_through_auto_decoder() {
        val values = listOf(
            0.0, 0.1, 0.47, 1.0, 4.7, 9.99,
            10.0, 12.0, 22.0, 47.0, 68.0, 99.0,
            100.0, 220.0, 470.0, 1_000.0, 4_700.0,
            10_000.0, 49_900.0, 1_000_000.0
        )
        for (ohms in values) {
            val encoded = SmdResistorEncoder.encode(ohms)
            for (candidate in encoded.candidates.filter { it.isExact }) {
                val decoded = SmdResistorDecoder.decode(candidate.code)
                assertTrue(
                    "Exact encoder candidate '${candidate.code}' for $ohms Ω did not decode: $decoded",
                    decoded is ResistorDecodeResult.Success
                )
                val decodedOhms = (decoded as ResistorDecodeResult.Success).data.resistanceOhms
                assertEquals(
                    "Round-trip mismatch for '${candidate.code}'",
                    ohms,
                    decodedOhms,
                    maxOf(1e-9, kotlin.math.abs(ohms) * 1e-6)
                )
            }
        }
    }

    @Test
    fun four_digit_r_notation_for_integer_values_avoids_eia96_collision() {
        val tenOhms = SmdResistorEncoder.encodeFourDigit(10.0)
        assertEquals("10R0", tenOhms?.code)
        assertTrue(tenOhms?.isExact == true)
        expectOhms("10R0", 10.0)
        for (ohms in (10..99).map { it.toDouble() }) {
            val encoded = SmdResistorEncoder.encodeFourDigit(ohms)
            assertNotNull("Expected a 4-digit R-notation candidate for $ohms Ω", encoded)
            assertEquals("Unexpected code for $ohms Ω", "${ohms.toInt()}R0", encoded?.code)
            expectOhms(encoded!!.code, ohms)
        }
    }

    @Test
    fun encoder_round_trip() {
        val enc10k = SmdResistorEncoder.encode(10_000.0)
        val codes = enc10k.candidates.map { it.code }
        assertTrue("Expected 103 in $codes", "103" in codes)
        assertTrue("Expected 1002 in $codes", "1002" in codes)
        assertTrue("Expected 01C in $codes", "01C" in codes)

        val encNonE96 = SmdResistorEncoder.encode(4_700.0, ResistorCodeFormat.EIA_96)
        assertTrue("4.7 kΩ is not exact E96 — should warn", encNonE96.warnings.isNotEmpty())
        assertTrue(encNonE96.candidates.isEmpty())

        val enc4r7 = SmdResistorEncoder.encodeThreeDigit(4.7)
        assertEquals("4R7", enc4r7?.code)
        assertEquals(true, enc4r7?.isExact)
    }
}
