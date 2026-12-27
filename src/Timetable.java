import java.util.*;

public class Timetable {
    public final List<Assignment> assignments = new ArrayList<>();
    public final List<Session> unscheduled = new ArrayList<>();
    public final List<String> warnings = new ArrayList<>();
    public final Map<Session, String> unscheduledReasons = new LinkedHashMap<>();

    public void print(int year) {
        System.out.println("\nYEAR " + year + " TIMETABLE");
        boolean found = false;
        for (Assignment a : assignments) {
            if (a.session.course.year == year) {
                System.out.println(a);
                found = true;
            }
        }
        if (!found) System.out.println("No sessions assigned.");
    }
}
