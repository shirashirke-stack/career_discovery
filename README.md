# Career Discovery — Interactive AI-Powered Career Assessment App

**Career Discovery** is a native Android application designed to guide students through interactive, age-appropriate career exploration activities. By observing meaningful player actions in real-time during gameplay, the app provides instant AI feedback powered by the **NVIDIA Nemotron API** (`nvidia/nemotron-4-340b-instruct`) and generates comprehensive career assessment reports and step-by-step career roadmaps.

---

## 🎯 Core 4-Step User Journey

The application follows a strict, sequential 4-step assessment and discovery flow:

```
[ Step 1: Interactive Challenges ]
       │  (Grade-adapted gameplay + Real-Time NVIDIA AI Insight Panel)
       ▼
[ Step 2: Post-Activity Reflection Questionnaire ]
       │  (Self-reflection on strategy, decision-making, and crisis adaptation)
       ▼
[ Step 3: LLM Assessment & Skill Insights ]
       │  (Synthesis of action telemetry, reflection answers, and LLM Insights)
       ▼
[ Step 4: Step-by-Step Career Roadmap ]
          (Personalized milestones, subject recommendations, and degree pathways)
```

---

## 🎮 Interactive Assessment Challenges

All activities run natively within the app without requiring external backends:

### 1. Creative Scene Builder (`challenge_scene.json`)
* **Type:** Interactive Spatial & Environmental Layout (`SCENE`)
* **Scenario:** Park & Workspace Design for Children (*"Design a park for children. Make it enjoyable, safe, and environmentally friendly."*)
* **Interactive Controls:**
  * **4x4 Grid Layout:** Tap an element chip, then tap any open grid cell to place it.
  * **Element Editing:** Select placed elements to **rotate** ($0^\circ, 90^\circ, 180^\circ, 270^\circ$), **resize** (*Small, Medium, Large*), **change color theme**, or **remove**.
  * **Undo Stack:** Revert previous layout decisions.
* **Mid-Task Crisis Event:** Unexpected heatwave requiring layout adjustments for shaded areas.

### 2. Budget & Resource Manager (`challenge_budget.json`)
* **Type:** Financial & Resource Allocation Simulation (`BUDGET`)
* **Scenario:** AED 10,000 Event & Department Budget Manager.
* **Interactive Categories:** Marketing & Outreach, Software Development, UI/UX Design, Operations & Logistics, Contingency Reserves.
* **Interactive Controls:**
  * Live **Budget Progress Bar** and remaining funds counter.
  * Allocation unit adjustment controls ($+$ and $-$ buttons per department).
  * Real-time **Constraint Violation Warnings** when below minimum required units.
* **Mid-Task Crisis Event:** 20% Inflation Spike in Operations and Development costs.

### 3. Emergency Resource Dispatch (`challenge_generic.json`)
* **Type:** Crisis Logistics & Resource Allocation (`CONFIGURABLE`)
* **Scenario:** Regional Emergency Unit Dispatch across Central Hospital Zone, Northern District, Eastern Coastal Region, and Western Industrial Park.
* **Interactive Controls:** Allocation controls with minimum safety quota enforcement.
* **Mid-Task Crisis Event:** Severe Heatwave Warning requiring doubling unit allocations to Central Hospital Zone.

---

## 🤖 NVIDIA Nemotron AI Integration & Real-Time Insight Panel

### Real-Time Action Insight Panel (`AiInsightPanel`)
* **Non-Blocking Compose UI Component:** Appears on the game screen after every meaningful player move without pausing or delaying gameplay.
* **Structured Real-Time Insights:**
  * **👀 What I Observed:** Concise description of the player action.
  * **Educational Insight:** Age- and grade-adapted explanation.
  * **Demonstrated Skills:** Skills identified with confidence metrics (e.g. *Spatial Planning 85%*).
  * **✨ Positive Feedback:** Encouraging reinforcement.
  * **🌱 Growth Suggestion:** Constructive suggestion for improvement.
  * **❓ Next Prompt:** Engaging question to guide the next move.
* **Timeline Tab:** Allows browsing every past action insight recorded during the active session.
* **Offline Resilience:** If the network is unavailable or AI is disabled, the `DeterministicInsightGenerator` instantly provides age-adapted local insights marked with an offline indicator.

---

## 🎨 UI/UX Design System (`mobile-app-ui-design` Compliant)

The user interface adheres strictly to modern mobile design guidelines:

* **60/30/10 Color Rule:**
  * **60% Neutral Backgrounds:** Clean, high-contrast surfaces (`#F8FAFC` light / `#0F172A` dark).
  * **30% Supporting Surfaces:** Elevated cards and surface variants (`#F1F5F9` light / `#334155` dark) with subtle 1.dp border outlines.
  * **10% Accent CTAs:** Crisp Teal (`#0D9488` light / `#2DD4BF` dark) reserved exclusively for primary action buttons, chips, and active progress indicators.
* **8-Point Grid System:** Spacing, padding, and component margins are strictly standardized to `4.dp`, `8.dp`, `16.dp`, `24.dp`, and `32.dp`.
* **Thumb-Zone CTAs:** Primary calls-to-action (height $\ge 48\text{dp}$, 12.dp/16.dp rounded corners) are positioned in primary touch reach zones.
* **Typography Hierarchy:** Limited to a maximum of 4 font sizes and 2 font weights for visual rhythm.

---

## 🛠️ Architecture & Tech Stack

* **Language:** Kotlin 100%
* **UI Framework:** Jetpack Compose with Material 3 Design
* **Dependency Injection:** Koin (`koin-androidx-compose:4.0.0`)
* **Local Persistence:** Room Database v6 (`PlayerActionEventEntity`, `AiActionInsightEntity`, `GameAssessmentEntity`, `StudentInterestEntity`, `TelemetryEventEntity`, `QuestionnaireResponseEntity`)
* **Asynchronous Operations:** Kotlin Coroutines & Flow
* **Serialization:** Kotlinx Serialization JSON
* **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose:2.8.5`)
* **Security:** Android `KeystoreManager` for API keys

---

## 📁 Package Structure

```
com.educorp.career
├── ai
│   ├── AiInsightModels.kt           # Room entities, DAOs, and JSON schemas
│   ├── AiInsightPanel.kt            # Real-Time Compose AI Insight Panel & Timeline UI
│   ├── DeterministicInsightGenerator.kt # Age/Grade-adapted offline fallback engine
│   ├── GameAssessmentEngine.kt      # Per-game and cumulative matrix generator
│   ├── KeystoreManager.kt           # Secure API Key & toggle storage
│   ├── NemotronAiServiceImpl.kt     # NVIDIA Nemotron API integration
├── app
│   ├── App.kt                       # Application class, Koin DI setup, MainActivity
│   └── Screens.kt                   # AppNav navigation host and route handlers
├── assessment
│   ├── AssessmentEngine.kt          # Telemetry validation & skill scoring engine
│   ├── AssessmentRepository.kt      # Assessment data orchestration
│   ├── AssessmentScreen.kt          # LLM Assessment Insights & Reports screen
│   ├── CumulativeReportScreen.kt    # Cross-game cumulative matrix report UI
│   └── GameReportScreen.kt          # Per-game assessment report UI
├── challenges
│   ├── ChallengeModels.kt           # Challenge configs, entities & DAOs
│   ├── ChallengeRepository.kt       # Challenge JSON asset loader
│   ├── ChallengeScreen.kt           # Interactive game runner & start guidelines UI
│   └── ChallengeViewModel.kt        # Real-time action aggregation & state management
├── core
│   ├── Db.kt                        # AppDb Room Database definition (v6)
│   └── Session.kt                   # Session state machine & stage enums
├── onboarding
│   └── Session.kt                   # Session repository & ViewModel
├── roadmap
│   └── RoadmapScreen.kt             # Step-by-step personalized career roadmap UI
└── telemetry
    ├── QuestionnaireScreen.kt       # Post-activity reflection questionnaire UI
    ├── TelemetryModels.kt           # Telemetry models & DAOs
    └── TelemetryRepository.kt       # Telemetry recording service
```

---

## 🧪 Testing

The codebase includes comprehensive automated unit tests and Compose UI tests:

- **Unit Tests (`Phase11InteractiveAiTest.kt`)**: Covers age-adapted prompt construction, Nemotron JSON response parsing/validation, deterministic offline fallback, game report generation, and cumulative skill matrix aggregation.
- **Compose UI Tests (`Phase11ComposeUiTest.kt`)**: Tests Compose rendering for the `AiInsightPanel` and challenge runner layout.

To run the unit tests:
```bash
./gradlew test
```

---

## 🚀 Building & Running the Project

### Prerequisites
- Android Studio Ladybug (or newer)
- JDK 17
- Android SDK 35 (Min SDK 26)

### Build Debug APK
```bash
./gradlew assembleDebug
```

### Install & Run on Connected Device / Emulator
```bash
./gradlew installDebug
```
Or use the IDE deploy target.
