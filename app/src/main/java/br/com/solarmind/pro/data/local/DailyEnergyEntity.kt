package br.com.solarmind.pro.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * One daily aggregate. source must be INVERTER_LOCAL, MANUAL or ENERGISA_PDF.
 * Date uses ISO-8601 (yyyy-MM-dd) in the plant's local timezone.
 */
@Entity(
    tableName = "daily_energy",
    indices = [Index(value = ["date", "source"], unique = true)]
)
data class DailyEnergyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val source: String,
    val generationKwh: Double,
    val injectedKwh: Double,
    val gridConsumptionKwh: Double?,
    val capturedAtEpochMillis: Long
) {
    init {
        require(runCatching { LocalDate.parse(date) }.isSuccess) { "Date must be a valid ISO calendar date" }
        require(source in ALLOWED_SOURCES) { "Unknown daily energy source" }
        require(generationKwh.isFinite() && generationKwh >= 0.0) { "Invalid generation" }
        require(injectedKwh.isFinite() && injectedKwh >= 0.0) { "Invalid injection" }
        require(injectedKwh <= generationKwh) { "Injection cannot exceed generation" }
        require(gridConsumptionKwh == null || (gridConsumptionKwh.isFinite() && gridConsumptionKwh >= 0.0)) {
            "Invalid grid consumption"
        }
        require(capturedAtEpochMillis > 0L) { "Capture timestamp must be positive" }
    }

    companion object {
        val ALLOWED_SOURCES = setOf("INVERTER_LOCAL", "MANUAL", "ENERGISA_PDF")
    }
}
