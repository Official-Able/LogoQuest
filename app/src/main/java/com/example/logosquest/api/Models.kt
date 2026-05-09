package com.example.logosquest.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String,
    @SerialName("display_name")
    val displayName: String,
    val country: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthData(
    @SerialName("player_id")
    val playerId: Int,
    val email: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String,
    val country: String,
    @SerialName("total_xp")
    val totalXp: Int,
    val level: Int,
    @SerialName("rank_title")
    val rankTitle: String,
    @SerialName("access_token")
    val accessToken: String
)

@Serializable
data class AuthResponse(
    val status: String,
    val data: AuthData? = null,
    val message: String? = null
)

@Serializable
data class CurrentPlayerBadge(
    val code: String? = null,
    val name: String? = null,
    val description: String? = null
)

@Serializable
data class CurrentPlayerData(
    @SerialName("player_id")
    val playerId: Int,
    val email: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String,
    val country: String,
    @SerialName("total_xp")
    val totalXp: Int,
    val level: Int,
    @SerialName("rank_title")
    val rankTitle: String,
    val league: String? = null,
    val badges: List<CurrentPlayerBadge> = emptyList()
)

@Serializable
data class CurrentPlayerResponse(
    val status: String,
    val data: CurrentPlayerData? = null,
    val message: String? = null
)

@Serializable
data class QuestionOption(
    val key: String,
    val text: String
)

@Serializable
data class SessionQuestion(
    val id: Int,
    @SerialName("question_order")
    val questionOrder: Int,
    val question: String,
    val options: List<QuestionOption>,
    @SerialName("correct_answer")
    val correctAnswer: String,
    val explanation: String,
    val citation: String,
    @SerialName("selected_answer")
    val selectedAnswer: String? = null,
    @SerialName("is_correct")
    val isCorrect: Boolean? = null
)

@Serializable
data class StartSessionRequest(
    val difficulty: String,
    val scope: String,
    @SerialName("total_questions")
    val totalQuestions: Int
)

@Serializable
data class SessionData(
    @SerialName("session_id")
    val sessionId: Int,
    @SerialName("player_id")
    val playerId: Int? = null,
    val mode: String,
    val difficulty: String,
    val scope: String,
    @SerialName("total_questions")
    val totalQuestions: Int,
    @SerialName("is_completed")
    val isCompleted: Boolean? = null,
    @SerialName("session_xp_awarded")
    val sessionXpAwarded: Int? = null,
    val questions: List<SessionQuestion>
)

@Serializable
data class SessionResponse(
    val status: String,
    val data: SessionData? = null,
    val message: String? = null
)

@Serializable
data class SubmitSessionAnswerRequest(
    @SerialName("session_question_id")
    val sessionQuestionId: Int,
    @SerialName("selected_answer")
    val selectedAnswer: String
)

@Serializable
data class SubmitSessionAnswerData(
    @SerialName("session_question_id")
    val sessionQuestionId: Int,
    @SerialName("selected_answer")
    val selectedAnswer: String,
    @SerialName("is_correct")
    val isCorrect: Boolean,
    @SerialName("correct_answer")
    val correctAnswer: String,
    val explanation: String,
    val citation: String
)

@Serializable
data class SubmitSessionAnswerResponse(
    val status: String,
    val data: SubmitSessionAnswerData? = null,
    val message: String? = null
)

@Serializable
data class SessionSummaryData(
    @SerialName("session_id")
    val sessionId: Int,
    @SerialName("player_id")
    val playerId: Int? = null,
    val mode: String,
    val difficulty: String,
    val scope: String,
    @SerialName("total_questions")
    val totalQuestions: Int,
    @SerialName("answered_questions")
    val answeredQuestions: Int,
    @SerialName("correct_answers")
    val correctAnswers: Int,
    @SerialName("wrong_answers")
    val wrongAnswers: Int,
    @SerialName("session_xp")
    val sessionXp: Int,
    @SerialName("is_completed")
    val isCompleted: Boolean
)

@Serializable
data class SessionSummaryResponse(
    val status: String,
    val data: SessionSummaryData? = null,
    val message: String? = null
)

@Serializable
data class FinalizeSessionData(
    @SerialName("session_id")
    val sessionId: Int,
    @SerialName("player_id")
    val playerId: Int,
    @SerialName("session_xp_awarded")
    val sessionXpAwarded: Int,
    @SerialName("player_total_xp")
    val playerTotalXp: Int,
    @SerialName("player_level")
    val playerLevel: Int,
    @SerialName("rank_title")
    val rankTitle: String,
    val league: String? = null
)

@Serializable
data class FinalizeSessionResponse(
    val status: String,
    val data: FinalizeSessionData? = null,
    val message: String? = null
)

@Serializable
data class LeaderboardEntry(
    val rank: Int,
    @SerialName("display_name")
    val displayName: String,
    val league: String? = null,
    val level: Int? = null,
    @SerialName("total_xp")
    val totalXp: Int? = null,
    @SerialName("rank_title")
    val rankTitle: String? = null,
    @SerialName("weekly_xp")
    val weeklyXp: Int? = null,
    @SerialName("best_streak")
    val bestStreak: Int? = null,
    @SerialName("max_questions_survived")
    val maxQuestionsSurvived: Int? = null
)

@Serializable
data class LeaderboardData(
    val leaderboard: List<LeaderboardEntry>
)

@Serializable
data class LeaderboardResponse(
    val status: String,
    val data: LeaderboardData? = null,
    val message: String? = null
)

@Serializable
data class SurvivalStartResponse(
    @SerialName("run_id")
    val runId: Int,
    val status: String,
    val difficulty: String,
    @SerialName("grace_used")
    val graceUsed: Boolean,
    @SerialName("mercy_used")
    val mercyUsed: Boolean
)

@Serializable
data class SurvivalOption(
    val key: String,
    val text: String
)

@Serializable
data class SurvivalQuestionData(
    @SerialName("question_id")
    val questionId: Int,
    @SerialName("question_text")
    val questionText: String,
    val options: List<SurvivalOption>,
    val difficulty: String
)

@Serializable
data class SurvivalAnswerResponse(
    val correct: Boolean,
    @SerialName("correct_answer")
    val correctAnswer: String,
    @SerialName("run_status")
    val runStatus: String,
    @SerialName("current_streak")
    val currentStreak: Int,
    @SerialName("best_streak")
    val bestStreak: Int,
    @SerialName("total_xp_earned")
    val totalXpEarned: Int,
    @SerialName("wrong_answers")
    val wrongAnswers: Int
)

@Serializable
data class SurvivalFinalizeResponse(
    @SerialName("run_id")
    val runId: Int,
    @SerialName("questions_answered")
    val questionsAnswered: Int,
    @SerialName("correct_answers")
    val correctAnswers: Int,
    @SerialName("best_streak")
    val bestStreak: Int,
    @SerialName("xp_earned")
    val xpEarned: Int,
    @SerialName("player_total_xp")
    val playerTotalXp: Int,
    val level: Int,
    @SerialName("rank_title")
    val rankTitle: String,
    val league: String
)

@Serializable
data class GlobalLeaderboardResponse(
    val status: String,
    val data: LeaderboardData? = null,
    val message: String? = null
)

@Serializable
data class WeeklyLeaderboardResponse(
    val status: String,
    val data: LeaderboardData? = null,
    val message: String? = null
)

@Serializable
data class SurvivalLeaderboardResponse(
    val status: String,
    val data: LeaderboardData? = null,
    val message: String? = null
)

@Serializable
data class CountryLeaderboardResponse(
    val status: String,
    val data: LeaderboardData? = null,
    val message: String? = null
)
