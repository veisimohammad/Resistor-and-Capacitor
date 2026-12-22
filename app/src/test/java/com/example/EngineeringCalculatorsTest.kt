package com.example

import com.example.domain.calculator.CapacitorCalculators
import com.example.domain.calculator.ResistorCalculators
import com.example.domain.format.EngineeringFormatter
import com.example.domain.model.CalculationState
import com.example.domain.model.CapacitanceUnit
import com.example.domain.model.ESeries
import com.example.domain.model.ResistanceUnit
import com.example.domain.tables.ESeriesTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineeringCalculatorsTest {

    @Test
    fun number_list_parser_keeps_decimal_commas_and_rejects_invalid_tokens() {
        assertEquals(listOf(4.7), EngineeringFormatter.parseNumberList("4,7"))
        assertEquals(listOf(4.7, 10.5), EngineeringFormatter.parseNumberList("4,7; 10,5"))
        assertEquals(listOf(10.0, 20.0), EngineeringFormatter.parseNumberList("10؛ 20"))
        assertEquals(listOf(4.7, 10.0), EngineeringFormatter.parseNumberList("۴٫۷ ۱۰"))
        assertTrue(EngineeringFormatter.parseNumberList("10; invalid; 5").isEmpty())
    }

    @Test
    fun resistor_series_and_parallel() {
        val ser = ResistorCalculators.seriesResistance(listOf(10.0, 4.7, 2.3), ResistanceUnit.KILO_OHM)
        assertTrue(ser is CalculationState.Ready)
        assertEquals("17 kΩ", (ser as CalculationState.Ready).proof.primaryResultValue)

        val par = ResistorCalculators.parallelResistance(listOf(10.0, 10.0), ResistanceUnit.KILO_OHM)
        assertTrue(par is CalculationState.Ready)
        assertEquals("5 kΩ", (par as CalculationState.Ready).proof.primaryResultValue)

        val zeroErr = ResistorCalculators.parallelResistance(listOf(10.0, 0.0), ResistanceUnit.OHM)
        assertTrue(zeroErr is CalculationState.Error)
    }

    @Test
    fun ohms_law_and_divider() {
        val ohm = ResistorCalculators.ohmsLaw(voltage = 5.0, currentA = null, resistanceOhms = 100.0, powerW = null)
        assertTrue(ohm is CalculationState.Ready)
        assertEquals("250 mW", (ohm as CalculationState.Ready).proof.primaryResultValue)

        val tooMany = ResistorCalculators.ohmsLaw(5.0, 0.05, 100.0, null)
        assertTrue(tooMany is CalculationState.Error)

        val div = ResistorCalculators.voltageDivider(vIn = 10.0, r1Ohms = 10_000.0, r2Ohms = 10_000.0)
        assertTrue(div is CalculationState.Ready)
        assertEquals("5 V", (div as CalculationState.Ready).proof.primaryResultValue)
    }

    @Test
    fun capacitor_calculators_and_rc() {
        val par = CapacitorCalculators.parallelCapacitance(listOf(100.0, 100.0), CapacitanceUnit.NF)
        assertTrue(par is CalculationState.Ready)
        assertEquals("200 nF", (par as CalculationState.Ready).proof.primaryResultValue)

        val ser = CapacitorCalculators.seriesCapacitance(listOf(100.0, 100.0), CapacitanceUnit.NF)
        assertTrue(ser is CalculationState.Ready)
        assertEquals("50 nF", (ser as CalculationState.Ready).proof.primaryResultValue)

        val tau = CapacitorCalculators.rcTimeConstant(10_000.0, 100e-9)
        assertTrue(tau is CalculationState.Ready)
        assertEquals("1 ms", (tau as CalculationState.Ready).proof.primaryResultValue)

        val fc = CapacitorCalculators.rcCutoffFrequency(10_000.0, 100e-9)
        assertTrue(fc is CalculationState.Ready)
        assertEquals("159.2 Hz", (fc as CalculationState.Ready).proof.primaryResultValue)

        val xc = CapacitorCalculators.capacitiveReactance(1_000.0, 1e-6)
        assertTrue(xc is CalculationState.Ready)
        assertEquals("159.15 Ω", (xc as CalculationState.Ready).proof.primaryResultValue)

        val energy = CapacitorCalculators.storedEnergy(100e-6, 10.0)
        assertTrue(energy is CalculationState.Ready)
        assertEquals("5 mJ", (energy as CalculationState.Ready).proof.primaryResultValue)

        val design = CapacitorCalculators.rcDesign(159.1549, knownR = null, knownCFarads = 100e-9)
        assertTrue(design is CalculationState.Ready)
        assertEquals("10 kΩ", (design as CalculationState.Ready).proof.primaryResultValue)
    }

    @Test
    fun e_series_counts_and_nearest() {
        assertEquals(6, ESeriesTable.valuesFor(ESeries.E6).size)
        assertEquals(12, ESeriesTable.valuesFor(ESeries.E12).size)
        assertEquals(24, ESeriesTable.valuesFor(ESeries.E24).size)
        assertEquals(48, ESeriesTable.valuesFor(ESeries.E48).size)
        assertEquals(96, ESeriesTable.valuesFor(ESeries.E96).size)
        assertEquals(192, ESeriesTable.valuesFor(ESeries.E192).size)

        val match = ESeriesTable.findNearest(4_800.0, ESeries.E24)
        assertNotNull(match)
        assertEquals(4_700.0, match!!.nearestOhms, 1e-3)
    }
}
