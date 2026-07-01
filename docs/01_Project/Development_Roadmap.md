# Achaari Brothers Android Application — 30-Phase Development Roadmap

This document outlines the granular, end-to-end development phases for the premium **Achaari Brothers** Android application, taking it from a high-fidelity local prototype to a production-grade, Google Play Store-ready marketplace.

---

## 🗺️ Roadmap Overview

| Milestone | Scope | Phases | Target Status |
|---|---|---|---|
| **M1: Foundation & Infrastructure** | Basic setup, core UI theme, navigation shell, baseline configuration. | Phases 1–5 | Completed |
| **M2: Local Persistence Engine** | Room schema design, DAOs, offline-first storage for cart, favorites, and profile. | Phases 6–10 | Backlog |
| **M3: Premium Presentation Layer** | UI layouts, custom widgets, state integrations for all tabs and sheets. | Phases 11–16 | In Progress (Prototype Done) |
| **M4: API Network Layer** | Retrofit configs, token intercepts, endpoints sync for catalog, cart, and checkout. | Phases 17–21 | Backlog |
| **M5: Authentication & Security** | OAuth2, traditional auth state, encrypted local storage, SSL pinning. | Phases 22–24 | Backlog |
| **M6: Payments & Location Services** | UPI, Google Maps autocomplete, dynamic shipping calculators. | Phases 25–27 | Backlog |
| **M7: Push Notifications & AI Support** | Firebase Cloud Messaging, smart Gemini recommendations engine. | Phases 28–29 | Backlog |
| **M8: Play Store Optimization & Release**| Robolectric, Roborazzi UI screenshots, app bundles, Google Play validation. | Phase 30 | Backlog |

---

## 🚀 Milestone 1: Project Foundation & Infrastructure

### Phase 1: Environment Setup & Project Baseline Validation
*   **Goal:** Establish a pristine compile-ready Android project base.
*   **Features:** Gradle Version Catalog configuration, baseline compilation scripts, and basic continuous integration checks.
*   **Expected Deliverables:** Clean `build.gradle.kts` files, `libs.versions.toml` central catalog, and fully compiling Android Gradle app module.
*   **Testing Checklist:**
    *   [ ] App compiles successfully via local Gradle wrapper (`assembleDebug`).
    *   [ ] Standard Android Lint issues resolved.
*   **Dependencies:** None.
*   **Status:** **Completed**

### Phase 2: Design System, Typography, & Theme Architecture
*   **Goal:** Build the unified Material 3 color palette and type pairings representing the brand.
*   **Features:** Implementation of custom `ColorScheme` in `Theme.kt`, custom typographic layout scales, and shape definitions.
*   **Expected Deliverables:** High-contrast warm themes supporting light and dark modes with branded accents (Deep Orange `#BD4B2A`, Mustard Yellow, Rich Earthy Brown).
*   **Testing Checklist:**
    *   [ ] Contrast compliance (WCAG AAA standards for major actions).
    *   [ ] Typography scales beautifully across varying screen sizes.
*   **Dependencies:** Phase 1.
*   **Status:** **Completed**

### Phase 3: Core Navigation Graph & App Shell Layout
*   **Goal:** Establish a responsive, type-safe navigation graph using Jetpack Navigation Compose.
*   **Features:** Central `Scaffold` container with top app bars, edge-to-edge system insets support, and highly responsive transitions.
*   **Expected Deliverables:** NavHost layout with strongly typed route structures supporting primary tabs and overlay dialogs.
*   **Testing Checklist:**
    *   [ ] Smooth tab switching with state preservation (prevents screen recreation).
    *   [ ] Edge-to-edge layouts work under navigation bars on Android 12+.
*   **Dependencies:** Phase 2.
*   **Status:** **Completed**

### Phase 4: Shared UI Components & Custom Icon Library
*   **Goal:** Create highly reusable widgets to speed up visual development.
*   **Features:** Custom premium cards, rounded buttons, styled input text-fields, and vector drawables under a single module.
*   **Expected Deliverables:** Vector definitions (`AchaariDrawables.kt`) containing custom brand logos and culinary graphic icons.
*   **Testing Checklist:**
    *   [ ] Visual alignment with standard Material Design 3 guidelines.
    *   [ ] Components have a minimum touch-target size of 48.dp x 48.dp.
*   **Dependencies:** Phase 3.
*   **Status:** **Completed**

### Phase 5: Dependency Injection & Architecture Setup (Hilt & Base MVVM)
*   **Goal:** Implement a scalable presentation architecture utilizing ViewModels.
*   **Features:** Clean constructor dependency injection structures configured to decouple presentation from future repositories.
*   **Expected Deliverables:** Decoupled `AchaariViewModel` serving as the centralized source of reactive state flows (`StateFlow`).
*   **Testing Checklist:**
    *   [ ] ViewModel retains states on configuration changes (rotation).
    *   [ ] Unidirectional Data Flow pattern strictly adhered to.
*   **Dependencies:** Phase 4.
*   **Status:** **Completed**

---

## 🗄️ Milestone 2: Offline Persistence & Local Database

### Phase 6: Room Database Setup & Core Schema
*   **Goal:** Establish the local SQL database baseline using the Room persistence library.
*   **Features:** Setup of the primary database class, background thread runners, and database setup scripts.
*   **Expected Deliverables:** Unified `AchaariDatabase` class with local entities for offline persistence.
*   **Testing Checklist:**
    *   [ ] Room compilation succeeds with KSP processing.
    *   [ ] In-memory database helper compiles for integration test coverage.
*   **Dependencies:** Phase 5.
*   **Status:** **Backlog**

### Phase 7: Local Cart DAO & Cart Storage Integration
*   **Goal:** Implement local storage persistence for customer shopping carts to prevent state loss.
*   **Features:** Local database tables tracking items, price metrics, quantities, and customized packing selections.
*   **Expected Deliverables:** Highly reactive `CartDao` exposing observable lists (`Flow<List<CartItemEntity>>`) directly into the ViewModel.
*   **Testing Checklist:**
    *   [ ] Item quantities can be updated, incremented, and decremented dynamically.
    *   [ ] Cart maintains state cleanly across application closures.
*   **Dependencies:** Phase 6.
*   **Status:** **Backlog**

### Phase 8: Local Favorites & Bookmarks Caching
*   **Goal:** Allow users to bookmark their favorite items for instant access offline.
*   **Features:** Database tables mapping product identifiers to personalized bookmarks.
*   **Expected Deliverables:** Dynamic `FavoriteDao` with quick insertion and deletion capabilities.
*   **Testing Checklist:**
    *   [ ] Toggling favorites updates database in real-time.
    *   [ ] Favorites persist across app restarts.
*   **Dependencies:** Phase 6.
*   **Status:** **Backlog**

### Phase 9: Secure Local User Account & Session Storage
*   **Goal:** Persist customer address databases, profile data, and session tokens locally.
*   **Features:** Dynamic user profiles holding primary names, verified phone numbers, and full physical delivery addresses.
*   **Expected Deliverables:** Secure data operations protecting customer identities.
*   **Testing Checklist:**
    *   [ ] Profile details edit and update fields correctly.
    *   [ ] Address updates refresh on checkouts instantly.
*   **Dependencies:** Phase 6.
*   **Status:** **Backlog**

### Phase 10: Local Order History Persistence
*   **Goal:** Maintain customer receipt copies offline to show historical orders instantly.
*   **Features:** Persistent tables storing transactional details, billing breakdowns, tracking numbers, and order items.
*   **Expected Deliverables:** Robust `OrderDao` showing past purchases.
*   **Testing Checklist:**
    *   [ ] Successfully reads orders list offline.
    *   [ ] Keeps structural relationships mapping multiple items to a single order.
*   **Dependencies:** Phase 6.
*   **Status:** **Backlog**

---

## 🎨 Milestone 3: Premium Presentation Layer

### Phase 11: Premium Product Showcase (Shop Screen Grid & Carousels)
*   **Goal:** Deliver a visually stunning shopping experience for customers.
*   **Features:** Hero product sliders, search bars, category tags, scrollable promotional cards, and dynamic product grids.
*   **Expected Deliverables:** Responsive, gorgeous Shop main view styled using Material 3 containers and spacing metrics.
*   **Testing Checklist:**
    *   [ ] Smooth scrolling without frame drops.
    *   [ ] Search filter bar reacts instantly to inputs.
*   **Dependencies:** Phase 5.
*   **Status:** **Completed (Visual Prototype)**

### Phase 12: Advanced Category Filtering & Interactive Search
*   **Goal:** Help users find specific culinary selections like mango, lime, garlic, or chili pickles.
*   **Features:** Real-time search query listeners, spice indicator filters, and dynamic categories.
*   **Expected Deliverables:** Search index flow matching metadata and keyword tags.
*   **Testing Checklist:**
    *   [ ] Queries with zero results show clean empty-state vectors.
    *   [ ] Category selections narrow down current listings instantly.
*   **Dependencies:** Phase 11.
*   **Status:** **Completed (Visual Prototype)**

### Phase 13: Immersive Product Details Overlay/Screen
*   **Goal:** Show high-fidelity pickle specifications, ingredient ratios, health badges, and reviews.
*   **Features:** Elegant bottom sheets displaying product galleries, detailed jars sizing options, and dietary callouts.
*   **Expected Deliverables:** Beautiful slide-up overlay sheets containing detailed specifications.
*   **Testing Checklist:**
    *   [ ] Bottom sheet opens smoothly and maintains height boundaries.
    *   [ ] Add-to-cart buttons within sheet execute correct state increments.
*   **Dependencies:** Phase 11.
*   **Status:** **Completed (Visual Prototype)**

### Phase 14: Fully-Functional Shopping Cart with Applied Coupon Engine
*   **Goal:** Provide full cart control alongside coupon validation mechanisms.
*   **Features:** Dynamic quantity controls, interactive item rows, customizable jar packing choices, and pricing summary cards.
*   **Expected Deliverables:** Integrated cart interface showing real-time price totals and discount codes applied.
*   **Testing Checklist:**
    *   [ ] Modifying quantities correctly updates overall summaries.
    *   [ ] Applying active coupons displays accurate discount reductions immediately.
*   **Dependencies:** Phase 7, Phase 11.
*   **Status:** **Completed (Visual Prototype)**

### Phase 15: Orders Dashboard & Historical Order Status Tracking
*   **Goal:** Keep customers informed about active ship statuses and previous invoices.
*   **Features:** Tracking milestones, direct delivery routes display, and dynamic order cards.
*   **Expected Deliverables:** Complete Orders tab detailing active packages and billing.
*   **Testing Checklist:**
    *   [ ] Dynamic items render correct state labels (Delivered, Pending, Out for Delivery).
    *   [ ] Clean empty-states shown for new accounts with no purchase histories.
*   **Dependencies:** Phase 10.
*   **Status:** **Completed (Visual Prototype)**

### Phase 16: Brand Support Center, Collapsible Policies, & FAQs
*   **Goal:** Provide trust, transparency, and accessible support.
*   **Features:** Interactive collapsible accordion cards displaying company terms, return policies, and direct touch points.
*   **Expected Deliverables:** Support view containing FAQs, WhatsApp integrations, and physical store locations.
*   **Testing Checklist:**
    *   [ ] Collapsible accordions transition smoothly.
    *   [ ] Interactive contact buttons open standard external system apps (Dialer, Mail).
*   **Dependencies:** Phase 4.
*   **Status:** **Completed (Visual Prototype)**

---

## 🌐 Milestone 4: Network Integration & Cloud Connectivity

### Phase 17: Networking Core (Retrofit/Ktor Setup & Serializer)
*   **Goal:** Establish secure, highly performant HTTP client foundations.
*   **Features:** OkHttpClient engines configured with custom timeouts, token interceptors, and logging features.
*   **Expected Deliverables:** Unified network client setup with Kotlinx Serialization configurations.
*   **Testing Checklist:**
    *   [ ] Interceptors inject secure credentials successfully.
    *   [ ] Server time-outs handled gracefully without crashes.
*   **Dependencies:** Phase 5.
*   **Status:** **Backlog**

### Phase 18: Product Inventory & Catalog Sync APIs
*   **Goal:** Fetch the live premium pickle database catalog directly from remote databases.
*   **Features:** Asynchronous GET requests to remote endpoints, fetching real-time price updates and current inventories.
*   **Expected Deliverables:** Complete Retrofit interfaces mapping API payloads into clean database models.
*   **Testing Checklist:**
    *   [ ] Pull-to-refresh feeds sync remote products seamlessly.
    *   [ ] Local database caching handles offline availability fallback.
*   **Dependencies:** Phase 6, Phase 17.
*   **Status:** **Backlog**

### Phase 19: Coupons, Gift Cards, & Promotions Sync APIs
*   **Goal:** Connect local promo dialogs with live cloud database validation engines.
*   **Features:** Secure checking endpoints confirming current date validations, minimum spends, and coupon availability.
*   **Expected Deliverables:** Unified server connection validating active discount values.
*   **Testing Checklist:**
    *   [ ] Invalid code returns explicit human-readable validation error states.
    *   [ ] Expired deals cannot be loaded or applied inside active checkout scopes.
*   **Dependencies:** Phase 14, Phase 17.
*   **Status:** **Backlog**

### Phase 20: Cloud Cart Synchronization & Session Recovery
*   **Goal:** Sync customer items seamlessly across multiple active devices.
*   **Features:** Background network synchronization push and pull mechanisms on user authentication transitions.
*   **Expected Deliverables:** Background work integrations ensuring active local cart items update on cloud databases.
*   **Testing Checklist:**
    *   [ ] Logged-in accounts load previously synchronized cloud carts.
    *   [ ] Conflict handling algorithms protect current local items.
*   **Dependencies:** Phase 7, Phase 17.
*   **Status:** **Backlog**

### Phase 21: Real-time Order Submission & Purchase Pipeline APIs
*   **Goal:** Submit validated shopping cart orders safely to inventory databases.
*   **Features:** POST request structures transmitting cart contents, selected delivery addresses, and payment signatures.
*   **Expected Deliverables:** Endpoint transaction flows ensuring clean invoice handshakes.
*   **Testing Checklist:**
    *   [ ] Returns detailed transaction receipts upon successful database entries.
    *   [ ] Insufficient stocks throw safe transaction reversals.
*   **Dependencies:** Phase 10, Phase 17.
*   **Status:** **Backlog**

---

## 🔒 Milestone 5: Advanced Authentication & Security

### Phase 22: Traditional Login/Signup & Account Management Flows
*   **Goal:** Provide secure, persistent login options for users.
*   **Features:** Custom password visibility buttons, strong criteria checkers, and token-based state persistences.
*   **Expected Deliverables:** High-security auth states integrated with ViewModel authentication loops.
*   **Testing Checklist:**
    *   [ ] Weak password configurations are caught before processing.
    *   [ ] Log-out triggers wipe local user caches and tokens completely.
*   **Dependencies:** Phase 9, Phase 17.
*   **Status:** **Completed (Interactive Interface Prototype Done)**

### Phase 23: OAuth2 Authentication (Google Sign-In integration)
*   **Goal:** Deliver simple, frictionless one-tap login flows.
*   **Features:** Custom Google Identity services credential manager API integrations.
*   **Expected Deliverables:** Unified sign-in flows returning valid token identifiers to our server.
*   **Testing Checklist:**
    *   [ ] Play Services connection failures handled gracefully.
    *   [ ] One-Tap credential sheets present correctly over UI screens.
*   **Dependencies:** Phase 22.
*   **Status:** **Backlog**

### Phase 24: Security Hardening (SSL Pinning, Encrypted Database, BuildConfig Protection)
*   **Goal:** Protect customer privacy and secure payment networks from external exploits.
*   **Features:** SQLCipher databases encryption layers, SSL pinning protocols, and secure `.env` compiler obfuscation.
*   **Expected Deliverables:** Solid production compliance layer safeguarding application integrity.
*   **Testing Checklist:**
    *   [ ] Rooted device or man-in-the-middle proxy connection attempts are safely terminated.
    *   [ ] Database contents are completely unreadable via standard external SQL viewers.
*   **Dependencies:** Phase 6, Phase 17.
*   **Status:** **Backlog**

---

## 💳 Milestone 6: Payments & Location Services

### Phase 25: Delivery Location Detection, Google Maps Autocomplete & Address Validator
*   **Goal:** Speed up physical address inputs during checkouts.
*   **Features:** Location permissions requests alongside integrated Google Places SDK search fields.
*   **Expected Deliverables:** Autocomplete search input fields resolving physical locations instantly.
*   **Testing Checklist:**
    *   [ ] Dynamic permission rejections do not crash or halt checkouts.
    *   [ ] Address selection accurately auto-fills street details.
*   **Dependencies:** Phase 9.
*   **Status:** **Backlog**

### Phase 26: Real-time Gateway Mock/Integration (Razorpay, UPI Deep Linking)
*   **Goal:** Support seamless payment checkouts via modern Indian channels.
*   **Features:** Integration of UPI Intent structures alongside card payment visualizer fields.
*   **Expected Deliverables:** Complete checkout interface launching Google Pay, PhonePe, or Paytm intent sheets.
*   **Testing Checklist:**
    *   [ ] Double payments are blocked via immediate disabled checkout buttons.
    *   [ ] Canceled payment intent cycles return users to active cart sessions.
*   **Dependencies:** Phase 21.
*   **Status:** **Backlog**

### Phase 27: Celebration Screens & Rich Feedback Dialogs
*   **Goal:** Celebrate purchases and build strong user delight.
*   **Features:** Lottie animations rendering elegant green checks, custom confetti layouts, and interactive tracking buttons.
*   **Expected Deliverables:** Visually polished checkout celebration overlays displaying transaction summaries.
*   **Testing Checklist:**
    *   [ ] Successful completions clear shopping cart values automatically.
    *   [ ] Navigation back-stack cleared post-checkout to block reverse back-navigation duplicate charges.
*   **Dependencies:** Phase 14, Phase 26.
*   **Status:** **Completed (Visual Prototype)**

---

## 🔔 Milestone 7: Push Notifications & AI Support

### Phase 28: Push Notifications via Firebase Cloud Messaging (FCM)
*   **Goal:** Keep users engaged with order delivery milestones and personalized culinary recommendations.
*   **Features:** Runtime notifications permission dialogs, customized payload managers, and sound channel builders.
*   **Expected Deliverables:** Firebase integration handling background delivery milestones.
*   **Testing Checklist:**
    *   [ ] Tapping notifications launches corresponding orders tracking views.
    *   [ ] Custom notification payloads parsed correctly under background and killed app environments.
*   **Dependencies:** Phase 15.
*   **Status:** **Backlog**

### Phase 29: Gemini AI-Powered Pickle Recommender Support Bot
*   **Goal:** Help users match spice preferences and meals with the perfect pickle jar.
*   **Features:** Smart conversational Gemini AI integrations processing taste profiles and recommending specific pickles.
*   **Expected Deliverables:** Conversational support box answering pickle questions.
*   **Testing Checklist:**
    *   [ ] Returns helpful advice about specific pickles and meal pairings.
    *   [ ] Handles server network disconnects with custom friendly fallback messaging.
*   **Dependencies:** Phase 16, Phase 17.
*   **Status:** **Backlog**

---

## 📦 Milestone 8: Release Validation & App Store Publication

### Phase 30: Production Store Asset Bundling & Google Play Submission
*   **Goal:** Package, sign, verify, and submit the application to the Google Play Store.
*   **Features:** Final release compiler obfuscations, adaptive launcher icons configuration, and play store asset creation.
*   **Expected Deliverables:** Google Play Console store listings alongside compiled production-ready Android App Bundles (AAB).
*   **Testing Checklist:**
    *   [ ] Play Console pre-release report returns zero major crashes.
    *   [ ] Target Android OS 12, 13, and 14 versions verified functional.
*   **Dependencies:** All previous phases.
*   **Status:** **Backlog**
