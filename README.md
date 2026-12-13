# Little Genius – Interactive Toddler & Preschool Learning Android App

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6750A4)](https://m3.material.io)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-informational)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-success)](https://developer.android.com)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20MVVM-0A66C2)](https://developer.android.com/topic/architecture)
[![DI](https://img.shields.io/badge/DI-Koin%204.0.2-FF6F00)](https://insert-koin.io)
[![Persistence](https://img.shields.io/badge/Persistence-Room%202.7%20%2B%20DataStore-00897B)](https://developer.android.com/training/data-storage)

> **Little Genius** is an enterprise-grade, offline-first **Android toddler and preschool learning application** (ages 2–4) built with **Kotlin, Jetpack Compose, Material Design 3, Clean MVVM Architecture, Koin, Room, and DataStore Preferences**. Designed with a Montessori-inspired pastel visual identity, bilingual **English + Hindi (Devanagari)** voice and visual curriculum, custom animated **3D clay-style Canvas illustrations**, an adaptive **phone & tablet** UI, and a full **multi-theme Light/Dark Design System**.

**Developed by [Padmakar Garg](https://gargpadmakar.github.io/)**

---

## Table of Contents

- [Overview & Product Vision](#overview--product-vision)
- [Key Features & Bilingual Curriculum](#key-features--bilingual-curriculum)
- [Theme Management & Design System](#theme-management--design-system)
- [Responsive Multi-Device Architecture](#responsive-multi-device-architecture)
- [System Architecture & Tech Stack](#system-architecture--tech-stack)
- [Project Structure](#project-structure)
- [Getting Started & Build Instructions](#getting-started--build-instructions)
- [Testing & Quality Assurance](#testing--quality-assurance)
- [Child Safety, Privacy & Accessibility](#child-safety-privacy--accessibility)
- [Author & Ownership](#author--ownership)

---

## Overview & Product Vision

Early childhood mobile education requires zero visual clutter, oversized tactile targets, calming aesthetics, instant audio-visual reinforcement, and strict child safety. **Little Genius** delivers an ad-free, offline-ready preschool learning suite featuring **Bobo the friendly baby elephant mascot** (`BabyElephantMascot`), custom programmatic Compose Canvas artwork (`CartoonIllustrations`), gentle pronunciation guidance via Android `TextToSpeech` + synthesized playful sound effects (`AudioEngine`), and gated parental analytics (`ParentDashboardScreen`).

### Core Product Pillars

- **Bilingual Early Learning (English & Hindi)**: Teaches **English ABCD (A–Z)**, **Hindi Varnamala (स्वर & व्यंजन)** with bundled `Noto Sans Devanagari` typography, **Numbers (1–20 / १–२०)**, **Fruits & Vegetables**, **Animals & Birds**, **Colors & Shapes**, **My Body (Body & Face Parts)**, **Multiplication Tables (1–10)**, **My Family**, **Vehicles & Transport**, **Daily Activities & Good Habits**, **Feelings & Emotions**, and **Phonics & Beginning Sounds (A–Z)**.
- **Unified 5-Stage Learning Flow (`LearningStage`)**: Structured **Learn → Listen → Identify → Play → Revise** progression backed by reusable toddler-safe quiz, memory-matching, category-sorting, and revision deck components.
- **Montessori Visual & Motion Craft**: Soft 3D clay-style vector artwork, lifecycle-aware & reduced-motion-compliant animations, fast frame-1 Home rendering, `Fredoka` + `Nunito` rounded preschool typography, and zero cognitive overload.
- **Enterprise-Grade Engineering**: Clean MVVM separation, reactive `StateFlow` pipelines, compile-time safe Navigation Compose (`@Serializable` routes), Room v2 progress tracking (`MIGRATION_1_2`), DataStore settings persistence, asynchronous SoundPool preloading + transient audio focus, and zero-flicker theme initialization.

---

## Key Features & Bilingual Curriculum

| Learning Module | Scope & Content | Interactive Capabilities |
| :--- | :--- | :--- |
| **English ABCD** | Full **A–Z** (`26` flashcards) | Uppercase & lowercase letters, phonetic hint, spoken phrase, custom illustration, auto-speak, Repeat/Next/Previous controls |
| **Hindi वर्णमाला (Varnamala)** | **13 स्वर (अ–अः)** + **36 व्यंजन (क–ज्ञ)** (`49` flashcards) | Dedicated Swar/Vyanjan tabs, Devanagari script, English transliteration, bilingual word pairing (e.g., *अ – अनार*, *क – कबूतर*), Hindi TTS |
| **Numbers** | **1–20** (`१–२०` Hindi numerals) | English & Hindi number words, interactive countable object visuals, step-by-step voice counting |
| **Fruits & Vegetables** | Curated healthy produce (`10` items) | Tabbed explorer (`Fruits` / `Vegetables`), English & Hindi names, colorful clay illustrations |
| **Animals & Birds** | Friendly wildlife & birds (`12` items) | Tabbed explorer (`Animals` / `Birds`), playful animal sound labels & audio cues (*Meow, Woof, Moo, Quack, Hoot*) |
| **Colors & Shapes** | **8 Colors** + **5 Shapes** (`13` items) | Color splash visuals, geometric clay shapes (*Circle, Square, Triangle, Rectangle, Star*), English & Hindi vocabulary |
| **My Body** | **20 External Body Parts** + **10 Face Parts** (`24` unique) | Interactive child-safe human body & face explorer, highlight rings, English & Hindi meanings, *"Touch Your..."* interactive challenge & visual quiz |
| **Multiplication Tables** | **Tables 1 to 10** (scalable to `1–20`) | Visual grouping dots, step-by-step spoken recitation (*"Two threes are six"*), gentle missing-product quiz |
| **My Family** | **10 Family Relationships** (*Mother, Father, Brother, Sister, Baby, Grandmother, Grandfather, Uncle, Aunt, Family*) | One-at-a-time spotlight + selector strip, Hindi relationship variations (*दादी/नानी, दादा/नाना, चाचा/मामा, चाची/बुआ/मौसी*), *"Who is this?"* identification quiz & memory match |
| **Vehicles & Transport** | **16 Vehicles** across **Road (8), Air (3), Water (3), Railway (2)** | Transport filter tabs, synthesized low-volume vehicle sound effects, *"Which vehicle makes this sound?"* quiz, category sorting & memory match |
| **Daily Activities & Good Habits** | **11 Daily Routines** + **8 Good Habits** (`19` items) | Numbered morning-to-bedtime routine sequence, *"What Comes Next?"* quiz, Routine vs. Good Habit sorting game, joyful non-punitive encouragement |
| **Feelings & Emotions** | **10 Child-Safe Emotions** (*Happy, Sad, Angry, Excited, Surprised, Scared, Sleepy, Confused, Calm, Proud*) | Friendly expressions, real-life toddler moments, non-shaming cozy tips, *"How are you feeling?"* check-in board & expression matching |
| **Phonics & Beginning Sounds** | **All 26 A–Z Phonemes** (`/æ/`..`/z/`) | Teaches true phoneme sounds separately from letter names, highlighted starting letter, dedicated **Play Sound** & **Play Word** audio, beginning-sound quiz & letter-picture matching |
| **Learning Games Hub** | **6** Interactive Mini-Games | *Find the Letter*, *Picture Match*, *Color Explorer*, *Count With Me*, *Animal Sounds*, and *Hindi अक्षर* |
| **My Stars & Rewards** | Persistent Star Counter & **13** Unlockable Stickers | Celebratory star bursts, module-specific milestone badges, category mastery & continue-learning resume card |
| **Parent Dashboard** | Math-Gated Parental Control Center | Module visit/activity/quiz/revision metrics, total learning time, voice/SFX/auto-speak toggles, speech speed (`Slow` / `Normal`), Hindi prompt toggle, Theme & Appearance settings, progress reset |

### Animated Mascot Moods (`MascotMood`)

`BabyElephantMascot` dynamically reacts to child interactions across **8 distinct expressive states**:
`WELCOME` · `IDLE` (breathing & natural blinking) · `HAPPY_JUMP` · `THINKING` · `WAVING` · `CELEBRATING` · `ENCOURAGING` · `SLEEPING`

---

## Theme Management & Design System

Little Genius implements a centralized, token-driven **Material 3 Theme Management System** engineered for live switching without `Activity` recreation and zero cold-start flicker.

### 4 Curated Preschool Themes (Light + Cozy Dark Palettes)

1. **Little Sunshine (Default)**: Warm Cream (`#FFF9F0`), Soft Yellow (`#FFE49A`), Mint Green (`#C5E8D1`), Soft Peach (`#FFD3BE`), Dark Text (`#343434`).
2. **Sky Dream**: Soft Sky Blue, Cloud White, Lavender, and gentle blue accents.
3. **Peach Blossom**: Warm Peach, Soft Pink, Cream, and gentle coral accents.
4. **Nature Garden**: Mint Green, Soft Leaf Green, Warm Yellow, and natural cream surfaces.

### Appearance Modes & Child-Friendly Dark Mode

- Supports **Light Mode**, **Dark Mode**, and **System Default** (`AppearanceMode`).
- Dark palettes use warm, low-glare twilight surfaces (never harsh `#000000` inversion) while preserving illustration clarity, flashcard contrast (`flashcardTint`, `flashcardAccent`, `contrastContentOn`), and WCAG-safe text readability (`>= 7.0:1` primary text contrast ratio on backgrounds and surfaces).
- **Theme & Appearance Screen (`ThemeSettingsScreen`)**: Accessible inside the gated Parent Dashboard with a **Live Preview** card, **Appearance Mode** selector, **4 Theme Cards** showing mini UI scene previews and 5-color swatch palettes, clear active badges, and **Reset to Default Theme**.
- **Anti-Flicker & Instant Home Startup**: `ThemeManager` preloads from `SettingsDataStore` with a bounded startup wait and serializes rapid writes via `Mutex`, while `AudioEngine` loads SoundPool WAV assets asynchronously on `Dispatchers.IO` and defers `TextToSpeech` initialization post-first-frame so `HomeScreen` renders immediately without jank.

---

## Responsive Multi-Device Architecture

All learning, game, dashboard, and theme screens adapt dynamically to available window dimensions (`WindowInfo.kt` / `rememberWindowAdaptiveInfo()`):

- **Small Phones (`320dp–359dp`)**: Single-column grids, compact mascot sizing, scaled headers, scroll-safe vertical spacing.
- **Standard & Large Phones (`360dp–599dp`)**: Balanced 2-column home & game grids (14 paired category cards + wide *My Learning Stars* footer) with bottom-friendly flashcard navigation.
- **Compact & Large Tablets (`600dp–839dp`, `840dp+`) & Landscape**: Balanced 3-column home grid (5 uniform rows of 3 across all 15 tiles), intentional **two-pane learning layouts** (large illustration pane paired with controls/typography pane), centered readable max-width containers (`widthIn`), and two-pane Theme Settings layout (`>= 720dp`).
- **Edge-to-Edge**: Uses `enableEdgeToEdge()`, `WindowInsets.safeDrawing`, and dynamic system bar icon contrast adjustment.

---

## System Architecture & Tech Stack

Little Genius follows **Clean MVVM Architecture** with unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle`) and strict separation of concerns:

```
┌────────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (Jetpack Compose)            │
│  MainActivity ─▶ AppTheme (ThemeManager) ─▶ LittleGeniusNavHost    │
│  14 Learning Modules · Common Game System · Stars · Parent Center  │
│  ViewModels: AppSessionViewModel · GameViewModel                   │
└───────────────────────────────┬────────────────────────────────────┘
                                │ StateFlow / Events
┌───────────────────────────────▼────────────────────────────────────┐
│                        Domain & Audio Layer                        │
│  LearningModels (14 Categories, 5 Stages, Progress, ThemeSpecs)    │
│  AudioEngine (Async SoundPool + Bilingual TTS + Audio Focus)       │
└───────────────────────────────┬────────────────────────────────────┘
                                │ Repository Contracts
┌───────────────────────────────▼────────────────────────────────────┐
│                             Data Layer                             │
│  LearningRepository ─┬─▶ Room DB v2 (Item + ModuleProgressEntity)  │
│                      ├─▶ SettingsDataStore (DataStore Preferences) │
│                      └─▶ CurriculumCatalog & ExtendedCurriculum    │
└────────────────────────────────────────────────────────────────────┘
```

### Technology Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.21` |
| **UI Toolkit** | Jetpack Compose BOM & Material 3 | `2024.09.00` |
| **Navigation** | Navigation Compose (Type-Safe `@Serializable` Routes) | `2.8.9` |
| **Serialization** | Kotlinx Serialization JSON | `1.8.0` |
| **Architecture / Lifecycle** | AndroidX Lifecycle ViewModel & Runtime Compose | `2.8.7` |
| **Dependency Injection** | Koin Android & Koin Compose | `4.0.2` |
| **Local Database** | Room Runtime, KTX & KSP Compiler (`v2` w/ `MIGRATION_1_2`) | `2.7.0` (`KSP 2.3.14`) |
| **Preferences Persistence** | Jetpack DataStore Preferences | `1.1.7` |
| **Async / Reactive** | Kotlin Coroutines & Flow | `1.10.2` |
| **Build System** | Android Gradle Plugin (Kotlin DSL) | `9.1.1` |
| **Testing** | JUnit 4, Kotlinx Coroutines Test, Robolectric, Compose UI Test | `JUnit 4.13.2` / `Robolectric 4.16.1` |

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── LittleGeniusApp.kt                  # Application entry & Koin DI bootstrap
│       │   │   ├── MainActivity.kt                     # Edge-to-edge host, ThemeManager preload & lifecycle tracking
│       │   │   ├── audio/
│       │   │   │   └── AudioEngine.kt                  # Async SoundPool SFX, vehicle sounds, bilingual TTS & audio focus
│       │   │   ├── data/
│       │   │   │   ├── curriculum/
│       │   │   │   │   ├── CurriculumCatalog.kt        # Core curriculum facade
│       │   │   │   │   └── ExtendedCurriculumCatalog.kt# Family, Vehicles, Habits, Emotions & Phonics datasets
│       │   │   │   ├── local/
│       │   │   │   │   ├── LearningEntities.kt         # Room entities (ItemProgressEntity & ModuleProgressEntity)
│       │   │   │   │   ├── LearningProgressDao.kt      # Reactive Flow DAOs for item & module stats
│       │   │   │   │   ├── LittleGeniusDatabase.kt     # Room database v2 with non-destructive MIGRATION_1_2
│       │   │   │   │   └── SettingsDataStore.kt        # DataStore Preferences (audio, resume, theme, mode)
│       │   │   │   └── repository/
│       │   │   │       └── LearningRepository.kt       # Unified learning, quiz, activity & revision tracking
│       │   │   ├── di/
│       │   │   │   └── AppModule.kt                    # Koin dependency injection graph
│       │   │   ├── domain/model/
│       │   │   │   └── LearningModels.kt               # Domain models, 14 categories, 5 stages & theme specs
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── BabyElephantMascot.kt       # Animated 3D clay baby elephant mascot (8 moods)
│       │   │       │   ├── CartoonIllustrations.kt     # Core Canvas 3D clay illustration library
│       │   │       │   ├── ExtendedIllustrations.kt    # Family, vehicle, habit, emotion & phonics illustrations
│       │   │       │   ├── HumanBodyIllustration.kt    # Interactive child-safe body & face explorer canvas
│       │   │       │   ├── CommonComponents.kt         # Reusable top bar, mascot banner, bouncy buttons
│       │   │       │   ├── ReusableGameComponents.kt   # Shared StageBar, Listen, Quiz, Match, Sort & Revise boards
│       │   │       │   └── MotionEffects.kt            # Confetti bursts & reduced-motion environment
│       │   │       ├── navigation/
│       │   │       │   └── LittleGeniusNavGraph.kt     # Type-safe Navigation Compose graph (all 14+ routes)
│       │   │       ├── screens/
│       │   │       │   ├── HomeScreen.kt
│       │   │       │   ├── EnglishAbcdScreen.kt
│       │   │       │   ├── HindiVarnamalaScreen.kt
│       │   │       │   ├── NumbersScreen.kt
│       │   │       │   ├── TopicExplorerScreen.kt
│       │   │       │   ├── MyBodyScreen.kt
│       │   │       │   ├── MultiplicationTablesScreen.kt
│       │   │       │   ├── MyFamilyScreen.kt
│       │   │       │   ├── VehiclesTransportScreen.kt
│       │   │       │   ├── DailyActivitiesHabitsScreen.kt
│       │   │       │   ├── FeelingsEmotionsScreen.kt
│       │   │       │   ├── PhonicsSoundsScreen.kt
│       │   │       │   ├── GamesHubScreen.kt
│       │   │       │   ├── GamePlayScreen.kt
│       │   │       │   ├── MyStarsScreen.kt
│       │   │       │   ├── ParentDashboardScreen.kt
│       │   │       │   └── ThemeSettingsScreen.kt
│       │   │       ├── theme/
│       │   │       │   ├── Color.kt                    # AppColors & 8 complete Light/Dark palettes
│       │   │       │   ├── DesignTokens.kt             # AppSpacing, radii, and elevation tokens
│       │   │       │   ├── Theme.kt                    # AppTheme, AppShapes & system bar styling
│       │   │       │   ├── ThemeManager.kt             # Thread-safe theme state & preload controller
│       │   │       │   ├── Type.kt                     # AppTypography (Fredoka, Nunito, Devanagari)
│       │   │       │   └── WindowInfo.kt               # Responsive phone/tablet/landscape breakpoints
│       │   │       └── viewmodel/
│       │   │           ├── AppSessionViewModel.kt
│       │   │           └── GameViewModel.kt
│       │   └── res/
│       │       ├── font/                               # Bundled Fredoka, Nunito & Noto Sans Devanagari fonts
│       │       ├── raw/                                # Gentle UI, animal & vehicle WAV sound effects
│       │       ├── mipmap-*/                           # Adaptive launcher icons
│       │       └── values/                             # Strings, colors & base window theme
│       └── test/java/com/example/
│           ├── ExampleUnitTest.kt                      # Curriculum (14 categories), responsive & theme/contrast tests
│           ├── LearningLogicTest.kt
│           └── ExampleRobolectricTest.kt
├── build.gradle.kts
├── gradle/libs.versions.toml
├── metadata.json
└── settings.gradle.kts
```

---

## Getting Started & Build Instructions

### Prerequisites

- **Android Studio** (Meerkat / Ladybug or newer supporting AGP `9.1.1` & JDK 11+)
- **JDK 11+** (build uses Java 11 compatibility; verified with JDK 21 runtime)
- **Android SDK** with `compileSdk = 36` (`minSdk = 24`)

### Build & Run

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd little-genius
   ```
2. **Build Debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```
3. **Run on Emulator or Physical Android Device**:
   Open the project in Android Studio, sync Gradle, select an Android `API 24+` target, and click **Run (`app`)**.

> **Note:** Little Genius works **100% offline** out of the box—no API keys, cloud credentials, or external backend configuration are required to build or run the core learning experience.

---

## Testing & Quality Assurance

Run the JVM unit test suite (`18` tests covering all `14` learning categories, bilingual curriculum datasets, responsive window breakpoints, theme parsing, and WCAG light/dark palette contrast safety):

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"
```

Run the full unit test suite (requires Maven Central / Robolectric SDK cache when running Robolectric tests):

```bash
./gradlew :app:testDebugUnitTest
```

---

## Child Safety, Privacy & Accessibility

- **Zero Ads & Zero Tracking**: No advertising SDKs, analytics trackers, or external browser links exposed to toddlers.
- **Parental Gate Protection**: Accessing `ParentDashboardScreen` and `ThemeSettingsScreen` is protected behind `ParentGateDialog` to prevent accidental toddler navigation into settings or progress reset.
- **Least-Privilege Manifest**: Declares no unnecessary dangerous runtime permissions.
- **Accessibility**: Minimum `48dp` interactive touch targets, semantic `contentDescription` labels, `testTag` coverage on primary interactive controls, and automatic reduced-motion fallback (`LocalAnimationsActive`).

---

## Author & Ownership

**Little Genius – Fun Learning** was architected and developed by:

- **Developer:** **Padmakar Garg**
- **Website:** [https://gargpadmakar.github.io/](https://gargpadmakar.github.io/)
- **Application ID / Package Name:** `com.littlegenius.app`

---

<p align="center">
  <strong>Little Genius</strong> — Built with care for curious young minds by <strong>Padmakar Garg</strong>.
</p>
