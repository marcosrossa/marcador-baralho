package com.marcadorbaralho.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcadorbaralho.app.ui.navigation.AppNavGraph
import com.marcadorbaralho.app.ui.theme.AppThemeMode
import com.marcadorbaralho.app.ui.theme.MarcadorBaralhoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MarcadorApplication
        setContent {
            val themeMode by app.themePreferences.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            MarcadorBaralhoTheme(darkTheme = darkTheme) {
                AppNavGraph(
                    repository = app.repository,
                    themeMode = themeMode,
                    onCycleTheme = app.themePreferences::cycleThemeMode
                )
            }
        }
    }
}
