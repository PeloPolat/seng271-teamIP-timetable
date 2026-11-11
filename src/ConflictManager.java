import java.util.*;
public class ConflictManager {
 public void printUnscheduled(Timetable t){if(t.unscheduled.isEmpty())System.out.println("No unscheduled sessions.");else for(Session s:t.unscheduled)System.out.println("UNSCHEDULED: "+s+" (no valid time/room found)");}
}
