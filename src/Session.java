public class Session {
 public final Course course;public final boolean lab;public final int duration;
 public Session(Course course,boolean lab,int duration){this.course=course;this.lab=lab;this.duration=duration;}
 public String toString(){return course.code+(lab?" LAB":" THEORY");}
}
