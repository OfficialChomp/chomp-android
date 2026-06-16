# 🍣 Chomp: Culinary Mastery App

## 🎨 Brand Identity & UI/UX Design

### Core Concept
Chomp is a gamified culinary education platform that transforms kitchen skills into an interactive RPG-like experience. The visual language is centered around a friendly, approachable aesthetic that balances professional culinary training with high-engagement gaming mechanics.

### The Face of Chomp: "Chompy"
The app's mascot is an **Onigiri (Rice Ball)** character with a visible bite (or "chomp") at the top right, revealing a delicious salmon filling.
- **Brand Colors:** 
  - **Mint Green (`#90E4D4`):** The primary brand color used for backgrounds and active states.
  - **Chomp Navy (`#1F2937`):** Used for typography and iconography for high-contrast legibility.
  - **Salmon Orange (`#FB923C`):** Used for accents and "filling" highlights.

---

## 🏗️ Technical Architecture

### 📱 Frontend: Jetpack Compose
The entire UI is built using **Jetpack Compose** (Material 3), following modern Android development standards.
- **Custom Graphics:** The logo is rendered programmatically via `androidx.compose.ui.graphics.Canvas` for infinite scalability and performance.
- **State Management:** Uses hoisted `mutableStateOf` in the `MainActivity` for session-wide persistence of XP, Levels, and Streaks.

### 🎮 Gamification Engine
- **XP System:**
  - New Lessons: **150 XP**
  - Replays: **30 XP**
  - Level Up: Every **1,000 XP**.
- **Achievement System:**
  - 100+ unique badges across 4 rarity tiers (Common, Uncommon, Rare, Epic, Legendary).
  - Categories: Cuisine Mastery, Knife Skills, Social, and Consistency Milestones.
- **Streak Feature:** Daily engagement tracker with a fire icon UI.

---

## 📂 Screen Registry

1. **`AuthScreen`**: High-end landing page featuring the custom Canvas-drawn onigiri logo and mint-themed branding.
2. **`HomeScreen`**: Mission control featuring a search bar, level progress tracker, and cuisine categories (Mexican, Spanish, Indian, German, etc.).
3. **`LessonDetailScreen`**: Deep dive into specific cuisines with a tiered curriculum (Theory -> Mini-Game -> IRL Cooking).
4. **`TheoryScreen`**: Educational reading interface for mastering concepts like "The Claw Grip."
5. **`MiniGame`**: High-definition interactive "Ingredient Catch" game with physics-based feedback.
6. **`CookingIRL`**: Real-world verification mode where users take photos of their finished dishes for AI-simulated approval.
7. **`ProfileScreen`**: Personal dashboard with XP stats, customizable profile photo, and earned awards.
8. **`SocialSettings`**: Dark mode toggles, language preferences, and a functional friend list.

---

## 🛠️ Developer Notes for Obsidian

- **Component Reuse:** `ChompBottomNavigation` uses the brand mint gradient for active states to ensure visual consistency.
- **Collision Prevention:** Unique class naming (e.g., `IRLRecipe` vs `MiniGameRecipe`) prevents package-wide redeclaration errors.
- **Navigation:** Controlled via a central `currentScreen` state in `MainActivity` for a lightweight, single-activity architecture.

---
*Document generated for Obsidian by Chomp Engineering Team.*
