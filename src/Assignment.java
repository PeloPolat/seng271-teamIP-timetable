public class Assignment {
 public final Session session;public final Room room;public final TimeSlot slot;
 public Assignment(Session session,Room room,TimeSlot slot){this.session=session;this.room=room;this.slot=slot;}
 public String toString(){return slot+" | "+session+" | "+room.id+" | Year "+session.course.year;}
}
