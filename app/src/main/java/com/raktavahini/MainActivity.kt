package com.raktavahini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.raktavahini.data.DonorRepository
import com.raktavahini.data.SessionManager
import com.raktavahini.ui.screens.MainScreen
import com.raktavahini.ui.theme.RaktaVahiniTheme
import com.raktavahini.ui.viewmodels.MainViewModel
import com.raktavahini.ui.viewmodels.MainViewModelFactory
import com.raktavahini.utils.NotificationHelper
import com.raktavahini.data.local.EmergencyAlert

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repository = DonorRepository()
        val sessionManager = SessionManager(applicationContext)
        val factory = MainViewModelFactory(repository, sessionManager)
        
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
        
        val notificationHelper = NotificationHelper(this)
        
        // Start listening for real-time broadcasts
        viewModel.startEmergencyListener { alert ->
            notificationHelper.showEmergencyNotification(
                alert.bloodGroup,
                alert.urgency,
                alert.latitude,
                alert.longitude
            )
        }

        setContent {
            RaktaVahiniTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val startDest = if (sessionManager.isLoggedIn()) "dashboard" else "login"
                    MainScreen(navController = navController, viewModel = viewModel, startDestination = startDest)
                }
            }
        }
    }
}
