package com.mahilashakti.unnati.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahilashakti.unnati.BuildConfig
import com.mahilashakti.unnati.data.AppDatabase
import com.mahilashakti.unnati.network.GeminiService
import com.mahilashakti.unnati.ui.screens.MainScreen
import com.mahilashakti.unnati.ui.theme.MahilaShaktiUnnatiTheme
import com.mahilashakti.unnati.viewmodel.FinanceViewModel
import com.mahilashakti.unnati.viewmodel.FinanceViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dao = AppDatabase.getDatabase(applicationContext).financeDao()
        val geminiService = GeminiService(BuildConfig.GEMINI_API_KEY)

        setContent {
            MahilaShaktiUnnatiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: FinanceViewModel = viewModel(
                        factory = FinanceViewModelFactory(dao)
                    )
                    MainScreen(viewModel = viewModel, geminiService = geminiService)
                }
            }
        }
    }
}
