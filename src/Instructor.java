import java.util.List;

public class Instructor {
    public final String id;
    public final String name;
    public final List<String> unavailable;
    public final List<String> preferred;

    public Instructor(String id, String name, List<String> unavailable) {
        this(id, name, unavailable, List.of());
    }

    public Instructor(String id, String name, List<String> unavailable, List<String> preferred) {
        this.id = id;
        this.name = name;
        this.unavailable = unavailable;
        this.preferred = preferred;
    }
}
