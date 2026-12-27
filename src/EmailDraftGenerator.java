import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmailDraftGenerator {
    private final ConstraintChecker checker = new ConstraintChecker();

    public void preview(Timetable timetable, DataLoader data, Scanner input) {
        System.out.println("=== CLASSROOM REQUEST ===");
        List<Session> sessions = shortages(timetable, data);
        boolean demo = false;
        if (sessions.isEmpty()) {
            System.out.println("No classroom request is needed for the current timetable.");
            System.out.print("D = try a separate lab shortage demo, 0 = return: ");
            if (!input.hasNextLine() || !input.nextLine().trim().equalsIgnoreCase("d")) return;
            demo = true;
            data = shortageExample(data);
            timetable = new Scheduler().generate(data);
            sessions = shortages(timetable, data);
            System.out.println("DEMO ONLY: B204 limited to 50 seats. The original timetable is unchanged.");
            if (sessions.isEmpty()) {
                System.out.println("This dataset produces no room shortage in the demo.");
                return;
            }
        }

        System.out.println("Sessions without a suitable room:");
        for (int i = 0; i < sessions.size(); i++) {
            Session s = sessions.get(i);
            System.out.printf("%d. %s (Year %d, %d students, %d h)%n",
                    i + 1, s, s.course.year, s.course.students, s.duration);
        }
        System.out.print("Select a session (0 to cancel): ");
        if (!input.hasNextLine()) return;
        int number;
        try {
            number = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
            return;
        }
        if (number == 0) return;
        if (number < 1 || number > sessions.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        Session s = sessions.get(number - 1);
        TimeSlot slot = suggest(s, timetable, data);
        if (slot == null) {
            System.out.println("No common free time. Review instructor and year-group constraints first.");
            return;
        }
        System.out.println("Suggested time (year group and instructor both free): " + slot);
        String message = draft(s, slot);
        System.out.println("---------- EMAIL DRAFT ----------");
        System.out.print(message);
        while (true) {
            System.out.print("Save this email to a file? (y/n): ");
            if (!input.hasNextLine()) return;
            String answer = input.nextLine().trim();
            if (answer.equalsIgnoreCase("n")) {
                System.out.println("Draft discarded. No file changed.");
                return;
            }
            if (answer.equalsIgnoreCase("y")) break;
            System.out.println("Please enter y or n.");
        }
        Path file = Path.of("output", demo ? "classroom-request-demo.txt" : "classroom-request.txt");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, message);
            System.out.println("Draft saved to " + file + " (not sent).");
        } catch (IOException e) {
            System.out.println("Could not save email draft: " + e.getMessage());
        }
    }

    private List<Session> shortages(Timetable t, DataLoader data) {
        List<Session> result = new ArrayList<>();
        for (Session s : t.unscheduled) {
            String reason = t.unscheduledReasons.getOrDefault(s, "");
            if (reason.startsWith("No room")) {
                result.add(s);
            } else if (reason.startsWith("No valid slot") && suggest(s, t, data) != null) {
                // A valid time exists for both people, but no permitted room was assigned.
                result.add(s);
            }
        }
        return result;
    }

    TimeSlot suggest(Session s, Timetable t, DataLoader data) {
        String key = s.course.code + (s.lab ? "|LAB" : "|THEORY");
        if (data.invalidMandatoryRequests.containsKey(key)) return null;
        String[] fixed = data.fixedRequests.get(key);
        // A hypothetical extra room lets the existing checker enforce all people/time rules.
        Room extra = new Room("", s.lab ? "LABORATORY" : "CLASSROOM", s.course.students);
        for (int day = 0; day < 5; day++) {
            for (int hour = 9; hour + s.duration <= 17; hour++) {
                if (fixed != null && (day != ConstraintChecker.dayIndex(fixed[2])
                        || hour != Integer.parseInt(fixed[3].split(":")[0]))) continue;
                TimeSlot slot = new TimeSlot(day, hour, s.duration);
                if (checker.canPlace(s, extra, slot, t.assignments, data.instructors)) return slot;
            }
        }
        return null;
    }

    String draft(Session s, TimeSlot slot) {
        return "To: Student Affairs Office\nSubject: Classroom Request - " + s.course.code
                + "\n\nDear Student Affairs Office,\n\n"
                + "We could not assign a suitable room for the following session.\n\n"
                + "Course: " + s.course.code + " - " + s.course.title + "\n"
                + "Session: " + (s.lab ? "Laboratory" : "Theory") + "\n"
                + "Students: " + s.course.students + "\n"
                + "Required room: " + (s.lab ? "Laboratory" : "Classroom") + "\n"
                + "Requested time: " + slot + "\nDuration: " + s.duration + " h\n\n"
                + "Could you help us find a room that meets these requirements?\n\n"
                + "Best regards,\nDepartment Timetable Coordinator\n"
                + "\nDraft for coordinator review. This email has not been sent.\n";
    }

    private DataLoader shortageExample(DataLoader source) {
        DataLoader copy = new DataLoader();
        copy.courses.addAll(source.courses);
        copy.instructors.putAll(source.instructors);
        copy.fixedRequests.putAll(source.fixedRequests);
        copy.requiredRooms.putAll(source.requiredRooms);
        copy.invalidMandatoryRequests.putAll(source.invalidMandatoryRequests);
        copy.labBeforeTheoryExceptions.addAll(source.labBeforeTheoryExceptions);
        for (Room r : source.rooms) {
            copy.rooms.add(r.id.equalsIgnoreCase("B204")
                    ? new Room(r.id, r.type, Math.min(50, r.capacity), r.unavailable) : r);
        }
        return copy;
    }
}
