package br.com.solarmind.pro.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyEnergyEntityTest {
    @Test
    fun acceptsDailyReadingWithKnownSourceAndNullableGridConsumption() {
        val reading = DailyEnergyEntity(
            date = "2026-12-27",
            source = "INVERTER_LOCAL",
            generationKwh = 18.75,
            injectedKwh = 11.20,
            gridConsumptionKwh = null,
            capturedAtEpochMillis = 1_798_387_200_000L
        )

        assertEquals(18.75, reading.generationKwh, 0.0)
        assertEquals("INVERTER_LOCAL", reading.source)
        assertEquals(null, reading.gridConsumptionKwh)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInjectionGreaterThanGeneration() {
        DailyEnergyEntity(
            date = "2026-12-27",
            source = "MANUAL",
            generationKwh = 10.0,
            injectedKwh = 10.1,
            gridConsumptionKwh = 2.0,
            capturedAtEpochMillis = 1_798_387_200_000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteGeneration() {
        DailyEnergyEntity(
            date = "2026-12-27",
            source = "ENERGISA_PDF",
            generationKwh = Double.NaN,
            injectedKwh = 0.0,
            gridConsumptionKwh = 5.0,
            capturedAtEpochMillis = 1_798_387_200_000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownSource() {
        DailyEnergyEntity(
            date = "2026-12-27",
            source = "DEMO",
            generationKwh = 10.0,
            injectedKwh = 5.0,
            gridConsumptionKwh = null,
            capturedAtEpochMillis = 1_798_387_200_000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedDate() {
        DailyEnergyEntity(
            date = "27/12/2026",
            source = "MANUAL",
            generationKwh = 10.0,
            injectedKwh = 5.0,
            gridConsumptionKwh = null,
            capturedAtEpochMillis = 1_798_387_200_000L
        )
    }
}
