public class ConflictManager {
    public void printUnscheduled(Timetable timetable) {
        if (timetable.unscheduled.isEmpty()) {
            System.out.println("No unscheduled sessions.");
            return;
        }
        for (Session session : timetable.unscheduled) {
            String reason = timetable.unscheduledReasons.getOrDefault(session, "Reason not recorded.");
            String category = reason.startsWith("No room") ? "NO ROOM" : "SCHEDULING CONSTRAINT";
            System.out.println("UNSCHEDULED: " + session + " | " + category + " | " + reason);
        }
    }
}
