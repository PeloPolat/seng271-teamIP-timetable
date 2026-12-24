# Code Version Notes — teamIP

These notes are prepared for the GitHub Releases required by the SENG 271 deliverable map. The supplied ZIP contained a working-tree snapshot but no `.git` history, so it does not contain the original commits needed to recreate historical `code-v5` and `code-v6` tags. Do not create fake historical tags from this final snapshot.

## Code v5 — scheduler and constraints
- Added mandatory fixed-time request processing before ordinary sessions.
- Added required-room requests for individual theory/lab sessions.
- Added room unavailable periods and instructor preferred periods to the input model.
- Extended hard-constraint checks for room availability and retained instructor, room, year-group, working-hour, capacity and room-type checks.
- Added preference-aware candidate ordering and warnings for soft-constraint violations / year-group gaps.

## Code v6 — coordinator operations and outputs
- Added manual assignment modification with hard-constraint revalidation.
- Added assignment removal and unscheduled-session tracking.
- Added TXT and CSV timetable export.
- Improved classroom-request email draft generation; the application saves a draft and does not send email.
- Added a repeatable Java verification program under `tests/`.

## Final — submission package
- Updated README execution and input-format instructions.
- Added final SRS, SDD, class diagram, scheduling flowchart and test results.
- Verification run on the supplied dataset: 9 automated checks passed; special-request and interactive edit scenarios were also exercised manually during preparation.

Before publishing each Release, both team members must review these notes, verify the corresponding code snapshot, and add their own commits. Update the notes if the team makes further changes.
