package com.example.proiect_licenta_cpphero.model

data class Level(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: Difficulty,
    val chapter: String,
    val isUnlocked: Boolean = false
)

enum class Difficulty {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED
}