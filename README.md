# weatheringwithyou
A modern Android weather application built with Jetpack Compose and Firebase Authentication, featuring real-time weather updates, location handling, and offline history storage.

Features
- User Authentication
  > Email/Password registration & login (Firebase Auth)
  > Google Sign-In integration
- Weather Information
  > Shows current weather (city, country, temperature in °C, sunrise & sunset)
  > Weather icons adapt dynamically (☀️ 🌙 🌧️ depending on time & condition)
  > Weather background animations using Lottie
- Tabs Navigation
  > Current Weather Tab → displays the latest weather for the current location
  > History Tab → stores previously fetched weather reports locally using Room
- Location Handling
  > Detects if GPS is disabled and prompts the user with a resolution dialog
  > Permission handling for fine & coarse location access
  > Handles denied permissions gracefully with dedicated UI screens
- Connectivity Handling
  > Detects no-internet scenarios and shows a themed "No Connection" screen
- Offline Support
  > Saves weather history in Room database for offline access
- Error Handling
  > Friendly error messages for sign-in failures (invalid credentials, no Google accounts, etc.)
  > Alert dialogs for specific authentication & location errors


🛠️ Tech Stack
- Language: Kotlin
- UI: Jetpack Compose, Material3
- Architecture: MVVM (ViewModel + Repository)
- Async: Kotlin Coroutines + Flow + StateFlow
- Dependency Injection: Hilt (Dagger)
- Local Storage: Room Database
- Preferences: DataStore + SharedPreferences
- Network: Retrofit + OkHttp (OpenWeather API)
- Authentication: Firebase Auth (Email/Password, Google Sign-In, Credential Manager)
- Animations: Lottie


Screenshots:
- Login/SignUp Screen
<img width="544" height="866" alt="image" src="https://github.com/user-attachments/assets/119be8ea-6c2d-4bcf-a35e-fce005799e37" />

- Weather Screen
<img width="412" height="861" alt="image" src="https://github.com/user-attachments/assets/a9073524-e981-4512-9a1c-0877c14a0a24" />

- History Screen
<img width="398" height="861" alt="image" src="https://github.com/user-attachments/assets/663f5ab2-296c-4ba4-ab10-96f0772088bc" />

- GPS Disabled Screen
<img width="411" height="869" alt="image" src="https://github.com/user-attachments/assets/4d599103-afde-4591-8026-fc815c681b13" />


🚀 Getting Started
1. Clone the repo
- git clone https://github.com/<your-username>/weathering-with-you.git
- cd weathering-with-you

2. Open in Android Studio
- Minimum Android Studio Ladybug or newer
- Compile SDK: 36
- Minimum SDK: 24

3. Setup Firebase (Optional)
- Create a Firebase project in Firebase Console
- Enable Email/Password and Google Sign-In authentication
- Add google-services.json under app/

4. Setup OpenWeather API
- Get a free API key from OpenWeather
- Add it in your local.properties:
- WEATHER_API_KEY=your_api_key_here

5. Run the App 🚀


---
## 📫 Connect with Me  

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Profile-blue?logo=linkedin)](https://www.linkedin.com/in/miko-galabay-10b748107/)  
[![GitHub](https://img.shields.io/badge/GitHub-MikoGalabay-black?logo=github)](https://github.com/miaBay)
