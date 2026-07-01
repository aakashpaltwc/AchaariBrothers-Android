# Achaari Brothers Android Application — UI/UX Design System

This document provides the formal specifications for the visual identity, typography, interface guidelines, and design components of the **Achaari Brothers** Android application. It acts as the single source of truth for both developers and designers, ensuring a highly polished, accessible, and premium Material 3 experience.

---

## 1. Brand Visual Identity

Our design style is characterized as **Traditional Premium Minimalism**. We combine warm, rich textures and colors associated with traditional Indian pickle-making (spices, mustard oil, clay jars) with clean, high-end, spacious e-commerce interfaces.

### 1.1 Brand Color Palette
We utilize a warm, high-contrast color scheme tailored for maximum visual scanning and appetizing appeal.

| Color Token | Hex Code | Usage / Purpose |
|---|---|---|
| **Deep Spicy Orange** (Primary) | `#BD4B2A` | Primary branding accent, call-to-actions, active indicators, hero buttons. |
| **Mustard Yellow** (Secondary) | `#E67E22` | Secondary highlights, warning tags, mild spice badges, promotions. |
| **Rich Dark Brown** (On-Primary/Text) | `#2C1B18` | Primary text color, heavy titles, high-contrast borders, structure lines. |
| **Soft Cream / Pearl White** (Background) | `#FFFDF9` | App canvas background, card backdrops, clean negative space containers. |
| **Hot Chili Red** (Accent/Alert) | `#962D22` | Spicy level indicators, error callouts, cancel actions, urgent badges. |
| **Basil Olive Green** (Success/Safe) | `#2E5A36` | Success dialogs, verified product badges, safe transaction highlights. |

---

## 2. Typography System

The typography pairs a heritage-style serif typeface for display headings (to evoke a sense of tradition and authenticity) with an ultra-clean, readable sans-serif typeface for body copy and UI metadata.

### 2.1 Typographic Hierarchy (Material 3 Scaled)

*   **Display Large (Branded Titles):**
    *   *Scale:* `32sp` / Bold
    *   *Usage:* Splash screens, massive promotional hero cards.
*   **Headline Medium (Screen Headers):**
    *   *Scale:* `24sp` / Bold / Serif Vibe
    *   *Usage:* Screen titles (e.g., "Our Pickle Jars", "Your Shopping Cart").
*   **Title Medium (Component Headings):**
    *   *Scale:* `16sp` / Semi-Bold
    *   *Usage:* Product names on cards, section dividers, modal titles.
*   **Body Large (Primary Text):**
    *   *Scale:* `14sp` / Regular / Height `20sp`
    *   *Usage:* Product descriptions, body text on policy pages, support text.
*   **Label Medium (Interactive Indicators):**
    *   *Scale:* `12sp` / Medium / Tracking `0.5sp`
    *   *Usage:* Button labels, category tag text, bottom navigation titles.
*   **Label Small (Metadata):**
    *   *Scale:* `10sp` / Medium
    *   *Usage:* Spice levels, price subtotals, review counts, timestamps.

---

## 3. Spacing & Grid System

The design adheres to a strict **8dp spatial grid** for consistent padding, margins, and component alignments.

```
  0dp ── None (Borders, Dividers)
  4dp ── Micro (Icon padding, adjacent chips)
  8dp ── Compact (Item-to-item inner spacing, text line spacing)
 16dp ── Standard (Screen edge margins, vertical lists spacing, card inner padding)
 24dp ── Generous (Hero banner padding, dialog headers)
 32dp+ ── Display (Splashes, large negative-space buffers)
```

---

## 4. Corner Radius (Shapes)

We leverage rounded corners to evoke an organic, handcrafted feel resembling traditional clay jars (*barnis*) and paper labels.

*   **Extra Small (`4dp`):** Small badges, spice indicators, outline dividers.
*   **Small (`8dp`):** Search bar input fields, category chips.
*   **Medium (`12dp`):** Product card containers, small detail sheets.
*   **Large (`16dp`):** Dialogue boxes, promo banners, checkouts.
*   **Extra Large (`28dp`):** Floating Action Buttons (FAB), bottom sheet containers, brand headers.

---

## 5. Elevation (Material 3 Tonal Elevation)

Material 3 replaces harsh drop-shadows with **Tonal Elevation** (infusing the container's background surface with a subtle tint of the primary accent color based on height).

*   **Level 0 (`0dp`):** Flat backgrounds (e.g., main screen canvas).
*   **Level 1 (`1dp` - Surface Tint):** Category chips, standard search bars.
*   **Level 2 (`3dp` - Surface Tint):** Product cards, navigation bars, top app bars.
*   **Level 3 (`6dp` - Light Shadow):** Dialogue boxes, active floating menus.
*   **Level 4 (`8dp` - Focused Shadow):** Draggable bottom sheets, active FAB overlays.

---

## 6. Buttons & Interactive States

Buttons utilize clear color hierarchies to direct user attention safely down the purchasing funnel.

```
 ┌───────────────────────────┐
 │       Primary Fill        │  --> Deep Spicy Orange Background | White Text
 └───────────────────────────┘  Usage: "Add to Cart", "Checkout Now", "Login"

 ┌───────────────────────────┐
 │      Secondary Outline    │  --> Clear Background | Dark Brown Border & Text
 └───────────────────────────┘  Usage: "View Details", "Add New Address", "Apply Promo"

 ┌───────────────────────────┐
 │         Text Only         │  --> Transparent Background | Orange or Brown Text
 └───────────────────────────┘  Usage: "Clear All", "Learn More", "Cancel"
```

### 6.1 Touch Targets & States
*   **Touch Targets:** All interactive triggers (including tiny edit icons or close buttons) must maintain a bounding box of at least **48dp x 48dp**.
*   **Ripples:** Click events trigger standard Material bounding ripples in contrast colors.
*   **Disabled States:** Disabled elements must dim to `38%` opacity, with click listeners completely de-allocated.

---

## 7. Cards

Cards contain unified content chunks (like products or orders).

*   **Product Card (Elevated):** Subtle `Level 2` elevation. Features cream canvas backgrounds and thin, elegant brown borders (`1dp`, `#EADCC9`) to look premium and sharp.
*   **Order Status Card (Outlined):** Strict border outlines with no elevation. Fits perfectly on historical listings.
*   **Coupon Card (Dotted Border Vibe):** Features stylized side-indent cutouts to look like traditional physical grocery stamps.

---

## 8. Chips & Badges

### 8.1 Choice Chips
*   Used for category selections (e.g., "Chili", "Mango", "Sweet", "Garlic").
*   *Inactive:* Soft cream background, dark brown text.
*   *Active:* Deep Orange background, white text, prefixed with a check mark icon.

### 8.2 Product Badges
*   **Spice Indicator Badges:** Mini pill containers.
    *   *Mild:* Yellow background, brown text, 1 chili icon.
    *   *Hot:* Orange background, white text, 2 chili icons.
    *   *Extra Hot:* Chili red background, white text, 3 chili icons.
*   **Best Seller Badge:** Premium golden tag overlaid on the top left of high-performing cards.

---

## 9. Core Layout Patterns & Components

### 9.1 Product Cards (Grid & Row Variations)
```
┌─────────────────────────────────┐
│ [Best Seller]        [Favorite] │
│                                 │
│          [Pickle Image]         │
│          (Coil Loading)         │
│                                 │
│  Traditional Mango Pickle       │
│  ⭐ 4.8 (120 reviews)           │
│  🌶️ Spicy [Hot]                 │
│                                 │
│  ₹249  <s>₹299</s>   [ + Add ]  │
└─────────────────────────────────┘
```
*   **Aspect Ratio:** Product image covers a strict 1:1 square ratio with subtle rounded corners.
*   **Add Button:** High-contrast floating circle or pill with clear `+ Add` layout indicators.

### 9.2 Search Bar
*   **Style:** Fully filled soft white/cream container centered within screen margins.
*   **Affordances:** Clear magnifying glass icon on the left, micro-phone or filter dial on the right. High-contrast placeholder text: *"Search traditional pickles..."*

### 9.3 Bottom Navigation
*   **Structure:** Standard Material 3 Navigation Bar pinning 5 items (Shop, Favorites, Cart, Orders, Support).
*   **Active Indicator:** Active tabs feature a rounded background capsule (`#F3D9C9`) overlaying the vector icon to indicate selection clearly, accompanied by a slight title font-weight increase.

---

## 10. Modals, Sheets, & Overlays

### 10.1 Dialogs
*   **AlertDialogs:** Centered overlays for confirmations (e.g., "Order Placed Successfully!", "Confirm Address").
*   **Aesthetics:** High-contrast header icons, title serifs, standard double actions on bottom-right (Cancel/Confirm), rounded to `16dp`.

### 10.2 Bottom Sheets
*   Used for detail summaries, filters, and login toggles.
*   **Visual Handle:** Soft grey bar (`40dp` width, `4dp` height) centered at the top of the sheet to indicate drag actions.
*   **Behavior:** Seamlessly collapses downward on vertical swipe. Keeps focus trapped inside sheet bounds.

---

## 11. Iconography Standards

*   **Resource Library:** All icons must utilize the **Material Symbols / Icons** standard library.
*   **Aesthetic Balance:** Use **Filled** icons for active states, key conversion buttons (e.g., add to cart, active bookmark), and primary checkout pipelines. Use **Outlined** icons for secondary metadata, filters, and standard navigational tabs.
*   **Mirroring:** Back-arrows, chevron icons, and navigation pointers must support automatic mirroring for Right-to-Left (RTL) layout systems.

---

## 12. Motion & Transitions

Animations are used purposefully to improve clarity and spatial relationships, avoiding visual noise.

*   **Standard Enter Transition:** Soft fade-in (`tween 250ms` with `FastOutSlowInEasing`) for loading states.
*   **Tab Transitions:** Clean horizontal slide transitions matching swipe direction.
*   **Micro-interactions:** Spring physics on Favorite buttons (clicking the bookmark triggers a fast, tactile bounce scale effect `1.2x -> 1.0x`).
*   **Collapsible Accordion:** Expandable FAQ cards slide up and down dynamically using the `animateContentSize()` modifier.

---

## 13. Accessibility Guidelines

*   **Text Contrast:** All critical body text and labels must maintain a contrast ratio of at least **4.5:1** against the background.
*   **Click Target Spacing:** Minimum target footprint of `48.dp x 48.dp`. No two interactive items should overlap footprints.
*   **Content Descriptions:** Images, active vector buttons, and progress status animations **must** provide non-null, clear `contentDescription` resources:
    ```kotlin
    IconButton(onClick = onFavoriteToggle) {
        Icon(
            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(R.string.desc_toggle_favorite)
        )
    }
    ```

---

## 14. Dark Mode Strategy

To maintain brand authenticity and ocular comfort during nighttime browsing, our dark mode strategy avoids raw digital charcoal and cold blues.

*   **Theme Vibe:** "Warm Spice Jar Shadow".
*   **Canvas Background:** Rich, ultra-dark brown-grey (`#1A100E`) which maintains the traditional brand identity.
*   **Tonal Overlay:** Primary elements retain orange and mustard yellow gradients but utilize muted, desaturated tones (`30%` desaturation) to avoid visual fatigue.
*   **Text Hierarchy:** Primary labels shift to soft pearl white (`#F3EDE8`) to guarantee rich readability without harsh glare.
