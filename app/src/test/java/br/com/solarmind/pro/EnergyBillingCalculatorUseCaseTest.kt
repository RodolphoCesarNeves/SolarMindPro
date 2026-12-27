package br.com.solarmind.pro
import br.com.solarmind.pro.domain.model.*
import br.com.solarmind.pro.domain.usecase.EnergyBillingCalculatorUseCase
import org.junit.Assert.assertEquals
import org.junit.Test
class EnergyBillingCalculatorUseCaseTest {
    private val calculator=EnergyBillingCalculatorUseCase()
    @Test fun fioBTransitionYears() {
        assertEquals(.60,calculator.fioBPercent(RegulatoryClass.GD_II,2026),.0001)
        assertEquals(.75,calculator.fioBPercent(RegulatoryClass.GD_II,2027),.0001)
        assertEquals(.90,calculator.fioBPercent(RegulatoryClass.GD_II,2028),.0001)
    }
    @Test fun creditBalanceIsCarriedForward() {
        val result=calculator.calculate(MonthlyBillingInput(2026,600.0,400.0,300.0,100.0,500.0),TariffConfig())
        assertEquals(200.0,result.selfConsumptionKwh,.001)
        assertEquals(300.0,result.compensatedKwh,.001)
        assertEquals(200.0,result.newCreditBalanceKwh,.001)
    }
    @Test fun compensationIsLimitedByAvailableCredits() {
        val result=calculator.calculate(MonthlyBillingInput(2026,100.0,80.0,250.0,20.0,350.0),TariffConfig())
        assertEquals(100.0,result.compensatedKwh,.001)
        assertEquals(0.0,result.newCreditBalanceKwh,.001)
    }
}
