# Chomp — Developer Reference

Chomp is a **Duolingo-style cooking education app** for Android. Users learn cuisines through lessons, mini-games, theory cards, and real-world cooking challenges. They earn XP, level up, maintain streaks, and collect achievement badges.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Auth / DB | Supabase (Auth + Postgrest) |
| HTTP client | Ktor (Android engine) |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 36 |

### Key dependencies (libs.versions.toml)
- `supabase-bom` + `supabase-gotrue` + `supabase-postgrest`
- `ktor-client-android`
- `androidx.compose.material.icons.extended` — all Material icons available

---

## Project Structure

```
app/src/main/java/com/example/chomp/
├── MainActivity.kt          # Single activity; owns ALL state
├── SupabaseClient.kt        # Supabase singleton (SupabaseManager.client)
├── AuthScreens.kt           # Login + Sign Up (Supabase email auth)
├── DashboardScreen.kt       # Home tab — XP card, streak, recommendations
├── HomeScreen.kt            # Lessons tab — 16 cuisine cards, search, tabs
├── LessonDetailScreen.kt    # Per-lesson activity hub (theory/game/IRL)
├── LessonScreen.kt          # (secondary lesson view)
├── TheoryScreen.kt          # Flashcard-style theory (+50 XP on complete)
├── MiniGame.kt              # Ingredient/recipe matching games (+150 XP new, +30 XP replay)
├── CookingIRL.kt            # Real-world cook-along challenge (+750 XP, marks lesson complete)
├── AchievementsScreen.kt    # Badges + milestones display
├── AchievementData.kt       # Static badge/milestone data (50+ badges, 15 milestones)
├── ProfileScreen.kt         # User profile, photo, stats, preferences
├── SocialSettingsScreen.kt  # Friends list + app settings (dark mode, language, accessibility)
├── BottomNavigation.kt      # Custom bottom nav bar (Home/Lessons/Awards/Profile)
├── AppLogo.kt               # ChompLogo composable (drawn in Canvas)
└── ui/theme/
    ├── Color.kt             # Brand color palette
    ├── Theme.kt             # ChompTheme — dark/high-contrast/color-blind/large-text
    └── Type.kt              # Typography
```

---

## Architecture

**Single Activity + state hoisting.** All mutable state lives in `MainActivity.kt` and is passed down as parameters. There is **no ViewModel, no NavController, no StateFlow** — navigation is a `var currentScreen by remember { mutableStateOf("auth") }` string.

### Navigation routes (strings)
| Route | Screen |
|---|---|
| `"auth"` | AuthScreen |
| `"home"` | DashboardScreen |
| `"lessons"` | HomeScreen |
| `"profile"` | ProfileScreen |
| `"social_settings"` | SocialSettingsScreen |
| `"achievements"` | AchievementsScreen |
| `"lesson_detail"` | LessonDetailScreen |
| `"theory"` | TheoryScreen |
| `"mini_game"` | MiniGame |
| `"cooking_irl"` | CookingIRL |

### State in MainActivity
```kotlin
var darkTheme: Boolean
var highContrast: Boolean
var colorBlindMode: Boolean
var largeText: Boolean
var userLanguage: String
var userPhoto: Bitmap?
var currentScreen: String
var selectedLesson: String
var selectedGameType: String
var userName: String
var xp: Int           // level = (xp / 1000) + 1
var streak: Int
var completedLessons: Set<String>
var completedGames: Set<String>
var completedRecipes: Set<String>
```

### XP rewards
| Action | XP |
|---|---|
| Theory complete | +50 |
| Mini-game (new) | +150 |
| Mini-game (replay) | +30 |
| CookingIRL complete | +750 |

---

## Brand & Theme

### Colors (`Color.kt`)
| Name | Hex | Usage |
|---|---|---|
| `ChompMint` | `#90E4D4` | Primary (dark theme), active nav |
| `ChompMintDark` | `#6ED2C1` | Primary (light theme) |
| `ChompNavy` | `#1F2937` | Backgrounds, text |
| `ChompSalmon` | `#FB923C` | Secondary, streak indicators |
| `ChompWhite` | `#FFFFFF` | Surfaces |
| `ChompSlate` | `#64748B` | Subtle text |

### Theme variants (`ChompTheme` parameters)
| Parameter | Effect |
|---|---|
| `darkTheme` | Inverts to navy background + mint text |
| `highContrast` | Max contrast — black/white + deep teal/brown |
| `colorBlindMode` | Swaps green→blue palette (safe for deuteranopia/protanopia) |
| `largeText` | Scales all `sp`-based text ×1.3 via `LocalDensity` |

---

## Supabase Integration

### Setup
Credentials are stored in `local.properties` (gitignored) and injected at compile time via `BuildConfig`:
```
SUPABASE_URL=https://xxxx.supabase.co
SUPABASE_ANON_KEY=your-anon-key
```

### Client (`SupabaseClient.kt`)
```kotlin
object SupabaseManager {
    val client = createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) {
        install(Auth)
        install(Postgrest)
    }
}
```

### Auth flow (`AuthScreens.kt`)
- Email/password sign-up → email verification required before access
- Email/password sign-in → calls `onAuthSuccess(name, email)`
- Google OAuth button exists but is not yet wired (needs Google Cloud Console + Supabase OAuth setup)
- Session persistence: **not yet implemented** — user is logged out on app restart

### Database
- No tables created yet. All lesson data, XP, and progress is **in-memory only** and resets on restart.
- Next step: create `profiles`, `progress`, and `completedLessons` tables in Supabase.

---

## Accessibility (`SocialSettingsScreen.kt` → Settings tab)

Located under **Profile → Settings icon → Settings tab → Accessibility section**.

| Setting | What it does |
|---|---|
| High Contrast | Black/white high-contrast Material3 color scheme |
| Color Blind Friendly | Blue/orange palette safe for red-green color blindness |
| Large Text | Scales all text 30% larger app-wide |

All three states are hoisted in `MainActivity` and passed through `ChompTheme`.

**Additional built-in accessibility** (always on):
- All `sp`-based text respects system font size
- `contentDescription` on interactive icons
- `RTL` support enabled in manifest (`android:supportsRtl="true"`)
- Minimum tap targets meet 48dp guideline

---

## Cuisine Lessons (HomeScreen.kt)

16 cuisines defined in `HomeScreen.kt` as `LessonCategory` data objects:
Basics, Vietnamese, Italian, Mexican, Japanese, Chinese, French, Thai, Spanish, Indian, Korean, Greek, German, American, Turkish, Brazilian.

Each lesson has: `id`, `title`, `icon (emoji)`, `color`, `progress (Float)`, `difficulty`, `skills[]`, `isFeatured`, `isLocked`.

---

## Known TODOs

- [ ] Wire Supabase Postgrest to persist XP, streak, and completed lessons
- [ ] Implement session persistence (check for existing session on app start)
- [ ] Complete Google OAuth flow
- [ ] Build out `LessonScreen.kt` (currently minimal)
- [ ] Add real lesson content to `TheoryScreen` (currently hardcoded "Knife Safety Basics")
- [ ] Make `MiniGame` content dynamic per `lessonName`
- [ ] Add `contentDescription` to all emoji `Text()` nodes for screen readers
- [ ] Create Supabase tables: `profiles`, `lesson_progress`, `achievements`
- [ ] Replace static `friends` list in `SocialView` with Supabase query

---

## Patterns to Follow When Vibe Coding

### Adding a new screen
1. Create `MyScreen.kt` in the `com.example.chomp` package
2. Add a route string to the `when (currentScreen)` block in `MainActivity.kt`
3. Add navigation trigger from whichever screen launches it
4. If it needs bottom nav, add its route to the `if` condition in the `bottomBar` lambda

### Adding a new setting
1. Add state in `MainActivity.kt`
2. Pass to `SocialSettingsScreen` and then `SettingsView`
3. Add a `SettingsItem(...)` row under the appropriate `SettingsHeader`

### Adding a new achievement badge
- Add a `BadgeData(...)` entry to `AchievementRepository.allBadges` in `AchievementData.kt`
- Rarity options: `"common"`, `"uncommon"`, `"rare"`, `"epic"`, `"legendary"`

### Color usage rule
Never use raw hex colors directly in composables. Use `MaterialTheme.colorScheme.*` for dynamic theming, or the named constants from `Color.kt` for brand-specific elements. This ensures all 4 theme variants work correctly.