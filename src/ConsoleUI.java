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
   System.out.println("6. Save classroom request draft");
   System.out.println("0. Exit");
   System.out.print("Choice: ");

   String c = input.nextLine().trim();

   switch (c) {
    case "1":
     data.load();
     System.out.println("Loaded " + data.courses.size()
             + " courses, " + data.rooms.size()
             + " rooms, and " + data.instructors.size()
             + " instructors.");
     data.warnings.forEach(System.out::println);
     break;

    case "2":
     if (data.courses.isEmpty()) {
      System.out.println("Please load input data first (option 1).");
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
       timetable.print(Integer.parseInt(input.nextLine()));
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
      new EmailDraftGenerator().saveDraft(timetable);
     } else {
      System.out.println("Please generate the timetable first.");
     }
     break;

    case "0":
     return;

    default:
     System.out.println("Invalid menu option.");
     break;
   }
  }
 }
}