# Code Version Notes — teamIP

## Final source snapshot — prepared for team review (27 December 2026)

- Reads course, instructor, room and special-request files.
- Validates malformed records, duplicate identifiers, references, numeric values and supported request formats.
- Supports mandatory fixed day/time/room requests, mandatory room-only requests and an explicit laboratory-before-theory exception.
- Creates theory/laboratory sessions and processes mandatory fixed requests before ordinary sessions.
- Checks working hours, instructor and room availability, room type/capacity, and instructor/room/year-group conflicts.
- Searches alternative valid time/room candidates for ordinary sessions.
- Considers instructor preferred periods and year-group gaps as soft preferences; reports soft-constraint deviations.
- Reports unscheduled sessions with a reason category and explanation.
- Supports manual assignment move/change-room and removal, with hard-constraint revalidation; mandatory fixed-time sessions are protected.
- Exports TXT and CSV timetable reports and saves a classroom-request draft without sending it.
- Includes automated verification and an interactive manual demonstration plan.

## Verification

Command:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

Prepared source snapshot: **24 passed, 0 failed** on OpenJDK 21.0.12.1. Interactive scenarios remain pending until performed and evidenced by the team.

## Version-history limitation

The supplied ZIP did not contain `.git` history. This note does not recreate or claim historical `code-v1` through `code-v6` tags or releases. The team must inspect the existing remote repository and create only tags/releases that correspond to genuine commits.
