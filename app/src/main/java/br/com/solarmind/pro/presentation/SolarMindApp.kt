package br.com.solarmind.pro.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarmind.pro.core.preferences.SolarPreferences
import br.com.solarmind.pro.data.repository.SolarRepository
import br.com.solarmind.pro.domain.model.SolarSnapshot
import br.com.solarmind.pro.presentation.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
 private val repository:SolarRepository,
 private val preferences:SolarPreferences
):ViewModel(){
 val snapshot=repository.observeSnapshot().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),null)
 val demoMode=preferences.demoMode.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),true)
 val darkTheme=preferences.darkTheme.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),null)
 fun setDemoMode(enabled:Boolean){viewModelScope.launch{preferences.setDemoMode(enabled)}}
 fun setDarkTheme(enabled:Boolean){viewModelScope.launch{preferences.setDarkTheme(enabled)}}
}

@Composable
fun SolarMindApp(vm:DashboardViewModel=hiltViewModel()){
 val snapshot by vm.snapshot.collectAsState()
 val demo by vm.demoMode.collectAsState()
 val savedDark by vm.darkTheme.collectAsState()
 val systemDark= androidx.compose.foundation.isSystemInDarkTheme()
 var selected by remember{mutableIntStateOf(0)}
 SolarMindTheme(darkTheme=savedDark ?: systemDark){
  val labels=listOf("Início","Análises","Fatura","Config.")
  Scaffold(containerColor=MaterialTheme.colorScheme.background,bottomBar={
   NavigationBar{
    val icons=listOf(Icons.Default.Home,Icons.Default.Insights,Icons.Default.ElectricMeter,Icons.Default.Settings)
    labels.forEachIndexed { i, label -> NavigationBarItem(selected = selected == i, onClick = { selected = i }, icon = { Icon(icons[i], label) }, label = { Text(label) }) }
   }
  }){padding->
   when(selected){
    0->DashboardScreen(snapshot,demo,Modifier.padding(padding))
    1->AnalyticsScreen(snapshot,Modifier.padding(padding))
    2->BillingScreen(Modifier.padding(padding))
    else->SettingsScreen(demo,savedDark ?: systemDark,vm::setDemoMode,vm::setDarkTheme,Modifier.padding(padding))
   }
  }
 }
}

@Composable
private fun DashboardScreen(data:SolarSnapshot?,demo:Boolean,modifier:Modifier=Modifier){
 LazyColumn(modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(top=22.dp,bottom=24.dp)){
  item{Row(verticalAlignment=Alignment.CenterVertically){
   Column(Modifier.weight(1f)){Text("SolarMind Pro",fontSize=27.sp,fontWeight=FontWeight.Bold);Text(data?.stationName ?: "Carregando usina...",color=Muted)}
   AssistChip(onClick={},label={Text("DADOS DEMONSTRATIVOS")},leadingIcon={Icon(Icons.Default.Bolt,null)})
  }}
  item{Card(shape=RoundedCornerShape(24.dp)){Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
   Text(if(data?.online==true)"● ONLINE" else "● OFFLINE",color=if(data?.online==true)SolarGreen else SolarCoral)
   Spacer(Modifier.height(14.dp))
   Box(contentAlignment=Alignment.Center,modifier=Modifier.size(190.dp)){
    CircularProgressIndicator(progress={((data?.currentPowerKw?:0.0)/(data?.capacityKwp?:1.0)).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxSize(),strokeWidth=13.dp,trackColor=MaterialTheme.colorScheme.surfaceVariant,color=SolarGreen)
    Column(horizontalAlignment=Alignment.CenterHorizontally){Text("%.2f".format(data?.currentPowerKw?:0.0),fontSize=34.sp,fontWeight=FontWeight.Bold);Text("kW de %.2f kWp".format(data?.capacityKwp?:0.0),color=Muted,fontSize=12.sp)}
   }
   Text("Potência instantânea",color=Muted,fontSize=12.sp)
  }}}
  item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
   MetricCard("GERAÇÃO HOJE","%.1f kWh".format(data?.todayKwh?:0.0),SolarGreen,Modifier.weight(1f))
   MetricCard("GERAÇÃO MÊS","%.1f kWh".format(data?.monthKwh?:0.0),SolarAmber,Modifier.weight(1f))
  }}
  item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
   MetricCard("ECONOMIA ESTIMADA","R$ %.2f".format(data?.estimatedSavingsBrl?:0.0),SolarGreen,Modifier.weight(1f))
   MetricCard("CRÉDITOS","%.1f kWh".format(data?.creditBalanceKwh?:0.0),SolarCyan,Modifier.weight(1f))
  }}
  item{Card{Column(Modifier.padding(18.dp)){
   Text("FLUXO DE ENERGIA",fontWeight=FontWeight.Bold);Spacer(Modifier.height(12.dp))
   FlowLine("☀ Geração",data?.monthKwh?:0.0,SolarGreen)
   FlowLine("⌂ Injetada na rede",data?.injectedKwh?:0.0,SolarCyan)
   FlowLine("↘ Consumo da rede",data?.gridConsumptionKwh?:0.0,SolarCoral)
  }}}
  item{Card{Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically){
   Icon(Icons.Default.Bolt,null,tint=SolarAmber);Spacer(Modifier.width(12.dp))
   Column{Text("Saúde do inversor",fontWeight=FontWeight.SemiBold);Text("Temperatura informada: %.1f °C".format(data?.temperatureC?:0.0),color=Muted,fontSize=12.sp)}
  }}}
 }
}
@Composable private fun MetricCard(title:String,value:String,color:Color,modifier:Modifier=Modifier){
 Card(modifier,shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(16.dp)){
  Text(title,color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));Text(value,color=color,fontSize=20.sp,fontWeight=FontWeight.Bold)
 }}
}
@Composable private fun FlowLine(label:String,value:Double,color:Color){
 Row(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
  Text(label,Modifier.weight(1f),fontSize=13.sp);Text("%.1f kWh".format(value),color=color,fontWeight=FontWeight.SemiBold)
 }
}
@Composable private fun AnalyticsScreen(data:SolarSnapshot?,modifier:Modifier=Modifier){
 LazyColumn(modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  item{Text("Análises energéticas",fontSize=25.sp,fontWeight=FontWeight.Bold)}
  item{Card{Column(Modifier.padding(18.dp)){
   Text("Geração mensal",fontWeight=FontWeight.Bold);Spacer(Modifier.height(16.dp))
   data?.monthly.orEmpty().forEach{m->
    Row(verticalAlignment=Alignment.CenterVertically){
     Text(m.month,Modifier.width(42.dp),color=Muted,fontSize=12.sp)
     LinearProgressIndicator(progress={(m.generationKwh/700.0).toFloat().coerceIn(0f,1f)},modifier=Modifier.weight(1f).height(10.dp),color=SolarGreen)
     Text("%.0f".format(m.generationKwh),Modifier.width(48.dp),fontSize=12.sp)
    };Spacer(Modifier.height(10.dp))
   }
  }}}
  item{Text("A série demonstrativa é ilustrativa. Gráficos comparativos avançados serão adicionados após validação da persistência histórica.",color=Muted)}
 }
}
@Composable private fun BillingPlaceholderScreen(modifier:Modifier=Modifier){
 Column(modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Text("Fatura & Fio B",fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Auditoria energética",color=Muted)
  MetricCard("REGRA DE TRANSIÇÃO · 2026","60% do Fio B",SolarCoral,Modifier.fillMaxWidth())
  Text("A calculadora de domínio está disponível para testes unitários. Cadastro de fatura, tarifas e memória de cálculo detalhada ainda serão conectados nesta tela.",color=Muted)
 }
}
@Composable private fun SettingsScreen(demo:Boolean,dark:Boolean,onDemoChange:(Boolean)->Unit,onDarkChange:(Boolean)->Unit,modifier:Modifier=Modifier){
 var baseUrl by remember{mutableStateOf("https://la5.fusionsolar.huawei.com/")}
 var username by remember{mutableStateOf("")}
 var systemCode by remember{mutableStateOf("")}
 Column(modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Text("Configurações",fontSize=25.sp,fontWeight=FontWeight.Bold)
  Text("Aparência",fontWeight=FontWeight.SemiBold)
  Row(verticalAlignment=Alignment.CenterVertically){Text("Tema escuro",Modifier.weight(1f));Switch(dark,onDarkChange)}
  Divider()
  Text("Huawei FusionSolar Northbound",fontWeight=FontWeight.SemiBold)
  OutlinedTextField(value=baseUrl,onValueChange={baseUrl=it},label={Text("URL base")},modifier=Modifier.fillMaxWidth(),singleLine=true)
  OutlinedTextField(value=username,onValueChange={username=it},label={Text("Usuário Northbound")},modifier=Modifier.fillMaxWidth(),singleLine=true)
  OutlinedTextField(value=systemCode,onValueChange={systemCode=it},label={Text("SystemCode / senha de API")},modifier=Modifier.fillMaxWidth(),singleLine=true)
  Text("Não salve credenciais no Git. O fluxo de autenticação segura e teste real de conexão ainda não está habilitado nesta versão.",color=Muted,fontSize=12.sp)
  Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Modo demonstração");Text("A integração Huawei real ainda não está habilitada.",color=Muted,fontSize=12.sp)};Switch(checked=true,onCheckedChange={},enabled=false)}
  Button(onClick={},enabled=false,modifier=Modifier.fillMaxWidth()){Text("Testar conexão — integração pendente")}
 }
}
