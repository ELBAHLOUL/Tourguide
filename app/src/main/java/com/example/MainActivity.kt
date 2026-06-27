package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NewTrailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.WarmGrey
import com.example.viewmodel.SummitBerberViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: SummitBerberViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                
                var currentScreen by remember { mutableStateOf("main") } // "main" or "new_entry"
                var currentTab by remember { mutableStateOf("home") } // "home", "history", "settings"

                if (currentScreen == "new_entry") {
                    NewTrailScreen(
                        viewModel = viewModel,
                        onNavigateBack = { currentScreen = "main" }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            androidx.compose.foundation.layout.Column {
                                HorizontalDivider(
                                    color = WarmGrey,
                                    thickness = 1.dp
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.background, // Match the polished cream background
                                    tonalElevation = 0.dp, // No default Material tonal shadowing overlay
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == "home",
                                        onClick = { currentTab = "home" },
                                        label = { Text("Home", fontWeight = FontWeight.Bold) },
                                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                        modifier = Modifier.testTag("nav_home_tab")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "history",
                                        onClick = { currentTab = "history" },
                                        label = { Text("History", fontWeight = FontWeight.Bold) },
                                        icon = { Icon(Icons.Default.List, contentDescription = "History") },
                                        modifier = Modifier.testTag("nav_history_tab")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == "settings",
                                        onClick = { currentTab = "settings" },
                                        label = { Text("Settings", fontWeight = FontWeight.Bold) },
                                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                        modifier = Modifier.testTag("nav_settings_tab")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (currentTab) {
                                "home" -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToNewEntry = { currentScreen = "new_entry" },
                                    onNavigateToHistory = { currentTab = "history" }
                                )
                                "history" -> HistoryScreen(
                                    viewModel = viewModel
                                )
                                "settings" -> SettingsScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
