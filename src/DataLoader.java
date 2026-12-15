import java.nio.file.*;
import java.util.*;
import java.io.*;

public class DataLoader {

public final List<Course> courses = new ArrayList<>();
public final List<Room> rooms = new ArrayList<>();
public final Map<String, Instructor> instructors = new LinkedHashMap<>();
public final List<String> warnings = new ArrayList<>();

public void load() {
courses.clear();
rooms.clear();
instructors.clear();
warnings.clear();

// Load instructors: ID | Name | Unavailable times
for (String[] r : records("data/instructors.txt", "\\|", 3)) {
try {
if (r[0].isBlank() || r[1].isBlank())
throw new IllegalArgumentException();

if (instructors.containsKey(r[0])) {
warnings.add("Duplicate instructor ID: " + r[0]);
continue;
}

List<String> unavailable = r[2].isBlank()
? List.of()
: Arrays.asList(r[2].split(";"));

instructors.put(
r[0],
new Instructor(r[0], r[1], unavailable)
);

} catch (Exception e) {
warnings.add("Invalid instructor record: " + Arrays.toString(r));
}
}

// Load rooms: ID, Type, Capacity
Set<String> roomIds = new HashSet<>();

for (String[] r : records("data/rooms.csv", ",", 3)) {
try {
String id = r[0];
String type = r[1].toUpperCase();
int capacity = Integer.parseInt(r[2]);

if (id.isBlank() ||
(!type.equals("CLASSROOM") && !type.equals("LABORATORY")) ||
capacity <= 0) {
throw new IllegalArgumentException();
}

if (!roomIds.add(id)) {
warnings.add("Duplicate room ID: " + id);
continue;
}

rooms.add(new Room(id, type, capacity));

} catch (Exception e) {
warnings.add("Invalid room record: " + Arrays.toString(r));
}
}

// Load courses: Code, Title, Year, Instructor ID,
// Theory Hours, Lab Hours, Students
Set<String> courseIds = new HashSet<>();

for (String[] r : records("data/courses.csv", ",", 7)) {
try {
int year = Integer.parseInt(r[2]);
int theory = Integer.parseInt(r[4]);
int lab = Integer.parseInt(r[5]);
int students = Integer.parseInt(r[6]);

if (r[0].isBlank() || r[1].isBlank() ||
year < 1 || year > 4 ||
theory < 0 || lab < 0 ||
students < 1 ||
!instructors.containsKey(r[3])) {
throw new IllegalArgumentException();
}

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

if (Files.exists(Path.of("data/constraints.txt"))) {
warnings.add(
"Special scheduling requests are not implemented yet."
);
}
}

private List<String[]> records(
String file,
String delimiter,
int count
) {
List<String[]> result = new ArrayList<>();

try {
int lineNo = 0;

for (String line : Files.readAllLines(Path.of(file))) {
lineNo++;

if (line.isBlank() || line.startsWith("#"))
continue;

String[] r = line.split(delimiter, -1);

if (r.length != count) {
warnings.add(
file + ":" + lineNo +
" expected " + count + " fields"
);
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
}
