import java.util.*;

/** Repeatable smoke and constraint checks for the sample project data. */
public class ProjectVerification {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        DataLoader data = new DataLoader();
        data.load();
        check("sample data loads 7 courses", data.courses.size() == 7);
        check("sample data loads 6 rooms", data.rooms.size() == 6);
        check("sample data loads 3 instructors", data.instructors.size() == 3);
        check("fixed SENG201 theory request is loaded", data.fixedRequests.containsKey("SENG201|THEORY"));

        Timetable timetable = new Scheduler().generate(data);
        check("scheduler creates assignments", !timetable.assignments.isEmpty());
        check("fixed request is respected", timetable.assignments.stream().anyMatch(a ->
                a.session.course.code.equals("SENG201") && !a.session.lab &&
                a.slot.day == 1 && a.slot.start == 9 && a.room.id.equals("B103")));

        ConstraintChecker checker = new ConstraintChecker();
        Assignment first = timetable.assignments.get(0);
        Instructor instructor = data.instructors.get(first.session.course.instructorId);
        check("same room overlap is rejected", !checker.canPlace(
                first.session, first.room,
                new TimeSlot(first.slot.day, first.slot.start, 1),
                timetable.assignments, data.instructors));
        Room alternateRoom = new Room("ALT", first.session.lab ? "LABORATORY" : "CLASSROOM", 200);
        check("same instructor overlap is rejected", !checker.canPlace(
                first.session, alternateRoom,
                new TimeSlot(first.slot.day, first.slot.start, 1),
                timetable.assignments, data.instructors));
        Course sameYearOtherCourse = data.courses.stream()
                .filter(x -> x.year == first.session.course.year && !x.instructorId.equals(first.session.course.instructorId))
                .findFirst().orElse(null);
        if (sameYearOtherCourse != null) {
            check("same year-group overlap is rejected", !checker.canPlace(
                    new Session(sameYearOtherCourse, false, 1),
                    new Room("YEARALT", "CLASSROOM", 200),
                    new TimeSlot(first.slot.day, first.slot.start, 1),
                    timetable.assignments, data.instructors));
        } else {
            check("same year-group overlap test data exists", false);
        }

        Course c = data.courses.get(0);
        Session session = new Session(c, false, 1);
        Room tooSmall = new Room("SMALL", "CLASSROOM", 1);
        check("insufficient room capacity is rejected", !checker.canPlace(
                session, tooSmall, new TimeSlot(0, 9, 1),
                Collections.emptyList(), data.instructors));
        Room wrongType = new Room("LAB", "LABORATORY", 100);
        check("wrong room type is rejected", !checker.canPlace(
                session, wrongType, new TimeSlot(0, 9, 1),
                Collections.emptyList(), data.instructors));
        check("outside working hours is rejected", !checker.canPlace(
                session, new Room("OK", "CLASSROOM", 100), new TimeSlot(0, 16, 2),
                Collections.emptyList(), data.instructors));

        // Instructor I02 is unavailable on Monday 09:00-12:00 in the sample data.
        Course i02Course = data.courses.stream().filter(x -> x.instructorId.equals("I02")).findFirst().orElseThrow();
        check("instructor unavailable period is rejected", !checker.canPlace(
                new Session(i02Course, false, 1), new Room("OK", "CLASSROOM", 100),
                new TimeSlot(0, 9, 1), Collections.emptyList(), data.instructors));
        Room unavailableRoom = new Room("BLOCKED", "CLASSROOM", 100,
                Collections.singletonList("MON 09:00-12:00"));
        check("room unavailable period is rejected", !checker.canPlace(
                session, unavailableRoom, new TimeSlot(0, 9, 1),
                Collections.emptyList(), data.instructors));

        new ReportGenerator().save(timetable);
        check("TXT report is created", java.nio.file.Files.exists(java.nio.file.Path.of("output/timetable.txt")));
        check("CSV report is created", java.nio.file.Files.exists(java.nio.file.Path.of("output/timetable.csv")));
        new EmailDraftGenerator().saveDraft(timetable);
        check("classroom request draft is created", java.nio.file.Files.exists(java.nio.file.Path.of("output/classroom-request.txt")));

        System.out.println("\nRESULT: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS: " + name); }
        else { failed++; System.out.println("FAIL: " + name); }
    }
}
