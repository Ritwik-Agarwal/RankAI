package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.CreatorProfileScreen
import com.example.ui.screens.OnboardingWizard
import com.example.ui.screens.SponsorshipCalculatorScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                if (currentScreen == "onboarding") {
                    OnboardingWizard(viewModel = viewModel)
                } else {
                    AppMainLayout(viewModel = viewModel, currentScreen = currentScreen)
                }
            }
        }
    }
}

@Composable
fun AppMainLayout(viewModel: MainViewModel, currentScreen: String) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)),
        bottomBar = {
            if (currentScreen != "onboarding") {
                NavigationBar(
                    containerColor = Color(0xFF141414),
                    contentColor = Color.LightGray
                ) {
                    val items = listOf(
                        Triple("dashboard", "Dashboard", Icons.Default.Dashboard),
                        Triple("calculator", "Calculator", Icons.Default.Calculate),
                        Triple("watchlist", "Watchlist", Icons.Default.Bookmark),
                        Triple("leaderboard", "Leaderboard", Icons.Default.Leaderboard)
                    )

                    items.forEach { (route, label, icon) ->
                        val isSelected = currentScreen == route || (route == "dashboard" && currentScreen == "creator_detail")
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.currentScreen.value = route },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Color(0xFF6366F1),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "creator_detail" -> CreatorProfileScreen(viewModel = viewModel)
                "calculator" -> SponsorshipCalculatorScreen(viewModel = viewModel)
                "watchlist" -> WatchlistScreen(viewModel = viewModel)
                "leaderboard" -> LeaderboardScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
            }
        }
    }
}
