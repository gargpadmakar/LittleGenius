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

> **Little Genius** is an enterprise-grade, offline-first **Android toddler and preschool learning application** (ages 2–4) built with **Kotlin, Jetpack Compose, Material Design 3, Clean MVVM Architecture, Koin, Room WAL, and DataStore Preferences**. Designed with glossy BYJU'S-inspired 3D clay-style icon medallions, dedicated **A–B–C** & Devanagari **अ–क** visual blocks, bilingual **English + Hindi** voice and curriculum support, **Good Touch & Bad Touch** child body-safety education, **Baby Eye Comfort** low-blue-light mode, **zero-lag 60/120fps rendering**, and adaptive layouts across **Phones, Tablets/Foldables, Wear OS, Android TV, Car, and Android XR**.

**Developed by [Padmakar Garg](https://gargpadmakar.github.io/)**

---

## Table of Contents

- [App Showcase & Screenshots](#app-showcase--screenshots)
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

## App Showcase & Screenshots

> Visual UI previews highlighting Little Genius's Montessori pastel home hub, bilingual flashcards, Draw & Trace Studio, Baby Eye Comfort theme, and adaptive experiences across **every Android form factor**.

### Core Mobile Learning Experience

<p align="center">
  <table>
    <tr>
      <td align="center" width="25%">
        <img src="docs/screenshots/home_screen.jpg" alt="Little Genius Phone Home Screen featuring Bobo Mascot, 2x2 Quick Shortcuts, and Glossy 3D Learning Tiles" width="200" />
        <br />
        <strong>Home &amp; Bobo Mascot</strong>
        <br />
        <sub>Glossy squircle icons, 2×2 quick shortcuts &amp; uniform grid</sub>
      </td>
      <td align="center" width="25%">
        <img src="docs/screenshots/learning_flashcards.jpg" alt="Little Genius English ABCD Flashcard Learning Screen" width="200" />
        <br />
        <strong>Interactive Flashcards</strong>
        <br />
        <sub>Bilingual audio, phonetics &amp; 3D clay artwork</sub>
      </td>
      <td align="center" width="25%">
        <img src="docs/screenshots/draw_trace_studio.jpg" alt="Little Genius Draw and Trace Studio Guided Canvas" width="200" />
        <br />
        <strong>Draw &amp; Trace Studio</strong>
        <br />
        <sub>60/120fps stroke canvas, dotted paths &amp; crayons</sub>
      </td>
      <td align="center" width="25%">
        <img src="docs/screenshots/eye_comfort_theme.jpg" alt="Little Genius Baby-Safe Low Blue-Light Eye Comfort Theme Settings" width="200" />
        <br />
        <strong>Baby Eye Comfort Theme</strong>
        <br />
        <sub>Warm oat-paper &amp; low blue-light palettes</sub>
      </td>
    </tr>
  </table>
</p>

### All Android Platforms & Form Factors

<p align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/home_screen.jpg" alt="Little Genius on Android Phone" height="190" />
        <br />
        <strong>Phone</strong>
        <br />
        <sub>Single-row utility header, 2×2 shortcuts &amp; A–B–C / अ–क 3D cards</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/tablet_large_screen.jpg" alt="Little Genius on Android Tablet and Large Screens" height="190" />
        <br />
        <strong>Tablet &amp; Foldables</strong>
        <br />
        <sub>3-column uniform hub, side-by-side hero &amp; two-pane flashcards</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/wear_os_round.jpg" alt="Little Genius on Wear OS Round Watch" height="190" />
        <br />
        <strong>Wear OS</strong>
        <br />
        <sub>Round-bezel safe insets, 1-column cards &amp; cozy dark twilight UI</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/android_tv_landscape.jpg" alt="Little Genius on Android TV and Google TV" width="280" />
        <br />
        <strong>Television (Android TV / Google TV)</strong>
        <br />
        <sub>Overscan safe margins, D-pad focus highlights &amp; Leanback banner</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/android_car_parked.jpg" alt="Little Genius on Android Automotive Car Display" width="280" />
        <br />
        <strong>Car (Android Automotive)</strong>
        <br />
        <sub>Extra-large 64dp+ touch targets, slim rail &amp; audio-first cards</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/android_xr_spatial.jpg" alt="Little Genius on Android XR Spatial Workspace" width="280" />
        <br />
        <strong>Android XR (Spatial)</strong>
        <br />
        <sub>Floating glass spatial panels &amp; gaze/pinch-friendly cards</sub>
      </td>
    </tr>
  </table>
</p>

---

## Overview & Product Vision

Early childhood mobile education requires zero visual clutter, oversized tactile targets, calming aesthetics, instant audio-visual reinforcement, and strict child safety. **Little Genius** delivers an ad-free, offline-ready preschool learning suite featuring **Bobo the friendly baby elephant mascot** (`BabyElephantMascot`), custom programmatic Compose Canvas artwork (`CartoonIllustrations`), gentle pronunciation guidance via Android `TextToSpeech` + synthesized playful sound effects (`AudioEngine`), and gated parental analytics (`ParentDashboardScreen`).

### Core Product Pillars

- **Bilingual Early Learning (English & Hindi)**: Teaches **18 Interactive Categories** including **English ABCD (A–Z)**, **Hindi Varnamala (स्वर & व्यंजन)** with bundled `Noto Sans Devanagari` typography, **Numbers (1–20 / १–२०)**, **Maths & Basic Operations (0–20)**, **Draw & Trace Studio**, **Story Time**, **First Words & Sentences**, **Fruits & Vegetables**, **Animals & Birds**, **Colors & Shapes**, **My Body (Body & Face Parts)**, **Multiplication Tables (1–10)**, **My Family**, **Vehicles & Transport**, **Daily Activities & Good Habits**, **Feelings & Emotions**, and **Phonics & Beginning Sounds (A–Z)**.
- **Unified 5-Stage Learning Flow & Playful Mastery**: Structured **Learn → Listen → Identify → Play → Revise** progression backed by reusable toddler-safe quiz, memory-matching, number-counting, word-picture match, category-sorting, voice-play, and smart revision boards.
- **Daily Learning Journey, Smart Revision & Achievement Garden**: Flexible 5-step suggested daily path (`DailyJourneyScreen`), non-repetitive adaptive recap engine (`SmartRevisionUseCase`), and a joyful collectible flower/friend/badge garden (`AchievementGardenScreen`).
- **Montessori Visual & Motion Craft**: Soft 3D clay-style vector artwork, lifecycle-aware & reduced-motion-compliant animations, fast frame-1 Home rendering, `Fredoka` + `Nunito` rounded preschool typography, and zero cognitive overload.
- **Enterprise-Grade Engineering**: Clean MVVM separation, reactive `StateFlow` pipelines, compile-time safe Navigation Compose (`@Serializable` routes), Room v3 progress tracking (`MIGRATION_1_2` & `MIGRATION_2_3`), DataStore settings persistence, asynchronous SoundPool preloading + transient audio focus, master volume scaling, and zero-flicker theme initialization.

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
| **My Body & Safe Touch** | **20 Body Parts**, **10 Face Parts** (`24` unique) + **7 Swimsuit Zones**, **3 Rules** & **8 Good/Bad Touch Scenarios** | Interactive body & face canvas explorer with highlight rings, **Safe / Ask First / Private No-Touch** zone badges, *"Say No • Run Away • Tell Trusted Adult"* bilingual safety rules & *"Good Touch vs Bad Touch"* interactive quiz |
| **Multiplication Tables** | **Tables 1 to 10** (scalable to `1–20`) | Visual grouping dots, step-by-step spoken recitation (*"Two threes are six"*), gentle missing-product quiz |
| **My Family** | **10 Family Relationships** (*Mother, Father, Brother, Sister, Baby, Grandmother, Grandfather, Uncle, Aunt, Family*) | One-at-a-time spotlight + selector strip, Hindi relationship variations (*दादी/नानी, दादा/नाना, चाचा/मामा, चाची/बुआ/मौसी*), *"Who is this?"* identification quiz & memory match |
| **Vehicles & Transport** | **16 Vehicles** across **Road (8), Air (3), Water (3), Railway (2)** | Transport filter tabs, synthesized low-volume vehicle sound effects, *"Which vehicle makes this sound?"* quiz, category sorting & memory match |
| **Daily Activities & Good Habits** | **11 Daily Routines** + **8 Good Habits** (`19` items) | Numbered morning-to-bedtime routine sequence, *"What Comes Next?"* quiz, Routine vs. Good Habit sorting game, joyful non-punitive encouragement |
| **Feelings & Emotions** | **10 Child-Safe Emotions** (*Happy, Sad, Angry, Excited, Surprised, Scared, Sleepy, Confused, Calm, Proud*) | Friendly expressions, real-life toddler moments, non-shaming cozy tips, *"How are you feeling?"* check-in board & expression matching |
| **Phonics & Beginning Sounds** | **All 26 A–Z Phonemes** (`/æ/`..`/z/`) | Teaches true phoneme sounds separately from letter names, highlighted starting letter, dedicated **Play Sound** & **Play Word** audio, beginning-sound quiz & letter-picture matching |
| **Draw & Trace Studio** | **105 Guided Templates** (`A–Z`, Hindi `स्वर & व्यंजन`, `0–20`, `Shapes`, `Drawings`) + **Free Draw** | Finger/stylus Canvas drawing with dotted trace paths, directional stroke guide dots, Undo/Retry, pastel color & brush size pickers, completion celebration & audio praise |
| **Maths & Basic Operations** | **0–20 Recognition** + **Counting, Addition (`+`), Subtraction (`−`), Comparison (`> < =`), Missing `#`, Groups** | Visual object counting apples/stars/ducks/balls/flowers, interactive take-away visuals, non-punitive gentle hints & celebratory feedback |
| **Story Time** | **6 Offline Bilingual Picture Stories** (*The Thirsty Crow*, *The Lion and the Mouse*, *The Clever Rabbit*, *The Honest Woodcutter*, *The Greedy Dog*, *The Little Bedtime Cloud*) | English / Hindi / Both reading switch, Play/Pause/Replay TTS narration, mid-story comprehension check-ins, Favorites & reading progress tracking |
| **First Words & Sentences** | **Everyday Vocabulary** (*Home, School, Food, Clothes, Toys, Places* + all **10 Action Words**) + **Sentence Builder** | Word flashcards with zero-overlap bilingual English/Hindi layout, adaptive audio button stacking, interactive word-tile Sentence Builder (*"This is a cat."*, *"I like apples."*), row-matched Word-to-Picture Match & Smart Revision deck |
| **Voice Learning (Optional)** | **3 Child-Safe Voice Modes** (*Listen & Pick Picture*, *Audio Quiz*, *Speak & Practice*) | Privacy-first on-demand Android `SpeechRecognizer`, clear parental mic disclosure before requesting `RECORD_AUDIO`, touch-only fallback always present |
| **Learning Games Hub** | **6** Interactive Mini-Games | *Find the Letter*, *Picture Match*, *Color Explorer*, *Count With Me*, *Animal Sounds*, and *Hindi अक्षर* |
| **Daily Journey, Smart Revision & Garden** | **5-Step Daily Path**, **Adaptive Revision**, **9 Garden Rewards** & **13 Stickers** | Flexible suggested daily checklist, non-repetitive revision session prioritizing missed/unrevised concepts, collectible flowers, garden friends & milestone badges |
| **Parent Dashboard** | Math-Gated Parental Control & Analytics Center | Learning time, sessions, accuracy & per-category status (`Completed` / `Practicing`), Smart Revision launch, Favorites, Recent Activity, master volume slider (`0–100%`), daily time limit reminder, category visibility toggles, voice toggle, Theme settings & progress reset |

### Animated Mascot Moods (`MascotMood`)

`BabyElephantMascot` dynamically reacts to child interactions across **8 distinct expressive states**:
`WELCOME` · `IDLE` (breathing & natural blinking) · `HAPPY_JUMP` · `THINKING` · `WAVING` · `CELEBRATING` · `ENCOURAGING` · `SLEEPING`

---

## Theme Management & Design System

Little Genius implements a centralized, token-driven **Material 3 Theme Management System** engineered for live switching without `Activity` recreation and zero cold-start flicker.

### 5 Curated Preschool Themes (Light + Cozy Dark Palettes)

1. **Little Sunshine (Default)**: Warm Cream (`#FFF9F0`), Soft Yellow (`#FFE49A`), Mint Green (`#C5E8D1`), Soft Peach (`#FFD3BE`), Dark Text (`#343434`).
2. **Eye Comfort (Baby Safe • Low Blue Light)**: Warm oat-paper & butter-linen (`#F6EFE0` / `#FAF5E8` Day, `#1E1A15` Candlelight Night) with sage/amber tones, softened flashcard tints, and an ultra-gentle warm paper eye-shield filter (`eyeShieldTint`) — 1-tap toggleable from Home, Parent Dashboard, and Theme Settings.
3. **Sky Dream**: Soft Sky Blue, Cloud White, Lavender, and gentle blue accents.
4. **Peach Blossom**: Warm Peach, Soft Pink, Cream, and gentle coral accents.
5. **Nature Garden**: Mint Green, Soft Leaf Green, Warm Yellow, and natural cream surfaces.

### Appearance Modes & Child-Friendly Dark Mode

- Supports **Light Mode**, **Dark Mode**, and **System Default** (`AppearanceMode`).
- Dark palettes use warm, low-glare twilight surfaces (never harsh `#000000` inversion) while preserving illustration clarity, flashcard contrast (`flashcardTint`, `flashcardAccent`, `contrastContentOn`), and WCAG-safe text readability (`>= 7.0:1` primary text contrast ratio on backgrounds and surfaces).
- **Theme & Appearance Screen (`ThemeSettingsScreen`)**: Accessible inside the gated Parent Dashboard with a **Live Preview** card, **Appearance Mode** selector, featured **Baby Eye Comfort** card + **4 Theme Cards** showing mini UI scene previews and 5-color swatch palettes, clear active badges, and **Reset to Default Theme**.
- **Anti-Flicker & Instant Home Startup**: `ThemeManager` preloads from `SettingsDataStore` with a bounded startup wait and serializes rapid writes via `Mutex`, while `AudioEngine` loads SoundPool WAV assets asynchronously on `Dispatchers.IO` and defers `TextToSpeech` initialization post-first-frame so `HomeScreen` renders immediately without jank.

---

## Responsive Multi-Device Architecture

All learning, game, dashboard, and theme screens adapt dynamically via `ProvideAdaptiveWindowInfo`, `WindowAdaptiveInfo` (`WindowInfo.kt`), and `BoxWithConstraints` font-scale-aware uniform grids:

- **Uniform Responsive Grids & Glossy Badges (`PlayfulGridIconBadge`)**: `BoxWithConstraints` computes exact per-column cell dimensions (`tileHeight`, `tileIllustrationSize`) plus `LocalDensity.fontScale` padding compensation so tiles stay crisp, equal-height, and overlap-free across **Phones, Tablets, Watches, TV, Car, and XR**—featuring dedicated **A–B–C** toy blocks (`english_abcd_hero`), Devanagari **अ–क** slates (`hindi_varnamala_hero`), and **`Hi!`** word bubbles (`first_words_hero`).
- **Phones (`Small < 360dp`, `Standard 360dp–599dp`)**: Single-row `HomeUtilityHeader` on phones (`>= 280dp`), 2×2 Quick Shortcuts row with `IntrinsicSize.Max` height parity, 1–2 column Home grid, and `48dp–52dp` minimum touch targets.
- **Tablets & Foldables (`600dp–839dp`, `840dp+`) & Landscape**: Balanced 3-column home grid, intentional **two-pane learning layouts** (illustration pane paired side-by-side with typography/controls), centered readable max-width containers (`widthIn`), `56dp+` touch targets, and two-pane Theme Settings & Safe Touch layouts.
- **Wear OS (`UI_MODE_TYPE_WATCH` / `< 280dp`)**: Automatic round-bezel safe insets (`18dp` horizontal & vertical round padding), 1-column full-width tactile cards, compact mascot (`48dp`), and condensed typography with overflow protection.
- **Television (`Android TV / Google TV`)**: `FEATURE_LEANBACK` launcher support with custom `tv_banner.xml`, `48dp` horizontal / `24dp` vertical overscan safe margins, `1240dp` max width, and `60dp` D-pad focus-ring targets.
- **Car (`Android Automotive OS`)**: `UI_MODE_TYPE_CAR` / `FEATURE_AUTOMOTIVE` detection with `32dp` margins, extra-large `64dp` minimum touch targets, slim left navigation rail (`width >= 720dp`), and audio-forward card legibility.
- **Android XR (`Spatial`)**: Spatial feature detection (`android.software.xr.api.spatial`), wide `1100dp` spatial pane framing, `28dp` breathing padding, and `56dp` gaze/pinch targets.
- **Edge-to-Edge & Zero-Lag Frame Pacing**: Uses `enableEdgeToEdge()`, `WindowInsets.safeDrawing`, **Room Write-Ahead Logging (WAL)**, `Dispatchers.Default` background Flow aggregation with `@Immutable` UI models, strictly route-scoped `StateFlow` collectors inside `LittleGeniusNavHost`, a **fast-path static Canvas branch** in `CartoonIllustration` (eliminating per-tile animation states in grids), pre-allocated `Path` reuse in `BabyElephantMascot` & `DrawTraceScreen` for smooth 60/120fps finger drawing, and cached `TextToSpeech` voice lookup.

---

## System Architecture & Tech Stack

Little Genius follows **Clean MVVM Architecture** with unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle`) and strict separation of concerns:

```
┌────────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (Jetpack Compose)            │
│  MainActivity ─▶ AppTheme (ThemeManager) ─▶ LittleGeniusNavHost    │
│  18 Learning Categories · Games · Story Time · Draw & Trace        │
│  Voice Play · Smart Revision · Daily Journey · Achievement Garden  │
│  ViewModels: AppSessionViewModel · GameViewModel                   │
└───────────────────────────────┬────────────────────────────────────┘
                                │ StateFlow / Events
┌───────────────────────────────▼────────────────────────────────────┐
│                    Domain, Use Cases & Audio Layer                 │
│  LearningModels & AdvancedLearningModels (18 Categories, 5 Stages) │
│  SmartRevisionUseCase · AchievementGardenUseCase · DailyJourneyUC  │
│  AudioEngine (Async SoundPool + Bilingual TTS + Master Volume)     │
│  VoiceRecognitionHelper (On-Demand SpeechRecognizer, No Recording) │
└───────────────────────────────┬────────────────────────────────────┘
                                │ Repository Contracts
┌───────────────────────────────▼────────────────────────────────────┐
│                             Data Layer                             │
│  LearningRepository ─┬─▶ Room DB v3 (Item, Module, Story, Garden,  │
│                      │   Session & DailyJourney Entities)          │
│                      ├─▶ SettingsDataStore (DataStore Preferences) │
│                      └─▶ CurriculumCatalog & AdvancedCurriculum    │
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
├── .github/
│   └── workflows/
│       └── android-ci.yml                              # GitHub Actions CI/CD (Unit Tests + APK Build)
├── docs/
│   └── screenshots/                                    # UI showcase images for README gallery
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── LittleGeniusApp.kt                  # Application entry & Koin DI bootstrap
│       │   │   ├── MainActivity.kt                     # Edge-to-edge host, ThemeManager preload & lifecycle tracking
│       │   │   ├── audio/
│       │   │   │   ├── AudioEngine.kt                  # Async SoundPool SFX, vehicle sounds, bilingual TTS & volume scaling
│       │   │   │   └── VoiceRecognitionHelper.kt       # On-demand privacy-first SpeechRecognizer helper
│       │   │   ├── data/
│       │   │   │   ├── curriculum/
│       │   │   │   │   ├── CurriculumCatalog.kt        # Core curriculum facade
│       │   │   │   │   ├── ExtendedCurriculumCatalog.kt# Family, Vehicles, Habits, Emotions & Phonics datasets
│       │   │   │   │   └── AdvancedCurriculumCatalog.kt# Tracing, Maths, Stories, First Words & Garden specs
│       │   │   │   ├── local/
│       │   │   │   │   ├── LearningEntities.kt         # Room v3 entities (Item, Module, Story, Garden, Session, Journey)
│       │   │   │   │   ├── LearningProgressDao.kt      # Reactive Flow DAOs for all progress & analytics metrics
│       │   │   │   │   ├── LittleGeniusDatabase.kt     # Room v3 with MIGRATION_1_2 & MIGRATION_2_3
│       │   │   │   │   └── SettingsDataStore.kt        # DataStore Preferences (audio, volume, limits, theme, mode)
│       │   │   │   └── repository/
│       │   │   │       └── LearningRepository.kt       # Unified learning, quiz, story, garden & revision tracking
│       │   │   ├── di/
│       │   │   │   └── AppModule.kt                    # Koin dependency injection graph
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   │   ├── LearningModels.kt           # Core domain models, 18 categories, 5 stages & theme specs
│       │   │   │   │   └── AdvancedLearningModels.kt   # Tracing, Maths, Stories, First Words, Garden & Journey models
│       │   │   │   └── usecase/
│       │   │   │       └── AdvancedLearningUseCases.kt # SmartRevision, AchievementGarden & DailyJourney use cases
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── BabyElephantMascot.kt       # Animated 3D clay baby elephant mascot (8 moods)
│       │   │       │   ├── CartoonIllustrations.kt     # Core Canvas 3D clay illustration library
│       │   │       │   ├── ExtendedIllustrations.kt    # Family, vehicle, habit, emotion, story & garden illustrations
│       │   │       │   ├── HumanBodyIllustration.kt    # Interactive child-safe body & face explorer canvas
│       │   │       │   ├── CommonComponents.kt         # Reusable top bar, mascot banner, bouncy buttons
│       │   │       │   ├── ReusableGameComponents.kt   # Shared Quiz, Match, Sort, Counting, WordMatch, Voice & Revise boards
│       │   │       │   └── MotionEffects.kt            # Confetti bursts & reduced-motion environment
│       │   │       ├── navigation/
│       │   │       │   └── LittleGeniusNavGraph.kt     # Type-safe Navigation Compose graph (all 20+ routes)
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
│       │   │       │   ├── DrawTraceScreen.kt
│       │   │       │   ├── MathsOperationsScreen.kt
│       │   │       │   ├── StoryTimeScreen.kt
│       │   │       │   ├── VoiceLearningScreen.kt
│       │   │       │   ├── FirstWordsScreen.kt
│       │   │       │   ├── SmartRevisionScreen.kt
│       │   │       │   ├── AchievementGardenScreen.kt
│       │   │       │   ├── DailyJourneyScreen.kt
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
│           ├── ExampleUnitTest.kt                      # Curriculum (18 categories), use cases, voice, responsive & theme tests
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
   Output APK location: `app/build/outputs/apk/debug/app-debug.apk`
3. **Run on Emulator or Physical Android Device**:
   Open the project in Android Studio, sync Gradle, select an Android `API 24+` target, and click **Run (`app`)**.

### GitHub Actions CI/CD & Automated APK Builds

The workflow at `.github/workflows/android-ci.yml` automatically:
- Runs all JVM unit & Robolectric tests (`:app:testDebugUnitTest`) and uploads the test report on every push, pull request, or manual `workflow_dispatch`.
- Packages and uploads platform-named APK artifacts (`little-genius-phone-debug.apk`, `little-genius-tablet-debug.apk`, `little-genius-wear-os-debug.apk`, `little-genius-android-tv-debug.apk`, `little-genius-android-car-debug.apk`, `little-genius-android-xr-debug.apk`, and `little-genius-universal-debug.apk`) plus `SHA256SUMS.txt` under **`little-genius-all-platforms-debug-apks`** and individual per-platform workflow artifacts.
- Publishes a **GitHub Release** with all platform-named APKs and checksums attached whenever a version tag (`v*`) is pushed (supports optional `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` repository secrets for signed release APKs).

> **Note:** Little Genius works **100% offline** out of the box—no API keys, cloud credentials, or external backend configuration are required to build or run the core learning experience.

---

## Testing & Quality Assurance

Run all **36 automated unit & Robolectric Compose UI tests** covering all `18` learning categories, Good Touch / Bad Touch safety catalog, Eye Comfort low-blue-light theme safety, tracing, maths operations, offline stories, first words, voice matching, Smart Revision, Achievement Garden, Daily Journey, responsive breakpoints, Wear OS round displays (`220dp`), Android TV (`1280x720` with `1.4x` font scale), and WCAG light/dark contrast safety:

```bash
# Run JVM unit tests only
./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"

# Run full unit + Robolectric Compose UI suite across form factors
./gradlew :app:testDebugUnitTest
```

### How to Test All Form Factors (Tablet, Watch, TV, Car & XR)

- **Automated Multi-Form-Factor Verification (Included)**: `ExampleRobolectricTest.kt` and `ExampleUnitTest.kt` automatically render and verify Compose layouts on **Phone**, **Tablet**, **Wear OS Round Watch (`w220dp-h220dp-round`)**, **Android TV (`w1280dp-h720dp-television`, `fontScale = 1.4f`)**, **Automotive (`Car`)**, and **Android XR** configurations during every CI run.
- **AI Studio Browser Preview**: The built-in AI Studio Streaming Emulator displays the **Phone** form factor (`1` active preview viewport).
- **Interactive Testing on Real Tablet, Watch, TV, Car & XR Emulators**: Export the project to **GitHub** or download the per-platform APK artifacts from **GitHub Actions** (`little-genius-tablet-debug.apk`, `little-genius-wear-os-debug.apk`, `little-genius-android-tv-debug.apk`, `little-genius-android-car-debug.apk`, `little-genius-android-xr-debug.apk`), then open the project in **Android Studio → Device Manager** and install/run on **Resizable Tablet**, **Wear OS Round Watch**, **Android TV**, **Automotive (AAOS)**, or **Android XR** virtual/physical devices.

---

## Child Safety, Privacy & Accessibility

- **Zero Ads & Zero Tracking**: No advertising SDKs, analytics trackers, or external browser links exposed to toddlers.
- **Privacy-First Optional Voice Practice**: Spoken practice (`VoiceLearningScreen`) uses on-demand Android `SpeechRecognizer` with zero background listening, zero audio recording/uploading, explicit parental disclosure prior to `RECORD_AUDIO` permission request, parent disable toggle, and an always-present touch-only fallback.
- **Parental Gate Protection**: Accessing `ParentDashboardScreen` and `ThemeSettingsScreen` is protected behind `ParentGateDialog` to prevent accidental toddler navigation into settings, category visibility controls, or progress reset.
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
