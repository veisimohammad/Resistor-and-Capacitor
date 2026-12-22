package com.example

import com.example.domain.capacitor.SmdCapacitorDecoder
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.CapacitorCodeConvention
import com.example.domain.model.CapacitorDecodeResult
import com.example.domain.model.DecodeConfidence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmdCapacitorDecoderTest {

    private fun expectPf(
        code: String,
        expectedPf: Double,
        convention: CapacitorCodeConvention = CapacitorCodeConvention.STANDARD_3_DIGIT_PF
    ): CapacitorDecodeResult.Success {
        val res = SmdCapacitorDecoder.decodeMarking(code, convention)
        assertTrue("Expected success for '$code' under $convention but got $res", res is CapacitorDecodeResult.Success)
        val success = res as CapacitorDecodeResult.Success
        assertEquals("pF mismatch for '$code'", expectedPf, success.data.capacitancePf, 1e-6)
        return success
    }

    @Test
    fun mandatory_three_digit_capacitor_codes() {
        val c104 = expectPf("104", 100_000.0)
        assertEquals("100 nF", c104.data.formattedNf)
        assertEquals("0.1 µF", c104.data.formattedUf)

        val c103 = expectPf("103", 10_000.0)
        assertEquals("10 nF", c103.data.formattedNf)

        val c105 = expectPf("105", 1_000_000.0)
        assertEquals("1 µF", c105.data.formattedUf)

        val c472 = expectPf("472", 4_700.0)
        assertEquals("4.7 nF", c472.data.formattedNf)

        assertEquals("10 pF", expectPf("100", 10.0).data.formattedPf)
        assertEquals("100 pF", expectPf("101", 100.0).data.formattedPf)
    }

    @Test
    fun uncommon_exponents_eight_and_nine_use_fractional_multipliers() {
        val exp8 = expectPf("228", 0.22)
        assertEquals(DecodeConfidence.AMBIGUOUS, exp8.data.confidence)

        val exp9 = expectPf("229", 2.2)
        assertEquals(DecodeConfidence.AMBIGUOUS, exp9.data.confidence)
        assertEquals("2.2 pF", exp9.data.formattedPf)
    }

    @Test
    fun decimal_r_and_explicit_unit_markings() {
        val r = expectPf("4R7", 4.7, CapacitorCodeConvention.DECIMAL_R_PF)
        assertEquals("4.7 pF", r.data.formattedPf)
        assertTrue(r.data.warnings.isNotEmpty())

        val expN = expectPf("100n", 100_000.0, CapacitorCodeConvention.EXPLICIT_UNIT)
        assertEquals("100 nF", expN.data.formattedNf)

        val expU = expectPf("4.7uF", 4_700_000.0, CapacitorCodeConvention.EXPLICIT_UNIT)
        assertEquals("4.7 µF", expU.data.formattedUf)

        val shorthandU = expectPf("4u7", 4_700_000.0, CapacitorCodeConvention.EXPLICIT_UNIT)
        assertEquals("4.7 µF", shorthandU.data.formattedUf)

        val shorthandN = expectPf("4n7", 4_700.0, CapacitorCodeConvention.EXPLICIT_UNIT)
        assertEquals("4.7 nF", shorthandN.data.formattedNf)
    }

    @Test
    fun manual_unmarked_entry_and_conversions() {
        val res = SmdCapacitorDecoder.fromManualEntry("2.2", CapacitanceUnit.UF)
        assertTrue(res is CapacitorDecodeResult.Success)
        val data = (res as CapacitorDecodeResult.Success).data
        assertEquals(2_200_000.0, data.capacitancePf, 1e-6)
        assertEquals("2200 nF", data.formattedNf)
        assertEquals("2.2 µF", data.formattedUf)
    }

    @Test
    fun non_guessing_policy_for_unknown_specs() {
        val c104 = expectPf("104", 100_000.0)
        assertTrue(c104.data.voltageSpec.en.startsWith("Unknown"))
        assertTrue(c104.data.toleranceSpec.en.startsWith("Unknown"))
        assertTrue(c104.data.dielectricSpec.en.startsWith("Unknown"))
    }

    @Test
    fun invalid_and_empty_capacitor_inputs() {
        assertEquals(
            CapacitorDecodeResult.Empty,
            SmdCapacitorDecoder.decodeMarking("", CapacitorCodeConvention.STANDARD_3_DIGIT_PF)
        )
        assertEquals(
            CapacitorDecodeResult.Empty,
            SmdCapacitorDecoder.fromManualEntry("  ", CapacitanceUnit.NF)
        )
        assertTrue(
            SmdCapacitorDecoder.decodeMarking("1045", CapacitorCodeConvention.STANDARD_3_DIGIT_PF)
                is CapacitorDecodeResult.Error
        )
        assertTrue(
            SmdCapacitorDecoder.decodeMarking("004", CapacitorCodeConvention.STANDARD_3_DIGIT_PF)
                is CapacitorDecodeResult.Error
        )
        assertTrue(
            SmdCapacitorDecoder.decodeMarking("4R7", CapacitorCodeConvention.STANDARD_3_DIGIT_PF)
                is CapacitorDecodeResult.Error
        )
        assertTrue(
            SmdCapacitorDecoder.decodeMarking("ABC", CapacitorCodeConvention.STANDARD_3_DIGIT_PF)
                is CapacitorDecodeResult.Error
        )
        assertTrue(
            SmdCapacitorDecoder.fromManualEntry("-5", CapacitanceUnit.NF)
                is CapacitorDecodeResult.Error
        )
    }
}
