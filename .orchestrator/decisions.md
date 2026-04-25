# Sudoku Decisions

## Product Decisions

### Native Android Is The First Shipping Target
- Date: 2026-04-24
- Decision: Build the first finished version as a native Android app.
- Reason: The user wants their own Android Sudoku app rather than a web-first clone, and a polished Android-native experience best matches that goal.
- Alternatives Considered: Web-first PWA; Flutter; game-engine route.
- Impact: The codebase, UX decisions, lifecycle handling, and validation flow should all optimize for Android first.
- Revisit Trigger: Only if the user explicitly changes platform direction.

### Classic Sudoku Ships First
- Date: 2026-04-24
- Decision: Traditional 9x9 Sudoku is the only required gameplay mode for v1.
- Reason: The user wants the classic experience finished properly before expanding into other variants.
- Alternatives Considered: Shipping multiple variants immediately.
- Impact: Future variant support matters architecturally, but not at the expense of finishing classic mode.
- Revisit Trigger: After classic mode is genuinely complete.

### Variant-Ready Architecture Is Required
- Date: 2026-04-24
- Decision: The implementation should avoid hardcoding classic-only assumptions throughout the app.
- Reason: The user wants several other Sudoku variants later.
- Alternatives Considered: One-off classic implementation that would be hard to extend.
- Impact: Domain models, validation, hinting, and board rules should have obvious extension points for future variant rules.
- Revisit Trigger: When an actual second variant is added and the abstraction proves insufficient.

### Completion Requires Product Quality, Not Mere Functionality
- Date: 2026-04-24
- Decision: The planner must not treat “board works” as equivalent to “product complete.”
- Reason: Sudoku clones often stall at functionality and miss the polish players actually care about.
- Alternatives Considered: Completing once a puzzle can technically be played.
- Impact: Persistence, notes flow, quality-of-life features, polish, and validation remain mandatory before completion.
- Revisit Trigger: Never for this build unless the user explicitly changes the standard.

## Technical Decisions

### Kotlin Plus Jetpack Compose
- Date: 2026-04-24
- Decision: Use Kotlin + Jetpack Compose for the Android app.
- Reason: This is the strongest fit for a polished native Android UI with modern state handling and good maintainability.
- Alternatives Considered: XML Views; Flutter; React Native; Godot.
- Impact: UI, navigation, theming, and major interaction surfaces should be Compose-first.
- Revisit Trigger: Only if the user explicitly changes stack direction.

### Core Sudoku Logic Stays Pure And Testable
- Date: 2026-04-24
- Decision: Solver, generator, validation, and rule logic should live outside the Compose UI layer in testable Kotlin code.
- Reason: Puzzle correctness is a high-risk surface and should not be buried in UI state.
- Alternatives Considered: Mixing domain logic directly into screens/viewmodels.
- Impact: Core logic can be unit tested and later reused for future variants.
- Revisit Trigger: If the architecture later introduces a stronger shared-domain pattern.

### Local Persistence First
- Date: 2026-04-24
- Decision: Save/resume, settings, and local stats should persist on-device with Android-appropriate local storage.
- Reason: The app must feel dependable without requiring backend infrastructure.
- Alternatives Considered: No persistence; backend-dependent sync.
- Impact: Device-local data storage is part of the core product, not a later add-on.
- Revisit Trigger: If cloud sync is intentionally added later.

## UX Decisions

### Touch-First Phone Experience
- Date: 2026-04-24
- Decision: The main interaction model must be optimized for touch-first Android phone use.
- Reason: Sudoku is commonly played in short sessions on phones, and awkward touch interaction ruins the experience quickly.
- Alternatives Considered: Desktop-style interaction patterns ported poorly to phone.
- Impact: Touch targets, spacing, keypad layout, and gesture/button comfort are first-class concerns.
- Revisit Trigger: If later tablet-specific or multi-platform work changes the primary target.

### Readability Comes First
- Date: 2026-04-24
- Decision: Board readability, clear state feedback, and ergonomic controls are more important than flashy visuals.
- Reason: Sudoku is cognitively dense, so visual noise hurts the actual play experience.
- Alternatives Considered: Decorative-first styling.
- Impact: Typography, spacing, contrast, note rendering, and state highlights should remain crisp and deliberate.
- Revisit Trigger: If future branding work can improve style without hurting readability.

### Expected Sudoku Tools Are In-Scope
- Date: 2026-04-24
- Decision: Notes, undo/redo, erase, hint, timer, pause/resume, restart, and difficulty selection are all expected for the first finished build.
- Reason: These are standard expectations for a respectable modern Sudoku app.
- Alternatives Considered: Shipping a stripped-down first version.
- Impact: The product is not done until these tools are present and coherent.
- Revisit Trigger: Only if the user explicitly removes one from scope.

### Visual Polish Is Mandatory
- Date: 2026-04-24
- Decision: The primary play flow, dialogs, states, and layout must receive a deliberate polish pass before completion.
- Reason: The user explicitly asked for a beautifully polished result.
- Alternatives Considered: Deferring polish to “later.”
- Impact: Prototype-grade visuals or inconsistent interaction states are not acceptable final output.
- Revisit Trigger: Never for this first build unless the user lowers the bar.

## Workflow Decisions

### Finish The Mainline Before Side Features
- Date: 2026-04-24
- Decision: Core game loop and product polish outrank optional extras such as advanced stats, theme depth, or novelty features.
- Reason: A tight, high-quality core is more valuable than a broad but uneven feature set.
- Alternatives Considered: Chasing many surface features early.
- Impact: Planner should prioritize the mainline player experience from launch to completion.
- Revisit Trigger: Once the classic core is genuinely complete.

### Ask Human Only For True Taste Or Product Direction Blocks
- Date: 2026-04-24
- Decision: The planner should avoid unnecessary interruptions and only ask for human input when a true taste or direction decision blocks real progress.
- Reason: The user wants the loop to continue meaningfully toward completion.
- Alternatives Considered: Frequent taste-check interruptions.
- Impact: The planner should prefer bounded execution and reasonable defaults where safe.
- Revisit Trigger: If a future workflow intentionally becomes more collaborative and interrupt-driven.

## Testing Decisions

### Core Logic Must Be Tested
- Date: 2026-04-24
- Decision: Solver, validator, generator, and key game-state transforms must have automated coverage.
- Reason: These are high-risk correctness surfaces in a Sudoku app.
- Alternatives Considered: Manual playtesting only.
- Impact: Domain logic changes should come with relevant tests.
- Revisit Trigger: If the architecture shifts enough to require a different testing strategy.

### Final Confidence Requires Manual Android QA
- Date: 2026-04-24
- Decision: Automated tests are necessary but not sufficient; final confidence includes manual playthrough on emulator and phone-sized layouts.
- Reason: Polished feel, layout comfort, and interaction quality are not fully captured by automated tests.
- Alternatives Considered: Treating passing tests as enough.
- Impact: Completion requires at least one serious Android QA pass.
- Revisit Trigger: Never for this build.

## Deferred Decisions
- Final product name/branding beyond the working title.
- Tablet-layout depth.
- Daily challenge implementation.
- Release/store packaging details.
- Which non-classic variant ships second.

## Decision Log Format
Copy this format when recording a durable decision.

### YYYY-MM-DD - Short Decision Name
- Date:
- Decision:
- Reason:
- Alternatives Considered:
- Impact:
- Revisit Trigger:
