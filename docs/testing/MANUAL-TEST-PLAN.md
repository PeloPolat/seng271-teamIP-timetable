# Manual Test Plan — Final Review

These scenarios require a human operator and must be executed by the team on the exact commit submitted to GitHub. They are intentionally marked **Pending team execution**; no screenshots or video evidence are fabricated here.

| ID | Scenario | Steps | Expected result | Evidence status |
|---|---|---|---|---|
| MT-01 | Load sample data | Select menu 1 | 7 courses, 6 rooms and 3 instructors load | Pending team execution |
| MT-02 | Generate timetable | Select menu 2 | A timetable is generated; fixed SENG201 theory request is Tue 09:00 in B103 | Pending team execution |
| MT-03 | View year group | Select menu 3; enter 1–4 | Only assignments for the selected year are displayed | Pending team execution |
| MT-04 | View unscheduled sessions | Select menu 4 | Unscheduled sessions show NO ROOM or SCHEDULING CONSTRAINT and a reason | Pending team execution |
| MT-05 | Save reports | Select menu 5 | TXT and CSV reports are written under output/ | Pending team execution |
| MT-06 | Save room request | Use an instructor-approved shortage fixture; select menu 6 | Draft identifies affected course, student count, room type and requested-time field; no email is sent | Pending team execution |
| MT-07 | Valid manual move | Select menu 7 and move a non-fixed assignment to a free valid slot/room | Assignment is updated | Pending team execution |
| MT-08 | Invalid manual move | Attempt a move violating a hard constraint | Change is rejected and original assignment is retained | Pending team execution |
| MT-09 | Remove assignment | Remove a non-fixed assignment | Session returns to the unscheduled list | Pending team execution |
| MT-10 | Protect fixed request | Attempt to move/remove the fixed SENG201 theory session | Operation is rejected | Pending team execution |
| MT-11 | Invalid menu input | Enter an unknown menu option or non-numeric year | Error message appears; application continues | Pending team execution |
| MT-12 | Room-only request | Temporarily use `ROOM|SENG201|THEORY|B103` in constraints.txt | Session is scheduled only in B103 if all hard constraints permit | Pending team execution |
| MT-13 | Lab-before-theory exception | Temporarily use `LAB_BEFORE_THEORY|SENG201` | The lab may be processed before theory; no SC-01 warning is emitted for that declared exception | Pending team execution |
| MT-14 | Invalid mandatory fixed request | Temporarily request a nonexistent room for a known course/session | The session remains unscheduled; the invalid mandatory request is not silently ignored | Pending team execution |

## Automated verification

Run from the repository root:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

Prepared snapshot result: **24 passed, 0 failed** on OpenJDK 21.0.12.1. The automated checks are listed in `Test-Results.pdf`. They do not replace the interactive scenarios above.
