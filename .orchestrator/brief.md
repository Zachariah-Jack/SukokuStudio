# Sudoku Brief

## App Name
- Sudoku Studio

## One-Sentence Summary
- A beautifully polished native Android Sudoku app focused on traditional 9x9 play first, with a clean architecture that can grow into additional Sudoku variants later.

## Product Vision
- Build a Sudoku app that feels good enough to stand beside strong Play Store Sudoku apps in everyday use, while being fully owned, customizable, and maintainable.
- Deliver a satisfying classic Sudoku experience first: fast, readable, touch-friendly, elegant, and dependable on Android phones.
- Lay the foundation for future Sudoku rule variants without forcing a rewrite of the core puzzle model, rule engine, game-session state, or interaction model.

## Target Users
- Primary users: Android players who want a polished, distraction-free Sudoku app with expected modern conveniences such as notes, undo, hints, and automatic save/resume.
- Secondary users: the app owner/developer, who wants a maintainable Android codebase that can later expand into a broader Sudoku platform.
- User expectations: strong visual clarity, comfortable touch controls, reliable puzzle logic, smooth state handling, and no “prototype” feeling.

## Core User Problems
- Many existing Sudoku apps are cluttered, ad-heavy, visually cheap, or overloaded with junk.
- Simple Sudoku clones often work mechanically but feel unfinished: awkward touch input, poor notes flow, weak feedback, ugly layouts, or unreliable save/resume.
- Extending a one-off classic Sudoku implementation into future variants becomes painful if rules, validation, and UI assumptions are hardcoded too early.

## Primary Use Cases
- Start a new classic Sudoku game by difficulty.
- Continue an in-progress game exactly where the player left off.
- Enter values quickly through touch, with clean support for Android back/navigation behavior.
- Toggle pencil/notes mode and manage candidate notes comfortably.
- Use undo/redo, erase, hint, pause, restart, and validation-related helpers during play.
- Enjoy a readable, attractive board with strong highlighting, clear states, and satisfying completion feedback.
- Preserve game state, settings, and lightweight statistics locally on device.
- Reuse the core architecture later for additional Sudoku rule variants.

## MVP Scope
- Traditional 9x9 Sudoku only.
- Native Android app first.
- Phone-first polished experience; tablet support is welcome if natural, but phone usability is the hard requirement.
- Puzzle generation and solving pipeline that can produce valid playable puzzles across multiple difficulty levels.
- Core play tools:
  - number entry
  - erase
  - pencil/notes mode
  - undo/redo
  - hint
  - restart
  - pause/resume
  - automatic save/resume
- Board feedback:
  - selected cell highlighting
  - row/column/box highlighting
  - same-value highlighting
  - conflicts or mistake visibility
  - clear note rendering
  - completed-state feedback
- Game systems:
  - timer
  - difficulty selection
  - win detection
  - completion modal/screen
  - basic local stats
  - practical settings for major play preferences where appropriate
- Variant-ready rule architecture, even though only classic Sudoku ships in this first build.

## Out of Scope
- Additional Sudoku variants in the first shipping dev build.
- Multiplayer, accounts, cloud sync, or backend services.
- Ads, subscriptions, or analytics infrastructure.
- iOS, desktop, or web versions.
- Daily challenge backend or online events.
- Puzzle import/export systems unless they are tiny and do not distract from the core classic experience.
- Excessive framework churn or gold-plating that does not materially improve the finished product.

## Platform / Stack Constraints
- Preferred product direction: native Android app.
- Preferred stack: Kotlin + Jetpack Compose.
- Use a maintainable Android architecture with clean separation between UI, app state, and pure Sudoku domain logic.
- Puzzle/domain logic should remain testable outside the UI layer.
- Local persistence should use Android-appropriate storage such as Room and/or DataStore where suitable.
- Styling should use a polished custom Compose UI rather than a raw starter-template look.
- Future rule variants should be enabled through extensible domain models and rule evaluation, not by duplicating the entire app.

## Integration Requirements
- No backend is required for the first finished dev build.
- Local persistence for in-progress games, settings, and stats is required.
- Standard Android build/test tooling should work locally through Gradle.
- The repo should be able to produce and run a local debug build on Android emulator, and on a physical Android device if one is available during QA.
- The app should remain compatible with future release packaging without major redesign.

## UX / Design Expectations
- The app should feel intentionally designed, not like a raw engineer demo.
- The board must be immediately legible and pleasant to use on Android phones.
- Interaction states must be clear:
  - selected
  - related row/column/box
  - same number
  - penciled notes
  - invalid/conflicting
  - completed
  - disabled
- Controls must be ergonomic and obvious for touch.
- Core actions should require minimal thought and minimal finger travel.
- The visual language should be cohesive across typography, spacing, cards, surfaces, buttons, dialogs, highlights, states, and transitions.
- Empty state, new-game flow, pause state, completion state, and saved-game restore state should all feel polished.
- Android conventions such as back behavior, safe spacing, dark/light theming, and touch target sizing should be respected.

## Performance / Reliability Expectations
- The app should start quickly and respond instantly to ordinary play interactions.
- Puzzle generation should be fast enough for normal use and should not feel stalled at New Game.
- No broken state transitions between play, pause, background, resume, restart, complete, and new game.
- Save/resume should be reliable after app backgrounding, process recreation, or reopen.
- Puzzle validity must be trustworthy.
- The main play flow should feel stable, with no obvious jank, visual tearing, or fragile state bugs.

## Security / Privacy Constraints
- No secrets or API keys should be required for normal gameplay.
- No hidden telemetry is required for the first build.
- Player data should remain local to the device for this build unless explicitly changed later.

## Success Criteria
- A player can install or run the local Android build, start a game, play comfortably, use notes and helpers, leave and return, and complete a puzzle without hitting rough edges.
- The app looks and feels polished enough that the owner would prefer using it over downloading a random low-quality Sudoku clone.
- Classic Sudoku gameplay is complete, correct, and satisfying.
- The codebase is structured so future variants can be added without tearing up the classic implementation.
- The finished dev build passes local validation and does not present itself as an incomplete prototype.

## Current Build Status
- New project target.
- No existing Sudoku implementation should be assumed.
- The first objective is to create a strong classic Sudoku foundation and then push it all the way to a polished Android dev build rather than stopping at a functional prototype.

## Immediate Next Goal
- Stand up the Android project foundation, implement the classic Sudoku domain engine and polished playable UI, then iterate until the full dev-build definition of done is actually met.

## Human Notes for Planner
- Traditional Sudoku is the only required gameplay mode for the first finished build.
- Future variants matter architecturally, but they must not delay or dilute finishing the classic experience.
- “Polished” means the UI, interactions, state handling, and completion flow should feel like a real Android product, not a coding exercise.
- Do not stop at “board renders and accepts numbers.”
- Favor tight, reviewable progress slices, but keep marching toward the full finished experience.
