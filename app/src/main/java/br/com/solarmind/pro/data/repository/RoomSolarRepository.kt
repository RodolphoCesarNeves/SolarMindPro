package br.com.solarmind.pro.data.repository

import br.com.solarmind.pro.data.local.MonthlyEnergyEntity
import br.com.solarmind.pro.data.local.SolarDao
import br.com.solarmind.pro.data.local.SolarSnapshotEntity
import br.com.solarmind.pro.domain.model.MonthlyEnergy
import br.com.solarmind.pro.domain.model.SolarSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomSolarRepository @Inject constructor(
    private val dao: SolarDao,
    private val demoRepository: FakeSolarRepository
) : SolarRepository {

    override fun observeSnapshot(): Flow<SolarSnapshot> =
        dao.observeSnapshot()
            .map { entity -> entity?.toDomain(dao.observeMonthlyHistory().first()) ?: demoRepository.snapshot() }
            .onStart {
                if (dao.observeSnapshot().first() == null) {
                    val demo = demoRepository.snapshot()
                    dao.saveSnapshot(demo.toEntity())
                    dao.replaceMonthlyHistory(demo.monthly.mapIndexed { index, row ->
                        row.toEntity(year = 2026, month = index + 1)
                    })
                }
            }

    override suspend fun refresh(): Result<SolarSnapshot> = runCatching {
        val snapshot = demoRepository.refresh().getOrThrow()
        dao.saveSnapshot(snapshot.toEntity())
        dao.replaceMonthlyHistory(snapshot.monthly.mapIndexed { index, row ->
            row.toEntity(year = 2026, month = index + 1)
        })
        snapshot
    }
}

internal fun SolarSnapshot.toEntity() = SolarSnapshotEntity(
    stationName = stationName,
    online = online,
    capacityKwp = capacityKwp,
    currentPowerKw = currentPowerKw,
    todayKwh = todayKwh,
    monthKwh = monthKwh,
    yearKwh = yearKwh,
    lifetimeKwh = lifetimeKwh,
    injectedKwh = injectedKwh,
    gridConsumptionKwh = gridConsumptionKwh,
    creditBalanceKwh = creditBalanceKwh,
    estimatedSavingsBrl = estimatedSavingsBrl,
    temperatureC = temperatureC,
    capturedAtEpochMillis = System.currentTimeMillis()
)

internal fun SolarSnapshotEntity.toDomain(history: List<MonthlyEnergyEntity>) = SolarSnapshot(
    stationName = stationName,
    online = online,
    capacityKwp = capacityKwp,
    currentPowerKw = currentPowerKw,
    todayKwh = todayKwh,
    monthKwh = monthKwh,
    yearKwh = yearKwh,
    lifetimeKwh = lifetimeKwh,
    injectedKwh = injectedKwh,
    gridConsumptionKwh = gridConsumptionKwh,
    creditBalanceKwh = creditBalanceKwh,
    estimatedSavingsBrl = estimatedSavingsBrl,
    temperatureC = temperatureC,
    monthly = history.map { it.toDomain() }
)

internal fun MonthlyEnergy.toEntity(year: Int, month: Int) = MonthlyEnergyEntity(
    year = year,
    month = month,
    generationKwh = generationKwh,
    gridConsumptionKwh = gridConsumptionKwh,
    injectedKwh = injectedKwh,
    creditBalanceKwh = creditBalanceKwh
)

internal fun MonthlyEnergyEntity.toDomain() = MonthlyEnergy(
    month = "%02d/%d".format(month, year),
    generationKwh = generationKwh,
    gridConsumptionKwh = gridConsumptionKwh,
    injectedKwh = injectedKwh,
    creditBalanceKwh = creditBalanceKwh
)
