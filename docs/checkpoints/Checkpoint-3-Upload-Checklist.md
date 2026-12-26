# Checkpoint 3 — Final Release Upload Checklist

## Files that must be in the GitHub repository

| Repository path | Required item | Prepared in this package |
|---|---|---|
| `src/` | Complete Java source code | Yes |
| `data/` | Required input datasets | Yes |
| `docs/requirements/SRS-final.pdf` | Final SRS | Yes — repository URL included; confirm full names on cover |
| `docs/design/SDD-final.pdf` | Final SDD | Yes — repository URL included; confirm full names on cover |
| `docs/design/class-diagram.png` | UML class diagram | Yes |
| `docs/design/scheduling-flowchart.png` | Scheduling algorithm flowchart | Yes |
| `docs/testing/Test-Results.pdf` | Manual / verification test results | Yes — reflects 17 repeatable checks; interactive scenarios remain for demonstration |
| `output/timetable.txt` | Sample generated timetable | Yes |
| `output/timetable.csv` | Sample generated timetable CSV | Yes |
| `output/classroom-request.txt` | Example classroom request draft | Yes; sample dataset has no room-failure, so inspect with an approved failure fixture |
| `README.md` | Execution instructions and project overview | Yes — add actual repository URL |
| `tests/ProjectVerification.java` | Repeatable verification checks | Yes |

## Before pushing

1. Replace `[INSERT ACTUAL GITHUB REPOSITORY URL]` in both PDF cover pages and README.
2. Confirm both members' full names and GitHub usernames on the cover pages.
3. Confirm the revision-history dates and authors are correct.
4. Both members should review the source code and make their own meaningful commits.
5. Run `javac -d out src/*.java tests/ProjectVerification.java` and `java -cp out ProjectVerification` from the repository root.
6. Demonstrate a successful timetable, a conflict rejection, a valid manual move, an invalid manual move, assignment removal, report export and email-draft generation.
7. Create/publish the appropriate GitHub Releases and tags only for the actual reviewed commits. The ZIP supplied for preparation did not contain `.git` history, so historical `code-v5` and `code-v6` tags cannot be reconstructed from it. Do not tag the final snapshot as if it were the earlier historical versions.

## Where to submit

- Push the complete project folder to the existing team GitHub repository, preserving the paths shown above.
- Create the final GitHub tag `final` on the reviewed final commit and publish the corresponding Release with the completed Code Version Notes.
- The course deliverable map lists the Week 13 final files and `final` tag. If WebOnline has a separate Week 13 upload slot, follow the instructor's announcement for whether PDFs are also uploaded there; the supplied overview only explicitly assigns the team/repository information to WebOnline and places the final package in GitHub.
