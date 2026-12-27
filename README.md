# Department Course Timetable Management System

**Course:** SENG 271  
**Team:** teamIP  
**Repository:** https://github.com/PeloPolat/seng271-teamIP-timetable

A Java console application for generating weekly timetables for four year groups. It loads course, instructor and room data, applies fixed scheduling requests, checks hard constraints, considers instructor preferred periods, reports unscheduled sessions, supports coordinator edits/removals, and exports TXT/CSV reports plus a classroom-request email draft.

## Team

| Team member | GitHub username |
|---|---|
| Team member A | [PeloPolat](https://github.com/PeloPolat) |
| Team member B | [irem2222](https://github.com/irem2222) |

> Confirm and add both members' full names to the final report cover pages before submission. Do not claim work or commits that were not made by the team members.

## Requirements and implemented behavior

- Monday-Friday, 09:00-17:00 scheduling window.
- Separate theory and laboratory sessions based on course hours.
- Hard checks: instructor availability and overlap, room availability and overlap, year-group overlap, room type, room capacity, working days/hours, and fixed-time/fixed-room requests.
- The scheduler attempts alternative rooms and time slots for ordinary sessions. Fixed requests are treated as mandatory; if a fixed request cannot be met, the session remains unscheduled and a warning is recorded.
- Soft preferences: theory sessions are ordered before laboratory sessions for the same duration priority, and instructor preferred periods are attempted before general time slots. Preferences never override hard constraints.
- Manual assignment move/change-room and removal, with hard-constraint validation.
- Unscheduled-session reporting with a reason category; classroom request draft is saved but never sent automatically.
- TXT and CSV timetable export.

## Project structure

```text
src/                         Java application source
 data/                       Input datasets
 output/                     Generated sample outputs
 docs/requirements/           Final SRS
 docs/design/                 Final SDD, UML and flowchart
 docs/testing/                Test results and team agreement
 docs/checkpoints/            Checkpoint materials and checklist
tests/                        Repeatable verification checks
```

## Input file formats

All paths are relative to the repository root. Run the application from the root folder.

### `data/courses.csv`

`courseCode,title,year,instructorId,theoryHours,labHours,studentCount`

### `data/instructors.txt`

Pipe-separated fields: `id | name | unavailablePeriods | preferredPeriods`.
The fourth field is optional. Period lists use semicolons, for example `MON 09:00-12:00;FRI 13:00-15:00`. Use an empty field when no periods are supplied.

### `data/rooms.csv`

`roomId,roomType,capacity,unavailablePeriods`
The fourth field is optional. Room types are `CLASSROOM` or `LABORATORY`. Unavailable periods use the same day/time syntax and semicolon separators.

### `data/constraints.txt`

Pipe-separated mandatory fixed request: `courseCode|THEORY-or-LAB|DAY|HH:00|roomId`.
Example: `SENG201|THEORY|TUE|09:00|B103`.

## Build and run

Requires JDK 11 or newer.

From the repository root:

```bash
javac -d out src/*.java
java -cp out Main
```

In IntelliJ IDEA, open the repository folder, set a JDK 11+ project SDK, mark `src` as Sources Root, and run `Main.java`. Keep the working directory set to the repository root so the `data/` and `output/` relative paths resolve.

## Run verification checks

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

The verification program checks the supplied data, fixed request handling, room/instructor/year/time constraints, report exports and email-draft creation. Interactive manual edit/remove scenarios should also be demonstrated in the final video/live demo.

## Console workflow

1. Select **1** to load input data.
2. Select **2** to generate a timetable.
3. Select **3** to view a year group.
4. Select **4** to view unscheduled sessions and reasons.
5. Select **5** to save `output/timetable.txt` and `output/timetable.csv`.
6. Select **6** to save `output/classroom-request.txt`.
7. Select **7** to move/change the room of an assignment or remove it. Every proposed move is checked against hard constraints.
8. Select **0** to exit.

## Known limitations

- The scheduler is a deterministic greedy heuristic, not a global optimizer. A session may remain unscheduled even if a different global rearrangement could produce a complete timetable.
- The model uses one primary year group per course and hour-aligned time slots. Student-level elective conflicts and minute-level scheduling are outside the current scope.
- Soft preferences are best-effort and do not guarantee an optimal timetable. Instructor preference periods are optional input; no numerical optimization is performed.
- The application generates an email draft only; it does not send email.
- The sample data is small and does not demonstrate every possible room-shortage or conflict scenario. Use instructor-approved test data for the live demonstration.

## Final documents

- `docs/requirements/SRS-final.pdf`
- `docs/design/SDD-final.pdf`
- `docs/design/class-diagram.png`
- `docs/design/scheduling-flowchart.png`
- `docs/testing/Test-Results.pdf`

## Version history and release

The submitted ZIP is a source snapshot and does not include the original `.git` history. Preserve the existing repository history when applying these changes. Both team members should review the final code, make their own genuine commits, and create the final tag/release only after checking the final repository state. Do not recreate historical tags from a snapshot.
