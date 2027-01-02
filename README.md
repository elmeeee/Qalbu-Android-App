# SĀAT (ساعات) — Modern & Elegant Islamic Companion App

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/KMP-Supported-6B46C1?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.10.00-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Android SDK](https://img.shields.io/badge/Android-SDK%2030%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt%202.59-FDAE04?style=for-the-badge)
![License](https://img.shields.io/badge/License-Proprietary-red?style=for-the-badge)

**Sāat (ساعات)** is a modern Muslim companion application designed for the Android platform and powered by a **Kotlin Multiplatform (KMP)** architecture. Combining serene **Material 3** aesthetics, an ad-free experience, and comprehensive spiritual functionality to accompany every moment of your daily worship.

[Key Features](#key-features) • [Architecture & Tech Stack](#architecture--tech-stack) • [System Requirements](#system-requirements) • [Setup Guide](#setup--configuration) • [Build & Release](#build--release)

</div>

---

## Key Features

### 1. Precision Prayer Times & Adhan Alarm
* **Accurate Calculations**: Powered by the `Adhan` library for precise prayer time calculations based on actual location coordinates (GPS / Network).
* **Full-Screen Adhan Alarm (`AdhanAlarmActivity`)**: Dedicated full-screen alarm view when prayer time arrives with crisp adhan audio and intuitive notification controls.
* **Upcoming Prayer Countdown**: Real-time summary and countdown for upcoming prayer times.

### 2. Digital Al-Quran & Audio Recitation
* **Surah & Verse Reader**: Comfortable reading view with Arabic text and translations alongside customizable font scaling.
* **Audio Recitation**: High-quality murottal playback using **AndroidX Media3 ExoPlayer** with background audio playback support.
* **Quran Foundation Integration**: Secure integration using **OAuth 2.0 PKCE Flow** via Custom Tabs for continue-reading sessions and bookmark synchronization.

### 3. Digital Qibla Compass
* **Real-Time Sensor Orientation**: Accurate Qibla direction locator utilizing device magnetometer and accelerometer sensors.

### 4. Spiritual Tools Suite
* **Digital Tasbih / Dhikr Counter**: Interactive dhikr counter with tactile haptic feedback response.
* **Supplications & Dhikr**: Comprehensive collection of daily supplications alongside **Manzil** recitations.
* **Qiyamullail Assistant**: Night prayer tracker and notification guide.
* **Zakat & Faraidh Calculators**:
  * **Zakat Calculator**: Detailed calculations for Zakat Maal (Savings, Gold, Income) and Zakat Fitrah.
  * **Faraidh Calculator**: Islamic inheritance division calculator compliant with Sharia law.

### 5. AI-Powered Spiritual Reflection
* **AI Reflection**: Daily Islamic reflection draft feature on the *Today* tab powered by generative LLM APIs (Groq API).
* **Ask Kīmi**: Groq-powered Q&A on Islamic teachings, Qur'an, hadith, duas, fiqh, and Islamic history, with selectable GPT-OSS 120B and Qwen 3.8 27B models and Quran/dua cards resolved from local app data.

### 6. Home Screen Widgets (Interactive & Transparent)
* **8 Native App Widgets** (`RemoteViews` with idempotent `WidgetTapQueue`):
  * **Prayer Times**: Small, Medium, Large (chronometer countdown), Times list, and **Next Prayer (Transparent/Clear)** for wallpapers.
  * **Quick Attend (`QuickAttendWidgetProvider`)**: One-tap check-in for the active prayer.
  * **Interactive Tasbih (`TasbihWidgetProvider`)**: Count dhikr and switch presets directly from the home screen.
  * **Reading & Streak (`ReadingStreakWidgetProvider`)**: Jump back to the last read ayah with live streak status.

### 7. Reliability, Privacy & Spiritual Continuity
* **Adhan Decision Engine (`AdhanDecisionEngine`)**: Pure Kotlin policy handling stale-alarm suppression, Friday Jumu'ah quiet mode, silent/vibrate ringer respect, active call interruption monitoring, explicit AudioFocus handling, custom vs follow-device alarm volume, and 200-event local diagnostic log (`AdhanAlarmLog`).
* **OEM Reliability Checklist (`AdhanReliabilitySettingsCard`)**: Live checks for notifications, adhan channel, exact alarm, full-screen intent (API 34+), battery optimization, and OEM autostart intents.
* **Murottal Sleep Timer & Fade-Out**: Duration presets with smooth 30s quadratic fade-out plus stop-at-end-of-surah mode in `AudioPlayerController`.
* **Monthly Worship Recap (`MonthlyRecapScreen`)**: Free shareable summary that excludes menstrual/maternal paused days from mandatory prayer expectations.
* **Family Domain Module**: Privacy-first contracts (`FamilyModels`) ready for Firestore integration.

---

## Architecture & Tech Stack

This application adheres strictly to Google's recommended modern Android architecture guidelines, leveraging **Clean Architecture**, **Layered Separation of Concerns**, and **Unidirectional Data Flow (UDF)**.

### System Architecture Overview

```mermaid
graph TD
    subgraph Presentation ["Presentation Layer"]
        Compose["Jetpack Compose UI Screens"]
        VM["ViewModels (StateFlow / UiState)"]
        Widget["Jetpack Glance Widgets"]
        AdhanUI["Adhan Fullscreen Alarm Activity"]
    end

    subgraph Domain ["Domain Layer"]
        UC["UseCases / Interactors"]
        Entities["Domain Models & Entities"]
        RepoSpec["Repository Contracts (Interfaces)"]
    end

    subgraph Infrastructure ["Infrastructure & Data Layer"]
        RepoImpl["Repository Implementations"]
        RemoteDS["Remote Data Sources<br/>(Retrofit, Ktor, Groq AI API)"]
        LocalDS["Local Data Sources<br/>(DataStore Preferences)"]
        AdhanLib["Batoul Apps Adhan Engine"]
        MediaExo["Media3 ExoPlayer Service"]
    end

    subgraph KMP ["Kotlin Multiplatform Shared Module"]
        CommonLogic["commonMain (Shared Models & Logic)"]
    end

    Compose -->|Emits User Events| VM
    VM -->|Exposes UiState| Compose
    Widget -->|Reads State| RepoSpec
    AdhanUI -->|Triggers Notification| AdhanLib
    
    VM -->|Invokes| UC
    UC -->|Operates on| Entities
    UC -->|Calls| RepoSpec
    
    RepoImpl -.->|Implements| RepoSpec
    RepoImpl -->|Fetches Data| RemoteDS
    RepoImpl -->|Persists Data| LocalDS
    RepoImpl -->|Calculates Times| AdhanLib
    RepoImpl -->|Controls Playback| MediaExo
    RepoImpl -->|Uses Shared Code| CommonLogic
```

### Unidirectional Data Flow (UDF)

```mermaid
flowchart LR
    User(["User Action"]) -->|1. Event| VM["ViewModel"]
    VM -->|2. Execute Business Logic| UC["UseCase / Repository"]
    UC -->|3. Data Result| VM
    VM -->|4. Update State| State["UiState (StateFlow)"]
    State -->|5. Recompose UI| UI["Compose UI"]
```

### Core Tech Stack

| Component | Technology / Library |
| :--- | :--- |
| **Primary Language** | Kotlin 2.2.10 |
| **Multiplatform Architecture** | Kotlin Multiplatform (KMP) |
| **UI Framework** | Jetpack Compose + Material 3 (BOM `2025.10.00`) |
| **Dependency Injection** | Hilt `2.59` |
| **Async & Concurrency** | Kotlin Coroutines `1.9.0` + StateFlow |
| **Prayer Times** | Batoul Apps `Adhan 1.2.1` |
| **Media Player** | AndroidX Media3 ExoPlayer `1.5.1` |
| **Networking** | Retrofit `2.11.0` + OkHttp `4.12.0` + Kotlinx Serialization |
| **Authentication & Sync** | Firebase Auth/Firestore + Credential Manager + RevenueCat `10.15.1` |
| **App Widgets** | Native `AppWidgetProvider` (`RemoteViews`) + `WidgetTapQueue` |
| **Local Storage** | DataStore Preferences `1.1.1` + Encrypted SharedPreferences + SQLite |
| **Camera** | AndroidX CameraX `1.4.1` |

---

## Project Module Structure

```text
Saat-Android/
├── app/                          # Android Application Module
│   └── src/main/java/app/kamy/saatApp/
│       ├── core/                 # Core Utilities, Extensions & Base Classes
│       ├── design/               # Material 3 Theme, Color Palette, Typography & UI Components
│       ├── di/                   # Dependency Injection Modules (Hilt)
│       ├── domain/               # Business Logic, Models & Use Cases
│       ├── features/             # Feature Modules / UI Screens
│       │   ├── account/          # User Profile & Settings
│       │   ├── quran/            # Surah Index & Bookmarks
│       │   ├── reader/           # Ayah Reading View & Audio Player
│       │   ├── share/            # Verse & Quote Sharing
│       │   ├── today/            # Home Dashboard: Prayer Times, AI Reflection, Hijri Date
│       │   └── tools/            # Tasbih, Qibla, Zakat, Faraidh, Supplications/Manzil, Qiyam
│       └── infrastructure/       # Repository Implementations & Network Clients
├── shared/                       # Kotlin Multiplatform (KMP) Shared Module
│   └── src/
│       ├── commonMain/           # Shared Business Logic (Android & iOS)
│       ├── androidMain/          # Android-Specific Implementations
│       └── iosMain/              # iOS-Specific Implementations
├── build_release.sh              # Interactive Script for Building AAB / APK
└── local.properties.example      # Secrets & Environment Configuration Template
```

---

## System Requirements

Ensure your development environment meets the following minimum requirements:

- **JDK**: Java Development Kit (JDK) 17
- **Android Studio**: Android Studio Ladybug / Meerkat (or newer)
- **Minimum Android SDK**: API Level 30 (Android 11)
- **Target / Compile Android SDK**: API Level 36 (Android 16)
- **Gradle / AGP**: Gradle 9.5.x with AGP 9.3.1

---

## Setup & Configuration

### 1. Clone the Repository
```bash
git clone https://github.com/elmeeee/Qalbu-Android-App.git
cd Qalbu-Android-App
```

### 2. Configure `local.properties`
Create your local environment file by copying `local.properties.example`:

```bash
cp local.properties.example local.properties
```

Populate the required credentials in `local.properties`:

```properties
# Quran Foundation OAuth client secrets
QF_OAUTH_CLIENT_SECRET_DEBUG=your_debug_client_secret
QF_OAUTH_CLIENT_SECRET_RELEASE=your_release_client_secret

# Groq API Key (Optional: Powers Ask Kīmi and AI Reflection)
API_KEY_GROQ=your_groq_api_key
AI_MODEL=qwen/qwen3-32b

# Release Signing Keystore (For production release builds)
RELEASE_STORE_FILE=keystore/saat-release.jks
RELEASE_STORE_PASSWORD=your_store_password
RELEASE_KEY_ALIAS=saat
RELEASE_KEY_PASSWORD=your_key_password
```

### 3. Build & Run
Open the project in **Android Studio**, wait for Gradle sync to complete, select the `app` run configuration, and run on an Emulator or connected Android device.

Alternatively, build via the command line:
```bash
./gradlew assembleDebug
```

---

## Build & Release

The project includes an interactive build assistant `./build_release.sh`.

Execute the script from the root directory:
```bash
chmod +x build_release.sh
./build_release.sh
```

The interactive CLI wizard will prompt you to build:
1. **AAB (Android App Bundle)** — Ready for Google Play Store upload (`app/build/outputs/bundle/release/app-release.aab`)
2. **APK (Android Package)** — Ready for QA testing / Direct installation (`app/build/outputs/apk/release/app-release.apk`)
3. **Both (AAB & APK)**

---

## License & Copyright

© 2026 **Elmee**. All Rights Reserved.

---
<div align="center">
  <i>Built with devotion to enrich your daily spiritual journey.</i>
</div>
