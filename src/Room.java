import java.util.List;

public class Room {
    public final String id;
    public final String type;
    public final int capacity;
    public final List<String> unavailable;

    public Room(String id, String type, int capacity) {
        this(id, type, capacity, List.of());
    }

    public Room(String id, String type, int capacity, List<String> unavailable) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailable = unavailable;
    }
}
