import java.util.*;
public class ConstraintChecker {
 public boolean canPlace(Session session,Room room,TimeSlot slot,List<Assignment> assigned,Map<String,Instructor> instructors){
  if(slot.day<0||slot.day>4||slot.start<9||slot.start+slot.duration>17)return false;
  if(!room.type.equals(session.lab?"LABORATORY":"CLASSROOM")||room.capacity<session.course.students)return false;
  Instructor inst=instructors.get(session.course.instructorId);
  if(inst!=null)for(String unavailable:inst.unavailable){String[] p=unavailable.trim().split(" ");if(p.length!=2)continue;int day=dayIndex(p[0]);String[] hrs=p[1].split("-");try{int st=Integer.parseInt(hrs[0].split(":")[0]);int en=Integer.parseInt(hrs[1].split(":")[0]);if(day>=0&&slot.overlaps(new TimeSlot(day,st,en-st)))return false;}catch(Exception ignored){}}
  for(Assignment a:assigned)if(slot.overlaps(a.slot)&&(a.room.id.equals(room.id)||a.session.course.instructorId.equals(session.course.instructorId)||a.session.course.year==session.course.year))return false;
  return true;
 }
 public static int dayIndex(String s){String[] days={"MON","TUE","WED","THU","FRI"};for(int i=0;i<days.length;i++)if(s.toUpperCase().startsWith(days[i]))return i;return -1;}
}
