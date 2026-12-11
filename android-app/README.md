# C++ Hero (Android app)

Android app for learning C++ through short quizzes. The user registers, goes through levels grouped by chapter, answers questions with explanations, and earns XP and daily streaks. This repository contains the **Android client**; it talks to a separate REST API.

## Features

- Register, login and logout (JWT token stored locally with DataStore).
- 5 levels: C++ basics, control structures, functions, pointers, OOP (beginner to advanced).
- Question types: multiple choice, true/false and code fill; each answer comes with an explanation, and code snippets can be shown in the question.
- Result screen at the end of every level.
- XP, current streak and best streak; a progress screen with the levels completed.
- Leaderboard with all players.
- Settings: change username, dark/light theme, logout.
- The interface is in Romanian.

## Tech stack

- Kotlin, Jetpack Compose (Material 3)
- MVVM: `ViewModel` + `StateFlow`
- Retrofit + OkHttp (with a logging interceptor) + Gson
- Kotlin coroutines
- Jetpack DataStore (token and username)
- Min SDK 26, target SDK 36

## Project structure

```
app/src/main/java/com/example/proiect_licenta_cpphero/
  MainActivity.kt      screen navigation
  model/               data classes (levels, questions, API requests and responses)
  viewmodel/           Auth, Quiz, Progress, Leaderboard, Settings
  ui/                  Compose screens: auth, home, quiz, progress, leaderboard, settings, theme
  utils/               Retrofit client, API interface, token storage, constants
```

## Backend API

The app expects a REST API that returns JSON and uses a JWT in the `Authorization` header:

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `auth/register` | Create an account |
| POST | `auth/login` | Log in, returns token and user |
| PUT | `user/change-username` | Change username |
| GET | `progress/stats` | XP and streaks |
| POST | `progress/complete-level` | Save a finished level and get XP |
| GET | `progress/levels` | Progress per level |
| GET | `leaderboard` | Players ranked by XP |
| GET | `quiz/questions/{levelId}` | Questions of a level |

**The backend is not included in this repository.**

## Build and run

1. Open the project in Android Studio.
2. Set `BASE_URL` in `utils/Constants.kt` to the address of a server that implements the API above. The value in the code is a temporary Cloudflare tunnel address that I used during development, so it will most likely not respond.
3. Run the `app` configuration on an emulator or a device (Android 8.0+).

## Known limitations

- It cannot be used without the backend.
- Only 5 levels; the level list is defined in the app, while the questions come from the server.
- `MOCK_QUESTIONS` in `Constants.kt` are sample questions from early development and are not used anymore.
