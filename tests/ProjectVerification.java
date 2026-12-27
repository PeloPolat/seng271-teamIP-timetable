import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Repeatable automated checks for the submitted sample project. */
public class ProjectVerification {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        DataLoader data = new DataLoader();
        data.load();
        check("TC-01 loads seven sample courses", data.courses.size() == 7);
        check("TC-02 loads six sample rooms", data.rooms.size() == 6);
        check("TC-03 loads three sample instructors", data.instructors.size() == 3);
        check("TC-04 loads the SENG201 fixed request", data.fixedRequests.containsKey("SENG201|THEORY"));

        Timetable timetable = new Scheduler().generate(data);
        check("TC-05 scheduler creates at least one assignment", !timetable.assignments.isEmpty());
        check("TC-06 honors the SENG201 Tuesday 09:00 B103 request", timetable.assignments.stream().anyMatch(a ->
                a.session.course.code.equals("SENG201") && !a.session.lab && a.slot.day == 1
                        && a.slot.start == 9 && a.room.id.equals("B103")));

        ConstraintChecker checker = new ConstraintChecker();
        Course theoryCourse = data.courses.stream().filter(c -> c.theoryHours > 0).findFirst().orElseThrow();
        Session theory = new Session(theoryCourse, false, 1);
        Room largeClassroom = new Room("TEST-CLASS", "CLASSROOM", 200);
        TimeSlot mondayNine = new TimeSlot(0, 9, 1);
        check("TC-07 rejects overlapping use of the same room by another session", !checker.canPlace(
                new Session(data.courses.get(1), false, 1), timetable.assignments.get(0).room,
                new TimeSlot(timetable.assignments.get(0).slot.day, timetable.assignments.get(0).slot.start, 1),
                new ArrayList<>(timetable.assignments), data.instructors));

        // Use two different sessions and an empty schedule to isolate each conflict rule.
        Course otherInstructorCourse = data.courses.stream()
                .filter(c -> !c.instructorId.equals(theoryCourse.instructorId) && c.theoryHours > 0)
                .findFirst().orElseThrow();
        Course sameInstructorCourse = data.courses.stream()
                .filter(c -> c.instructorId.equals(theoryCourse.instructorId) && !c.code.equals(theoryCourse.code)
                        && c.theoryHours > 0).findFirst().orElseThrow();
        Session otherInstructorSession = new Session(otherInstructorCourse, false, 1);
        Session sameInstructorSession = new Session(sameInstructorCourse, false, 1);
        Assignment roomOccupant = new Assignment(otherInstructorSession, largeClassroom, mondayNine);
        check("TC-08 rejects instructor overlap between distinct sessions", !checker.canPlace(
                new Session(theoryCourse, false, 1), new Room("ALT-CLASS", "CLASSROOM", 200), mondayNine,
                Collections.singletonList(new Assignment(sameInstructorSession,
                        new Room("OTHER", "CLASSROOM", 200), mondayNine)), data.instructors));
        Course sameYearCourse = data.courses.stream()
                .filter(c -> c.year == theoryCourse.year && !c.code.equals(theoryCourse.code)
                        && !c.instructorId.equals(theoryCourse.instructorId) && c.theoryHours > 0)
                .findFirst().orElse(null);
        if (sameYearCourse != null) {
            check("TC-09 rejects same-year overlap between distinct sessions", !checker.canPlace(
                    new Session(sameYearCourse, false, 1), new Room("YEAR-ALT", "CLASSROOM", 200), mondayNine,
                    Collections.singletonList(roomOccupant), data.instructors));
        } else {
            check("TC-09 same-year test fixture exists", false);
        }

        check("TC-10 rejects insufficient room capacity", !checker.canPlace(theory,
                new Room("SMALL", "CLASSROOM", 1), mondayNine, Collections.emptyList(), data.instructors));
        check("TC-11 rejects the wrong room type", !checker.canPlace(theory,
                new Room("LAB", "LABORATORY", 200), mondayNine, Collections.emptyList(), data.instructors));
        check("TC-12 rejects sessions outside the working window", !checker.canPlace(theory,
                largeClassroom, new TimeSlot(0, 16, 2), Collections.emptyList(), data.instructors));
        check("TC-13 rejects an invalid weekday", !checker.canPlace(theory,
                largeClassroom, new TimeSlot(5, 9, 1), Collections.emptyList(), data.instructors));

        Course i02Course = data.courses.stream().filter(c -> c.instructorId.equals("I02") && c.theoryHours > 0)
                .findFirst().orElseThrow();
        check("TC-14 rejects instructor-unavailable periods", !checker.canPlace(
                new Session(i02Course, false, 1), largeClassroom, mondayNine,
                Collections.emptyList(), data.instructors));
        Room unavailableRoom = new Room("BLOCKED", "CLASSROOM", 200,
                Collections.singletonList("MON 09:00-12:00"));
        check("TC-15 rejects room-unavailable periods", !checker.canPlace(theory,
                unavailableRoom, mondayNine, Collections.emptyList(), data.instructors));
        check("TC-16 accepts a valid candidate when no conflict exists", checker.canPlace(theory,
                largeClassroom, new TimeSlot(0, 14, 1), Collections.emptyList(), data.instructors));

        Files.createDirectories(Path.of("output"));
        new ReportGenerator().save(timetable);
        check("TC-17 writes the TXT timetable report", Files.exists(Path.of("output/timetable.txt")));
        check("TC-18 writes the CSV timetable report", Files.exists(Path.of("output/timetable.csv")));

        Timetable shortage = new Timetable();
        Session noRoom = new Session(theoryCourse, false, 1);
        shortage.unscheduled.add(noRoom);
        shortage.unscheduledReasons.put(noRoom, "No room of the required type and capacity is available.");
        new EmailDraftGenerator().saveDraft(shortage);
        String draft = Files.readString(Path.of("output/classroom-request.txt"));
        check("TC-19 includes course and student count in the room request", draft.contains(theoryCourse.code)
                && draft.contains(String.valueOf(theoryCourse.students)));
        check("TC-20 includes room type and a requested-time field", draft.contains("Required room:")
                && draft.contains("Requested time:"));
        check("TC-21 states that the email is not sent automatically", draft.contains("not been sent"));

        Path constraintsPath = Path.of("data/constraints.txt");
        String originalConstraints = Files.readString(constraintsPath);
        try {
            Files.writeString(constraintsPath, "ROOM|SENG201|THEORY|B103\nLAB_BEFORE_THEORY|SENG201\n");
            DataLoader specialRequestData = new DataLoader();
            specialRequestData.load();
            check("TC-22 loads a mandatory room-only request", "B103".equals(
                    specialRequestData.requiredRooms.get("SENG201|THEORY")));
            check("TC-23 loads an exceptional lab-before-theory request",
                    specialRequestData.labBeforeTheoryExceptions.contains("SENG201"));
            Files.writeString(constraintsPath, "SENG201|THEORY|TUE|09:00|MISSING_ROOM\n");
            DataLoader invalidRequestData = new DataLoader();
            invalidRequestData.load();
            Timetable invalidRequestTimetable = new Scheduler().generate(invalidRequestData);
            check("TC-24 invalid mandatory fixed request does not silently schedule elsewhere",
                    invalidRequestTimetable.unscheduled.stream().anyMatch(s -> s.course.code.equals("SENG201") && !s.lab));
        } finally {
            Files.writeString(constraintsPath, originalConstraints);
        }

        // Restore the ordinary sample-data output after the isolated shortage-draft fixture.
        new EmailDraftGenerator().saveDraft(timetable);
        System.out.println("\nRESULT: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS: " + name); }
        else { failed++; System.out.println("FAIL: " + name); }
    }
}
