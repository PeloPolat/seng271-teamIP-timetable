[README.md](https://github.com/user-attachments/files/34685607/README.md)
# Department Course Timetable Management System

**Course:** SENG 271\
**Team:** teamIP

A Java console application intended to help a Department Course
Timetable Coordinator prepare weekly course timetables. The system reads
course, instructor, room and special scheduling request data, checks
scheduling constraints, attempts to assign sessions, and reports the
resulting timetable, unscheduled sessions and warnings.

> **Project status:** This README describes the project goal and the
> initial setup. Features will be implemented incrementally during the
> semester. Do not assume that every planned feature is already
> implemented.

## Team Members

  Role       Name / identifier   GitHub username
  ---------- ------------------- --------------------------------------------
  Member A   PeloPolat           [@PeloPolat](https://github.com/PeloPolat)
  Member B   irem2222            [@irem2222](https://github.com/irem2222)

## Planned Features

-   Read course, instructor, room and special-request input files.
-   Validate input records and display understandable warnings for
    invalid data.
-   Create separate theory and laboratory sessions when applicable.
-   Generate a weekly timetable for year groups 1--4.
-   Check hard constraints such as instructor, room and year-group
    conflicts, room capacity, room type and availability.
-   Consider soft constraints such as theory-before-laboratory order and
    instructor time preferences.
-   Display scheduled sessions, unscheduled sessions and warnings.
-   Support valid timetable changes by the coordinator as the project
    develops.

## Technology

-   Java
-   JDK 21 or JDK 25
-   IntelliJ IDEA (recommended)
-   Git and GitHub

## Project Structure

The following structure is planned for the repository. Some folders may
be added as the project progresses.

``` text
.
├── src/
├── data/
├── output/
├── docs/
│   ├── team-agreement.md
│   ├── requirements/
│   ├── design/
│   ├── testing/
│   └── checkpoints/
├── .gitignore
└── README.md
```

## Input Data

The planned input files are:

  -----------------------------------------------------------------------
  File                                Purpose
  ----------------------------------- -----------------------------------
  `data/courses.csv`                  Course details, year group,
                                      instructor, theory/lab hours and
                                      student count

  `data/instructors.txt`              Instructor details, unavailable
                                      periods and preferred periods

  `data/rooms.csv`                    Room identifiers, room types and
                                      capacities

  `data/constraints.txt`              Course-specific scheduling requests
  -----------------------------------------------------------------------

The exact file syntax and validation rules must remain consistent with
the current SRS version and sample data.

## Requirements

The requirements are documented in:

-   `docs/requirements/SRS-v1.pdf` --- initial requirements baseline.
-   Later SRS versions will be added to the same folder as the
    requirements are revised.

## Design

The design documents and diagrams are stored in `docs/design/`.

-   UML class diagram
-   Scheduling algorithm flowchart
-   Software Design Document (SDD)

## Setup and Run

1.  Install JDK 21 or JDK 25.
2.  Clone this repository.
3.  Open the project folder in IntelliJ IDEA.
4.  Set the project SDK to the installed JDK.
5.  Mark `src` as **Sources Root**.
6.  Run `Main.java` after it has been added to the project.

### Run from the terminal

When `src/Main.java` exists and the initial Java skeleton is ready, run
these commands from the repository root:

``` bash
javac -d out src/*.java
java -cp out Main
```

These commands assume that the Java source files are in the top-level
`src/` directory and that the project does not yet use package
declarations. Update the commands if the project structure changes.

## Team Workflow

-   Pull the latest changes before starting work.
-   Work on agreed tasks and avoid editing the same file simultaneously
    when possible.
-   Commit small, understandable changes with clear messages.
-   Pull again before pushing if the remote repository has changed.
-   Run the program after pulling changes.
-   Both members review and understand each other's work before a
    version tag or release.

## Repository

**GitHub repository URL:** Add the repository URL after Member A creates
it.\
**WebOnline submission:** Submit the team information and repository
link as required by the course.

## Notes

This is an academic project for SENG 271. The team will update this
README as the implementation, input formats and project structure
evolve.
