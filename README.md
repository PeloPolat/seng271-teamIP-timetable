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

The prepared source snapshot has **24 passed, 0 failed** repeatable checks on OpenJDK 21.0.12.1. These checks cover sample data, fixed and special requests, key hard constraints, reports and the classroom-request draft. This is not exhaustive proof of all possible input combinations. See `docs/testing/MANUAL-TEST-PLAN.md` for interactive scenarios that the team must still perform and record.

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

- The scheduler is a greedy heuristic. It does not backtrack or globally rearrange previous assignments and therefore does not guarantee a feasible or optimal timetable whenever one exists.
- Time is represented in whole-hour slots; minute-level scheduling is not supported.
- All courses in a year group are assumed to share one cohort. Student-level elective/enrolment conflicts are outside scope.
- The classroom-request draft includes a requested-time field for coordinator completion; it does not invent a proposed time.

## Final submission checks still requiring the team

- Both members must review the code and PDFs, complete the interactive manual demonstration, and retain genuine screenshots/video evidence.
- Confirm the GitHub repository is current and both members have genuine commits for their own contributions.
- Create `code-v1` through `code-v6` and `final` tags/releases only where the corresponding real commits/history exist. This ZIP does not contain `.git` history; historical tags cannot be recreated from it.
- Add the instructor-accessible demo video/link to the repository if required by the course announcement.
- Complete any missing team-only checkpoint evidence and WebOnline submissions. Do not claim that these actions were completed by this package.
