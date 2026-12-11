package com.example.proiect_licenta_cpphero.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiect_licenta_cpphero.model.CompleteLevelRequest
import com.example.proiect_licenta_cpphero.model.Question
import com.example.proiect_licenta_cpphero.model.QuestionDto
import com.example.proiect_licenta_cpphero.model.QuestionType
import com.example.proiect_licenta_cpphero.utils.Constants
import com.example.proiect_licenta_cpphero.utils.RetrofitClient
import com.example.proiect_licenta_cpphero.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.getApiService()
    private val tokenManager = TokenManager(application)

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswer = MutableStateFlow<String?>(null)
    val selectedAnswer: StateFlow<String?> = _selectedAnswer.asStateFlow()

    private val _hasAnswered = MutableStateFlow(false)
    val hasAnswered: StateFlow<Boolean> = _hasAnswered.asStateFlow()

    private val _isCorrect = MutableStateFlow(false)
    val isCorrect: StateFlow<Boolean> = _isCorrect.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private val _unlockedLevels = MutableStateFlow<Set<Int>>(setOf(1))
    val unlockedLevels: StateFlow<Set<Int>> = _unlockedLevels.asStateFlow()

    // Numaram greselile pentru a sti daca e un run perfect
    private var wrongAnswers = 0

    private var correctAnswersCount = 0

    // XP castigat la finalul nivelului (primit de la server)
    private val _xpEarned = MutableStateFlow(0)
    val xpEarned: StateFlow<Int> = _xpEarned.asStateFlow()

    private val _xpTotal = MutableStateFlow(0)
    val xpTotal: StateFlow<Int> = _xpTotal.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()


    val currentQuestion: Question?
        get() = _questions.value.getOrNull(_currentQuestionIndex.value)

    fun loadUnlockedLevels() {
        viewModelScope.launch {
            try {
                val token = tokenManager.token.first() ?: return@launch
                val response = api.getLevels(token)
                if (response.isSuccessful) {
                    val levels = response.body() ?: return@launch
                    val unlocked = mutableSetOf(1)
                    levels.filter { it.completed == 1 }.forEach { level ->
                        unlocked.add(level.level_id)
                        unlocked.add(level.level_id + 1)
                    }
                    _unlockedLevels.value = unlocked
                }
            } catch (e: Exception) {
                // Nivelul 1 ramane deblocat
            }
        }
    }

    fun loadQuestionsForLevel(levelId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentQuestionIndex.value = 0
            _selectedAnswer.value = null
            _hasAnswered.value = false
            _isCorrect.value = false
            _score.value = 0
            _isQuizFinished.value = false
            wrongAnswers = 0
            correctAnswersCount = 0
            _xpEarned.value = 0
            _xpTotal.value = 0

            try {
                val token = withTimeoutOrNull(5000) {
                    tokenManager.token.first { it != null }
                } ?: return@launch
                val response = api.getQuestions(token, levelId)
                if (response.isSuccessful) {
                    val dtos = response.body() ?: emptyList()
                    _questions.value = dtos.mapIndexed { index, dto ->
                        android.util.Log.d("QuizVM", "Intrebari incarcate: ${_questions.value.size}")
                        convertToQuestion(index, levelId, dto)
                    }
                }
            } catch (e: Exception) {
                // Daca serverul nu raspunde, lista ramane goala
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun convertToQuestion(index: Int, levelId: Int, dto: QuestionDto): Question {
        val type = when (dto.type) {
            "MULTIPLE_CHOICE" -> QuestionType.MULTIPLE_CHOICE
            "TRUE_FALSE" -> QuestionType.TRUE_FALSE
            "CODE_FILL" -> QuestionType.CODE_FILL
            else -> QuestionType.MULTIPLE_CHOICE
        }
        return Question(
            id = index,
            levelId = levelId,
            type = type,
            text = dto.question,
            codeSnippet = dto.codeSnippet,
            options = dto.options,
            correctAnswer = dto.correctAnswer,
            explanation = dto.explanation
        )
    }

    fun selectAnswer(answer: String) {
        if (!_hasAnswered.value) {
            _selectedAnswer.value = answer
        }
    }

    fun submitAnswer() {
        val question = currentQuestion ?: return
        val selected = _selectedAnswer.value ?: return

        _hasAnswered.value = true
        _isCorrect.value = selected == question.correctAnswer

        if (_isCorrect.value) {
            _score.value += 10
            correctAnswersCount++
        } else {
            wrongAnswers++
        }
    }

    fun nextQuestion(currentLevelId: Int) {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < _questions.value.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswer.value = null
            _hasAnswered.value = false
            _isCorrect.value = false
        } else {
            val isPerfect = wrongAnswers == 0
            _unlockedLevels.value = _unlockedLevels.value + (currentLevelId + 1)
            _isQuizFinished.value = true
            sendLevelCompleteToServer(currentLevelId, isPerfect, correctAnswersCount)
        }
    }

    private fun sendLevelCompleteToServer(levelId: Int, perfect: Boolean, correctAnswers: Int) {
        viewModelScope.launch {
            try {
                val token = withTimeoutOrNull(5000) {
                    tokenManager.token.first { it != null }
                } ?: return@launch
                val response = api.completeLevel(
                    token = token,
                    request = CompleteLevelRequest(levelId, perfect, correctAnswers)
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        _xpEarned.value = body.xp_castigat
                        _xpTotal.value = body.xp_total
                    }
                }
            } catch (e: Exception) { }
        }
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _selectedAnswer.value = null
        _hasAnswered.value = false
        _isCorrect.value = false
        _score.value = 0
        _isQuizFinished.value = false
        wrongAnswers = 0
        _xpEarned.value = 0
        _xpTotal.value = 0
    }
}