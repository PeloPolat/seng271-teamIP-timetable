# Department Course Timetable Management System — SENG 271

A Java console application for generating weekly timetables for four Software Engineering year groups. The scheduler applies mandatory hard constraints, considers soft preferences, reports unscheduled sessions and exports timetable/request files.

## Team

| Member | GitHub username |
|---|---|
| Pelin Polat | [@PeloPolat](https://github.com/PeloPolat) |
| İrem Ağaoğlu | [@irem2222](https://github.com/irem2222) |

Repository: https://github.com/PeloPolat/seng271-teamIP-timetable

Both members must review the submitted code and documents and be able to explain the implementation. AI assistance is disclosed in the SRS and SDD; the team must verify the material before submission.

## Features

- Loads courses, instructors, rooms and scheduling requests from CSV/TXT files.
- Validates records, references, duplicate identifiers, numeric values and request formats; invalid records produce warnings.
- Creates separate theory and laboratory sessions for positive weekly hour values.
- Generates a Monday–Friday timetable within 09:00–17:00 using contiguous multi-hour blocks.
- Enforces instructor, room and year-group non-overlap; room type/capacity; instructor/room unavailability; working hours; and mandatory fixed-time requests.
- Supports mandatory room-only requests and an explicit laboratory-before-theory exception.
- Searches alternative candidate times and rooms for ordinary sessions.
- Considers instructor preferred periods and year-group gaps as soft preferences and reports soft-constraint warnings.
- Displays year-group timetables and unscheduled sessions with reason categories.
- Allows the coordinator to move/change-room or remove non-fixed assignments, with hard-constraint revalidation.
- Exports TXT/CSV timetables and a classroom-request email draft. The draft is never sent automatically.

## Project structure

```text
src/                         Java source files
 data/                        Input datasets
 output/                      Generated sample outputs
 tests/                       Repeatable verification program
 docs/requirements/           SRS versions and final SRS
 docs/design/                 SDD, UML class diagram and flowchart
 docs/testing/                Test results, manual test plan and team agreement
docs/checkpoints/             Checkpoint materials and final checklist
README.md
```

## Input formats

Run the application from the repository root because file paths are relative to that directory.

### `data/courses.csv`

```text
courseCode,title,year,instructorId,theoryHours,labHours,studentCount
```

Year must be 1–4; hours must be non-negative whole numbers; studentCount must be positive; instructorId must exist.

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

`roomType` must be `CLASSROOM` or `LABORATORY`. The unavailable-period field is optional and uses the same period format.

### `data/constraints.txt`

Mandatory fixed day/time/room request (five fields):

```text
courseCode|THEORY-or-LAB|DAY|HH:00|roomId
```

Mandatory room-only request (four fields):

```text
ROOM|courseCode|THEORY-or-LAB|roomId
```

Exceptional laboratory-before-theory order (two fields):

```text
LAB_BEFORE_THEORY|courseCode
```

Fixed requests must satisfy all hard constraints. If a fixed request cannot be satisfied, the session remains unscheduled and a warning is displayed.

## Build and run (macOS / Linux / Windows)

Requirements: JDK 11 or newer. JDK 21 is recommended. No external libraries are required.

```bash
javac -d out src/*.java
java -cp out Main
```

In IntelliJ IDEA, open the repository folder, set Project SDK to JDK 21 (or the same supported JDK used by your teammate), mark `src` as Sources Root if necessary, and run `Main.java` with the repository root as the working directory.

## Run automated verification

From the repository root:

```bash
javac -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
```

The verification run on OpenJDK 21.0.13.1 passed 24 of 24 checks. See [console cases](docs/testing/MANUAL-TEST-PLAN.md) and [results](docs/testing/Test-Results.pdf) for the separate gap-warning diagnostic.

## Main menu

1. Load input data
2. Generate timetable
3. View year timetable
4. View unscheduled sessions
5. Save TXT and CSV reports
6. Generate classroom request email
7. Manually move/change-room or remove an assignment
0. Exit

## Email preview
Choose 6 after generating a timetable. Select a shortage by number. Review the proposed time and answer y to save output/classroom-request.txt or n to leave files unchanged.
With the sample data all sessions fit. Use 1 → 2 → 6 → D → 1 → y for a separate example limiting B204 to 50 seats in memory. The demo writes output/classroom-request-demo.txt and keeps the active timetable intact.

## Known limitations

- The scheduler is a greedy heuristic. It does not backtrack or globally rearrange previous assignments and therefore does not guarantee a feasible or optimal timetable whenever one exists.
- Time is represented in whole-hour slots; minute-level scheduling is not supported.
- All courses in a year group are assumed to share one cohort. Student-level elective/enrolment conflicts are outside scope.
- A proposed time is not a room booking. No email is sent.

- A one-hour gap can go unreported during SC-03 warning generation (MT-16). Recheck cohort gaps after editing.

## Documentation

[Requirements](docs/requirements/SRS-final.pdf) · [Design](docs/design/SDD-final.pdf) · [Test results](docs/testing/Test-Results.pdf) · [Release notes](docs/Code-Version-Notes.md)

The default data produces 11 assignments. See [the separate room-shortage example](output/classroom-request-shortage.txt) for the 55-seat lab request. It uses a temporary 50-seat limit for B204. The supplied input files remain unchanged.
