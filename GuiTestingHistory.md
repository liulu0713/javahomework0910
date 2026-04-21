# Testing History


When it comes to testing gui's you often have to document how you tested, and what you did. Use this document to document including screen shots of your testing.
# GUI Testing History

This document records manual testing sessions performed on the BGArena Planner GUI. Each entry
describes the scenario tested, the steps taken, the expected outcome, and the actual result.

---

## Test Session 1 – Initial Load

**Date:** 2026-04-01  
**Tester:** Lu Liu
**Build:** v1.0

| # | Step | Expected | Actual | Pass/Fail |
|---|------|----------|--------|-----------|
| 1 | Launch `BGArenaGui.main()` | Window opens at 1000×700, status bar reads "Loaded collection — N games available." | Window opened; status bar showed correct game count | ✅ Pass |
| 2 | Observe results table | All games displayed, sorted by Name ascending | All games listed A→Z | ✅ Pass |
| 3 | Observe My List panel | Empty | Panel was empty | ✅ Pass |

---

## Test Session 2 – Apply Filter (Numeric)

**Date:** 2024-04-01  
**Tester:** Lu Liu 
**Build:** v1.0

| # | Step | Expected | Actual | Pass/Fail |
|---|------|----------|--------|-----------|
| 1 | Set column = "Min Players", operator = ">", value = "3", click Apply | Only games with minPlayers > 3 shown | Correct subset displayed | ✅ Pass |
| 2 | Set column = "Rating", operator = ">=", value = "8", click Apply (progressive) | Previous result further filtered to rating ≥ 8 | Correct progressive result | ✅ Pass |
| 3 | Click Reset | All games shown again | Full collection restored | ✅ Pass |

---

## Test Session 3 – Apply Filter (String / Contains)

**Date:** 2024-04-02 
**Tester:** Lu Liu 
**Build:** v1.0

| # | Step | Expected | Actual | Pass/Fail |
|---|------|----------|--------|-----------|
| 1 | Set column = "Name", operator = "~=", value = "catan", click Apply | Games whose name contains "catan" (case-insensitive) | Catan and expansions listed | ✅ Pass |
| 2 | Set column = "Name", operator = "==", value = "pandemic", click Apply | Only exact match "pandemic" (case-insensitive) | One game returned | ✅ Pass |

---

## Test Session 4 – Add to My List

**Date:** 2024-04-02  
**Tester:** Lu Liu  
**Build:** v1.0

| # | Step | Expected | Actual | Pass/Fail |
|---|------|----------|--------|-----------|
| 1 | Type "1" in Add field, click Add | First filtered game added to My List | Game appeared in My List | ✅ Pass |
| 2 | Type "2-4" in Add field, click Add | Games 2, 3, 4 added | Three games added | ✅ Pass |
| 3 | Type "all" in Add field, click Add | All filtered games added | All added; status bar updated | ✅ Pass |
| 4 | Type invalid index "9999" in Add field, click Add | Error dialog shown | Error dialog appeared | ✅ Pass |

---

## Test Session 5 – Remove from My List

**Date:** 2024-04-02  
**Tester:** Lu Liu 
**Build:** v1.0

| # | Step | Expected | Actual | Pass/Fail |
|---|------|----------|--------|-----------|
| 1 | Type "1" in Remove field, click Remove | First game removed from My List | Game removed | ✅ Pass |
| 2 | Type "all" in Remove field, click Remove | My List cleared | List emptied | ✅ Pass |
| 3 | Type non-existent name in Remove field | Error dialog shown | Error dialog appeared | ✅ Pass |

---

