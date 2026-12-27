# Checkpoint 3 · Department Course Timetable Management System

SENG 271 · teamIP · 27 December 2026  
Pelin Polat (@PeloPolat) and İrem Ağaoğlu (@irem2222)  
[Verified Java source](https://github.com/PeloPolat/seng271-teamIP-timetable/tree/final/src)

## Changes

- Menu 6 previews a selected room request with a suggested time. Only y saves it. With the default data, enter 1, 2, 6, D, 1, y to try an isolated B204 capacity example.

- Restored validation of mandatory requests and the scheduler after the merge. An invalid fixed room now leaves the session unassigned (BUG-01).
- Documented the candidate score, fixed-session behavior and room-only filters. The design includes the service and domain diagrams and scheduling flowchart.
- Added console evidence, a shortage example and a reproducible test plan.

## Run from the project root with JDK 21

```sh
javac -encoding UTF-8 -d out src/*.java tests/ProjectVerification.java
java -cp out ProjectVerification
java -cp out Main
```

The runner writes sample outputs and temporarily changes the request file. Run it on a copy. On the normal dataset choose 1, 2, 3, 2 for Year 2. Select 7, 7, 1, 1, 10, B202 to demonstrate rejection and 7, 7, 1, 3, 10, B202 for a valid move.

## Results and limitations

All 24 automated checks passed on OpenJDK 21.0.13.1. All 11 sample sessions were scheduled. Console replays MT-01 through MT-15 matched expectations. MT-16 exposed a missing SC-03 warning for a one-hour gap (BUG-02). The greedy search cannot guarantee an optimal schedule. Theory before lab is a preference. No messages are sent.

See `docs/requirements/SRS-final.pdf`, `docs/design/SDD-final.pdf` and `docs/testing/Test-Results.pdf`. AI assistance covered the email revision, debugging, test execution, diagrams and documentation. The reports distinguish human observations from scripted verification.
