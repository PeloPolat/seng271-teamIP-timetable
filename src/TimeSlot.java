public class TimeSlot {
 public final int day,start,duration;
 public TimeSlot(int day,int start,int duration){this.day=day;this.start=start;this.duration=duration;}
 public boolean overlaps(TimeSlot other){return day==other.day && start<other.start+other.duration && other.start<start+duration;}
 public String toString(){return new String[]{"Mon","Tue","Wed","Thu","Fri"}[day]+" "+start+":00-"+(start+duration)+":00";}
}
