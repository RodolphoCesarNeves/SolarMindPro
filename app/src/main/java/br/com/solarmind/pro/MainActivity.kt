package br.com.solarmind.pro
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import br.com.solarmind.pro.presentation.SolarMindApp
import br.com.solarmind.pro.presentation.theme.SolarMindTheme
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SolarMindTheme { SolarMindApp() } }
    }
}
