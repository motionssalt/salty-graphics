# FINDINGS (append-only lab notebook)

Never delete or rewrite entries; a wrong finding gets a new entry saying so.

## 2026-12-01 session start (fix_round_4 resume)
- State read: fix_round_4 exists; V0 in_progress; last verified checkpoint 308 tests green (Actions run 43748110040, commit 8904c44, 2026-11-15).
- V0 remaining: wire production vector toolbar (SaltyVectorPage) through registered library bindings; audit remaining definition/property bindings; complete every-component/state/theme goldens; finish migration checklist in docs/SCAFFOLD.md.
- Paused waiting for V0: V5, V29, V34, V38, V39, V43. V0b workflow fix present but two-consecutive-release verification not done.
- Pending: V8, V24, V30-V33, V35, V36 (+sub), V40-V42, E1-E7, V37.
- Sandbox: cannot run Gradle/emulator; use GitHub Actions (tests.yml, release.yml). Network allows github.com and api.github.com.
- Security: the GitHub PAT was pasted in plain text in the prompt/chat; Victor should rotate it. Never commit it.

## 2026-12-01 V0 vector toolbar
- SaltyVectorPage "Shape" tab hand-chunked SaltyTonalButton rows (chunked(2)). Replaced with shared SaltySegmentedChips over SaltyVectorToolMode (labels map back to enum). Behaviour unchanged (onTool callback). Verification pending via tests.yml run.

## 2026-12-01 CI result
- Actions run 46591411515 (tests.yml, commit a442726): success. Vector toolbar migration verified. Polling tip: single bash calls cap at 300 s, so poll in loops of <=4 min; use the PAT in the Authorization header to avoid the unauthenticated API rate limit.

## 2026-12-01 V0 goldens
- Intent: golden matrix covered only 14 components. Added structureMatrixHasReviewedLightAndDarkGoldens (tiles, chips, tabs, toggle rows, swatches, progress bar, empty state). Added SALTY_UPDATE_GOLDENS=1 env mode in the test helper plus a tests.yml workflow_dispatch input `update_goldens` that regenerates and commits PNGs (needs contents: write). Normal pushes will fail on the missing new goldens until the dispatch has been run once. Spinner skipped (animated, not deterministic).

## 2026-12-01 CI log access (session 2)
- Dispatch runs 46594449276 and 46594458316 (commit 3b5ea5f) failed at step "Regenerate goldens", exit code 1. Job logs are NOT downloadable from the sandbox: the API 303-redirects to productionresultssa13.blob.core.windows.net, which is not in the egress allow-list. Check-run annotations (GET /check-runs/<job_id>/annotations) ARE reachable but only show "exit code 1".
- Intent: add a workflow step that prints failing testcases from the JUnit XML as ::error:: annotations (they show up in the annotations API), then re-dispatch update_goldens to read the real failure.

## 2026-12-01 golden regeneration failure root cause (suspected)
- Run 46596225869 annotation: structureMatrixHasReviewedLightAndDarkGoldens -> AppNotIdleException "Compose did not get idle after 9461012 attempts in 60 SECONDS". No infiniteRepeatable/LaunchedEffect loops in the structure components; the only new component vs the passing controls matrix that animates is SaltyTabRow (Material3 ScrollableTabRow: indicator offset + scroll-to-selected animation).
- Intent: remove SaltyTabRow from the structure golden matrix and re-dispatch update_goldens. If it still fails, bisect next suspects: determinate LinearProgressIndicator, SaltyEmptyState, SaltyColorSwatch checkerboard. SaltyTabRow then needs its own non-golden behaviour test (still TODO).

## 2026-12-01 tab row was NOT the cause
- Run 46596717164 (tab row removed) still hit AppNotIdleException in the structure matrix. Intent: split the structure matrix into 4 section tests (tiles/chips, rows/swatches, progress, empty state) so the failing one is named in the annotation; goldens are now components_structure_{tiles,rows,progress,empty}_{dark,light}.png. The old single components_structure_* golden names (if any exist) are obsolete.
