package com.marcadorbaralho.app

import android.app.Application
import com.marcadorbaralho.app.data.local.AppDatabase
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.ui.theme.ThemePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MarcadorApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: CardGameRepository by lazy { CardGameRepository(database) }
    val themePreferences: ThemePreferences by lazy { ThemePreferences(this) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureDefaultCatalogSeeded()
        }
    }
}
