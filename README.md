<div align="center">

# Compose Scientific Calculator & Utility Suite

**Minimalist Native Android Scientific Calculator, Unit Converter, and Financial & Fitness Toolkit**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-0F172A?style=for-the-badge&logo=kotlin&logoColor=7F52FF)](./app/build.gradle.kts)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-0F172A?style=for-the-badge&logo=jetpackcompose&logoColor=4285F4)](./app/src/main/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-24--36-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84)](./app/build.gradle.kts)
[![Roborazzi](https://img.shields.io/badge/Visual_Testing-Roborazzi-0F172A?style=for-the-badge)](./app/src/test/)

*A fluid, zero-lag Android calculation suite built with Kotlin and Jetpack Compose—engineered for dense 9-row scientific ergonomics without display truncation across varied screen aspect ratios.*

</div>

---

## Engineering Highlights

Designing a scientific calculator on mobile often forces an awkward compromise between **cramped, mis-tappable keys** and **scrollable/hidden operator rows**. This project solves layout density at the Compose layout-weight level while bundling everyday conversion and analytical tools into a single minimalist workspace:

- **Fluid 72% Keypad Weight Architecture** — Dynamically allocates `72%` of vertical viewport weight to the keypad container in Scientific mode so all **9 rows** of trigonometric, logarithmic, memory, and standard arithmetic operators render simultaneously without scrolling or clipping.
- **Dynamic Compact Capsule Geometry (`isCompact`)** — Automatically switches high-density scientific rows into pill-shaped capsule buttons with calibrated touch targets and typography scaling across multi-DPI Android displays.
- **Multi-Domain Calculation Toolkit** — Inspired by Apple's minimalist industrial aesthetic and Calculator.net's breadth, unifying:
  - **Scientific & Standard Calculator** — Real-time expression evaluation with low-latency keypad feedback.
  - **Unit Converter** — Instantaneous cross-unit physical measurement conversions.
  - **Financial & Fitness Calculators** — Everyday planning utilities in a distraction-free native UI.
- **Automated Screenshot Regression Testing** — Integrated with **Robolectric** and **Roborazzi** (`app/src/test/`) to catch layout regressions across Compose UI updates.

---

## Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Kotlin (JVM target 11) |
| **UI Toolkit** | Jetpack Compose + Material Design 3 |
| **Android Target** | `minSdk 24` (Android 7.0) → `targetSdk 36` |
| **Build & Codegen** | Gradle Kotlin DSL (`build.gradle.kts`), Version Catalogs (`libs.versions.toml`), KSP |
| **Config Management** | Secrets Gradle Plugin (`.env` / `.env.example` parity) |
| **Testing** | JUnit, Robolectric, Roborazzi visual screenshot verification |

---

## Quick Start

### 1. Clone & Configure Environment

```bash
git clone https://github.com/kushagraks-io/Calculator.git
cd Calculator
cp .env.example .env
```

### 2. Build & Run

Open the project in **Android Studio** (Ladybug or newer) and run the `app` configuration on an emulator or physical device, or build from the terminal:

```bash
./gradlew assembleDebug
```

### 3. Run Unit & Screenshot Tests

```bash
./gradlew testDebugUnitTest
```

---

## Project Structure

```text
Calculator/
├── app/
│   ├── build.gradle.kts        # Compose, KSP, Roborazzi & Secrets plugin setup
│   └── src/
│       ├── main/               # Jetpack Compose screens, keypad geometry & engines
│       └── test/               # Robolectric unit tests & Roborazzi screenshot baselines
├── gradle/
│   └── libs.versions.toml      # Centralized dependency version catalog
└── .env.example                # Environment template for Secrets Gradle Plugin
```

---

## Author

Built by **Kushagra Shukla** — [Portfolio](https://kushagrashukla.dpdns.org/) · [LinkedIn](https://www.linkedin.com/in/kushagrashukla10/) · [GitHub](https://github.com/kushagraks-io)
