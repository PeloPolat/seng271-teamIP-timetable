import java.util.*;

/** Greedy rule-based scheduler. Mandatory requests are placed first; remaining
 * sessions are assigned to the lowest-penalty valid room/time candidate. */
public class Scheduler {
    private final ConstraintChecker checker = new ConstraintChecker();

    public Timetable generate(DataLoader data) {
        Timetable timetable = new Timetable();
        List<Session> sessions = new ArrayList<>();
        for (Course course : data.courses) {
            if (course.theoryHours > 0) sessions.add(new Session(course, false, course.theoryHours));
            if (course.labHours > 0) sessions.add(new Session(course, true, course.labHours));
        }

        // Mandatory fixed requests first. For the same course, theory precedes lab.
        sessions.sort(Comparator
                .comparing((Session s) -> !data.fixedRequests.containsKey(requestKey(s)))
                .thenComparing(s -> s.course.code)
                .thenComparing(s -> s.lab)
                .thenComparing(Comparator.comparingInt((Session s) -> s.duration).reversed()));

        for (Session session : sessions) {
            String[] request = data.fixedRequests.get(requestKey(session));
            Assignment selected = null;
            if (request != null) {
                selected = placeFixed(session, request, timetable, data);
                if (selected == null) timetable.warnings.add("Mandatory fixed request could not be satisfied: " + requestKey(session));
            } else {
                selected = placeBestCandidate(session, timetable, data);
            }
            if (selected != null) timetable.assignments.add(selected);
            else {
                timetable.unscheduled.add(session);
                timetable.unscheduledReasons.put(session, explainFailure(session, data));
            }
        }
        timetable.warnings.addAll(data.warnings);
        return timetable;
    }

    private String requestKey(Session s) { return s.course.code + "|" + (s.lab ? "LAB" : "THEORY"); }

    private Assignment placeFixed(Session session, String[] request, Timetable timetable, DataLoader data) {
        try {
            int day = ConstraintChecker.dayIndex(request[2]);
            int hour = Integer.parseInt(request[3].substring(0, 2));
            String requestedRoom = request[4];
            for (Room room : data.rooms) {
                if (room.id.equalsIgnoreCase(requestedRoom)) {
                    TimeSlot slot = new TimeSlot(day, hour, session.duration);
                    if (checker.canPlace(session, room, slot, timetable.assignments, data.instructors))
                        return new Assignment(session, room, slot);
                    return null;
                }
            }
        } catch (RuntimeException ignored) { }
        return null;
    }

    private Assignment placeBestCandidate(Session session, Timetable timetable, DataLoader data) {
        Instructor instructor = data.instructors.get(session.course.instructorId);
        Assignment best = null;
        int bestScore = Integer.MAX_VALUE;
        for (int day = 0; day < 5; day++) {
            for (int hour = 9; hour + session.duration <= 17; hour++) {
                TimeSlot slot = new TimeSlot(day, hour, session.duration);
                for (Room room : data.rooms) {
                    if (!checker.canPlace(session, room, slot, timetable.assignments, data.instructors)) continue;
                    int score = preferencePenalty(slot, instructor) + gapPenalty(slot, session.course.year, timetable);
                    if (score < bestScore) {
                        bestScore = score;
                        best = new Assignment(session, room, slot);
                    }
                }
            }
        }
        return best;
    }

    private int preferencePenalty(TimeSlot slot, Instructor instructor) {
        if (instructor == null || instructor.preferred.isEmpty()) return 0;
        for (String period : instructor.preferred) {
            TimeSlot preferred = parsePeriod(period);
            if (preferred != null && preferred.day == slot.day &&
                    slot.start >= preferred.start &&
                    slot.start + slot.duration <= preferred.start + preferred.duration) return 0;
        }
        return 100;
    }

    // Penalize introducing additional gaps into the year group's daily timetable.
    private int gapPenalty(TimeSlot candidate, int year, Timetable timetable) {
        int minStart = candidate.start;
        int maxEnd = candidate.start + candidate.duration;
        int occupied = candidate.duration;
        for (Assignment a : timetable.assignments) {
            if (a.session.course.year == year && a.slot.day == candidate.day) {
                minStart = Math.min(minStart, a.slot.start);
                maxEnd = Math.max(maxEnd, a.slot.start + a.slot.duration);
                occupied += a.slot.duration;
            }
        }
        return Math.max(0, maxEnd - minStart - occupied) * 2;
    }

    private TimeSlot parsePeriod(String value) {
        try {
            String[] parts = value.trim().split("\\s+");
            if (parts.length != 2) return null;
            int day = ConstraintChecker.dayIndex(parts[0]);
            String[] times = parts[1].split("-");
            if (day < 0 || times.length != 2) return null;
            int start = Integer.parseInt(times[0].substring(0, 2));
            int end = Integer.parseInt(times[1].substring(0, 2));
            if (start < 9 || end > 17 || end <= start) return null;
            return new TimeSlot(day, start, end - start);
        } catch (RuntimeException e) { return null; }
    }

    private String explainFailure(Session s, DataLoader data) {
        boolean matchingRoom = false;
        for (Room r : data.rooms) {
            String required = s.lab ? "LABORATORY" : "CLASSROOM";
            if (r.type.equalsIgnoreCase(required) && r.capacity >= s.course.students) matchingRoom = true;
        }
        if (!matchingRoom) return "No room of the required type and capacity is available.";
        if (!data.instructors.containsKey(s.course.instructorId)) return "Instructor record is missing.";
        return "No valid slot found after checking fixed requests, availability and timetable conflicts.";
    }
}
