
import java.nio.file.*;
import java.util.*;
import java.io.*;

public class DataLoader {

    public final List<Course> courses = new ArrayList<>();
    public final List<Room> rooms = new ArrayList<>();
    public final Map<String, Instructor> instructors = new LinkedHashMap<>();
    public final List<String> warnings = new ArrayList<>();
    public final Map<String, String[]> fixedRequests = new LinkedHashMap<>();
    public final Map<String, String> requiredRooms = new LinkedHashMap<>();
    public final Set<String> labBeforeTheoryExceptions = new HashSet<>();
    public final Map<String, String> invalidMandatoryRequests = new LinkedHashMap<>();

    public void load() {
        courses.clear();
        rooms.clear();
        instructors.clear();
        warnings.clear();
        fixedRequests.clear();
        requiredRooms.clear();
        labBeforeTheoryExceptions.clear();
        invalidMandatoryRequests.clear();

// Load instructors
        for (String[] r : recordsFlexible("data/instructors.txt", "\\|", 3, 4)) {
            try {
                if (r[0].isBlank() || r[1].isBlank())
                    throw new IllegalArgumentException();

                if (instructors.containsKey(r[0])) {
                    warnings.add("Duplicate instructor ID: " + r[0]);
                    continue;
                }

                List<String> unavailable = r[2].isBlank()
                        ? List.of() : Arrays.asList(r[2].split(";"));
                List<String> preferred = r.length < 4 || r[3].isBlank()
                        ? List.of() : Arrays.asList(r[3].split(";"));

                instructors.put(r[0],
                        new Instructor(r[0], r[1], unavailable, preferred));

            } catch (Exception e) {
                warnings.add("Invalid instructor record: " + Arrays.toString(r));
            }
        }

// Load rooms
        Set<String> roomIds = new HashSet<>();

        for (String[] r : recordsFlexible("data/rooms.csv", ",", 3, 4)) {
            try {
                String id = r[0];
                String type = r[1].toUpperCase();
                int capacity = Integer.parseInt(r[2]);

                if (id.isBlank()
                        || (!type.equals("CLASSROOM") && !type.equals("LABORATORY"))
                        || capacity <= 0)
                    throw new IllegalArgumentException();

                if (!roomIds.add(id)) {
                    warnings.add("Duplicate room ID: " + id);
                    continue;
                }

                List<String> unavailable = r.length < 4 || r[3].isBlank()
                        ? List.of() : Arrays.asList(r[3].split(";"));
                rooms.add(new Room(id, type, capacity, unavailable));

            } catch (Exception e) {
                warnings.add("Invalid room record: " + Arrays.toString(r));
            }
        }

// Load courses
        Set<String> courseIds = new HashSet<>();

        for (String[] r : records("data/courses.csv", ",", 7)) {
            try {
                int year = Integer.parseInt(r[2]);
                int theory = Integer.parseInt(r[4]);
                int lab = Integer.parseInt(r[5]);
                int students = Integer.parseInt(r[6]);

                if (r[0].isBlank() || r[1].isBlank()
                        || year < 1 || year > 4
                        || theory < 0 || lab < 0
                        || students < 1
                        || !instructors.containsKey(r[3]))
                    throw new IllegalArgumentException();

                if (!courseIds.add(r[0])) {
                    warnings.add("Duplicate course ID: " + r[0]);
                    continue;
                }

                courses.add(new Course(
                        r[0], r[1], year, r[3],
                        theory, lab, students
                ));

            } catch (Exception e) {
                warnings.add("Invalid course record: " + Arrays.toString(r));
            }
        }

// Load mandatory fixed-time requests and special room/order requests.
        try {
            int lineNo = 0;
            for (String line : Files.readAllLines(Path.of("data/constraints.txt"))) {
                lineNo++;
                if (line.isBlank() || line.trim().startsWith("#")) continue;

                String[] r = line.split("\\|", -1);
                for (int i = 0; i < r.length; i++) r[i] = r[i].trim();

                String invalidKey = null;

                try {
                    if (r.length == 5) {
                        if (!r[1].equalsIgnoreCase("THEORY")
                                && !r[1].equalsIgnoreCase("LAB"))
                            throw new IllegalArgumentException("Unknown session type");

                        Course c = findCourse(r[0]);
                        boolean lab = r[1].equalsIgnoreCase("LAB");
                        invalidKey = c.code + "|" + (lab ? "LAB" : "THEORY");

                        if (ConstraintChecker.dayIndex(r[2]) < 0
                                || !r[3].matches("\\d{2}:00")
                                || r[4].isBlank())
                            throw new IllegalArgumentException("Invalid day, time or room");

                        int duration = lab ? c.labHours : c.theoryHours;
                        if (duration <= 0)
                            throw new IllegalArgumentException("Requested session does not exist");

                        Room room = findRoom(r[4]);
                        String type = lab ? "LABORATORY" : "CLASSROOM";

                        if (room == null || !room.type.equalsIgnoreCase(type)
                                || room.capacity < c.students)
                            throw new IllegalArgumentException("Requested room is missing or unsuitable");

                        int hour = Integer.parseInt(r[3].substring(0, 2));
                        if (hour < 9 || hour + duration > 17)
                            throw new IllegalArgumentException("Outside working hours");

                        String key = c.code + "|" + (lab ? "LAB" : "THEORY");
                        if (fixedRequests.putIfAbsent(key, r) != null)
                            throw new IllegalArgumentException("Duplicate fixed request");

                    } else if (r.length == 4 && r[0].equalsIgnoreCase("ROOM")) {
                        if (!r[2].equalsIgnoreCase("THEORY")
                                && !r[2].equalsIgnoreCase("LAB"))
                            throw new IllegalArgumentException("Unknown session type");

                        Course c = findCourse(r[1]);
                        boolean lab = r[2].equalsIgnoreCase("LAB");
                        invalidKey = c.code + "|" + (lab ? "LAB" : "THEORY");

                        if ((lab ? c.labHours : c.theoryHours) <= 0
                                || findRoom(r[3]) == null)
                            throw new IllegalArgumentException("Session or requested room does not exist");

                        String key = c.code + "|" + (lab ? "LAB" : "THEORY");
                        if (requiredRooms.putIfAbsent(key, r[3]) != null)
                            throw new IllegalArgumentException("Duplicate room request");

                    } else if (r.length == 2
                            && r[0].equalsIgnoreCase("LAB_BEFORE_THEORY")) {
                        Course c = findCourse(r[1]);

                        if (c.labHours <= 0 || c.theoryHours <= 0)
                            throw new IllegalArgumentException("Course must have theory and lab hours");

                        labBeforeTheoryExceptions.add(c.code);

                    } else {
                        throw new IllegalArgumentException("Unsupported request format");
                    }

                } catch (Exception e) {
                    if (invalidKey != null)
                        invalidMandatoryRequests.put(invalidKey, e.getMessage());

                    warnings.add("data/constraints.txt:" + lineNo
                            + " invalid request: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            warnings.add("Could not read data/constraints.txt: " + e.getMessage());
        }
    }

    private Course findCourse(String code) {
        return courses.stream()
                .filter(c -> c.code.equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown course: " + code));
    }

    private Room findRoom(String id) {
        return rooms.stream()
                .filter(r -> r.id.equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // Only one recordsFlexible method
    private List<String[]> recordsFlexible(String file, String delimiter, int min, int max) {
        List<String[]> result = new ArrayList<>();

        try {
            int lineNo = 0;

            for (String line : Files.readAllLines(Path.of(file))) {
                lineNo++;

                if (line.isBlank() || line.startsWith("#")) continue;

                String[] r = line.split(delimiter, -1);

                if (r.length < min || r.length > max) {
                    warnings.add(file + ":" + lineNo
                            + " expected " + min + " or " + max + " fields");
                    continue;
                }

                for (int i = 0; i < r.length; i++)
                    r[i] = r[i].trim();

                result.add(r);
            }

        } catch (IOException e) {
            warnings.add("Could not read " + file + ": " + e.getMessage());
        }

        return result;
    }

    private List<String[]> records(String file, String delimiter, int count) {
        List<String[]> result = new ArrayList<>();

        try {
            int lineNo = 0;

            for (String line : Files.readAllLines(Path.of(file))) {
                lineNo++;

                if (line.isBlank() || line.startsWith("#")) continue;

                String[] r = line.split(delimiter, -1);

                if (r.length != count) {
                    warnings.add(file + ":" + lineNo
                            + " expected " + count + " fields");
                    continue;
                }

                for (int i = 0; i < r.length; i++)
                    r[i] = r[i].trim();

                result.add(r);
            }

        } catch (IOException e) {
            warnings.add("Could not read " + file + ": " + e.getMessage());
        }

        return result;
    }
}