# 06. Local Persistence & Room Database

Technical outline for local offline-first capabilities using SQLite and the Room persistence library.

## Schema Configuration
The database maintains the following local entities:
*   `ProductEntity`: Caches products loaded from the server for instant screen rendering.
*   `CartEntity`: Tracks offline shopping cart quantities, preserving session states during connectivity loss.
*   `FavoriteEntity`: Stores user-bookmarked items.
*   `UserEntity`: Stores the logged-in user profile, delivery address details, and secure session state.

## Architectural Guidelines
*   **DAOs (Data Access Objects):** Exposed as reactive Flows (`Flow<List<T>>`) to stream databases changes immediately into the ViewModels.
*   **KSP (Kotlin Symbol Processing):** Configured within the Kotlin Gradle build chain for database code generation.
*   **Migrations:** Automatic migrations configured for non-destructive updates.
