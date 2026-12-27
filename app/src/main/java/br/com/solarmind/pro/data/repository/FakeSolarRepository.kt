package br.com.solarmind.pro.data.repository
import br.com.solarmind.pro.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeSolarRepository @Inject constructor() : SolarRepository {
    private val demo = SolarSnapshot(
        stationName = "Usina Residencial", online = true, capacityKwp = 6.60,
        currentPowerKw = 4.82, todayKwh = 28.40, monthKwh = 612.80,
        yearKwh = 6842.30, lifetimeKwh = 18420.70, injectedKwh = 351.50,
        gridConsumptionKwh = 281.00, creditBalanceKwh = 428.60,
        estimatedSavingsBrl = 487.35, temperatureC = 42.0,
        monthly = listOf(
            MonthlyEnergy("Jan",610.0,310.0,290.0,320.0),
            MonthlyEnergy("Fev",585.0,295.0,275.0,300.0),
            MonthlyEnergy("Mar",642.0,280.0,330.0,350.0),
            MonthlyEnergy("Abr",620.0,275.0,340.0,415.0),
            MonthlyEnergy("Mai",590.0,281.0,310.0,444.0),
            MonthlyEnergy("Jun",612.8,281.0,351.5,428.6)
        )
    )
    fun snapshot(): SolarSnapshot = demo
    override fun observeSnapshot(): Flow<SolarSnapshot> = flowOf(demo)
    override suspend fun refresh(): Result<SolarSnapshot> = Result.success(demo)
}
