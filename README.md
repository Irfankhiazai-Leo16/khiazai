# Kids Alphabet Tracer (Android — Kotlin + Jetpack Compose)

A touch-and-stylus alphabet tracing and pronunciation app for young children supporting **English**, **Urdu (اردو)**, and **Arabic (العربية)**.

## Features
- **Local Sign-Up & Login (`SignUpScreen.kt`, `UserPreferences.kt`)**: Child's name, age, username/email, and SHA-256 hashed password saved offline via `SharedPreferences`.
- **3-Language Front Page (`LanguageSelectionScreen.kt`)**: Select **English (A–Z)**, **Urdu (ا–ے)**, or **Arabic (أ–ي)** with per-language progress tracking.
- **Interactive Touch & Stylus Tracing (`TracingScreen.kt`, `LetterTraceEvaluator.kt`)**:
  - Displays each letter's dotted structural outline underneath.
  - Supports finger touch and stylus/pen input (including tapping dots/nuqtas).
  - Evaluates glyph coverage and stroke precision; encourages the child to keep trying until the shape closely matches.
- **Native Text-to-Speech Pronunciation (`PronunciationManager.kt`)**:
  - Automatically pronounces the letter in the selected language (`en-US`, `ur-PK`, `ar-SA`) once traced accurately.
  - Includes a prompt to open Android TTS voice installation if an offline Urdu/Arabic voice pack is missing on the device.

## Opening & Running in Android Studio
1. Open Android Studio and choose **File → Open...**
2. Select the `KidsAlphabetTracer` folder.
3. Let Gradle sync (`AGP 8.5.2`, `Kotlin 2.0.20`, `compileSdk 34`).
4. Run on an Android device or emulator (`minSdk 24`).
