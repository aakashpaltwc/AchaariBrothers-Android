# Achaari Brothers Android Application

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84.svg?style=flat-square&logo=android)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6750A4.svg?style=flat-square)](https://m3.material.io)

Welcome to the official repository for the **Achaari Brothers** Android application. This is a premium, high-end e-commerce marketplace dedicated to offering traditional, authentic, and premium Indian pickles. Combining heritage culinary craftsmanship with modern mobile technology, this application provides an immersive and visually stunning shopping experience.

---

## 📖 Project Overview

**Achaari Brothers** is a gourmet direct-to-consumer (D2C) marketplace for artisanal Indian pickles. The application is built from the ground up using a modern Android stack. It utilizes Jetpack Compose, Material Design 3, and a highly responsive single-activity architecture to provide a seamless, rich interface that reflects the warm, authentic, and premium identity of the brand.

### Core Visual & Brand Vibe
*   **Aesthetic:** Traditional yet minimalist, warm, premium, high-end packaging feel.
*   **Color Palette:** Deep Orange (spices and warmth), Mustard Yellow (authentic mustard oil), Rich Dark Brown (earthy textures and high-contrast text), Soft Cream/Pearl White (clean negative space).
*   **Core Flows:** Fluid tabbed browsing, beautiful category carousels, immersive product overlays, local favorites, an integrated persistent cart, dynamic checkout dialogs, and a responsive documentation and support hub.

---

## 🎯 Project Vision

Our vision is to build the world's finest digital marketplace for culinary heritage. We believe that buying artisanal food should feel as premium and delightful as tasting it. 

### Core Product Pillars
1.  **Immersive Storytelling:** Each pickle is showcased with full ingredient breakdowns, heritage stories, spice levels, and safety/quality badges.
2.  **Frictionless Checkout:** A highly optimized, persistent checkout funnel designed to maximize conversions.
3.  **Visual Perfection:** Absolute adherence to modern Material 3 design principles—featuring custom vector graphics, rich dynamic typography, comfortable margins, and smooth transitions.
4.  **Offline-First Stability:** Bulletproof local caching and state management ensuring the app remains perfectly usable and fast under poor network conditions.

---

## 🛠️ Technology Stack

The application leverages standard, modern, industry-recommended libraries and frameworks to maintain high stability, small APK size, and rapid build times.

*   **Language:** Kotlin (1.9+)
*   **UI Framework:** Jetpack Compose (1.5+)
*   **Design System:** Material Design 3 (M3)
*   **Architecture:** Clean Architecture + MVVM (Model-View-ViewModel) + Unidirectional Data Flow (UDF)
*   **Asynchronous Engine:** Kotlin Coroutines & Flow
*   **Image Loading:** Coil (Coroutines Image Loader)
*   **Local Database:** Room Persistence Library
*   **Serialization:** Kotlinx Serialization (Type-safe JSON parser)
*   **Navigation:** Navigation Compose (with Type-Safe Routes)
*   **Testing:** JUnit 4, Robolectric (JVM-based UI testing), Roborazzi (Visual Regression & Screenshot Testing)
*   **Build Tooling:** Gradle Kotlin DSL (`build.gradle.kts`) and Version Catalog (`libs.versions.toml`)

---

## 🏗️ Architecture & Design Patterns

The project follows **Clean Architecture** principles decoupled into clean presentation, domain, and data flows to ensure robust testability, isolation of concerns, and massive scalability.

```
                    ┌─────────────────────────┐
                    │       Compose UI        │
                    │  (Activities & Screens) │
                    └────────────┬────────────┘
                                 │ Observes UI State
                                 ▼
                    ┌─────────────────────────┐
                    │        ViewModel        │
                    │   (Exposes StateFlow)   │
                    └────────────┬────────────┘
                                 │ Calls
                                 ▼
                    ┌─────────────────────────┐
                    │       Repository        │
                    │  (Single Source of Truth)│
                    └──────┬────────────┬─────┘
                           │            │
         Fetches/Caches    │            │ Makes Network Calls
                           ▼            ▼
                    ┌────────────┐┌────────────┐
                    │    Room    ││  Retrofit  │
                    │  Database  ││ API Client │
                    └────────────┘└────────────┘
```

### Architectural Rules
*   **Unidirectional Data Flow (UDF):** The UI layer sends user events up to the ViewModel, and the ViewModel exposes read-only states down to the UI via Kotlin `StateFlow`.
*   **Single Source of Truth:** Repository classes encapsulate both network calls and local database operations. The ViewModel never communicates with network APIs or databases directly.
*   **Stateless UI Components:** Composables are designed to be stateless whenever possible, depending purely on passed parameters and hoist states to maintain testability and preview stability.

---

## 📂 Folder Structure

The repository maintains an elegant, clean folder structure reflecting the modular nature of the application:

```
├── .github/                   # CI/CD Workflows
├── app/                       # Android Application Module
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/example/
│   │   │   │   ├── data/       # Data Layer: Entities, DAOs, APIs, Repositories, Models
│   │   │   │   ├── ui/         # Presentation Layer: ViewModel, Screens, Components, Theme
│   │   │   │   │   ├── components/ # Reusable custom elements, icons, vector assets
│   │   │   │   │   ├── screens/    # Screen composables (Shop, Cart, Favorites, Support, Orders)
│   │   │   │   │   ├── theme/      # M3 Typography, Color palettes, Shapes, Themes
│   │   │   │   │   └── AchaariViewModel.kt
│   │   │   │   └── MainActivity.kt
│   │   │   └── res/            # Android resources (Strings, launcher icons, values)
│   │   └── test/               # Local JVM Unit, Robolectric, and Roborazzi Tests
│   └── build.gradle.kts       # App module build configuration
├── docs/                      # Comprehensive Architecture & Business Documentation
│   ├── 01_Project/            # High-level goals and project guidelines
│   ├── 02_Architecture/       # In-depth structural rules, DI patterns, and Clean guidelines
│   ├── 03_UI_UX/              # Dynamic styling guides, typographies, and component metrics
│   ├── 04_Features/           # Functional screen breakdowns and active tab specifications
│   ├── 05_APIs/               # Network specification contracts
│   ├── 06_Database/           # Schema layouts and persistent entity relationships
│   ├── 07_Testing/            # Quality assurance standards and screenshot verification
│   ├── 08_Releases/           # Version listings and semantic histories
│   ├── 09_Prompt_Library/     # Prompt engineering templates for developers and AI agents
│   └── 10_PlayStore/          # Publication criteria and Store Listing metadata
├── gradle/
│   └── libs.versions.toml     # Central dependency version catalog
├── build.gradle.kts           # Root project Gradle configuration
├── settings.gradle.kts        # Root Gradle module settings
└── README.md                  # Project Entry Documentation (This file)
```

---

## 🔄 Development Workflow

To ensure high-quality software delivery and minimize regressions, all engineers must follow this unified lifecycle:

1.  **Local Environment Synchronization:** Keep the environment up-to-date and run compilation verification (`compile_applet`) before writing any code.
2.  **Surgical Code Edits:** Call `view_file` on files to read their exact contents before calling `edit_file` or `multi_edit_file` to perform targeted, minimal changes.
3.  **Local Static Analysis:** Run the local linter tool (`lint_applet`) to identify syntax formatting discrepancies, missing imports, or non-optimal composable declarations.
4.  **Local Testing Execution:** Run unit tests and screenshot visual verifications locally to confirm layout rendering holds.
5.  **Compile & Launch:** Run the final build compiler to generate clean, launchable APKs for user testing.

---

## 🌿 Git Branch Strategy

We employ a structured, robust Git Flow workflow to keep the main branch production-ready at all times.

```
┌────────────────────────────────────────────────────────┐
│  main        [Production Releases] (v1.0.0, v1.1.0)     │
└────────▲───────────────────▲───────────────────────────┘
         │ Merge (Release)   │ Hotfix
┌────────┴───────────────────┴───────────────────────────┐
│  develop     [Integration & Nightly Builds]            │
└────────▲───────────────────▲───────────────────────────┘
         │ Merge             │ Merge
┌────────┴───────────┐     ┌─┴───────────────────┐
│  feature/cart-db   │     │  bugfix/checkout-m3 │
└────────────────────┘     └─────────────────────┘
```

*   **`main`**: Contains strictly stable, Play Store-ready production code. Every commit tagged here is an official release.
*   **`develop`**: The primary integration branch where features are combined and verified.
*   **`feature/*`**: Dedicated branches for individual feature development (e.g., `feature/checkout-room-integration`). Created from `develop`, merged back to `develop` via Pull Request.
*   **`bugfix/*`**: Dedicated branches for addressing visual or logic errors (e.g., `bugfix/cart-item-spacing`).
*   **`hotfix/*`**: Urgent production patches created directly from `main` and merged back to both `main` and `develop`.

---

## 🎨 Coding Standards & Guidelines

### 1. Kotlin & Code Style
*   Use Kotlin idioms (such as `let`, `also`, `run`, `takeIf`, and `coalescing operators`) to make the code highly expressive.
*   Expose asynchronous database or network feeds using read-only `Flow<T>` or `StateFlow<T>`.
*   Maintain clear, functional documentation on top of utility classes and repositories.

### 2. Jetpack Compose UI
*   **Never Hardcode Colors:** Rely exclusively on `MaterialTheme.colorScheme` styles defined in the `Theme.kt` file.
*   **Touch Targets:** Interactive components (buttons, links, checkmarks) **must** be surrounded by a minimum clickable bounding box of `48.dp` or larger.
*   **Window Insets:** Use `Modifier.windowInsetsPadding` or Scaffold's native `contentWindowInsets` parameter to properly support edge-to-edge layouts under system and status bars.
*   **Optimize Recomposition:** Wrap parameters using `remember` and use lambda modifier calls (e.g. `scrollState::value`) to avoid excessive UI thread calculations.

### 3. State Management
*   Keep logic completely out of screen views. All actions, calculations, and inputs must flow into the `AchaariViewModel`.
*   Handle error, empty, and loading states cleanly inside a sealed class structure (e.g., `sealed interface UiState<out T>`).

---

## 🚀 Build & Run Instructions

Use standard command line triggers to build, compile, and verify the application.

### Compilation
To run an incremental Gradle compile and verify standard syntax and dependency structures:
```bash
gradle :app:assembleDebug
```
*(Alternatively, run `compile_applet` within the platform environment to execute a quick production build validation)*

### Code Quality Verification
To run the static linter analysis and ensure code styling standards are adhered to:
```bash
gradle :app:lintDebug
```

### Running Local Tests
To execute JVM-based Unit tests and Robolectric mock architecture flows:
```bash
gradle :app:testDebugUnitTest
```

### Verification of Screenshots
To execute Roborazzi visual regression checks:
```bash
gradle :app:verifyRoborazziDebug
```

---

## 🗺️ Future Roadmap

Our engineering and product roadmap is divided into clear milestones aimed at taking the application to a world-class level:

### Phase 1: Local Offline-First (Near Term)
*   Integrate full Room Database schema configurations to cache products, favorites, and cart contents locally.
*   Implement background synchronization using `WorkManager` to sync local edits when network connections return.

### Phase 2: Production APIs & Payment (Medium Term)
*   Connect Retrofit endpoints to live D2C inventories and content management engines.
*   Implement secure payment integrations (UPI, card, and Razorpay) using modern Android SDKs.

### Phase 3: Push Notifications & AI (Long Term)
*   Integrate Firebase Cloud Messaging (FCM) to deliver tailored gourmet delivery tracking and promotion reminders.
*   Build a smart Gemini-powered pickle recommendation companion inside the support and shopping feed.

---

## 🤝 Contribution Guidelines

We welcome contributions from senior engineers, designers, and e-commerce specialists. To submit changes:

1.  **Locate Active Issues:** Prior to writing code, check the project board or discuss in the community.
2.  **Branch Creation:** Branch out from `develop` with a clean descriptor name matching `feature/your-feature` or `bugfix/your-fix`.
3.  **Local Testing:** Run standard compilation checks and mock unit tests to confirm existing layout flows and state calculations remain intact.
4.  **Issue Pull Request:** Submit your branch to the repository targeting `develop`. Include an in-depth summary of modified files, design layouts, and visual changes if any.
5.  **Review Process:** Each pull request requires peer approval and clean automated builds before being merged.

---

*Crafted with authentic passion and engineering excellence by the Achaari Brothers Mobile team.*
