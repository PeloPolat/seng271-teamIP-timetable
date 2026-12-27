import java.util.*;

public class Scheduler {
    private final ConstraintChecker checker = new ConstraintChecker();

    public Timetable generate(DataLoader data) {
        Timetable timetable = new Timetable();
        List<Session> sessions = new ArrayList<>();
        for (Course course : data.courses) {
            if (course.theoryHours > 0) sessions.add(new Session(course, false, course.theoryHours));
            if (course.labHours > 0) sessions.add(new Session(course, true, course.labHours));
        }
        // Longer sessions first; theory before lab for the same course supports SC-01.
        sessions.sort(Comparator.comparingInt((Session s) -> s.duration).reversed()
                .thenComparing(s -> s.lab));

        for (Session session : sessions) {
            String type = session.lab ? "LAB" : "THEORY";
            String key = session.course.code + "|" + type;
            String[] request = data.fixedRequests.get(key);
            boolean placed = false;

            if (request != null) {
                try {
                    int day = ConstraintChecker.dayIndex(request[2]);
                    int hour = Integer.parseInt(request[3].substring(0, 2));
                    String roomId = request[4];
                    for (Room room : data.rooms) {
                        if (room.id.equalsIgnoreCase(roomId)) {
                            TimeSlot slot = new TimeSlot(day, hour, session.duration);
                            if (checker.canPlace(session, room, slot, timetable.assignments, data.instructors)) {
                                timetable.assignments.add(new Assignment(session, room, slot));
                                placed = true;
                            }
                            break;
                        }
                    }
                    if (!placed) timetable.warnings.add("Fixed request could not be applied: " + key + " (hard requirement retained)");
                } catch (RuntimeException e) {
                    timetable.warnings.add("Invalid fixed request: " + key);
                }
            } else {
                Instructor instructor = data.instructors.get(session.course.instructorId);
                List<TimeSlot> candidates = new ArrayList<>();
                // Preferred periods are tried first, but never override hard constraints.
                if (instructor != null) {
                    for (String pref : instructor.preferred) {
                        TimeSlot preferred = parsePeriod(pref, session.duration);
                        if (preferred != null) candidates.add(preferred);
                    }
                }
                for (int day = 0; day < 5; day++)
                    for (int hour = 9; hour + session.duration <= 17; hour++)
                        candidates.add(new TimeSlot(day, hour, session.duration));

                for (TimeSlot slot : candidates) {
                    if (placed) break;
                    for (Room room : data.rooms) {
                        if (checker.canPlace(session, room, slot, timetable.assignments, data.instructors)) {
                            timetable.assignments.add(new Assignment(session, room, slot));
                            placed = true;
                            break;
                        }
                    }
                }
            }
            if (!placed) {
                timetable.unscheduled.add(session);
                timetable.unscheduledReasons.put(session, explainFailure(session, data));
            }
        }
        timetable.warnings.addAll(data.warnings);
        return timetable;
    }

    private TimeSlot parsePeriod(String value, int duration) {
        try {
            String[] parts = value.trim().split("\\s+");
            if (parts.length != 2) return null;
            int day = ConstraintChecker.dayIndex(parts[0]);
            String[] times = parts[1].split("-");
            if (day < 0 || times.length != 2) return null;
            int start = Integer.parseInt(times[0].substring(0, 2));
            int end = Integer.parseInt(times[1].substring(0, 2));
            if (end - start < duration) return null;
            return new TimeSlot(day, start, duration);
        } catch (RuntimeException e) { return null; }
    }

    private String explainFailure(Session s, DataLoader data) {
        boolean matchingRoom = false;
        for (Room r : data.rooms) {
            String required = s.lab ? "LABORATORY" : "CLASSROOM";
            if (r.type.equalsIgnoreCase(required) && r.capacity >= s.course.students) matchingRoom = true;
        }
        if (!matchingRoom) return "No room of the required type and capacity is available.";
        Instructor i = data.instructors.get(s.course.instructorId);
        if (i == null) return "Instructor record is missing.";
        return "No valid slot found after checking instructor availability and timetable conflicts.";
    }
}
