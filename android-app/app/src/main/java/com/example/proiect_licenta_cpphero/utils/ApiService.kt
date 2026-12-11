package com.example.proiect_licenta_cpphero.utils

import com.example.proiect_licenta_cpphero.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ───────────────────────────────
    // AUTH
    // ───────────────────────────────

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @PUT("user/change-username")
    suspend fun changeUsername(
        @Header("Authorization") token: String,
        @Body request: ChangeUsernameRequest
    ): Response<RegisterResponse>

    // ───────────────────────────────
    // PROGRESS
    // ───────────────────────────────

    @GET("progress/stats")
    suspend fun getStats(
        @Header("Authorization") token: String
    ): Response<StatsResponse>

    @POST("progress/complete-level")
    suspend fun completeLevel(
        @Header("Authorization") token: String,
        @Body request: CompleteLevelRequest
    ): Response<CompleteLevelResponse>

    @GET("progress/levels")
    suspend fun getLevels(
        @Header("Authorization") token: String
    ): Response<List<LevelProgressDto>>

    // ───────────────────────────────
    // LEADERBOARD
    // ───────────────────────────────

    @GET("leaderboard")
    suspend fun getLeaderboard(): Response<List<LeaderboardEntry>>

    // ───────────────────────────────
    // QUESTIONS
    // ───────────────────────────────
    @GET("quiz/questions/{levelId}")
    suspend fun getQuestions(
        @Header("Authorization") token: String,
        @Path("levelId") levelId: Int
    ): Response<List<QuestionDto>>
}
