# Final Phone Emulator QA Checklist

## Device
- AVD: `SudokuStudio_API35_Phone`
- Android: 15 / API 35
- Size/density: 1080x2400, 420 dpi

## Runtime Scenarios Validated
- Launch and home stats surface.
- Difficulty/new game generation path.
- Board rendering and cell selection.
- Number entry, notes mode, note entry/removal, erase, undo, redo, and hint.
- Given/locked-cell accessibility labels are present through cell descriptions.
- Restart confirmation and cancel.
- New-game replacement confirmation and cancel.
- Background/reopen lifecycle pause through ActivityScenario state transition.
- Portrait/landscape rotation recovery.
- Pause/resume dialog.
- Settings dialog and show-mistakes/match-highlight preference toggles.
- Help dialog.
- Deterministic UI completion path from a one-cell-left saved puzzle.
- Completion dialog copy, best-time message, win detection, and persisted local stats.
- Next-game action from completion dialog.

## Visual/Phone-Width Review
- Reviewed valid screenshots captured through `adb shell screencap` plus `adb pull`:
  - `home-light-portrait.png`
  - `game-light-portrait.png`
  - `game-dark-portrait.png`
  - `game-dark-landscape.png`
- Home and gameplay typography, board, highlights, and controls are legible on the API 35 phone viewport.
- Dark mode is readable and visually consistent.
- Landscape remains usable through vertical scrolling.
- The full tool row is below the initial fold on this phone height, but visible/reachable by scroll; no clipping or unreadable text was found in the captured first-screen states.

## Accessibility Sanity
- `final-window.xml` confirms key runtime semantics/content descriptions for board and controls, including `Sudoku board`, `Pause puzzle`, coordinate cell labels such as `Row 1, column 1, given, value 9`, digit actions such as `Enter 9`, and tool labels such as `Notes`, `Erase`, and `Hint`.
- Full TalkBack interaction was not automated in this environment.

## Validation Commands
- `.\gradlew.bat :app:assembleDebugAndroidTest --no-daemon --stacktrace --console=plain`: passed.
- `.\gradlew.bat :app:connectedDebugAndroidTest --no-daemon --stacktrace --console=plain`: passed on phone AVD, 2 tests, 0 failures.
- `.\gradlew.bat :app:testDebugUnitTest --no-daemon --stacktrace --console=plain`: passed.
- `.\gradlew.bat :app:lintDebug --no-daemon --stacktrace --console=plain`: passed.
- `.\gradlew.bat :app:build --no-daemon --stacktrace --console=plain`: passed.

## Remaining Human-Subjective Checks
- Human judgment of touch comfort during a full natural solve on a visible device.
- Subjective polish review over a longer play session.
- Full TalkBack usability pass.
