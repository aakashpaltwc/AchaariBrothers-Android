# 02. Architecture & Design Patterns

This section defines the architectural principles and technical foundation of the Achaari Brothers Android application.

## Core Architectural Patterns
The application strictly follows modern Android development practices:
*   **MVVM (Model-View-ViewModel):** Decouples UI presentation logic from business rules.
*   **Repository Pattern:** Acts as a single source of truth for all data operations, encapsulating both remote (network) and local (database) data sources.
*   **Unidirectional Data Flow (UDF):** State flows down from ViewModels using Kotlin `StateFlow`, while events flow up from Compose UI elements.

## Module & Folder Structure
*   `com.example.data`: Contains models, database definitions, API endpoints, and repository implementations.
*   `com.example.ui`: Contains UI screens, ViewModels, visual themes, custom components, and assets.

## Key Technologies
*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose with Material Design 3
*   **Asynchronous Flow:** Kotlin Coroutines & Flow
*   **Dependency Injection:** Clean constructor injection designed for high performance and scaling.
