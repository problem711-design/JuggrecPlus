package app.juggrecplus

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.juggrecplus.data.JuggrecRepository
import app.juggrecplus.data.local.AppDatabase
import app.juggrecplus.data.local.AppThemeMode
import app.juggrecplus.data.local.ThemePreferences
import app.juggrecplus.ui.JuggrecApp
import app.juggrecplus.ui.state.JuggrecViewModel
import app.juggrecplus.ui.theme.JuggrecTheme

class MainActivity : ComponentActivity() {
    private val viewModel: JuggrecViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val themePrefs = ThemePreferences(applicationContext)
        JuggrecViewModel.factory(JuggrecRepository(db), themePrefs)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val isDark = themeMode == AppThemeMode.DARK

            LaunchedEffect(isDark) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    )
                }
            }

            JuggrecTheme(darkTheme = isDark) {
                JuggrecApp(viewModel = viewModel)
            }
        }
    }
}
