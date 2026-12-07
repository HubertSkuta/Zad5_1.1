import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class Service {

    public void addStudent(Student student) throws IOException {
        FileWriter f = new FileWriter("db.txt", true);
        BufferedWriter b = new BufferedWriter(f);
        b.append(student.toString());
        b.newLine();
        b.close();
    }

    public Collection<Student> getStudents() throws IOException {
        ArrayList<Student> ret = new ArrayList<Student>();
        FileReader f = new FileReader("db.txt");
        BufferedReader reader = new BufferedReader(f);
        String line = "";
        while (true) {
            line = reader.readLine();
            if (line == null) {
                break;
            }
            Student parsed = Student.Parse(line);
            if (parsed != null) {
                ret.add(parsed);
            }
        }
        reader.close();
        return ret;
    }

    public Student findStudentByName(String name) {
        return null;
    }
}