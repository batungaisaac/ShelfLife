# AI Use Log (Milestone 3)

Running log for the design document's "AI Use & External Code Declaration" section.
Tool for every entry: Claude Code, model Claude Opus 5.5 (claude-opus-5-5).

## 2026-12-06 15:36 · cdf9ad3 · Pass warning window to item rows
- **Prompt:** "Make the orange expiry labels follow the warning window from Settings" (first of two commits).
- **Files / functions:** `ui/FoodItemRow.kt` (`FoodItemRow`), `ui/SwipeableFoodItemRow.kt` (`SwipeableFoodItemRow`).
- **What it does:** Both rows take a new `warningDays` parameter, defaulting to the old 3-day constant, and the orange colour now checks `days <= warningDays`. Nothing passes a value yet, so the app looks the same until the screens hand in the Settings value in the next commit.
- **Student changes:** none yet.
