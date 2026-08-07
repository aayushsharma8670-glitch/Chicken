package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudyViewModel

@Composable
fun MainLayout(viewModel: StudyViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val selectedTab by viewModel.selectedBottomTab.collectAsState()

    val showBottomBar = currentScreen in listOf(
        AppScreen.MainHome,
        AppScreen.NotesTab,
        AppScreen.AiHubTab,
        AppScreen.PlannerTab,
        AppScreen.ProfileTab
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { viewModel.selectBottomTab(0) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { viewModel.selectBottomTab(1) },
                        icon = { Icon(Icons.Default.StickyNote2, contentDescription = "Notes") },
                        label = { Text("Notes", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { viewModel.selectBottomTab(2) },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Hub") },
                        label = { Text("AI Hub", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { viewModel.selectBottomTab(3) },
                        icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Planner") },
                        label = { Text("Planner", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { viewModel.selectBottomTab(4) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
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
                AppScreen.Splash -> SplashScreen(viewModel)
                AppScreen.Onboarding -> OnboardingScreen(viewModel)
                AppScreen.MainHome -> HomeScreen(viewModel)
                AppScreen.NotesTab -> NotesScreen(viewModel)
                AppScreen.PdfViewer -> PdfViewerScreen(viewModel)
                AppScreen.AiHubTab -> AiHubScreen(viewModel)
                AppScreen.AiChatScreen -> AiChatScreen(viewModel)
                AppScreen.AiSummaryScreen -> AiSummaryScreen(viewModel)
                AppScreen.AiQuestionSolverScreen -> AiQuestionSolverScreen(viewModel)
                AppScreen.QuizTab -> QuizScreen(viewModel)
                AppScreen.FlashcardsTab -> FlashcardsScreen(viewModel)
                AppScreen.PlannerTab -> PlannerScreen(viewModel)
                AppScreen.PomodoroScreen -> PomodoroScreen(viewModel)
                AppScreen.ProfileTab -> ProfileScreen(viewModel)
                AppScreen.SettingsScreen -> SettingsScreen(viewModel)
                AppScreen.PremiumScreen -> PremiumScreen(viewModel)
                AppScreen.OcrScreen -> OcrScreen(viewModel)
                AppScreen.GlobalSearchScreen -> GlobalSearchScreen(viewModel)
                else -> HomeScreen(viewModel)
            }
        }
    }
}
