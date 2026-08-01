package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.auth.SplashScreen
import com.example.ui.screens.auth.BannedScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.NotificationHelper
import com.example.util.UnityAdsManager
import com.example.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            NotificationHelper.createNotificationChannel(applicationContext)
            NotificationHelper.startRealtimeMatchListener(applicationContext)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Unity Ads SDK smoothly
        try {
            UnityAdsManager.initialize(applicationContext)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "UnityAds init error: ${e.message}")
        }
        
        // Setup Notification Channel & Listener
        try {
            NotificationHelper.createNotificationChannel(applicationContext)
            NotificationHelper.startRealtimeMatchListener(applicationContext)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "NotificationHelper init error: ${e.message}")
        }
        
        // Ask for Notification Permission on launch for Android 13+ (API 33+)
        try {
            checkAndRequestNotificationPermission()
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Permission check error: ${e.message}")
        }
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()

                    NavHost(navController = navController, startDestination = Screen.Splash.route) {
                        composable(Screen.Splash.route) {
                            SplashScreen(navController, authViewModel)
                        }
                        composable(Screen.Login.route) {
                            LoginScreen(navController, authViewModel)
                        }
                        composable(Screen.Register.route) {
                            RegisterScreen(navController, authViewModel)
                        }
                        composable(Screen.Banned.route) {
                            BannedScreen(authViewModel)
                        }
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(navController, authViewModel)
                        }
                        composable(Screen.AdminDashboard.route) {
                            com.example.ui.screens.admin.AdminDashboardScreen(navController)
                        }
                        composable("admin_category") {
                            com.example.ui.screens.admin.AdminCategoryScreen(navController)
                        }
                        composable("admin_match") {
                            com.example.ui.screens.admin.AdminMatchScreen(navController)
                        }
                        composable("admin_user") {
                            com.example.ui.screens.admin.AdminUserScreen(navController)
                        }
                        composable("admin_slider") {
                            com.example.ui.screens.admin.AdminSliderScreen(navController)
                        }
                        composable("admin_wallet") {
                            com.example.ui.screens.admin.AdminWalletScreen(navController)
                        }
                        composable("settings") {
                            com.example.ui.screens.settings.SettingsScreen(navController, authViewModel)
                        }
                        composable(
                            route = Screen.MatchDetail.route,
                            arguments = listOf(androidx.navigation.navArgument("matchId") { type = androidx.navigation.NavType.StringType })
                        ) { backStackEntry ->
                            val matchId = backStackEntry.arguments?.getString("matchId") ?: ""
                            com.example.ui.screens.dashboard.MatchDetailScreen(navController, matchId)
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(permission)
            }
        }
    }
}
