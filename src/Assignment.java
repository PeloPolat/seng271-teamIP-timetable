public class Assignment {
    public final Session session;
    public final Room room;
    public final TimeSlot slot;

    public Assignment(Session session, Room room, TimeSlot slot) {
        this.session = session;
        this.room = room;
        this.slot = slot;
    }

    @Override
    public String toString() {
        return slot + " | " + session + " | " + session.course.title +
                " | " + room.id + " | " + instructorName() +
                " | Year " + session.course.year;
    }

    private String instructorName() {
        return session.course.instructorId;
    }
}
