package br.com.solarmind.pro.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the daily energy ledger without deleting existing snapshots, bills or tariffs.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS daily_energy (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                date TEXT NOT NULL,
                source TEXT NOT NULL,
                generationKwh REAL NOT NULL,
                injectedKwh REAL NOT NULL,
                gridConsumptionKwh REAL,
                capturedAtEpochMillis INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_daily_energy_date_source ON daily_energy(date, source)"
        )
    }
}
