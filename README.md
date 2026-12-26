# Department Course Timetable Management System

**Course:** SENG 271  
**Team:** teamIP  
**Repository:** https://github.com/PeloPolat/seng271-teamIP-timetable

A Java console application that prepares weekly timetables for four year groups. It loads course, instructor, room and fixed-request data; creates theory/laboratory sessions; applies hard scheduling constraints; considers instructor preferred periods and year-group gaps; reports unscheduled sessions; supports coordinator edits; and exports TXT/CSV reports plus a classroom-request email draft.

## Team

| Team member | GitHub username |
|---|---|
| PeloPolat | [@PeloPolat](https://github.com/PeloPolat) |
| irem2222 | [@irem2222](https://github.com/irem2222) |

Confirm that both team members can explain the submitted implementation and documents. Do not claim contributions or commits that were not made.

## Implemented functionality

- Loads `courses.csv`, `instructors.txt`, `rooms.csv` and `constraints.txt`.
- Validates required fields, duplicate identifiers, references, numeric values, fixed-request session types, requested rooms and working-hour bounds. Invalid records produce warnings rather than stopping the entire application.
- Creates separate theory and laboratory sessions for positive hour values.
- Generates a Monday-Friday timetable within 09:00-17:00.
- Enforces instructor, room and year-group non-overlap; instructor and room unavailability; room type; room capacity; working hours; and mandatory fixed day/time/room requests.
- Processes fixed requests before ordinary sessions. If a mandatory request cannot be met, the session remains unscheduled and a warning is produced.
- Tries valid alternative time/room candidates for sessions without fixed requests.
- Uses a greedy scoring rule to try instructor preferred periods and reduce gaps in a year group's daily schedule. These are preferences, never hard constraints.
- Keeps each multi-hour session in consecutive one-hour slots.
- Displays year-group schedules and unscheduled sessions with reason text.
- Allows a coordinator to move/change-room or remove an assignment. Manual changes are checked against hard constraints; mandatory fixed-request sessions cannot be moved or removed.
- Saves `output/timetable.txt`, `output/timetable.csv` and `output/classroom-request.txt`. The email draft is not sent automatically.

## Project structure

```text
src/                         Java application source
 data/                       Input datasets
 output/                     Generated sample outputs
 docs/requirements/           SRS and requirements history
 docs/design/                 SDD, UML class diagram and flowchart
 docs/testing/                Test results and manual test plan
docs/checkpoints/             Checkpoint materials and checklist
tests/                        Repeatable Java verification program
README.md
```

## Input file formats

Run the program from the repository root because file paths are relative to that directory.

### `data/courses.csv`

```text
courseCode,title,year,instructorId,theoryHours,labHours,studentCount
```

### `data/instructors.txt`

One instructor per line, pipe-delimited:

```text
id | name | unavailablePeriods | preferredPeriods
```

The fourth field is optional. Period lists use semicolon separators, for example `MON 09:00-12:00;WED 13:00-15:00`.

### `data/rooms.csv`

```text
roomId,roomType,capacity,unavailablePeriods
```

The fourth field is optional. `roomType` must be `CLASSROOM` or `LABORATORY`. Room unavailable periods use the same `DAY HH:00-HH:00` format and semicolon separators.

### `data/constraints.txt`

One mandatory fixed request per line:

```text
courseCode|THEORY-or-LAB|DAY|HH:00|roomId
```

Example:

```text
SENG201|THEORY|TUE|09:00|B103
```

The requested course/session and room must exist, the room type and capacity must be suitable, and the requested session must fit within the working window. If a fixed request conflicts with another mandatory condition, the session is left unscheduled with a warning.

## Requirements and design documents

- Final requirements: `docs/requirements/SRS-final.pdf`
- Final software design: `docs/design/SDD-final.pdf`
- UML class diagram: `docs/design/class-diagram.png`
- Scheduling flowchart: `docs/design/scheduling-flowchart.png`
- Automated test report: `docs/testing/Test-Results.pdf`
- Interactive manual test plan: `docs/testing/MANUAL-TEST-PLAN.md`

Older drafts are retained as development history and are not the final versions.

## Setup and run

Requirements: JDK 11 or newer. No external libraries are required.

### IntelliJ IDEA

1. Open the repository folder.
2. Set the Project SDK to an installed JDK (11 or newer; JDK 21 recommended).
3. Mark `src` as Sources Root if IntelliJ does not do so automatically.
4. Run `src/Main.java`.

### Terminal

From the repository root:

```bash
javac -d out src/*.java
java -cp out Main
```

## Run automated verification

From the repository root:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

The submitted sample-data verification currently reports **17 passed, 0 failed**. This verifies the scenarios implemented in `ProjectVerification`; it is not exhaustive proof of every possible input. Interactive scenarios in `docs/testing/MANUAL-TEST-PLAN.md` should be demonstrated and recorded by the team.

## Main menu

1. Load input data
2. Generate timetable
3. View year timetable
4. View unscheduled sessions
5. Save TXT and CSV reports
6. Save classroom-request draft
7. Manually move/change-room or remove an assignment
0. Exit

## Known limitations

- The scheduler is a greedy heuristic, not a global optimizer. A different ordering or a more advanced search could find a schedule when this implementation leaves a session unscheduled.
- Time is represented in whole-hour slots; minute-level scheduling is not supported.
- Student-level elective/enrolment conflicts and automatic email sending are outside the scope of this console application.
- The sample dataset is intentionally small. Additional test fixtures are needed to demonstrate every shortage and malformed-input scenario.

## Repository

https://github.com/PeloPolat/seng271-teamIP-timetable
