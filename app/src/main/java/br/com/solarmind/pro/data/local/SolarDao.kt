package br.com.solarmind.pro.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarDao {
    @Query("SELECT * FROM solar_snapshots WHERE id=1")
    fun observeSnapshot(): Flow<SolarSnapshotEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnapshot(snapshot: SolarSnapshotEntity)

    @Query("SELECT * FROM monthly_energy ORDER BY year, month")
    fun observeMonthlyHistory(): Flow<List<MonthlyEnergyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMonthlyHistory(rows: List<MonthlyEnergyEntity>)

    @Query("DELETE FROM monthly_energy")
    suspend fun clearMonthlyHistory()

    @Transaction
    suspend fun replaceMonthlyHistory(rows: List<MonthlyEnergyEntity>) {
        clearMonthlyHistory()
        saveMonthlyHistory(rows)
    }

    @Query("SELECT * FROM daily_energy WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun observeDailyEnergy(startDate: String, endDate: String): Flow<List<DailyEnergyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyEnergy(reading: DailyEnergyEntity): Long

    @Query("SELECT * FROM billing_records ORDER BY referenceYear DESC, referenceMonth DESC")
    fun observeBills(): Flow<List<BillingRecordEntity>>

    @Insert
    suspend fun insertBill(bill: BillingRecordEntity): Long

    @Query("SELECT * FROM tariff_settings WHERE id=1")
    fun observeTariff(): Flow<TariffSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTariff(tariff: TariffSettingsEntity)
}
