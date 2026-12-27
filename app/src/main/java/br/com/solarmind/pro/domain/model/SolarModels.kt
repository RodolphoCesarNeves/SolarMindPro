package br.com.solarmind.pro.domain.model

data class SolarSnapshot(
    val stationName: String, val online: Boolean, val capacityKwp: Double,
    val currentPowerKw: Double, val todayKwh: Double, val monthKwh: Double,
    val yearKwh: Double, val lifetimeKwh: Double, val injectedKwh: Double,
    val gridConsumptionKwh: Double, val creditBalanceKwh: Double,
    val estimatedSavingsBrl: Double, val temperatureC: Double,
    val monthly: List<MonthlyEnergy>
)
data class MonthlyEnergy(
    val month: String, val generationKwh: Double,
    val gridConsumptionKwh: Double, val injectedKwh: Double,
    val creditBalanceKwh: Double
)
enum class GridConnection { MONOPHASIC, BIPHASIC, THREE_PHASE }
enum class RegulatoryClass { GD_I, GD_II, GD_III }
data class TariffConfig(
    val regulatoryClass: RegulatoryClass = RegulatoryClass.GD_II,
    val teBrlKwh: Double = 0.32, val tusdBrlKwh: Double = 0.48,
    val fioBBrlKwh: Double = 0.22, val icmsPercent: Double = 20.0,
    val pisPercent: Double = 0.8, val cofinsPercent: Double = 3.7,
    val icmsExemptionOnCompensatedEnergy: Boolean = false,
    val cipBrl: Double = 25.0, val additionalFlagBrlKwh: Double = 0.0,
    val connection: GridConnection = GridConnection.BIPHASIC,
    val fixedAvailabilityBrl: Double? = null, val art17BrlKwh: Double? = null
)
data class MonthlyBillingInput(
    val year: Int, val generationKwh: Double, val injectedKwh: Double,
    val gridConsumptionKwh: Double, val previousCreditsKwh: Double,
    val totalConsumptionKwh: Double
)
data class BillingResult(
    val selfConsumptionKwh: Double, val compensatedKwh: Double,
    val newCreditBalanceKwh: Double, val estimatedCreditAutonomyMonths: Double,
    val fioBChargeBrl: Double, val availabilityChargeBrl: Double,
    val uncompensatedEnergyChargeBrl: Double, val taxesBrl: Double,
    val cipBrl: Double, val estimatedBillBrl: Double,
    val estimatedSavingsBrl: Double, val fioBPercent: Double
)
