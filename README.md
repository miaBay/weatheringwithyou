# weatheringwithyou
A modern Android weather application built with Jetpack Compose and Firebase Authentication, featuring real-time weather updates, location handling, and offline history storage.

Features

User Authentication
Email/Password registration & login (Firebase Auth)
Google Sign-In integration

Weather Information
Shows current weather (city, country, temperature in °C, sunrise & sunset)
Weather icons adapt dynamically (☀️ 🌙 🌧️ depending on time & condition)
Weather background animations using Lottie

Tabs Navigation
Current Weather Tab → displays the latest weather for the current location
History Tab → stores previously fetched weather reports locally using Room

Location Handling
Detects if GPS is disabled and prompts the user with a resolution dialog
Permission handling for fine & coarse location access
Handles denied permissions gracefully with dedicated UI screens

Connectivity Handling
Detects no-internet scenarios and shows a themed "No Connection" screen

Offline Support
Saves weather history in Room database for offline access

Error Handling
Friendly error messages for sign-in failures (invalid credentials, no Google accounts, etc.)
Alert dialogs for specific authentication & location errors

🛠️ Tech Stack

Language: Kotlin

UI: Jetpack Compose, Material3

Architecture: MVVM (ViewModel + Repository)

Async: Kotlin Coroutines + Flow + StateFlow


Dependency Injection: Hilt (Dagger)

Local Storage: Room Database

Preferences: DataStore + SharedPreferences

Network: Retrofit + OkHttp (OpenWeather API)

Authentication: Firebase Auth (Email/Password, Google Sign-In, Credential Manager)

Animations: Lottie
