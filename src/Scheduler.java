import java.util.*;

public class Scheduler {

 private final ConstraintChecker checker = new ConstraintChecker();

 public Timetable generate(DataLoader data) {
  Timetable timetable = new Timetable();
  List<Session> sessions = new ArrayList<>();

  for (Course course : data.courses) {
   if (course.theoryHours > 0)
    sessions.add(new Session(course, false, course.theoryHours));

   if (course.labHours > 0)
    sessions.add(new Session(course, true, course.labHours));
  }

  sessions.sort(
          Comparator.comparingInt((Session s) -> s.duration).reversed()
  );

  for (Session session : sessions) {
   boolean placed = false;

   String type = session.lab ? "LAB" : "THEORY";
   String key = session.course.code + "|" + type;

   String[] request = data.fixedRequests.get(key);

   if (request != null) {
    try {
     int day = ConstraintChecker.dayIndex(request[2]);
     int hour = Integer.parseInt(request[3].substring(0, 2));
     String roomId = request[4];

     for (Room room : data.rooms) {
      if (room.id.equalsIgnoreCase(roomId)) {
       TimeSlot slot =
               new TimeSlot(day, hour, session.duration);

       if (checker.canPlace(
               session, room, slot,
               timetable.assignments, data.instructors)) {

        timetable.assignments.add(
                new Assignment(session, room, slot)
        );
        placed = true;
       }
       break;
      }
     }

     if (!placed) {
      timetable.warnings.add(
              "Fixed request could not be applied: " + key
      );
     }

    } catch (Exception e) {
     timetable.warnings.add(
             "Invalid fixed request: " + key
     );
    }

   } else {
    for (int day = 0; day < 5 && !placed; day++) {
     for (int hour = 9;
          hour + session.duration <= 17 && !placed;
          hour++) {

      TimeSlot slot =
              new TimeSlot(day, hour, session.duration);

      for (Room room : data.rooms) {
       if (checker.canPlace(
               session, room, slot,
               timetable.assignments, data.instructors)) {

        timetable.assignments.add(
                new Assignment(session, room, slot)
        );
        placed = true;
        break;
       }
      }
     }
    }
   }

   if (!placed)
    timetable.unscheduled.add(session);
  }

  timetable.warnings.addAll(data.warnings);
  return timetable;
 }
}
