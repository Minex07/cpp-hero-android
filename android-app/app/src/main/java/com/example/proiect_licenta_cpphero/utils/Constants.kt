package com.example.proiect_licenta_cpphero.utils

import com.example.proiect_licenta_cpphero.model.Difficulty
import com.example.proiect_licenta_cpphero.model.Level
import com.example.proiect_licenta_cpphero.model.Question
import com.example.proiect_licenta_cpphero.model.QuestionType

object Constants {

    const val BASE_URL = "https://convertible-granted-buys-follow.trycloudflare.com/"

    val LEVELS = listOf(
        Level(
            id = 1,
            title = "Bazele C++",
            description = "Variabile, tipuri de date, operatori",
            difficulty = Difficulty.BEGINNER,
            chapter = "Introducere",
            isUnlocked = true
        ),
        Level(
            id = 2,
            title = "Structuri de control",
            description = "If, for, while, switch",
            difficulty = Difficulty.BEGINNER,
            chapter = "Control Flow",
            isUnlocked = false
        ),
        Level(
            id = 3,
            title = "Funcții",
            description = "Declarare, parametri, recursivitate",
            difficulty = Difficulty.INTERMEDIATE,
            chapter = "Funcții",
            isUnlocked = false
        ),
        Level(
            id = 4,
            title = "Pointeri",
            description = "Pointeri, referințe, memorie dinamică",
            difficulty = Difficulty.INTERMEDIATE,
            chapter = "Pointeri",
            isUnlocked = false
        ),
        Level(
            id = 5,
            title = "OOP",
            description = "Clase, obiecte, moștenire, polimorfism",
            difficulty = Difficulty.ADVANCED,
            chapter = "Programare Orientată pe Obiecte",
            isUnlocked = false
        )
    )

    val MOCK_QUESTIONS = listOf(
        Question(
            id = 1,
            levelId = 1,
            type = QuestionType.MULTIPLE_CHOICE,
            text = "Care este tipul de date corect pentru a stoca un număr întreg în C++?",
            options = listOf("float", "int", "string", "bool"),
            correctAnswer = "int",
            explanation = "În C++, tipul 'int' este folosit pentru numere întregi. 'float' e pentru zecimale, 'string' pentru text, 'bool' pentru true/false."
        ),
        Question(
            id = 2,
            levelId = 1,
            type = QuestionType.MULTIPLE_CHOICE,
            text = "Ce afișează următorul cod?",
            codeSnippet = """
                #include <iostream>
                using namespace std;
                int main() {
                    int x = 5;
                    cout << x * 2;
                    return 0;
                }
            """.trimIndent(),
            options = listOf("5", "10", "52", "Eroare"),
            correctAnswer = "10",
            explanation = "Variabila x are valoarea 5, iar 5 * 2 = 10. cout afișează rezultatul înmulțirii."
        ),
        Question(
            id = 3,
            levelId = 1,
            type = QuestionType.TRUE_FALSE,
            text = "În C++, variabilele trebuie declarate cu un tip de date înainte de folosire.",
            options = listOf("Adevărat", "Fals"),
            correctAnswer = "Adevărat",
            explanation = "C++ este un limbaj cu tipare statică — fiecare variabilă trebuie să aibă un tip declarat explicit (int, float, string etc.)."
        )
    )
}