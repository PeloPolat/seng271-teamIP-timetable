import java.util.*;
public class Scheduler {
 private final ConstraintChecker checker=new ConstraintChecker();
 public Timetable generate(DataLoader data){Timetable t=new Timetable();List<Session> sessions=new ArrayList<>();for(Course c:data.courses){if(c.theoryHours>0)sessions.add(new Session(c,false,c.theoryHours));if(c.labHours>0)sessions.add(new Session(c,true,c.labHours));}sessions.sort(Comparator.comparingInt((Session s)->s.duration).reversed());
 for(Session s:sessions){boolean placed=false;for(int day=0;day<5&&!placed;day++)for(int hour=9;hour+s.duration<=17&&!placed;hour++)for(Room r:data.rooms){TimeSlot slot=new TimeSlot(day,hour,s.duration);if(checker.canPlace(s,r,slot,t.assignments,data.instructors)){t.assignments.add(new Assignment(s,r,slot));placed=true;break;}}if(!placed)t.unscheduled.add(s);}t.warnings.addAll(data.warnings);return t;}
}
