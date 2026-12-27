package br.com.solarmind.pro.domain.usecase

import br.com.solarmind.pro.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EnergyBillingCalculatorUseCaseTest {
    private val calculator = EnergyBillingCalculatorUseCase()

    @Test fun fioBTransitionScheduleForGdTwoIsApplied() {
        assertEquals(0.15, calculator.fioBPercent(RegulatoryClass.GD_II, 2023), 0.0001)
        assertEquals(0.30, calculator.fioBPercent(RegulatoryClass.GD_II, 2024), 0.0001)
        assertEquals(0.45, calculator.fioBPercent(RegulatoryClass.GD_II, 2025), 0.0001)
        assertEquals(0.60, calculator.fioBPercent(RegulatoryClass.GD_II, 2026), 0.0001)
        assertEquals(0.75, calculator.fioBPercent(RegulatoryClass.GD_II, 2027), 0.0001)
        assertEquals(0.90, calculator.fioBPercent(RegulatoryClass.GD_II, 2028), 0.0001)
    }

    @Test fun gdOneHasNoFioBOnlyWhenClassifiedAsGdOne() {
        assertEquals(0.0, calculator.fioBPercent(RegulatoryClass.GD_I, 2026), 0.0)
    }

    @Test fun creditsAreLimitedByGridConsumptionAndAvailableBalance() {
        val result = calculator.calculate(
            MonthlyBillingInput(2026, 500.0, 400.0, 250.0, 100.0, 600.0),
            TariffConfig()
        )
        assertEquals(100.0, result.selfConsumptionKwh, 0.0001)
        assertEquals(250.0, result.compensatedKwh, 0.0001)
        assertEquals(250.0, result.newCreditBalanceKwh, 0.0001)
    }

    @Test fun noGridConsumptionDoesNotCreateInfiniteCreditAutonomy() {
        val result = calculator.calculate(
            MonthlyBillingInput(2026, 300.0, 200.0, 0.0, 50.0, 300.0),
            TariffConfig()
        )
        assertEquals(0.0, result.compensatedKwh, 0.0001)
        assertEquals(250.0, result.newCreditBalanceKwh, 0.0001)
        assertEquals(0.0, result.estimatedCreditAutonomyMonths, 0.0001)
    }

    @Test fun fixedAvailabilityOverridesCalculatedMinimum() {
        val result = calculator.calculate(
            MonthlyBillingInput(2026, 0.0, 0.0, 10.0, 0.0, 10.0),
            TariffConfig(fixedAvailabilityBrl = 42.50)
        )
        assertEquals(42.50, result.availabilityChargeBrl, 0.0001)
    }

    @Test fun negativeEnergyInputIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                MonthlyBillingInput(2026, 100.0, -1.0, 20.0, 0.0, 120.0),
                TariffConfig()
            )
        }
    }

    @Test fun negativeTariffIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                MonthlyBillingInput(2026, 100.0, 50.0, 50.0, 0.0, 100.0),
                TariffConfig(teBrlKwh = -0.1)
            )
        }
    }

    @Test fun nanAndInfiniteEnergyValuesAreRejected() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                calculator.calculate(
                    MonthlyBillingInput(2026, 100.0, 50.0, invalid, 0.0, 100.0),
                    TariffConfig()
                )
            }
        }
    }

    @Test fun injectedEnergyCannotExceedGeneration() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                MonthlyBillingInput(2026, 100.0, 101.0, 50.0, 0.0, 150.0),
                TariffConfig()
            )
        }
    }

    @Test fun taxRatesOutsideZeroToOneHundredAreRejected() {
        listOf(-0.01, 100.01, Double.NaN).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                calculator.calculate(
                    MonthlyBillingInput(2026, 100.0, 50.0, 50.0, 0.0, 100.0),
                    TariffConfig(icmsPercent = invalid)
                )
            }
        }
    }

    @Test fun negativeFixedAvailabilityIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                MonthlyBillingInput(2026, 100.0, 50.0, 50.0, 0.0, 100.0),
                TariffConfig(fixedAvailabilityBrl = -1.0)
            )
        }
    }

    @Test fun invalidReferenceYearIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(
                MonthlyBillingInput(1800, 100.0, 50.0, 50.0, 0.0, 100.0),
                TariffConfig()
            )
        }
    }
}
