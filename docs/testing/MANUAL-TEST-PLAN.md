# Manual Test Plan — Checkpoint 3

These are demonstration procedures, not claimed automated passes. The team should execute them on the submitted build and retain genuine screenshots/video evidence.

| ID | Scenario | Steps | Expected result | Evidence status |
|---|---|---|---|---|
| MT-01 | Load sample data | Select menu 1 | 7 courses, 6 rooms and 3 instructors load | Demonstrated in local smoke run |
| MT-02 | Generate timetable | Select menu 2 | Timetable is generated; sample has 11 scheduled sessions | Demonstrated in local smoke run |
| MT-03 | View year group | Select menu 3, enter 2 | Only year 2 assignments are displayed | Team to record during demo |
| MT-04 | View unscheduled sessions | Select menu 4 | Unscheduled sessions and reasons are displayed | Team to record during demo |
| MT-05 | Save reports | Select menu 5 | TXT and CSV files are written under output/ | Demonstrated in local smoke run |
| MT-06 | Save room request draft | Select menu 6 | Draft text file is created and not sent | Demonstrated in local smoke run |
| MT-07 | Valid manual move | Select menu 7 and move a non-fixed assignment to a free valid slot/room | Assignment is updated | Team to record during demo |
| MT-08 | Invalid manual move | Attempt a room/time that violates a hard constraint | Change is rejected and original assignment is retained | Team to record during demo |
| MT-09 | Remove assignment | Remove a non-fixed assignment | Session is moved to unscheduled list | Team to record during demo |
| MT-10 | Protect fixed request | Attempt to move/remove a fixed-request session | Operation is rejected | Team to record during demo |
| MT-11 | Invalid menu input | Enter an unknown menu option | Error message appears and menu is shown again | Team to record during demo |

## Automated verification

Run from the repository root:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

The latest recorded run on the submitted source snapshot produced 17 passed and 0 failed checks. See `Test-Results.pdf` for the automated test summary.
