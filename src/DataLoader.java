import java.nio.file.*;import java.util.*;import java.io.*;
public class DataLoader {
 public final List<Course> courses=new ArrayList<>();public final List<Room> rooms=new ArrayList<>();public final Map<String,Instructor> instructors=new LinkedHashMap<>();public final List<String> warnings=new ArrayList<>();
 public void load(){courses.clear();rooms.clear();instructors.clear();warnings.clear();
  for(String[] r:records("data/instructors.txt","\\|",4))try{instructors.put(r[0],new Instructor(r[0],r[1],r[2].isBlank()?List.of():Arrays.asList(r[2].split(";"))));}catch(Exception e){warnings.add("Invalid instructor record: "+Arrays.toString(r));}
  for(String[] r:records("data/rooms.csv",",",3))try{rooms.add(new Room(r[0],r[1].toUpperCase(),Integer.parseInt(r[2])));}catch(Exception e){warnings.add("Invalid room record: "+Arrays.toString(r));}
  for(String[] r:records("data/courses.csv",",",8))try{int year=Integer.parseInt(r[2]),th=Integer.parseInt(r[4]),lab=Integer.parseInt(r[5]),n=Integer.parseInt(r[6]);if(year<1||year>4||th<0||lab<0||n<1||!instructors.containsKey(r[3]))throw new IllegalArgumentException();courses.add(new Course(r[0],r[1],year,r[3],th,lab,n));}catch(Exception e){warnings.add("Invalid course record: "+Arrays.toString(r));}
  if(Files.exists(Path.of("data/constraints.txt")))warnings.add("Special requests file exists; fixed-time and room requests are not yet implemented in this starter version.");
 }
 private List<String[]> records(String file,String delimiter,int count){List<String[]> result=new ArrayList<>();try{int lineNo=0;for(String line:Files.readAllLines(Path.of(file))){lineNo++;if(line.isBlank()||line.startsWith("#"))continue;String[] r=line.split(delimiter,-1);if(r.length!=count){warnings.add(file+":"+lineNo+" expected "+count+" fields");continue;}for(int i=0;i<r.length;i++)r[i]=r[i].trim();result.add(r);}}catch(IOException e){warnings.add("Could not read "+file+": "+e.getMessage());}return result;}
}
