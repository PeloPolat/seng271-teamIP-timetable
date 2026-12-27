import java.util.Scanner;

public class ConsoleUI {
 private final Scanner input = new Scanner(System.in);
 private final DataLoader data = new DataLoader();
 private Timetable timetable;

 public void run() {
  while (true) {
   System.out.println("\n=== DEPARTMENT COURSE TIMETABLE MANAGEMENT ===");
   System.out.println("1. Load input data");
   System.out.println("2. Generate timetable");
   System.out.println("3. View year timetable");
   System.out.println("4. View unscheduled sessions");
   System.out.println("5. Save report");
   System.out.println("6. Generate classroom request email");
   System.out.println("7. Manually edit timetable");
   System.out.println("0. Exit");
   System.out.print("Choice: ");

   if (!input.hasNextLine()) return;
   String choice = input.nextLine().trim();

   switch (choice) {
    case "1":
     data.load();
     timetable = null;
     System.out.println("Loaded " + data.courses.size()
             + " courses, " + data.rooms.size()
             + " rooms, and " + data.instructors.size()
             + " instructors.");
     data.warnings.forEach(System.out::println);
     break;

    case "2":
     if (data.courses.isEmpty()) {
      System.out.println("Please load input data first.");
     } else {
      timetable = new Scheduler().generate(data);
      System.out.println("Scheduled: " + timetable.assignments.size()
              + "; Unscheduled: " + timetable.unscheduled.size());
      timetable.warnings.forEach(System.out::println);
     }
     break;

    case "3":
     if (timetable == null) {
      System.out.println("Please generate the timetable first.");
     } else {
      System.out.print("Enter year group (1-4): ");
      try {
       int year = Integer.parseInt(input.nextLine());
       if (year < 1 || year > 4) {
        System.out.println("Invalid year group.");
       } else {
        timetable.print(year);
       }
      } catch (NumberFormatException e) {
       System.out.println("Invalid year group.");
      }
     }
     break;

    case "4":
     if (timetable != null) {
      new ConflictManager().printUnscheduled(timetable);
     } else {
      System.out.println("Please generate the timetable first.");
     }
     break;

    case "5":
     if (timetable != null) {
      new ReportGenerator().save(timetable);
     } else {
      System.out.println("Please generate the timetable first.");
     }
     break;

    case "6":
     if (timetable != null) {
      new EmailDraftGenerator().preview(timetable, data, input);
     } else {
      System.out.println("Please generate the timetable first.");
     }
     break;

    case "7":
     editTimetable();
     break;

    case "0":
     return;

    default:
     System.out.println("Invalid menu option.");
   }
  }
 }

 private void editTimetable() {
  if (timetable == null || timetable.assignments.isEmpty()) {
   System.out.println("Generate a timetable first.");
   return;
  }

  for (int i = 0; i < timetable.assignments.size(); i++) {
   System.out.println((i + 1) + ". " + timetable.assignments.get(i));
  }

  try {
   System.out.print("Select assignment number (0 to cancel): ");
   int index = Integer.parseInt(input.nextLine()) - 1;
   if (index == -1) return;

   if (index < 0 || index >= timetable.assignments.size()) {
    System.out.println("Invalid assignment number.");
    return;
   }

   Assignment old = timetable.assignments.get(index);
   String fixedKey = old.session.course.code + "|" + (old.session.lab ? "LAB" : "THEORY");
   if (data.fixedRequests.containsKey(fixedKey)) {
    System.out.println("This session has a mandatory fixed request and cannot be moved or removed.");
    return;
   }
   System.out.print("Choose action (1=move/change room, 2=remove): ");
   String action = input.nextLine().trim();
   if (action.equals("2")) {
    timetable.assignments.remove(index);
    timetable.unscheduled.add(old.session);
    timetable.unscheduledReasons.put(old.session, "Removed manually by coordinator.");
    System.out.println("Assignment removed and session returned to unscheduled list.");
    return;
   }
   if (!action.equals("1")) { System.out.println("Invalid action."); return; }

   System.out.print("New day (1=MON, 2=TUE, 3=WED, 4=THU, 5=FRI): ");
   int day = Integer.parseInt(input.nextLine()) - 1;

   System.out.print("New start hour (9-16): ");
   int hour = Integer.parseInt(input.nextLine());

   System.out.print("New room ID: ");
   String roomId = input.nextLine().trim();

   Room newRoom = null;
   for (Room room : data.rooms) {
    if (room.id.equalsIgnoreCase(roomId)) {
     newRoom = room;
     break;
    }
   }

   if (newRoom == null) {
    System.out.println("Room not found.");
    return;
   }
   String requiredRoom = data.requiredRooms.get(fixedKey);
   if (requiredRoom != null && !newRoom.id.equalsIgnoreCase(requiredRoom)) {
    System.out.println("Change rejected: this session must use room " + requiredRoom + ".");
    return;
   }
   String requiredType = old.session.lab ? "LABORATORY" : "CLASSROOM";
   if (!newRoom.type.equalsIgnoreCase(requiredType)) {
    System.out.println("Change rejected: this session requires a " + requiredType + ".");
    return;
   }
   if (newRoom.capacity < old.session.course.students) {
    System.out.println("Change rejected: room capacity is below the expected student count.");
    return;
   }

   if (day < 0 || day > 4 || hour < 9 || hour + old.session.duration > 17) {
    System.out.println("Invalid day or time. Assignment was not changed.");
    return;
   }
   TimeSlot newSlot = new TimeSlot(day, hour, old.session.duration);
   timetable.assignments.remove(index);

   ConstraintChecker checker = new ConstraintChecker();

   if (checker.canPlace(
           old.session,
           newRoom,
           newSlot,
           timetable.assignments,
           data.instructors)) {

    timetable.assignments.add(
            new Assignment(old.session, newRoom, newSlot));
    timetable.unscheduled.remove(old.session);
    timetable.unscheduledReasons.remove(old.session);
    System.out.println("Assignment updated successfully.");
   } else {
    timetable.assignments.add(index, old);
    System.out.println("Change rejected: scheduling conflict or invalid room/time.");
   }

  } catch (NumberFormatException e) {
   System.out.println("Please enter valid numbers.");
  }
 }
}