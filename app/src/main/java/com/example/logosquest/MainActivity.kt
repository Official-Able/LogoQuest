package com.example.logosquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.logosquest.api.ApiClient
import com.example.logosquest.ui.*
import com.company.logosquest.ui.theme.LogosQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LogosQuestTheme {
                var isAuthenticated by remember { mutableStateOf(false) }
                var currentScreen by remember { mutableStateOf("home") }

                var leagueMatchCorrect by remember { mutableStateOf(0) }
                var leagueMatchTotal by remember { mutableStateOf(15) }

                var currentOpponentName by remember { mutableStateOf("FaithRunner") }
                var pvpPlayerScore by remember { mutableStateOf(0) }
                var pvpOpponentScore by remember { mutableStateOf(0) }
                
                var survivalScore by remember { mutableStateOf(0) }

                if (!isAuthenticated) {
                    AuthScreen(
                        onAuthenticated = {
                            isAuthenticated = true
                            currentScreen = "home"
                        }
                    )
                } else {
                    val noBottomBarScreens = listOf(
                        "quiz",
                        "league_matchday",
                        "league_result",
                        "pvp_challenge",
                        "pvp_result",
                        "survival",
                        "survival_result"
                    )
                    val showBottomBar = currentScreen !in noBottomBarScreens

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentScreen == "home",
                                        onClick = { currentScreen = "home" },
                                        label = { Text("Home") },
                                        icon = { Icon(Icons.Default.Home, contentDescription = null) }
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "league",
                                        onClick = { currentScreen = "league" },
                                        label = { Text("League") },
                                        icon = { Icon(Icons.Default.Star, contentDescription = null) }
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "leaderboard",
                                        onClick = { currentScreen = "leaderboard" },
                                        label = { Text("Leaders") },
                                        icon = { Icon(Icons.Default.List, contentDescription = null) }
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen == "profile",
                                        onClick = { currentScreen = "profile" },
                                        label = { Text("Profile") },
                                        icon = { Icon(Icons.Default.Person, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Surface(modifier = Modifier.padding(innerPadding)) {
                            when (currentScreen) {
                                "home" -> HomeDashboardScreen(
                                    onStartQuiz = { currentScreen = "quiz" },
                                    onOpenSurvival = { currentScreen = "survival" },
                                    onOpenLeague = { currentScreen = "league" },
                                    onOpenPvp = { currentScreen = "pvp_challenge" },
                                    onLogout = {
                                        ApiClient.accessToken = null
                                        isAuthenticated = false
                                        currentScreen = "home"
                                    }
                                )

                                "quiz" -> SessionQuizScreen(
                                    onBackHome = { currentScreen = "home" }
                                )

                                "league" -> LeagueScreen()

                                "league_matchday" -> LeagueMatchdayScreen(
                                    onExit = { currentScreen = "league" },
                                    onFinish = { correct, total ->
                                        leagueMatchCorrect = correct
                                        leagueMatchTotal = total
                                        currentScreen = "league_result"
                                    }
                                )

                                "league_result" -> LeagueResultScreen(
                                    correctAnswers = leagueMatchCorrect,
                                    totalQuestions = leagueMatchTotal,
                                    onBackToLeague = { currentScreen = "league" },
                                    onPlayAnother = { currentScreen = "league_matchday" }
                                )

                                "pvp_challenge" -> PvpChallengeScreen(
                                    onBack = { currentScreen = "home" },
                                    onChallengeStart = { opponent ->
                                        currentOpponentName = opponent
                                        pvpPlayerScore = 9
                                        pvpOpponentScore = 7
                                        currentScreen = "pvp_result"
                                    }
                                )

                                "pvp_result" -> PvpResultScreen(
                                    opponentName = currentOpponentName,
                                    playerScore = pvpPlayerScore,
                                    opponentScore = pvpOpponentScore,
                                    onBackHome = { currentScreen = "home" },
                                    onNewChallenge = { currentScreen = "pvp_challenge" }
                                )
                                
                                "survival" -> SurvivalScreen(
                                    onGameOver = { score, bestStreak ->
                                        survivalScore = score
                                        currentScreen = "survival_result"
                                    },
                                    onExit = { currentScreen = "home" }
                                )
                                
                                "survival_result" -> SurvivalResultScreen(
                                    score = survivalScore,
                                    onReplay = { currentScreen = "survival" },
                                    onHome = { currentScreen = "home" }
                                )

                                "leaderboard" -> LeaderboardScreen()

                                "profile" -> ProfileScreen(
                                    onLogout = {
                                        ApiClient.accessToken = null
                                        isAuthenticated = false
                                        currentScreen = "home"
                                    }
                                )

                                else -> HomeDashboardScreen(
                                    onStartQuiz = { currentScreen = "quiz" },
                                    onOpenSurvival = { currentScreen = "survival" },
                                    onOpenLeague = { currentScreen = "league" },
                                    onOpenPvp = { currentScreen = "pvp_challenge" },
                                    onLogout = {
                                        ApiClient.accessToken = null
                                        isAuthenticated = false
                                        currentScreen = "home"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
