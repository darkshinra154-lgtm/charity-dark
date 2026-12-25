package com.example.whatsapp

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.whatsapp.presentation.navigation.WhatsAppNavigationSystem
import com.example.whatsapp.presentation.viewmodels.ThemeViewModel
import com.example.whatsapp.ui.theme.WhatsappTheme
import com.example.whatsapp.util.configureAppCheck
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val arabicLocale = Locale.Builder().setLanguage("ar").build()
        Locale.setDefault(arabicLocale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(arabicLocale)
        config.setLayoutDirection(arabicLocale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()

            WhatsappTheme(darkTheme = isDarkMode) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WhatsAppNavigationSystem()
                }
            }
        }
    }
}
