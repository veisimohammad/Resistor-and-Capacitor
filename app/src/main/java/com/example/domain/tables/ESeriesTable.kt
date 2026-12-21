package com.example.domain.tables

import com.example.domain.model.ESeries
import com.example.domain.model.NearestStandardMatch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

/**
 * Standard IEC 60063 preferred value series (E6, E12, E24, E48, E96, E192)
 * plus nearest-standard-value finder across any resistance decade.
 */
object ESeriesTable {

    private val e6 = listOf(1.0, 1.5, 2.2, 3.3, 4.7, 6.8)

    private val e12 = listOf(
        1.0, 1.2, 1.5, 1.8, 2.2, 2.7, 3.3, 3.9, 4.7, 5.6, 6.8, 8.2
    )

    private val e24 = listOf(
        1.0, 1.1, 1.2, 1.3, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7, 3.0,
        3.3, 3.6, 3.9, 4.3, 4.7, 5.1, 5.6, 6.2, 6.8, 7.5, 8.2, 9.1
    )

    private val e48: List<Double> = listOf(
        1.00, 1.05, 1.10, 1.15, 1.21, 1.27, 1.33, 1.40, 1.47, 1.54, 1.62, 1.69,
        1.78, 1.87, 1.96, 2.05, 2.15, 2.26, 2.37, 2.49, 2.61, 2.74, 2.87, 3.01,
        3.16, 3.32, 3.48, 3.65, 3.83, 4.02, 4.22, 4.42, 4.64, 4.87, 5.11, 5.36,
        5.62, 5.90, 6.19, 6.49, 6.81, 7.15, 7.50, 7.87, 8.25, 8.66, 9.09, 9.53
    )

    private val e96: List<Double> = Eia96Table.baseValues.values.map { it / 100.0 }

    private val e192: List<Double> = buildE192Series()

    /** IEC 60063 E192 with the canonical published 9.19/9.20 adjustment. */
    private fun buildE192Series(): List<Double> {
        return List(192) { i ->
            val raw = 10.0.pow(i.toDouble() / 192.0)
            val rounded = round(raw * 100.0) / 100.0
            when (i) {
                184 -> 9.09
                185 -> 9.20
                else -> rounded
            }
        }
    }

    fun valuesFor(series: ESeries): List<Double> = when (series) {
        ESeries.E6 -> e6
        ESeries.E12 -> e12
        ESeries.E24 -> e24
        ESeries.E48 -> e48
        ESeries.E96 -> e96
        ESeries.E192 -> e192
    }

    fun findNearest(targetOhms: Double, series: ESeries): NearestStandardMatch? {
        if (!targetOhms.isFinite() || targetOhms <= 0.0) return null
        val baseList = valuesFor(series)
        val exponent = floor(log10(targetOhms)).toInt()

        val candidates = mutableListOf<Double>()
        for (dec in (exponent - 1)..(exponent + 1)) {
            val scale = 10.0.pow(dec)
            for (v in baseList) {
                candidates.add(v * scale)
            }
        }
        candidates.sort()

        val nearest = candidates.minByOrNull { abs(it - targetOhms) } ?: return null
        val lower = candidates.lastOrNull { it <= targetOhms }
        val upper = candidates.firstOrNull { it >= targetOhms }
        val diff = nearest - targetOhms
        val percentError = (diff / targetOhms) * 100.0

        return NearestStandardMatch(
            series = series,
            targetOhms = targetOhms,
            nearestOhms = nearest,
            differenceOhms = diff,
            percentError = percentError,
            lowerOhms = lower,
            upperOhms = upper
        )
    }
}
