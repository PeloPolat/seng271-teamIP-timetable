# Checkpoint 3 — final package upload instructions

## Before replacing your local project
1. Make a backup copy of your current `seng271-teamIP-timetable` folder.
2. Download and extract the final ZIP supplied with this package.
3. Open the extracted `seng271-teamIP-timetable-main` folder in IntelliJ IDEA.
4. Confirm the project SDK is Java 11 or newer and the working directory is the project root.
5. Run the verification commands from the README. Expected result: 17 passed, 0 failed.
6. Run `Main.java` and check the menu and sample data once more.

## Update the existing GitHub repository
Preferred method: use Git from the project root, so the existing repository history is preserved.

```bash
git status
git add README.md FINAL-UPLOAD-INSTRUCTIONS.md .gitignore src data tests docs output
git commit -m "Complete Checkpoint 3 final implementation and documentation"
git push origin main
```

If your default branch is not `main`, replace `main` with the branch shown on GitHub. If Git reports that the remote contains newer commits, do not force-push; pull/reconcile first.

## Final GitHub checks
- Confirm `src/`, `data/`, `tests/`, `docs/` and `output/` appear in the repository.
- Open each PDF on GitHub to confirm it displays.
- Confirm README repository URL is correct.
- Both members should review the package and make genuine commits reflecting their own review/contribution. Never share passwords or tokens.
- Create the `final` tag/Release only after the final commit has been reviewed. Do not invent older version tags.
- Add the demo video (or a direct view link with instructor access) to the repository, as required by the course handout.

## Live demo/video checklist
1. Load data and generate timetable.
2. Show the fixed SENG201 theory request in Tuesday 09:00, room B103.
3. Show a year-group timetable and unscheduled list.
4. Attempt a conflicting manual move and show rejection.
5. Make a valid move, then remove an assignment and show it as unscheduled.
6. Save TXT and CSV reports.
7. Use an instructor-approved room-shortage test dataset to generate a classroom request draft. The supplied sample dataset does not itself create a room shortage.
8. Explain greedy scheduling and its limitation: it does not backtrack or guarantee a globally optimal timetable.
