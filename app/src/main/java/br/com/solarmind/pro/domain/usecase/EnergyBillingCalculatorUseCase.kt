package br.com.solarmind.pro.domain.usecase
import br.com.solarmind.pro.domain.model.*
import kotlin.math.max
import kotlin.math.min

/**
 * Estimativa preliminar. Não substitui memória de cálculo da distribuidora.
 * A tributação, disponibilidade e regras específicas precisam ser parametrizadas por UF/concessionária.
 */
class EnergyBillingCalculatorUseCase {
    fun fioBPercent(regulatoryClass: RegulatoryClass, year: Int): Double =
        when (regulatoryClass) {
            RegulatoryClass.GD_I -> 0.0 // Somente se o enquadramento do art. 26 estiver comprovado.
            RegulatoryClass.GD_II -> when (year) {
                2023 -> .15; 2024 -> .30; 2025 -> .45; 2026 -> .60
                2027 -> .75; 2028 -> .90
                else -> 1.0 // Placeholder: 2029+ exige cálculo conforme art. 17, não percentual universal.
            }
            RegulatoryClass.GD_III -> 1.0 // Modelo incompleto: exige componentes adicionais do art. 27, §1º.
        }

    fun calculate(input: MonthlyBillingInput, tariff: TariffConfig): BillingResult {
        require(input.year in 2000..2100) { "Ano de referência inválido." }

        val energyInputs = listOf(
            input.generationKwh, input.injectedKwh, input.gridConsumptionKwh,
            input.previousCreditsKwh, input.totalConsumptionKwh
        )
        require(energyInputs.all { it.isFinite() && it >= 0.0 }) {
            "Os valores de energia devem ser finitos e não negativos."
        }
        require(input.injectedKwh <= input.generationKwh) {
            "A energia injetada não pode superar a geração informada."
        }

        val tariffValues = listOf(
            tariff.teBrlKwh, tariff.tusdBrlKwh, tariff.fioBBrlKwh,
            tariff.cipBrl, tariff.additionalFlagBrlKwh
        )
        require(tariffValues.all { it.isFinite() && it >= 0.0 }) {
            "Tarifas, bandeiras e CIP devem ser finitos e não negativos."
        }
        require(listOf(tariff.icmsPercent, tariff.pisPercent, tariff.cofinsPercent)
            .all { it.isFinite() && it in 0.0..100.0 }) {
            "As alíquotas de tributos devem estar entre 0% e 100%."
        }
        require(tariff.fixedAvailabilityBrl == null ||
            (tariff.fixedAvailabilityBrl.isFinite() && tariff.fixedAvailabilityBrl >= 0.0)) {
            "O custo fixo de disponibilidade deve ser finito e não negativo."
        }
        require(tariff.art17BrlKwh == null ||
            (tariff.art17BrlKwh.isFinite() && tariff.art17BrlKwh >= 0.0)) {
            "O componente do art. 17 deve ser finito e não negativo."
        }

        // Autoconsumo simultâneo: geração que não foi injetada na rede.
        val selfUse = max(0.0, input.generationKwh - input.injectedKwh)
        // Energia injetada + saldo transportado do ciclo anterior.
        val available = input.injectedKwh + input.previousCreditsKwh
        // Créditos nunca podem exceder o consumo de rede nem o saldo disponível.
        val compensated = min(input.gridConsumptionKwh, available)
        val balance = max(0.0, available - compensated)
        val autonomy = if (input.gridConsumptionKwh > 0) balance / input.gridConsumptionKwh else 0.0

        val fioPercent = fioBPercent(tariff.regulatoryClass, input.year)
        val fioB = compensated * tariff.fioBBrlKwh * fioPercent

        val minimumKwh = when (tariff.connection) {
            GridConnection.MONOPHASIC -> 30.0
            GridConnection.BIPHASIC -> 50.0
            GridConnection.THREE_PHASE -> 100.0
        }
        val availability = tariff.fixedAvailabilityBrl
            ?: minimumKwh * (tariff.teBrlKwh + tariff.tusdBrlKwh)

        val nonCompensated = max(0.0, input.gridConsumptionKwh - compensated)
        val fullEnergy = nonCompensated *
            (tariff.teBrlKwh + tariff.tusdBrlKwh + tariff.additionalFlagBrlKwh)

        // Bases tributáveis simplificadas; isenção de ICMS depende da legislação estadual aplicável.
        val icmsBase = if (tariff.icmsExemptionOnCompensatedEnergy) fullEnergy
            else fullEnergy + compensated * tariff.teBrlKwh
        val icms = icmsBase * tariff.icmsPercent / 100.0
        val pis = (fullEnergy + fioB) * tariff.pisPercent / 100.0
        val cofins = (fullEnergy + fioB) * tariff.cofinsPercent / 100.0
        val taxes = icms + pis + cofins

        // O custo mínimo funciona como piso, não como parcela a somar cegamente ao Fio B.
        val energyNetwork = max(availability, fullEnergy + fioB)
        val bill = energyNetwork + taxes + tariff.cipBrl
        val baseline = input.totalConsumptionKwh *
            (tariff.teBrlKwh + tariff.tusdBrlKwh + tariff.additionalFlagBrlKwh) + tariff.cipBrl
        val savings = max(0.0, baseline - bill)

        return BillingResult(selfUse, compensated, balance, autonomy, fioB, availability,
            fullEnergy, taxes, tariff.cipBrl, bill, savings, fioPercent)
    }
}
