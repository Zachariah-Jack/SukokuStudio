# Runtime QA API 35 Summary

## Devices
- Phone AVD: SudokuStudio_API35_Phone, Pixel 8 profile, Android 15 / API 35, 1080x2400, 420 dpi.
- Tablet AVD: SudokuStudio_API35_Tablet, Pixel Tablet profile, Android 15 / API 35, 2560x1600, 320 dpi.
- Emulator acceleration observed: Windows Hypervisor Platform operational in phone emulator stdout.

## Connected QA Covered
- Launch and home stats surface.
- Help dialog open/dismiss.
- Start Easy puzzle from difficulty card with unique-puzzle generation wait.
- Board availability and cell selection.
- Notes mode on/off, note entry/removal path.
- Erase, undo, redo.
- Number entry and hint use.
- Restart destructive confirmation and cancel.
- New-game replacement confirmation and keep-current cancel.
- Background/reopen lifecycle pause via ActivityScenario CREATED -> RESUMED.
- Portrait/landscape rotation on the active game.
- Manual pause/resume dialog.
- Settings dialog and show-mistakes/match-highlight preference toggles.
- Return to gameplay board after dialogs.

## Artifacts
- Phone: .orchestrator/artifacts/executor/runtime-qa-api35-phone/
- Tablet: .orchestrator/artifacts/executor/runtime-qa-api35-tablet-final/
- Phone screenshots: home light portrait, home dark portrait, home dark landscape, game light portrait, game dark portrait.
- Connected Android test XML and HTML reports copied for both phone and tablet.
- Device info and logcat snapshots copied for both emulator runs.

## Remaining Manual-Only Checks
- Subjective visual polish review on a physical handheld device.
- TalkBack/readout quality beyond content-description existence.
- A full human solve from start to completion across more than one difficulty.
- Human assessment of touch comfort and perceived animation/feedback feel over longer play.
