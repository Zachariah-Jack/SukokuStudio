# AGENTS.md

This repo is being built through a planner-led orchestrator workflow.

## Read Before Non-Trivial Changes

Before making a multi-file or workflow-shaping change, read:
1. .orchestrator/brief.md
2. .orchestrator/roadmap.md
3. .orchestrator/decisions.md
4. .orchestrator/human-notes.md

## Working Rules

- Keep diffs tight, real, and reviewable.
- Prefer bounded implementation slices with explicit acceptance criteria.
- Preserve human-authored product context in .orchestrator/.
- Run the narrowest relevant tests after changes.
- Put orchestration-owned artifacts under .orchestrator/artifacts/.
- Do not write orchestration summaries or repo-analysis files into repo root unless the task explicitly requires it.
- Respect existing repo conventions before introducing new ones.
