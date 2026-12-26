# Code Version Notes — teamIP

This file summarizes the final source snapshot. It does not recreate or claim historical commits or releases.

## Final implementation

- Reads course, instructor, room and mandatory fixed-request files.
- Supports optional instructor preferred periods and room unavailable periods.
- Validates records and reports malformed/duplicate/unknown references as warnings.
- Creates theory and laboratory sessions and processes mandatory fixed requests before ordinary sessions.
- Checks working hours, instructor and room availability, room type/capacity, and instructor/room/year-group conflicts.
- Searches alternative valid time/room candidates for ordinary sessions and applies a preference/gap scoring heuristic.
- Reports unscheduled sessions with reason text.
- Supports manual assignment move/change-room and removal, with hard-constraint revalidation; mandatory fixed-request sessions are protected.
- Exports TXT and CSV timetable reports and saves a classroom-request draft without sending it.
- Includes `tests/ProjectVerification.java` and a manual demonstration plan.

## Verification

The command in README.md was run against this source snapshot. The latest repeatable result was 17 passed, 0 failed. Interactive scenarios are separately listed in `docs/testing/MANUAL-TEST-PLAN.md` and must be demonstrated by the team before claiming them as completed.
