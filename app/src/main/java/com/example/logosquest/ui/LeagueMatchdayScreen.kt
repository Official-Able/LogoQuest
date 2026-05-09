package com.example.logosquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

data class LeagueMatchdayQuestion(
    val id: Int,
    val question: String,
    val options: List<Pair<String, String>>
)

private fun formatRemainingTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
fun LeagueMatchdayScreen(
    onExit: () -> Unit,
    onFinish: (correctCount: Int, totalQuestions: Int) -> Unit
) {
    val demoQuestions = remember {
        listOf(
            LeagueMatchdayQuestion(
                id = 1,
                question = "Who built the ark according to Scripture?",
                options = listOf(
                    "A" to "Moses",
                    "B" to "Noah",
                    "C" to "Abraham",
                    "D" to "David"
                )
            ),
            LeagueMatchdayQuestion(
                id = 2,
                question = "Which king asked God for wisdom?",
                options = listOf(
                    "A" to "Saul",
                    "B" to "Solomon",
                    "C" to "Hezekiah",
                    "D" to "Josiah"
                )
            ),
            LeagueMatchdayQuestion(
                id = 3,
                question = "Who was swallowed by a great fish?",
                options = listOf(
                    "A" to "Jonah",
                    "B" to "Elijah",
                    "C" to "Jeremiah",
                    "D" to "Amos"
                )
            ),
            LeagueMatchdayQuestion(
                id = 4,
                question = "Who denied Jesus three times?",
                options = listOf(
                    "A" to "John",
                    "B" to "James",
                    "C" to "Peter",
                    "D" to "Thomas"
                )
            ),
            LeagueMatchdayQuestion(
                id = 5,
                question = "On which mountain did Moses receive the commandments?",
                options = listOf(
                    "A" to "Carmel",
                    "B" to "Sinai",
                    "C" to "Zion",
                    "D" to "Moriah"
                )
            )
        )
    }

    val answerKey = remember {
        mapOf(
            1 to "B",
            2 to "B",
            3 to "A",
            4 to "C",
            5 to "B"
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, String>() }

    // Demo timer: 3 minutes for the whole matchday session.
    // Later this should come from backend deadline_at.
    val totalDurationSeconds = 180
    var remainingSeconds by remember { mutableIntStateOf(totalDurationSeconds) }
    var matchClosed by remember { mutableStateOf(false) }

    val currentQuestion = demoQuestions[currentIndex]
    val progress = ((currentIndex + 1).toFloat() / demoQuestions.size.toFloat()).coerceIn(0f, 1f)
    val timerProgress = (remainingSeconds.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0f, 1f)

    LaunchedEffect(matchClosed) {
        while (!matchClosed && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }

        if (!matchClosed && remainingSeconds <= 0) {
            matchClosed = true
            val correctCount = demoQuestions.count { q ->
                selectedAnswers[q.id] == answerKey[q.id]
            }
            onFinish(correctCount, demoQuestions.size)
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
                text = "League Matchday",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Bronze League • Matchday 8",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.86f)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Time Remaining",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = formatRemainingTime(remainingSeconds),
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (remainingSeconds <= 30) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (remainingSeconds <= 30) {
                            "Hurry. Matchday session is about to lock."
                        } else {
                            "Submit all answers before the timer expires."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${demoQuestions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    currentQuestion.options.forEach { option ->
                        val optionKey = option.first
                        val optionText = option.second
                        val isSelected = selectedAnswers[currentQuestion.id] == optionKey

                        Button(
                            onClick = {
                                if (!matchClosed) {
                                    selectedAnswers[currentQuestion.id] = optionKey
                                }
                            },
                            enabled = !matchClosed,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        ) {
                            Text("$optionKey. $optionText")
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            if (currentIndex < demoQuestions.lastIndex) {
                Button(
                    onClick = {
                        if (!matchClosed && selectedAnswers.containsKey(currentQuestion.id)) {
                            currentIndex += 1
                        }
                    },
                    enabled = !matchClosed && selectedAnswers.containsKey(currentQuestion.id),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Next Question")
                }
            } else {
                Button(
                    onClick = {
                        if (!matchClosed) {
                            matchClosed = true
                            val correctCount = demoQuestions.count { q ->
                                selectedAnswers[q.id] == answerKey[q.id]
                            }
                            onFinish(correctCount, demoQuestions.size)
                        }
                    },
                    enabled = !matchClosed && selectedAnswers.containsKey(currentQuestion.id),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Finish Matchday")
                }
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Exit Matchday")
            }
        }
    }
}
