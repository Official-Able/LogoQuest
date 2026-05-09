package com.example.logosquest.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ApiClient {
    private const val BASE_URL = "https://unilluminant-kayce-ethnological.ngrok-free.dev"

    var accessToken: String? = null

    private val client = HttpClient(CIO) {
        install(HttpTimeout) {
            requestTimeoutMillis = 120000
            connectTimeoutMillis = 120000
            socketTimeoutMillis = 120000
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                }
            )
        }
    }

    suspend fun register(request: RegisterRequest): AuthResponse {
        return client.post("$BASE_URL/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun login(request: LoginRequest): AuthResponse {
        return client.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getCurrentPlayer(): CurrentPlayerResponse {
        return client.get("$BASE_URL/auth/me") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun getGlobalLeaderboard(): LeaderboardResponse {
        return client.get("$BASE_URL/quiz/leaderboard/global") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun getWeeklyLeaderboard(): LeaderboardResponse {
        return client.get("$BASE_URL/quiz/leaderboard/weekly") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun getSurvivalLeaderboard(): LeaderboardResponse {
        return client.get("$BASE_URL/quiz/leaderboard/survival") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun startSession(
        difficulty: String,
        scope: String = "General Bible",
        totalQuestions: Int = 5
    ): SessionResponse {
        return client.post("$BASE_URL/quiz/session/start") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
            setBody(
                StartSessionRequest(
                    difficulty = difficulty,
                    scope = scope,
                    totalQuestions = totalQuestions
                )
            )
        }.body()
    }

    suspend fun submitSessionAnswer(
        sessionQuestionId: Int,
        selectedAnswer: String
    ): SubmitSessionAnswerResponse {
        return client.post("$BASE_URL/quiz/session/answer") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
            setBody(
                SubmitSessionAnswerRequest(
                    sessionQuestionId = sessionQuestionId,
                    selectedAnswer = selectedAnswer
                )
            )
        }.body()
    }

    suspend fun getSessionSummary(sessionId: Int): SessionSummaryResponse {
        return client.get("$BASE_URL/quiz/session/$sessionId/summary") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun finalizeSession(sessionId: Int): FinalizeSessionResponse {
        return client.post("$BASE_URL/quiz/session/$sessionId/finalize") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    // Survival Endpoints
    suspend fun startSurvival(difficulty: String = "medium"): SurvivalStartResponse {
        return client.post("$BASE_URL/quiz/survival/start") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
            setBody(mapOf("difficulty" to difficulty))
        }.body()
    }

    suspend fun getSurvivalQuestion(runId: Int): SurvivalQuestionData {
        return client.get("$BASE_URL/quiz/survival/$runId/question") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }

    suspend fun submitSurvivalAnswer(
        runId: Int,
        questionId: Int,
        selectedAnswer: String
    ): SurvivalAnswerResponse {
        return client.post("$BASE_URL/quiz/survival/$runId/answer") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
            setBody(
                mapOf(
                    "question_id" to questionId,
                    "selected_answer" to selectedAnswer
                )
            )
        }.body()
    }

    suspend fun finalizeSurvival(runId: Int): SurvivalFinalizeResponse {
        return client.post("$BASE_URL/quiz/survival/$runId/finalize") {
            header(HttpHeaders.Authorization, "Bearer ${accessToken.orEmpty()}")
        }.body()
    }
}
