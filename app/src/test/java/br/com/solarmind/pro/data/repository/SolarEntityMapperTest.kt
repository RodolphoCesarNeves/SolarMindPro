package br.com.solarmind.pro.data.repository

import br.com.solarmind.pro.domain.model.MonthlyEnergy
import org.junit.Assert.assertEquals
import org.junit.Test

class SolarEntityMapperTest {
    @Test
    fun snapshotMappingPreservesEnergyAndFinancialMetrics() {
        val original = FakeSolarRepository().snapshot()
        val restored = original.toEntity().toDomain(emptyList())

        assertEquals(original.stationName, restored.stationName)
        assertEquals(original.capacityKwp, restored.capacityKwp, 0.0)
        assertEquals(original.currentPowerKw, restored.currentPowerKw, 0.0)
        assertEquals(original.todayKwh, restored.todayKwh, 0.0)
        assertEquals(original.monthKwh, restored.monthKwh, 0.0)
        assertEquals(original.creditBalanceKwh, restored.creditBalanceKwh, 0.0)
        assertEquals(original.estimatedSavingsBrl, restored.estimatedSavingsBrl, 0.0)
    }

    @Test
    fun monthlyEnergyMappingPreservesValuesAndPeriod() {
        val original = MonthlyEnergy(
            month = "Jun",
            generationKwh = 612.8,
            gridConsumptionKwh = 281.0,
            injectedKwh = 351.5,
            creditBalanceKwh = 428.6
        )

        val restored = original.toEntity(year = 2026, month = 6).toDomain()

        assertEquals("06/2026", restored.month)
        assertEquals(original.generationKwh, restored.generationKwh, 0.0)
        assertEquals(original.gridConsumptionKwh, restored.gridConsumptionKwh, 0.0)
        assertEquals(original.injectedKwh, restored.injectedKwh, 0.0)
        assertEquals(original.creditBalanceKwh, restored.creditBalanceKwh, 0.0)
    }
}
