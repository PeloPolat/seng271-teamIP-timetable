
import java.io.*;
import java.nio.file.*;

public class EmailDraftGenerator {
    public void saveDraft(Timetable t) {
        try {
            Files.createDirectories(Path.of("output"));

            try (PrintWriter w = new PrintWriter(
                    Files.newBufferedWriter(Path.of("output/classroom-request.txt")))) {

                w.println("To: Student Affairs Office");
                w.println("Subject: Request for Additional Classroom / Laboratory Capacity");
                w.println();
                w.println("Dear Student Affairs Team,");
                w.println("This draft has not been sent and requires coordinator review.");
                w.println();
                w.println("The following sessions could not be assigned a suitable room:");

                boolean found = false;

                for (Session s : t.unscheduled) {
                    String reason = t.unscheduledReasons.getOrDefault(
                            s, "Reason not recorded");

                    if (reason.startsWith("No room")) {
                        found = true;

                        w.println("- Course: " + s.course.code + " - " + s.course.title);
                        w.println(" Session: " + (s.lab ? "Laboratory" : "Theory"));
                        w.println(" Students: " + s.course.students);
                        w.println(" Required room: " + (s.lab ? "Laboratory" : "Classroom"));
                        w.println(" Requested time: Not assigned; coordinator should propose a suitable day and time.");
                        w.println(" Duration: " + s.duration + " consecutive hour(s)");
                        w.println(" Reason: " + reason);
                    }
                }

                if (!found) {
                    w.println("No unscheduled session was identified as a room-capacity/type shortage in the current run.");
                }

                w.println();
                w.println("Please advise whether an additional suitable room can be made available.");
                w.println();
                w.println("Best regards,");
                w.println("Department Timetable Coordinator");
            }

            System.out.println("Draft saved to output/classroom-request.txt (not sent).");

        } catch (IOException e) {
            System.out.println("Could not save email draft: " + e.getMessage());
        }
    }
}