package br.com.solarmind.pro.core.preferences
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.solarDataStore by preferencesDataStore(name="solar_mind_preferences")
@Singleton
class SolarPreferences @Inject constructor(@ApplicationContext private val context:Context){
 private val demoKey=booleanPreferencesKey("demo_mode")
 private val darkKey=booleanPreferencesKey("dark_theme")
 private val stationKey=stringPreferencesKey("selected_station_code")
 val demoMode:Flow<Boolean> = context.solarDataStore.data.map{it[demoKey] ?: true}
 val darkTheme:Flow<Boolean?> = context.solarDataStore.data.map{it[darkKey]}
 val selectedStationCode:Flow<String?> = context.solarDataStore.data.map{it[stationKey]}
 suspend fun setDemoMode(enabled:Boolean){context.solarDataStore.edit{it[demoKey]=enabled}}
 suspend fun setDarkTheme(enabled:Boolean){context.solarDataStore.edit{it[darkKey]=enabled}}
 suspend fun setSelectedStation(code:String?){context.solarDataStore.edit{if(code.isNullOrBlank())it.remove(stationKey) else it[stationKey]=code}}
}
