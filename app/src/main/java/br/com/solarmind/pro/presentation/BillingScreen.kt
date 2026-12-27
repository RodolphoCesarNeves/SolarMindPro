package br.com.solarmind.pro.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarmind.pro.data.local.BillingRecordEntity
import br.com.solarmind.pro.data.local.SolarDao
import br.com.solarmind.pro.data.local.TariffSettingsEntity
import br.com.solarmind.pro.domain.model.BillingResult
import br.com.solarmind.pro.domain.model.GridConnection
import br.com.solarmind.pro.domain.model.MonthlyBillingInput
import br.com.solarmind.pro.domain.model.RegulatoryClass
import br.com.solarmind.pro.domain.model.TariffConfig
import br.com.solarmind.pro.domain.usecase.EnergyBillingCalculatorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class BillingViewModel @Inject constructor(
    private val dao: SolarDao,
    private val calculator: EnergyBillingCalculatorUseCase
) : ViewModel() {
    val bills = dao.observeBills().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val tariff = dao.observeTariff().map { it?.toDomain() ?: TariffConfig() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TariffConfig())

    var result = kotlinx.coroutines.flow.MutableStateFlow<BillingResult?>(null)
        private set
    var error = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
        private set

    fun calculateAndSave(
        year: Int, month: Int, generation: Double, injected: Double,
        gridConsumption: Double, previousCredits: Double, totalConsumption: Double,
        config: TariffConfig
    ) {
        viewModelScope.launch {
            error.value = null
            result.value = null
            try {
                require(month in 1..12) { "Mês de referência inválido." }
                val input = MonthlyBillingInput(
                    year, generation, injected, gridConsumption, previousCredits, totalConsumption
                )
                val calculated = calculator.calculate(input, config)
                dao.saveTariff(config.toEntity())
                dao.insertBill(
                    BillingRecordEntity(
                        referenceYear = year,
                        referenceMonth = month,
                        generationKwh = generation,
                        injectedKwh = injected,
                        gridConsumptionKwh = gridConsumption,
                        previousCreditsKwh = previousCredits,
                        totalConsumptionKwh = totalConsumption,
                        estimatedBillBrl = calculated.estimatedBillBrl,
                        estimatedSavingsBrl = calculated.estimatedSavingsBrl,
                        createdAtEpochMillis = System.currentTimeMillis()
                    )
                )
                result.value = calculated
            } catch (exception: IllegalArgumentException) {
                error.value = exception.message ?: "Confira os valores informados."
            } catch (exception: Exception) {
                error.value = "Não foi possível salvar a simulação. Tente novamente."
            }
        }
    }
}

private fun TariffSettingsEntity.toDomain() = TariffConfig(
    regulatoryClass = runCatching { RegulatoryClass.valueOf(regulatoryClass) }.getOrDefault(RegulatoryClass.GD_II),
    teBrlKwh = teBrlKwh,
    tusdBrlKwh = tusdBrlKwh,
    fioBBrlKwh = fioBBrlKwh,
    icmsPercent = icmsPercent,
    pisPercent = pisPercent,
    cofinsPercent = cofinsPercent,
    icmsExemptionOnCompensatedEnergy = icmsExemption,
    cipBrl = cipBrl,
    additionalFlagBrlKwh = additionalFlagBrlKwh,
    connection = runCatching { GridConnection.valueOf(connection) }.getOrDefault(GridConnection.BIPHASIC),
    fixedAvailabilityBrl = fixedAvailabilityBrl
)

private fun TariffConfig.toEntity() = TariffSettingsEntity(
    regulatoryClass = regulatoryClass.name,
    teBrlKwh = teBrlKwh,
    tusdBrlKwh = tusdBrlKwh,
    fioBBrlKwh = fioBBrlKwh,
    icmsPercent = icmsPercent,
    pisPercent = pisPercent,
    cofinsPercent = cofinsPercent,
    icmsExemption = icmsExemptionOnCompensatedEnergy,
    cipBrl = cipBrl,
    additionalFlagBrlKwh = additionalFlagBrlKwh,
    connection = connection.name,
    fixedAvailabilityBrl = fixedAvailabilityBrl
)

@Composable
fun BillingScreen(
    modifier: Modifier = Modifier,
    vm: BillingViewModel = hiltViewModel()
) {
    val savedTariff by vm.tariff.collectAsState()
    val bills by vm.bills.collectAsState()
    val result by vm.result.collectAsState()
    val error by vm.error.collectAsState()

    var year by remember { mutableStateOf("2026") }
    var month by remember { mutableStateOf("12") }
    var generation by remember { mutableStateOf("500") }
    var injected by remember { mutableStateOf("400") }
    var grid by remember { mutableStateOf("250") }
    var credits by remember { mutableStateOf("100") }
    var total by remember { mutableStateOf("600") }
    var te by remember(savedTariff) { mutableStateOf(savedTariff.teBrlKwh.toString()) }
    var tusd by remember(savedTariff) { mutableStateOf(savedTariff.tusdBrlKwh.toString()) }
    var fioB by remember(savedTariff) { mutableStateOf(savedTariff.fioBBrlKwh.toString()) }
    var cip by remember(savedTariff) { mutableStateOf(savedTariff.cipBrl.toString()) }
    var icms by remember(savedTariff) { mutableStateOf(savedTariff.icmsPercent.toString()) }
    var pis by remember(savedTariff) { mutableStateOf(savedTariff.pisPercent.toString()) }
    var cofins by remember(savedTariff) { mutableStateOf(savedTariff.cofinsPercent.toString()) }
    var regulatoryClass by remember(savedTariff) { mutableStateOf(savedTariff.regulatoryClass) }

    fun number(value: String): Double? = value.trim().replace(",", ".").toDoubleOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Fatura & Fio B", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Simulação e histórico salvos no dispositivo", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dados da fatura", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Field("Ano", year, { year = it }, Modifier.weight(1f))
                        Field("Mês (1–12)", month, { month = it }, Modifier.weight(1f))
                    }
                    Field("Consumo total (kWh)", total, { total = it })
                    Field("Geração (kWh)", generation, { generation = it })
                    Field("Energia injetada (kWh)", injected, { injected = it })
                    Field("Consumo da rede (kWh)", grid, { grid = it })
                    Field("Créditos anteriores (kWh)", credits, { credits = it })
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tarifas e enquadramento", fontWeight = FontWeight.SemiBold)
                    Text("Classe regulatória", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RegulatoryClass.values().forEach { option ->
                            FilterChip(
                                selected = regulatoryClass == option,
                                onClick = { regulatoryClass = option },
                                label = { Text(option.name.replace("_", " ")) }
                            )
                        }
                    }
                    Field("TE (R$/kWh)", te, { te = it })
                    Field("TUSD (R$/kWh)", tusd, { tusd = it })
                    Field("Fio B (R$/kWh)", fioB, { fioB = it })
                    Field("ICMS (%)", icms, { icms = it })
                    Field("PIS (%)", pis, { pis = it })
                    Field("COFINS (%)", cofins, { cofins = it })
                    Field("CIP (R$)", cip, { cip = it })
                    Text("A estimativa não substitui a memória oficial da distribuidora. Informe tarifas e tributos conforme sua fatura.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Button(
                onClick = {
                    val values = listOf(year.toIntOrNull()?.toDouble(), month.toIntOrNull()?.toDouble(),
                        number(generation), number(injected), number(grid), number(credits), number(total),
                        number(te), number(tusd), number(fioB), number(icms), number(pis), number(cofins), number(cip))
                    if (values.any { it == null }) {
                        // Reuse the validation message area for malformed numeric input.
                        vm.calculateAndSave(0, 0, -1.0, 0.0, 0.0, 0.0, 0.0, TariffConfig())
                    } else {
                        val config = savedTariff.copy(
                            regulatoryClass = regulatoryClass,
                            teBrlKwh = number(te)!!,
                            tusdBrlKwh = number(tusd)!!,
                            fioBBrlKwh = number(fioB)!!,
                            icmsPercent = number(icms)!!,
                            pisPercent = number(pis)!!,
                            cofinsPercent = number(cofins)!!,
                            cipBrl = number(cip)!!
                        )
                        vm.calculateAndSave(
                            year.toInt(), month.toInt(), number(generation)!!, number(injected)!!,
                            number(grid)!!, number(credits)!!, number(total)!!, config
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Calcular e salvar fatura") }
        }
        if (error != null) {
            item { Text(error!!, color = MaterialTheme.colorScheme.error) }
        }
        if (result != null) {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Memória de cálculo estimada", fontWeight = FontWeight.Bold)
                        ResultLine("Energia autoconsumida", "%.2f kWh".format(result!!.selfConsumptionKwh))
                        ResultLine("Energia compensada", "%.2f kWh".format(result!!.compensatedKwh))
                        ResultLine("Novo saldo de créditos", "%.2f kWh".format(result!!.newCreditBalanceKwh))
                        ResultLine("Cobrança de Fio B", money(result!!.fioBChargeBrl))
                        ResultLine("Disponibilidade", money(result!!.availabilityChargeBrl))
                        ResultLine("Tributos estimados", money(result!!.taxesBrl))
                        ResultLine("Economia estimada", money(result!!.estimatedSavingsBrl))
                        Text("Total estimado: " + money(result!!.estimatedBillBrl), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text("Histórico de simulações", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        if (bills.isEmpty()) {
            item { Text("Nenhuma fatura salva ainda.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(bills, key = { it.id }) { bill ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("%02d/%d".format(bill.referenceMonth, bill.referenceYear), fontWeight = FontWeight.SemiBold)
                        ResultLine("Conta estimada", money(bill.estimatedBillBrl))
                        ResultLine("Economia estimada", money(bill.estimatedSavingsBrl))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun Field(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) },
        modifier = modifier.fillMaxWidth(), singleLine = true
    )
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

private fun money(value: Double): String =
    String.format(Locale("pt", "BR"), "R$ %.2f", value)
