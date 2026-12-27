import java.util.*;

public class ConstraintChecker {

 public boolean canPlace(
         Session session,
         Room room,
         TimeSlot slot,
         List<Assignment> assigned,
         Map<String, Instructor> instructors) {

  if (session == null || room == null || slot == null ||
          assigned == null || instructors == null) {
   return false;
  }

// Working days: Monday-Friday
  if (slot.day < 0 || slot.day > 4) {
   return false;
  }

// Working hours: 09:00-17:00
  if (slot.start < 9 ||
          slot.duration <= 0 ||
          slot.start + slot.duration > 17) {
   return false;
  }

// Check instructor existence
  Instructor instructor =
          instructors.get(session.course.instructorId);

  if (instructor == null) {
   return false;
  }

// Check room type
  String requiredType =
          session.lab ? "LABORATORY" : "CLASSROOM";

  if (!room.type.equalsIgnoreCase(requiredType)) {
   return false;
  }

// Check room capacity
  if (room.capacity < session.course.students) {
   return false;
  }

// Check room unavailable periods (format: MON 09:00-12:00;TUE 13:00-15:00)
  for (String unavailable : room.unavailable) {
   String[] parts = unavailable.trim().split("\\s+");
   if (parts.length != 2) return false;
   int unavailableDay = dayIndex(parts[0]);
   if (unavailableDay < 0) return false;
   if (unavailableDay != slot.day) continue;
   String[] times = parts[1].split("-");
   if (times.length != 2) return false;
   try {
    int startHour = parseHour(times[0]);
    int endHour = parseHour(times[1]);
    if (startHour >= endHour) return false;
    if (slot.overlaps(new TimeSlot(unavailableDay, startHour, endHour - startHour))) return false;
   } catch (RuntimeException e) { return false; }
  }

// Check instructor unavailable periods
  for (String unavailable : instructor.unavailable) {

   String[] parts = unavailable.trim().split("\\s+");

   if (parts.length != 2) {
    return false;
   }

   int unavailableDay =
           dayIndex(parts[0]);

   if (unavailableDay < 0) return false;
   if (unavailableDay != slot.day) {
    continue;
   }

   String[] times = parts[1].split("-");

   if (times.length != 2) {
    return false;
   }

   try {
    int startHour = parseHour(times[0]);
    int endHour = parseHour(times[1]);

    if (startHour >= endHour) {
     return false;
    }

    TimeSlot unavailableSlot =
            new TimeSlot(
                    unavailableDay,
                    startHour,
                    endHour - startHour
            );

    if (slot.overlaps(unavailableSlot)) {
     return false;
    }

   } catch (Exception e) {
    return false;
   }
  }

// Check existing assignments
  for (Assignment a : assigned) {

   if (!slot.overlaps(a.slot)) {
    continue;
   }

// Same room cannot be used twice
   if (a.room.id.equals(room.id)) {
    return false;
   }

// Same instructor cannot teach two sessions
   if (a.session.course.instructorId.equals(
           session.course.instructorId)) {
    return false;
   }

// Same year group cannot have overlapping sessions
   if (a.session.course.year ==
           session.course.year) {
    return false;
   }
  }

  return true;
 }

 private int parseHour(String time) {

  String[] parts = time.split(":");

  if (parts.length != 2) {
   throw new IllegalArgumentException(
           "Invalid time format: " + time
   );
  }

  int hour = Integer.parseInt(parts[0]);
  int minute = Integer.parseInt(parts[1]);

  if (minute != 0 || hour < 0 || hour > 23) {
   throw new IllegalArgumentException(
           "Unsupported time: " + time
   );
  }

  return hour;
 }

 public static int dayIndex(String day) {

  String[] days = {
          "MON", "TUE", "WED", "THU", "FRI"
  };

  for (int i = 0; i < days.length; i++) {

   if (day.toUpperCase().startsWith(days[i])) {
    return i;
   }
  }

  return -1;
 }
}

