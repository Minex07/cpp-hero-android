package com.example.proiect_licenta_cpphero.ui.quiz

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proiect_licenta_cpphero.R
import com.example.proiect_licenta_cpphero.model.Question
import com.example.proiect_licenta_cpphero.model.QuestionType
import com.example.proiect_licenta_cpphero.ui.theme.ThemeState
import com.example.proiect_licenta_cpphero.viewmodel.QuizViewModel
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    levelId: Int,
    viewModel: QuizViewModel,
    onQuizFinished: () -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(levelId) {
        viewModel.loadQuestionsForLevel(levelId)
    }

    val questions by viewModel.questions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val hasAnswered by viewModel.hasAnswered.collectAsState()
    val isCorrect by viewModel.isCorrect.collectAsState()
    val isQuizFinished by viewModel.isQuizFinished.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val score by viewModel.score.collectAsState()
    val isDark = ThemeState.isDarkTheme

    LaunchedEffect(isQuizFinished) {
        if (isQuizFinished) onQuizFinished()
    }

    val currentQuestion = questions.getOrNull(currentIndex)

    // State pentru CODE_FILL — se reseteaza la fiecare intrebare noua
    val blankCount = currentQuestion?.codeSnippet?.split("___")?.size?.minus(1) ?: 0
    var filledBlanks by remember(currentIndex, blankCount) {
        mutableStateOf(List<String?>(blankCount) { null })
    }

    // Auto-submit cand toate spatiile sunt completate
    LaunchedEffect(filledBlanks) {
        if (blankCount > 0
            && filledBlanks.size == blankCount
            && filledBlanks.all { it != null }
            && !hasAnswered
        ) {
            viewModel.selectAnswer(filledBlanks.joinToString(","))
            viewModel.submitAnswer()
        }
    }

    val backgroundColor = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0A0E21), Color(0xFF1D1E33)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF0F4FF), Color(0xFFDDE8F8)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00B4D8))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Se generează întrebările...",
                    color = if (isDark) Color.White.copy(alpha = 0.7f) else Color(0xFF4A6080),
                    fontSize = 15.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onBackClick) {
                        Text("← Înapoi", color = if (isDark) Color(0xFF8D8DAA) else Color(0xFF4A6080))
                    }
                    Text(
                        text = "Scor: $score",
                        color = Color(0xFF00B4D8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Progress bar
                if (questions.isNotEmpty()) {
                    val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()
                    Column {
                        Text(
                            text = "Întrebarea ${currentIndex + 1} din ${questions.size}",
                            color = if (isDark) Color(0xFF8D8DAA) else Color(0xFF4A6080),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF00B4D8),
                            trackColor = if (isDark) Color(0xFF1F2340) else Color(0xFFCCD8F0)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (hasAnswered) {
                    MascotWidget(isCorrect = isCorrect)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                currentQuestion?.let { question ->
                    if (question.type == QuestionType.CODE_FILL) {
                        CodeFillQuestion(
                            question = question,
                            filledBlanks = filledBlanks,
                            hasAnswered = hasAnswered,
                            isCorrect = isCorrect,
                            isDark = isDark,
                            onWordSelected = { word ->
                                val nextEmpty = filledBlanks.indexOfFirst { it == null }
                                if (nextEmpty != -1 && !hasAnswered) {
                                    val newBlanks = filledBlanks.toMutableList()
                                    newBlanks[nextEmpty] = word
                                    filledBlanks = newBlanks
                                }
                            },
                            onBlankTapped = { blankIdx ->
                                if (!hasAnswered && filledBlanks.any { it == null }) {
                                    val newBlanks = filledBlanks.toMutableList()
                                    newBlanks[blankIdx] = null
                                    filledBlanks = newBlanks
                                }
                            }
                        )
                    } else {
                        QuestionContent(
                            question = question,
                            selectedAnswer = selectedAnswer,
                            hasAnswered = hasAnswered,
                            isCorrect = isCorrect,
                            isDark = isDark,
                            onAnswerSelected = { viewModel.selectAnswer(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (hasAnswered) {
                        FeedbackCard(
                            isCorrect = isCorrect,
                            explanation = question.explanation,
                            correctAnswer = question.correctAnswer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Butonul "Gata" nu apare pentru CODE_FILL (auto-submit)
                    // "Urmatoarea" apare intotdeauna dupa ce s-a raspuns
                    if (question.type != QuestionType.CODE_FILL || hasAnswered) {
                        Button(
                            onClick = {
                                if (!hasAnswered) viewModel.submitAnswer()
                                else viewModel.nextQuestion(levelId)
                            },
                            enabled = if (question.type == QuestionType.CODE_FILL) hasAnswered
                            else selectedAnswer != null,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00B4D8),
                                disabledContainerColor = if (isDark) Color(0xFF1F2340) else Color(0xFFCCD8F0)
                            )
                        ) {
                            Text(
                                text = if (!hasAnswered) "Gata" else "Următoarea →",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodeFillQuestion(
    question: Question,
    filledBlanks: List<String?>,
    hasAnswered: Boolean,
    isCorrect: Boolean,
    isDark: Boolean,
    onWordSelected: (String) -> Unit,
    onBlankTapped: (Int) -> Unit
) {
    val code = question.codeSnippet ?: return
    val correctAnswers = question.correctAnswer.split(",")

    // Card cu textul intrebarii
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1F2340) else Color(0xFFDDE8F8)
        )
    ) {
        Text(
            text = question.text,
            modifier = Modifier.padding(16.dp),
            fontSize = 16.sp,
            color = if (isDark) Color.White else Color(0xFF1A3A5C),
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Bloc de cod cu spatii interactive
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1117), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF30363D), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        // Precalculam segmentele pentru fiecare linie
        var globalBlankIndex = 0
        val lineSegments = code.split("\n").map { line ->
            val parts = line.split("___")
            val segments = mutableListOf<Pair<String, Int>>()
            parts.forEachIndexed { i, part ->
                segments.add(part to -1)
                if (i < parts.size - 1) {
                    segments.add("" to globalBlankIndex)
                    globalBlankIndex++
                }
            }
            segments.toList()
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            lineSegments.forEach { segments ->
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    segments.forEach { (text, blankIdx) ->
                        if (blankIdx == -1) {
                            if (text.isNotEmpty()) {
                                Text(
                                    text = text,
                                    color = Color(0xFF79C0FF),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            val filledWord = filledBlanks.getOrNull(blankIdx)
                            val correctWord = correctAnswers.getOrNull(blankIdx)
                            val bgColor = when {
                                !hasAnswered && filledWord != null -> Color(0xFF00B4D8).copy(alpha = 0.3f)
                                hasAnswered && filledWord == correctWord -> Color(0xFF4CAF50).copy(alpha = 0.3f)
                                hasAnswered -> Color(0xFFF44336).copy(alpha = 0.3f)
                                else -> Color.Transparent
                            }
                            val borderColor = when {
                                !hasAnswered && filledWord != null -> Color(0xFF00B4D8)
                                hasAnswered && filledWord == correctWord -> Color(0xFF4CAF50)
                                hasAnswered -> Color(0xFFF44336)
                                else -> Color(0xFF8D8DAA)
                            }
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .background(bgColor, RoundedCornerShape(6.dp))
                                    .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                                    .clickable(
                                        enabled = !hasAnswered
                                                && filledWord != null
                                                && filledBlanks.any { it == null }
                                    ) { onBlankTapped(blankIdx) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filledWord ?: "___",
                                    color = if (filledWord != null) Color.White else Color(0xFF8D8DAA),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = if (filledWord != null) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
        text = "Alege cuvintele în ordine:",
        color = if (isDark) Color(0xFF8D8DAA) else Color(0xFF4A6080),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Word bank
    question.options.chunked(3).forEach { rowWords ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowWords.forEach { word ->
                val isUsed = word in filledBlanks
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (isUsed) Color(0xFF1F2340).copy(alpha = 0.3f)
                            else Color(0xFF00B4D8).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (isUsed) Color(0xFF2A2B45) else Color(0xFF00B4D8),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = !isUsed && !hasAnswered) { onWordSelected(word) }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = word,
                        color = if (isUsed) Color(0xFF4A5568) else Color(0xFF00B4D8),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            repeat(3 - rowWords.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// Pastram MascotWidget, QuestionContent si FeedbackCard identice ca inainte
@Composable
fun MascotWidget(isCorrect: Boolean) {
    if (isCorrect) {
        val offsetY = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            repeat(3) {
                offsetY.animateTo(-30f, animationSpec = tween(200, easing = EaseOut))
                offsetY.animateTo(0f, animationSpec = tween(200, easing = EaseIn))
            }
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = R.drawable.logo_happy),
                contentDescription = "Mascota fericita",
                modifier = Modifier.height(100.dp).offset { IntOffset(0, offsetY.value.roundToInt()) },
                contentScale = ContentScale.Fit
            )
        }
    } else {
        val offsetX = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            repeat(4) {
                offsetX.animateTo(-20f, animationSpec = tween(80))
                offsetX.animateTo(20f, animationSpec = tween(80))
            }
            offsetX.animateTo(0f, animationSpec = tween(80))
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = R.drawable.logo_sad),
                contentDescription = "Mascota trista",
                modifier = Modifier.height(100.dp).offset { IntOffset(offsetX.value.roundToInt(), 0) },
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun QuestionContent(
    question: Question,
    selectedAnswer: String?,
    hasAnswered: Boolean,
    isCorrect: Boolean,
    isDark: Boolean,
    onAnswerSelected: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1F2340) else Color(0xFFDDE8F8)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = question.text,
                fontSize = 16.sp,
                color = if (isDark) Color.White else Color(0xFF1A3A5C),
                fontWeight = FontWeight.Medium,
                lineHeight = 24.sp
            )
            question.codeSnippet?.let { code ->
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D1117), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF30363D), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = code,
                        fontSize = 13.sp,
                        color = Color(0xFF79C0FF),
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    question.options.forEach { option ->
        val borderColor = when {
            !hasAnswered && selectedAnswer == option -> Color(0xFF00B4D8)
            hasAnswered && option == question.correctAnswer -> Color(0xFF4CAF50)
            hasAnswered && selectedAnswer == option && !isCorrect -> Color(0xFFF44336)
            else -> if (isDark) Color(0xFF2A2B45) else Color(0xFFB0C4DE)
        }
        val bgColor = when {
            !hasAnswered && selectedAnswer == option -> Color(0xFF00B4D8).copy(alpha = 0.15f)
            hasAnswered && option == question.correctAnswer -> Color(0xFF4CAF50).copy(alpha = 0.15f)
            hasAnswered && selectedAnswer == option && !isCorrect -> Color(0xFFF44336).copy(alpha = 0.15f)
            else -> if (isDark) Color(0xFF1F2340) else Color(0xFFEAF0FF)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .background(bgColor, RoundedCornerShape(12.dp))
                .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable(enabled = !hasAnswered) { onAnswerSelected(option) }
                .padding(16.dp)
        ) {
            Text(
                text = option,
                color = if (isDark) Color.White else Color(0xFF1A3A5C),
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun FeedbackCard(isCorrect: Boolean, explanation: String, correctAnswer: String) {
    val bgColor = if (isCorrect) Color(0xFF1B5E20).copy(alpha = 0.4f) else Color(0xFFB71C1C).copy(alpha = 0.4f)
    val borderColor = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = if (isCorrect) "🎉 Bravo! Răspuns corect!" else "❌ Răspuns greșit",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (!isCorrect) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Răspuns corect: $correctAnswer",
                    color = Color(0xFF4CAF50),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = explanation, color = Color(0xFFCCCCCC), fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}