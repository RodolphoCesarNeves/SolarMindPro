package br.com.solarmind.pro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SolarSnapshotEntity::class,
        MonthlyEnergyEntity::class,
        BillingRecordEntity::class,
        TariffSettingsEntity::class,
        DailyEnergyEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class SolarDatabase : RoomDatabase() {
    abstract fun solarDao(): SolarDao
}
