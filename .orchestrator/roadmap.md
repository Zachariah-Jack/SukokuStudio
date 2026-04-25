# Sudoku Roadmap

## Mission
- Build a polished native Android Sudoku app that feels complete and enjoyable in daily use.
- Ship traditional 9x9 Sudoku first, while keeping the architecture ready for future Sudoku variants.
- Reach a true finished dev build, not just a playable prototype.

## Source of Truth / How to Use This Roadmap
- `brief.md` defines the product, scope, and quality bar.
- `decisions.md` records durable architecture and workflow choices.
- `human-notes.md` is append-only steering context and taste guidance.
- This roadmap is the working implementation plan and quality gate for the Sudoku repo.
- The planner should use this roadmap to sequence work, judge progress, and avoid premature completion.

## Current Status Snapshot
- Current phase: project bootstrap.
- Current product surface: none yet; target is a polished native Android Sudoku app.
- Immediate challenge: avoid stopping at a technically functional but visually rough build.
- Current validation expectation: local Gradle build, automated tests for core logic, and manual playthrough on emulator plus phone-sized layouts.

## Definition of Done
The work is done only when all of the following are true:

- The app builds locally and launches into a clean, polished, understandable Android experience.
- A user can start a new classic 9x9 Sudoku puzzle at multiple difficulty levels.
- Puzzle generation produces valid, solvable classic Sudoku puzzles suitable for play.
- The gameplay loop is fully usable:
  - select cells
  - enter digits
  - erase digits
  - toggle notes mode
  - add and remove pencil marks
  - undo and redo moves
  - request hints
  - restart puzzle
  - pause and resume
  - finish puzzle and see a polished completion state
- Board feedback is complete and pleasant:
  - selected cell highlighting
  - row/column/box emphasis
  - same-number highlighting
  - clear note rendering
  - conflict or mistake feedback
  - completed-number/state feedback where appropriate
- Save/resume works reliably after app backgrounding, process recreation, and reopen.
- The UI is responsive and comfortable on normal Android phone widths.
- The visual system is cohesive across home/new-game flow, puzzle screen, controls, dialogs, pause state, and completion flow.
- The app does not feel like a default starter template, rough internal tool, or unfinished prototype.
- Basic local persistence for game session, settings, and any included stats works correctly.
- The codebase is structured so classic Sudoku is complete now without blocking future variants later.
- Core logic tests pass.
- Manual QA has been done on emulator and mobile-width layouts, and the obvious issues found during that pass have been fixed.
- There are no major broken flows, major console/logcat errors, or obvious product-quality gaps in the main user path.

## Phase 0: Product And Architecture Lock

### Objective
- Lock the product direction to native Android classic Sudoku first.

### Why It Matters
- The planner must not waste cycles wavering between web, game-engine, or cross-platform strategies once implementation begins.

### Tasks
- Establish native Android as the target.
- Lock classic 9x9 Sudoku as the only required mode for v1.
- Record variant-ready but not variant-heavy architecture expectations.
- Define what “beautifully polished” means in practical terms.

### Acceptance Criteria
- Brief, roadmap, decisions, and goal all agree on platform, scope, and quality bar.
- The planner is not free to treat “playable” as “done.”

### Validation
- Contract files are internally consistent.

### Notes
- Strong completion discipline matters as much as feature scope.

## Phase 1: Android Project Bootstrap

### Objective
- Stand up a healthy Android foundation that is pleasant to build on.

### Why It Matters
- Bad Android scaffolding creates drag across every later slice.

### Tasks
- Create the Android project and module structure.
- Set up Kotlin + Jetpack Compose app foundation.
- Establish app theme, navigation approach, and package structure.
- Establish testable domain layer boundaries.
- Add any baseline tooling needed for formatting, testing, and repeatable local builds.

### Acceptance Criteria
- The app builds and launches locally.
- The repo structure is understandable and not overcomplicated.
- There is a clear separation between UI and Sudoku domain logic.
- A basic shell screen exists without locking in ugly or throwaway UI decisions.

### Validation
- Local Gradle build succeeds.
- App launches on emulator.

### Notes
- Avoid architecture theater. The point is a strong base for the finished product.

## Phase 2: Sudoku Domain Engine

### Objective
- Implement a trustworthy classic Sudoku engine.

### Why It Matters
- A beautiful UI is worthless if puzzles, validation, or difficulty logic are shaky.

### Tasks
- Implement board model and cell state model.
- Implement row/column/box validation for classic Sudoku.
- Implement solver support suitable for correctness checks and hinting.
- Implement puzzle generation pipeline.
- Establish difficulty handling with meaningful differentiation.
- Add automated tests for solver, validator, generator, and major state transforms.

### Acceptance Criteria
- Generated puzzles are valid and solvable.
- Given cells are protected correctly.
- Validation rules are correct.
- Difficulty selection is real, not cosmetic.
- Logic tests cover the risky surfaces.

### Validation
- Automated tests pass.
- Manual sanity checks confirm generated puzzles behave correctly.

### Notes
- Keep the engine variant-ready, but do not let future abstraction block finishing classic mode.

## Phase 3: Game Session, Persistence, And State Flow

### Objective
- Make game state durable and coherent across normal Android lifecycle behavior.

### Why It Matters
- Sudoku is commonly played across short sessions; unreliable resume kills trust quickly.

### Tasks
- Implement session state for current board, givens, notes, timer, history, mistakes/conflicts, and completion state as needed.
- Implement undo/redo behavior.
- Implement save/resume persistence.
- Implement settings persistence.
- Implement local stats if included.
- Ensure app backgrounding and reopening do not lose active game progress.

### Acceptance Criteria
- A user can leave the app and come back without losing progress.
- Undo/redo and restart behave consistently.
- Settings persist reliably.
- The session model is understandable and testable.

### Validation
- Manual lifecycle testing.
- Tests for critical state transitions where practical.

### Notes
- State bugs in Sudoku feel especially bad because players invest time into a puzzle.

## Phase 4: Core Play UI And Interaction Model

### Objective
- Deliver a fully usable, touch-friendly Compose play experience.

### Why It Matters
- The board and number-entry flow are the heart of the app.

### Tasks
- Build the main puzzle screen.
- Build the Sudoku board with clean states and crisp layout.
- Build number entry controls and notes mode controls.
- Implement cell selection, related-cell highlighting, same-number highlighting, and note rendering.
- Implement pause/resume flow.
- Implement hint and restart flows.
- Implement completion flow.
- Make sure touch targets and spacing feel good on phone.

### Acceptance Criteria
- A player can comfortably play a full puzzle on Android.
- Board states are clear and readable.
- Controls feel deliberate and ergonomic.
- Mainline game flow is complete end-to-end.

### Validation
- Manual playthrough of complete puzzle.
- QA pass on narrow phone layout and at least one larger phone layout.

### Notes
- Do not tolerate cramped controls, confusing states, or weak note rendering.

## Phase 5: Visual Polish And Product Feel

### Objective
- Push the app from functional to genuinely polished.

### Why It Matters
- This project is explicitly aiming for a product-quality feel.

### Tasks
- Refine spacing, typography, color use, surfaces, elevation, and visual hierarchy.
- Polish dialogs, transitions, animations, and feedback states.
- Polish empty states, saved-game restore flow, pause state, and completion state.
- Ensure light/dark theming or strong theme consistency where appropriate.
- Reduce visual noise while preserving clarity.
- Remove placeholder UI, rough edges, and inconsistent interaction states.

### Acceptance Criteria
- The app looks intentional and cohesive.
- No major part of the main experience feels neglected.
- The owner would not describe the build as “just a prototype.”
- The app would not feel embarrassing next to common Play Store Sudoku apps.

### Validation
- Manual polish review across the whole main flow.
- Fix obvious quality issues discovered during review.

### Notes
- This phase is mandatory, not optional cleanup.

## Phase 6: Validation And Dev-Build Readiness

### Objective
- Prove the Android build is actually ready as a finished dev build.

### Why It Matters
- The planner must not stop at an unverified state.

### Tasks
- Run automated tests.
- Run Gradle build.
- Perform manual play QA from start to completion.
- Check lifecycle and resume behavior.
- Fix important defects found during validation.
- Confirm the app can be run or installed as a local Android debug build.

### Acceptance Criteria
- Local build succeeds.
- Core tests pass.
- Manual QA confirms the main user journey is solid.
- No major open defects remain in the core play experience.
- Completion is supported by real validation, not optimism.

### Validation
- Gradle build/test commands succeed.
- Manual QA notes are reflected in fixes.

### Notes
- Completion requires evidence.

## Future-Ready Backlog
- Additional Sudoku variants such as Killer, Diagonal, Hyper, or Jigsaw.
- Daily challenge mode.
- Richer long-term stats.
- Tablet-specific layout enhancements.
- Optional sound/haptics/theme customization depth.
- Release packaging, store assets, and publication work.

## Risks
- Stopping too early once the board becomes technically playable.
- Overengineering future variant support and delaying the finished classic mode.
- Weak puzzle generation or fake difficulty tiers.
- Fragile Android lifecycle handling causing lost progress.
- UI that works technically but feels cramped or cheap on phone.
- Inconsistent Compose state handling causing subtle gameplay bugs.

## Validation Checklist
- Local Gradle build succeeds:
- App launches on emulator:
- Core logic tests pass:
- Save/resume survives background and reopen:
- Manual full-puzzle playthrough completed:
- Mobile-width layout reviewed:
- Main logcat output checked for major issues:
- Major defects from QA fixed:

## Next Implementation Slice
- Slice title: Bootstrap the native Android Sudoku app.
- Goal: Establish the Android app foundation and then climb steadily toward a finished classic play experience without losing the polish bar.
- Acceptance criteria: app builds, launches, and has a credible architecture foundation for the finished product.
- Validation command(s): local Gradle build plus any initial test command(s).

## Planner Guidance
- Use collect_context for repo facts or implementation facts that can be gathered mechanically.
- Use ask_human only when blocked by real product taste or direction decisions.
- Use execute for slices that measurably advance the actual finished app.
- Do not emit complete for a merely playable board.
- Keep the classic experience as the priority until it is truly done.

## Executor Guidance
- Keep diffs focused and reviewable.
- Preserve separation between UI, app state, and domain logic.
- Add or update tests for logic changes.
- Report exact files changed and validation run.
- Avoid churn that does not clearly improve the finished Android product.

## Human Review Points
- Any proposal to change platform or stack away from native Android.
- Any major simplification that weakens the polished quality bar.
- Any proposal to add future variants before classic mode is truly complete.
- Final acceptance for finished dev-build quality.
