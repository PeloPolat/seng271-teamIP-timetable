import java.io.*;
import java.nio.file.*;

public class ReportGenerator {
    public void save(Timetable t) {
        try {
            Files.createDirectories(Path.of("output"));
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(Path.of("output/timetable.txt")))) {
                w.println("DEPARTMENT COURSE TIMETABLE");
                w.println("Scheduled sessions: " + t.assignments.size());
                w.println("Unscheduled sessions: " + t.unscheduled.size());
                for (Assignment a : t.assignments) w.println(a);
                for (Session s : t.unscheduled) w.println("UNSCHEDULED: " + s + " | " + t.unscheduledReasons.getOrDefault(s, "Reason not recorded"));
                for (String warning : t.warnings) w.println("WARNING: " + warning);
            }
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(Path.of("output/timetable.csv")))) {
                w.println("status,course_code,course_title,year,session_type,day,start,end,room,room_type,students,instructor,reason");
                for (Assignment a : t.assignments) {
                    Session s = a.session;
                    w.println("SCHEDULED," + csv(s.course.code) + "," + csv(s.course.title) + "," + s.course.year + "," + (s.lab ? "LAB" : "THEORY") + "," + day(a.slot.day) + "," + a.slot.start + ":00," + (a.slot.start + a.slot.duration) + ":00," + csv(a.room.id) + "," + csv(a.room.type) + "," + s.course.students + "," + csv(s.course.instructorId) + ",");
                }
                for (Session s : t.unscheduled) w.println("UNSCHEDULED," + csv(s.course.code) + "," + csv(s.course.title) + "," + s.course.year + "," + (s.lab ? "LAB" : "THEORY") + ",,,,,,," + s.course.students + "," + csv(s.course.instructorId) + "," + csv(t.unscheduledReasons.getOrDefault(s, "Reason not recorded")));
            }
            System.out.println("Saved output/timetable.txt and output/timetable.csv");
        } catch (IOException e) { System.out.println("Could not save report: " + e.getMessage()); }
    }
    private String csv(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }
    private String day(int d) { return new String[]{"MON","TUE","WED","THU","FRI"}[d]; }
}
