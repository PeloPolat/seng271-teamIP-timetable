import java.io.*;import java.nio.file.*;
public class ReportGenerator {
 public void save(Timetable t){try{Files.createDirectories(Path.of("output"));try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(Path.of("output/timetable.txt")))){for(Assignment a:t.assignments)w.println(a);for(Session s:t.unscheduled)w.println("UNSCHEDULED: "+s);}System.out.println("Saved output/timetable.txt");}catch(IOException e){System.out.println("Could not save report: "+e.getMessage());}}
}
