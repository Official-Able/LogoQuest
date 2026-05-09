package com.example.logosquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.logosquest.api.ApiClient
import com.example.logosquest.api.SurvivalQuestionData
import kotlinx.coroutines.launch

@Composable
fun SurvivalScreen(
    onExit: () -> Unit,
    onGameOver: (score: Int, bestStreak: Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var runId by remember { mutableIntStateOf(-1) }
    var currentQuestion by remember { mutableStateOf<SurvivalQuestionData?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Correction State
    var showCorrection by remember { mutableStateOf(false) }
    var lastCorrectAnswer by remember { mutableStateOf("") }
    var lastExplanation by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val response = ApiClient.startSurvival()
            runId = response.runId
            val question = ApiClient.getSurvivalQuestion(runId)
            currentQuestion = question
            loading = false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to start survival"
            loading = false
        }
    }

    fun nextQuestionOrFinish(isCorrect: Boolean, correctAnswer: String = "") {
        if (isCorrect) {
            score += 1
            if (score > bestStreak) bestStreak = score
            
            scope.launch {
                loading = true
                try {
                    currentQuestion = ApiClient.getSurvivalQuestion(runId)
                } catch (e: Exception) {
                    onGameOver(score, bestStreak)
                } finally {
                    loading = false
                }
            }
        } else {
            // Wrong answer - show correction then finish
            lastCorrectAnswer = correctAnswer
            showCorrection = true
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (loading && currentQuestion == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                Button(onClick = onExit) { Text("Go Back") }
            }
        } else if (showCorrection) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Incorrect", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Correct Answer: $lastCorrectAnswer", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onGameOver(score, bestStreak) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("End Run")
                }
            }
        } else {
            currentQuestion?.let { question ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Survival Mode",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("Score: $score", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = question.questionText,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            question.options.forEach { option ->
                                Button(
                                    onClick = {
                                        if (loading) return@Button
                                        scope.launch {
                                            loading = true
                                            try {
                                                val result = ApiClient.submitSurvivalAnswer(runId, question.questionId, option.key)
                                                nextQuestionOrFinish(result.correct, result.correctAnswer)
                                            } catch (e: Exception) {
                                                onGameOver(score, bestStreak)
                                            } finally {
                                                loading = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    enabled = !loading
                                ) {
                                    Text("${option.key}. ${option.text}")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Exit Survival")
                    }
                }
            }
        }
    }
}
