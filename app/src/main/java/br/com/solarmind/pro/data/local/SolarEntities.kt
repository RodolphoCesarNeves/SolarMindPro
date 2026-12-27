package br.com.solarmind.pro.data.local
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(tableName="solar_snapshots")
data class SolarSnapshotEntity(
 @PrimaryKey val id:Int=1, val stationName:String, val online:Boolean,
 val capacityKwp:Double, val currentPowerKw:Double, val todayKwh:Double,
 val monthKwh:Double, val yearKwh:Double, val lifetimeKwh:Double,
 val injectedKwh:Double, val gridConsumptionKwh:Double,
 val creditBalanceKwh:Double, val estimatedSavingsBrl:Double,
 val temperatureC:Double, val capturedAtEpochMillis:Long
)
@Entity(tableName="monthly_energy", indices=[Index(value=["year","month"], unique=true)])
data class MonthlyEnergyEntity(
 @PrimaryKey(autoGenerate=true) val id:Long=0,
 val year:Int, val month:Int, val generationKwh:Double,
 val gridConsumptionKwh:Double, val injectedKwh:Double,
 val creditBalanceKwh:Double
)
@Entity(tableName="billing_records")
data class BillingRecordEntity(
 @PrimaryKey(autoGenerate=true) val id:Long=0,
 val referenceYear:Int, val referenceMonth:Int,
 val generationKwh:Double, val injectedKwh:Double,
 val gridConsumptionKwh:Double, val previousCreditsKwh:Double,
 val totalConsumptionKwh:Double, val estimatedBillBrl:Double,
 val estimatedSavingsBrl:Double, val createdAtEpochMillis:Long
)
@Entity(tableName="tariff_settings")
data class TariffSettingsEntity(
 @PrimaryKey val id:Int=1, val regulatoryClass:String,
 val teBrlKwh:Double, val tusdBrlKwh:Double, val fioBBrlKwh:Double,
 val icmsPercent:Double, val pisPercent:Double, val cofinsPercent:Double,
 val icmsExemption:Boolean, val cipBrl:Double, val additionalFlagBrlKwh:Double,
 val connection:String, val fixedAvailabilityBrl:Double?
)
