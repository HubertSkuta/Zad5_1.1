import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Service {
    private static final String DB_FILE = "db.txt";

    private void saveAllStudents(List<Student> students) throws IOException {
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (Student student : students) {
                b.write(student.toString());
                b.newLine();
            }
        }
    }

    public void addStudent(Student student) throws IOException {
        String album = student.getAlbumNumber().trim();
        if (findStudentByAlbumNumber(album) != null) {
            throw new IllegalArgumentException("Student o podanym numerze albumu już istnieje.");
        }
        Student toSave = new Student(
                album,
                student.getFirstName(),
                student.getLastName(),
                student.getAge(),
                student.getBirthDate()
        );
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, true))) {
            b.write(toSave.toString());
            b.newLine();
        }
    }

    public ArrayList<Student> getStudents() throws IOException {
        ArrayList<Student> ret = new ArrayList<Student>();
        File file = new File(DB_FILE);
        if (!file.exists()) {
            return ret;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Student parsed = Student.Parse(line);
                if (parsed != null) {
                    ret.add(parsed);
                }
            }
        }
        return ret;
    }

    public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
        if (albumNumber == null || albumNumber.trim().isEmpty()) {
            return null;
        }
        String target = albumNumber.trim();
        for (Student student : getStudents()) {
            if (student.getAlbumNumber().equals(target)) {
                return student;
            }
        }
        return null;
    }

    public boolean deleteStudentByAlbumNumber(String albumNumber) throws IOException {
        if (albumNumber == null || albumNumber.trim().isEmpty()) {
            return false;
        }
        String target = albumNumber.trim();
        ArrayList<Student> students = getStudents();
        ArrayList<Student> remaining = new ArrayList<Student>();
        boolean removed = false;
        for (Student student : students) {
            if (student.getAlbumNumber().equals(target)) {
                removed = true;
            } else {
                remaining.add(student);
            }
        }
        if (removed) {
            saveAllStudents(remaining);
        }
        return removed;
    }

    public boolean updateStudent(String currentAlbumNumber, Student updatedStudent) throws IOException {
        if (currentAlbumNumber == null || currentAlbumNumber.trim().isEmpty()) {
            return false;
        }
        String target = currentAlbumNumber.trim();
        ArrayList<Student> students = getStudents();
        int foundIndex = -1;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getAlbumNumber().equals(target)) {
                foundIndex = i;
                break;
            }
        }
        if (foundIndex == -1) {
            return false;
        }
        String newAlbum = updatedStudent.getAlbumNumber().trim();
        for (int i = 0; i < students.size(); i++) {
            if (i != foundIndex && students.get(i).getAlbumNumber().equals(newAlbum)) {
                throw new IllegalArgumentException("Student o podanym numerze albumu już istnieje.");
            }
        }
        Student toSave = new Student(
                newAlbum,
                updatedStudent.getFirstName(),
                updatedStudent.getLastName(),
                updatedStudent.getAge(),
                updatedStudent.getBirthDate()
        );
        students.set(foundIndex, toSave);
        saveAllStudents(students);
        return true;
    }
}
