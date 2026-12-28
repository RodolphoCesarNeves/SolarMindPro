package br.com.solarmind.pro.data.repository

import br.com.solarmind.pro.data.local.MonthlyEnergyEntity
import br.com.solarmind.pro.data.local.SolarDao
import br.com.solarmind.pro.data.local.SolarSnapshotEntity
import br.com.solarmind.pro.domain.model.MonthlyEnergy
import br.com.solarmind.pro.domain.model.SolarSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository de produção: só expõe leituras persistidas de uma fonte real.
 * Não cria snapshots nem histórico de demonstração automaticamente.
 */
@Singleton
class RoomSolarRepository @Inject constructor(
    private val dao: SolarDao
) : SolarRepository {

    override fun observeSnapshot(): Flow<SolarSnapshot?> =
        combine(dao.observeSnapshot(), dao.observeMonthlyHistory()) { entity, history ->
            entity?.toDomain(history)
        }

    override suspend fun refresh(): Result<SolarSnapshot?> =
        Result.failure(IllegalStateException(
            "Nenhuma fonte Huawei local foi configurada. Nenhum dado foi atualizado."
        ))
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
