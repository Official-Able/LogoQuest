package com.example.logosquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.logosquest.api.ApiClient
import com.example.logosquest.api.SessionQuestion
import com.example.logosquest.api.SubmitSessionAnswerData
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SessionQuizScreen(
    onBackHome: () -> Unit = {}
) {
    var difficulty by remember { mutableStateOf("easy") }
    var sessionId by remember { mutableStateOf<Int?>(null) }
    var questions by remember { mutableStateOf<List<SessionQuestion>>(emptyList()) }
    var currentIndex by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    var summaryText by remember { mutableStateOf("") }
    
    // Correction tracking
    val wrongAnswers = remember { mutableStateListOf<SubmitSessionAnswerData>() }
    var showingWrongAnswers by remember { mutableStateOf(false) }

    // Timer state
    val maxTime = if (difficulty == "hard" || difficulty == "very_hard") 15 else 10
    var remainingTime by remember { mutableIntStateOf(maxTime) }
    var isTimerActive by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun resetSessionState() {
        sessionId = null
        questions = emptyList()
        currentIndex = 0
        feedback = ""
        summaryText = ""
        isTimerActive = false
        wrongAnswers.clear()
        showingWrongAnswers = false
    }

    suspend fun finalize() {
        loading = true
        try {
            val finalizeResponse = ApiClient.finalizeSession(sessionId!!)
            summaryText = if (finalizeResponse.status == "success" && finalizeResponse.data != null) {
                "XP Gained: ${finalizeResponse.data.sessionXpAwarded}\n" +
                        "Total XP: ${finalizeResponse.data.playerTotalXp}\n" +
                        "Level: ${finalizeResponse.data.playerLevel}\n" +
                        "Rank: ${finalizeResponse.data.rankTitle}\n" +
                        "League: ${finalizeResponse.data.league ?: "Bronze League"}"
            } else {
                finalizeResponse.message ?: "Failed to finalize session"
            }
        } catch (e: Exception) {
            feedback = e.message ?: "Failed to finalize session"
        } finally {
            loading = false
            isTimerActive = false
        }
    }

    suspend fun nextQuestion() {
        if (currentIndex < questions.lastIndex) {
            currentIndex += 1
            remainingTime = maxTime
        } else {
            finalize()
        }
    }

    // Timer Effect
    LaunchedEffect(isTimerActive, currentIndex) {
        if (isTimerActive && summaryText.isBlank() && !showingWrongAnswers) {
            remainingTime = maxTime
            while (remainingTime > 0) {
                delay(1000)
                remainingTime -= 1
            }
            // Time's up - move to next question (auto-skip)
            nextQuestion()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background
    ) {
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
                text = "Standard Session",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (!showingWrongAnswers) {
                Text(
                    text = "Choose a difficulty and enter the Word arena.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Difficulty",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DifficultyOptions.forEach { option ->
                                FilterChip(
                                    selected = difficulty == option.key,
                                    onClick = { difficulty = option.key },
                                    label = { Text(option.label) }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }

                        if (sessionId == null) {
                            Button(
                                onClick = {
                                    loading = true
                                    feedback = ""
                                    summaryText = ""

                                    scope.launch {
                                        try {
                                            // Updated to always request 10 questions as per requirement
                                            val response = ApiClient.startSession(
                                                difficulty = difficulty,
                                                totalQuestions = 10
                                            )

                                            if (response.status == "success" && response.data != null) {
                                                sessionId = response.data.sessionId
                                                questions = response.data.questions
                                                currentIndex = 0
                                                isTimerActive = true
                                            } else {
                                                feedback = response.message ?: "Failed to start session"
                                            }
                                        } catch (e: Exception) {
                                            feedback = e.message ?: "Failed to start session"
                                        } finally {
                                            loading = false
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                enabled = !loading,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(if (loading) "Starting..." else "Start Session")
                            }
                        }
                    }
                }
            }

            if (feedback.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = feedback,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (summaryText.isNotBlank() && !showingWrongAnswers) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Session Complete",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(summaryText, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (wrongAnswers.isNotEmpty()) {
                            Button(
                                onClick = { showingWrongAnswers = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Text("Review Corrections (${wrongAnswers.size})")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Button(
                            onClick = { resetSessionState() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("Start Another Session")
                        }
                    }
                }
            }

            if (showingWrongAnswers) {
                Text(
                    "Corrections",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                
                wrongAnswers.forEachIndexed { index, correction ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Question ${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Your Answer: ${correction.selectedAnswer}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Correct Answer: ${correction.correctAnswer}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                correction.explanation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (correction.citation.isNotBlank()) {
                                Text(
                                    "Citation: ${correction.citation}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                Button(
                    onClick = { resetSessionState() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Done")
                }
            }

            if (sessionId != null && questions.isNotEmpty() && summaryText.isBlank()) {
                val question = questions[currentIndex]
                val timerProgress = (remainingTime.toFloat() / maxTime.toFloat()).coerceIn(0f, 1f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${currentIndex + 1} of ${questions.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            Text(
                                text = "${remainingTime}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (remainingTime <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { timerProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = if (remainingTime <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        question.options.forEach { option ->
                            Button(
                                onClick = {
                                    loading = true
                                    feedback = ""

                                    scope.launch {
                                        try {
                                            val answerResponse = ApiClient.submitSessionAnswer(
                                                sessionQuestionId = question.id,
                                                selectedAnswer = option.key
                                            )

                                            if (answerResponse.status == "success" && answerResponse.data != null) {
                                                if (!answerResponse.data.isCorrect) {
                                                    wrongAnswers.add(answerResponse.data)
                                                }
                                                nextQuestion()
                                            } else {
                                                feedback = answerResponse.message ?: "Failed to submit answer"
                                            }
                                        } catch (e: Exception) {
                                            feedback = e.message ?: "Failed to submit answer"
                                        } finally {
                                            loading = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !loading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text("${option.key}. ${option.text}")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (feedback.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                feedback,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        resetSessionState()
                        onBackHome()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Exit Session")
                }
            } else if (sessionId == null && !showingWrongAnswers) {
                OutlinedButton(
                    onClick = onBackHome,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Back to Home")
                }
            }
        }
    }
}
