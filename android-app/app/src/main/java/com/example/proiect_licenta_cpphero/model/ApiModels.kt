package com.example.proiect_licenta_cpphero.model

// ───────────────────────────────
// AUTH
// ───────────────────────────────

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: Int,
    val username: String,
    val email: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)

data class ChangeUsernameRequest(
    val newUsername: String
)

// ───────────────────────────────
// PROGRESS
// ───────────────────────────────

data class StatsResponse(
    val user_id: Int,
    val xp_total: Int,
    val streak_current: Int,
    val streak_max: Int,
    val last_active: String?
)

data class CompleteLevelRequest(
    val levelId: Int,
    val perfect: Boolean,
    val correctAnswers: Int
)

data class CompleteLevelResponse(
    val message: String,
    val xp_castigat: Int,
    val xp_total: Int,
    val streak_current: Int,
    val streak_max: Int
)

data class LevelProgressDto(
    val id: Int,
    val user_id: Int,
    val level_id: Int,
    val completed: Int,
    val perfect: Int
)

// ───────────────────────────────
// LEADERBOARD
// ───────────────────────────────

data class LeaderboardEntry(
    val username: String,
    val xp_total: Int,
    val streak_current: Int,
    val streak_max: Int
)

// ───────────────────────────────
// QUESTIONS
// ───────────────────────────────

data class QuestionDto(
    val type: String,
    val question: String,
    val codeSnippet: String?,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)