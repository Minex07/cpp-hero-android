package com.example.proiect_licenta_cpphero

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proiect_licenta_cpphero.model.Level
import com.example.proiect_licenta_cpphero.ui.auth.LoginScreen
import com.example.proiect_licenta_cpphero.ui.auth.RegisterScreen
import com.example.proiect_licenta_cpphero.ui.home.HomeScreen
import com.example.proiect_licenta_cpphero.ui.leaderboard.LeaderboardScreen
import com.example.proiect_licenta_cpphero.ui.progress.ProgressScreen
import com.example.proiect_licenta_cpphero.ui.quiz.QuizScreen
import com.example.proiect_licenta_cpphero.ui.quiz.ResultScreen
import com.example.proiect_licenta_cpphero.ui.settings.SettingsScreen
import com.example.proiect_licenta_cpphero.ui.theme.Proiect_Licenta_CppHeroTheme
import com.example.proiect_licenta_cpphero.viewmodel.AuthViewModel
import com.example.proiect_licenta_cpphero.viewmodel.QuizViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proiect_Licenta_CppHeroTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    CppHeroApp()
                }
            }
        }
    }
}

@Composable
fun CppHeroApp() {
    val authViewModel: AuthViewModel = viewModel()
    val quizViewModel: QuizViewModel = viewModel()
    val unlockedLevels by quizViewModel.unlockedLevels.collectAsState()

    val token by authViewModel.token.collectAsState()
    val isReady by authViewModel.isReady.collectAsState()

    if (!isReady) return
    LaunchedEffect(token) {
        if (token != null) {
            quizViewModel.loadUnlockedLevels()
        }
    }
    var currentScreen by remember { mutableStateOf(if (token != null) "home" else "login") }
    var selectedLevel by remember { mutableStateOf<Level?>(null) }

    val xpEarned by quizViewModel.xpEarned.collectAsState()
    val xpTotal by quizViewModel.xpTotal.collectAsState()
    val score by quizViewModel.score.collectAsState()

    // Functie pentru navigarea din bottom nav bar
    fun onTabClick(tab: String) {
        currentScreen = tab
    }

    when (currentScreen) {
        "login" -> LoginScreen(
            onLoginSuccess = { currentScreen = "home" },
            onNavigateToRegister = { currentScreen = "register" },
            authViewModel = authViewModel
        )
        "register" -> RegisterScreen(
            onRegisterSuccess = { currentScreen = "login" },
            onNavigateToLogin = { currentScreen = "login" },
            authViewModel = authViewModel
        )
        "home" -> HomeScreen(
            onLevelClick = { level ->
                selectedLevel = level
                currentScreen = "quiz"
            },
            unlockedLevels = unlockedLevels,
            selectedTab = "home",
            onTabClick = { tab -> onTabClick(tab) }
        )
        "progress" -> ProgressScreen(
            selectedTab = "progress",
            onTabClick = { tab -> onTabClick(tab) }
        )
        "leaderboard" -> LeaderboardScreen(
            selectedTab = "leaderboard",
            onTabClick = { tab -> onTabClick(tab) }
        )
        "settings" -> SettingsScreen(
            authViewModel = authViewModel,
            onLogout = { currentScreen = "login" },
            selectedTab = "settings",
            onTabClick = { tab -> onTabClick(tab) }
        )
        "quiz" -> {
            selectedLevel?.let { level ->
                QuizScreen(
                    levelId = level.id,
                    viewModel = quizViewModel,
                    onQuizFinished = { currentScreen = "result" },
                    onBackClick = { currentScreen = "home" }
                )
            }
        }
        "result" -> ResultScreen(
            score = score,
            xpEarned = xpEarned,
            xpTotal = xpTotal,
            onContinue = {
                quizViewModel.resetQuiz()
                currentScreen = "home"
            }
        )
    }
}