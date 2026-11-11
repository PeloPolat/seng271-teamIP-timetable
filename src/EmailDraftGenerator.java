import java.io.*;import java.nio.file.*;
public class EmailDraftGenerator {
 public void saveDraft(Timetable t){try{Files.createDirectories(Path.of("output"));try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(Path.of("output/classroom-request.txt")))){w.println("Subject: Classroom / Laboratory Request");w.println("Dear Coordinator,\nThe following sessions could not be scheduled:");for(Session s:t.unscheduled)w.println("- "+s+"; students: "+s.course.students+"; room type: "+(s.lab?"LABORATORY":"CLASSROOM"));w.println("Please advise on additional available rooms.\nBest regards,\nDepartment Timetable Team");}System.out.println("Draft saved to output/classroom-request.txt (not sent).");}catch(IOException e){System.out.println(e.getMessage());}}
}
