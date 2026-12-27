# Console test plan and results

SENG 271 / teamIP · 27 December 2026 · Email revision

Start each case on a disposable copy. Use menu 1 then 2 before edits and exports. Each space in the input sequence denotes Enter. Recheck session indices before editing a changed dataset. The logs in evidence/ were produced by scripted console replays. Test-Results.pdf identifies separately observed manual actions.

| ID | Input | Expected | Observed | Verdict | Log |
|---|---|---|---|---|---|
| MT-01 | 1 | Read sample files | 7 courses, 6 rooms and 3 instructors loaded. | PASS | [output](evidence/baseline.txt) |
| MT-02 | 1 → 2 | Place all blocks and honor SENG201 | 11 scheduled, 0 unassigned. B103 on Tue 09:00–12:00. | PASS | [output](evidence/baseline.txt) |
| MT-03 | 3 → 1, 2, 3 or 4 | Filter by year | Each view contained its own cohort. Year 2 had four entries. | PASS | [output](evidence/baseline.txt) |
| MT-04 | 4 | Show the empty state | No unscheduled sessions. MT-06 also checks the non-empty case. | PASS | [output](evidence/baseline.txt) |
| MT-05 | 5 | Write TXT and CSV | Both timetable files were written under output/. | PASS | [output](evidence/baseline.txt) |
| MT-06 | 6 → 1 → y (B204 at 50) | Identify a room shortage | 10 scheduled. SENG201 LAB needs 55 seats for 2 h. Preview and saved file show Tue 15:00–17:00. No email sent. | PASS | [output](evidence/shortage.txt) |
| MT-07 | 7 7 1 3 10 B202 | Accept a free slot | Year 2 showed SENG202 LAB on Wed 10:00–12:00 in B202. | PASS | [output](evidence/moves.txt) |
| MT-08 | 7 7 1 1 10 B202 | Reject theory overlap | Rejected. Year 2 retained Mon 12:00–14:00 in B202. | PASS | [output](evidence/moves.txt) |
| MT-09 | 7 7 2 then 4 | Return removed block | SENG202 LAB listed as removed manually by coordinator. | PASS | [output](evidence/remove.txt) |
| MT-10 | 7 1 | Protect fixed request | Edit stopped before the action prompt. | PASS | [output](evidence/remove.txt) |
| MT-11 | 99 then 3 abc | Reject invalid choices | Two errors displayed. Year 2 still opened afterward. | PASS | [output](evidence/invalid.txt) |
| MT-12 | Room-only | Enforce B103 | SENG201 theory in B103, Tue 09:00. | PASS | [output](evidence/room.txt) |
| MT-13 | Lab exception | Permit lab first | Lab Tue 09:00, theory Tue 11:00. No SC-01 warning. | PASS | [output](evidence/exception.txt) |
| MT-14 | Unknown room | No fallback | Theory unassigned. Mandatory room missing or unsuitable. | PASS | [output](evidence/missing.txt) |
| MT-15 | Bad CSV record | Warn and continue | Expected 7 fields on line 9. All 11 valid sessions scheduled. | PASS | [output](evidence/malformed.txt) |
| MT-16 | Fixed gap | Report 1 h gap | No SC-03 warning. The gap was present at noon. | FAIL | [output](evidence/gap.txt) |

## Temporary input changes

- MT-06 changes the capacity of B204 from 80 to 50 in data/rooms.csv. Enter 4, 6, 1, y. Inspect the saved draft. Repeat with n to decline saving.
- MT-12 replaces constraints.txt with `ROOM|SENG201|THEORY|B103`.
- MT-13 replaces it with `LAB_BEFORE_THEORY|SENG201`.
- MT-14 replaces it with `SENG201|THEORY|TUE|09:00|MISSING_ROOM`.
- MT-15 appends a blank line and `BAD,record` to courses.csv.
- MT-16 replaces constraints.txt with these two lines. Enter 1, 2, 3, 2, 0.

```text
SENG202|THEORY|MON|09:00|B101
SENG202|LAB|MON|13:00|B202
```

All other cases use the original input files. The fixture changes are independent. Use instructor-approved inputs for the live demonstration.
