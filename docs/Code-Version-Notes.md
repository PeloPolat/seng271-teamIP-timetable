# Code Version Notes — teamIP

This file summarizes the final package. The ZIP used to prepare it is a source snapshot without the original `.git` directory; it cannot establish or recreate earlier commit history or historical tags.

## Final package changes

- Enforced hard checks for instructor availability/overlap, room availability/overlap, year-group overlap, room type, room capacity and working day/hour boundaries.
- Loaded mandatory fixed day/time/room requests and retained an unfulfilled fixed session as unscheduled with a warning.
- Added optional instructor preferred periods and optional room unavailable periods to the input formats.
- Tried instructor preferred periods before ordinary time slots; preferences do not override hard constraints.
- Prioritized longer sessions and theory before laboratory when duration priorities are equal.
- Added coordinator choice to move/change-room or remove an assignment. Manual changes use the same hard-constraint checker.
- Added unscheduled reason reporting and TXT/CSV timetable export.
- Improved classroom-request email draft generation. The application saves a draft and does not send it.
- Added `tests/ProjectVerification.java` for repeatable verification.

## Verification

Command:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

Latest run: **17 checks passed, 0 failed** on the supplied sample data and isolated constraint test cases. Interactive manual editing/removal should be demonstrated separately in the live demo and video.

## Release note

Both team members must review the final source and documents, make genuine commits reflecting their own work, and publish the final tag/release on the actual reviewed commit. Do not claim historical code-v5/code-v6 tags unless those commits exist in Git history.
