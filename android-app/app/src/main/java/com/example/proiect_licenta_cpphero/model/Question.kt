package com.example.proiect_licenta_cpphero.model

data class Question(
    val id: Int,
    val levelId: Int,
    val type: QuestionType,
    val text: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)

enum class QuestionType {
    MULTIPLE_CHOICE,
    FILL_IN_THE_BLANK,
    TRUE_FALSE,
    CODE_FILL
}