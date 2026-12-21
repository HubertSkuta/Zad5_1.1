import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Service {
    private static final String DB_FILE = "db.txt";
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public void validateRequiredField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Pole '" + fieldName + "' nie może być puste.");
        }
        if (value.contains(";")) {
            throw new IllegalArgumentException("Pole '" + fieldName + "' nie może zawierać znaku ';'.");
        }
    }

    public void validateAge(int age) {
        if (age < 16 || age > 100) {
            throw new IllegalArgumentException("Wiek musi być liczbą całkowitą z przedziału od 16 do 100.");
        }
    }

    public void validateBirthDate(String birthDate) {
        if (birthDate == null || !birthDate.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Data urodzenia musi mieć format YYYY-MM-DD.");
        }
        try {
            LocalDate.parse(birthDate.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Podana data urodzenia jest niepoprawna.");
        }
    }

    public void validateUniqueAlbumNumber(String albumNumber, String excludedAlbumNumber) throws IOException {
        validateRequiredField(albumNumber, "Numer albumu");
        String trimmed = albumNumber.trim();
        for (Student student : getStudents()) {
            if (excludedAlbumNumber != null && student.getAlbumNumber().equals(excludedAlbumNumber.trim())) {
                continue;
            }
            if (student.getAlbumNumber().equals(trimmed)) {
                throw new IllegalArgumentException("Student o podanym numerze albumu już istnieje.");
            }
        }
    }

    public void validateStudent(Student student, String excludedAlbumNumber) throws IOException {
        if (student == null) {
            throw new IllegalArgumentException("Dane studenta nie mogą być puste.");
        }
        validateUniqueAlbumNumber(student.getAlbumNumber(), excludedAlbumNumber);
        validateRequiredField(student.getFirstName(), "Imię");
        validateRequiredField(student.getLastName(), "Nazwisko");
        validateAge(student.getAge());
        validateBirthDate(student.getBirthDate());
    }

    private Student normalizeStudent(Student student) {
        return new Student(
                student.getAlbumNumber().trim(),
                student.getFirstName().trim(),
                student.getLastName().trim(),
                student.getAge(),
                student.getBirthDate().trim()
        );
    }

    private void saveAllStudents(List<Student> students) throws IOException {
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (Student student : students) {
                b.write(student.toString());
                b.newLine();
            }
        }
    }

    public void addStudent(Student student) throws IOException {
        validateStudent(student, null);
        Student normalized = normalizeStudent(student);
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, true))) {
            b.write(normalized.toString());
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
        validateStudent(updatedStudent, target);
        students.set(foundIndex, normalizeStudent(updatedStudent));
        saveAllStudents(students);
        return true;
    }

    public ArrayList<Student> getSortedStudents(Comparator<Student> comparator) throws IOException {
        ArrayList<Student> students = getStudents();
        Collections.sort(students, comparator);
        return students;
    }

    public ArrayList<Student> filterStudentsByAge(int minAge, int maxAge) throws IOException {
        if (minAge > maxAge) {
            throw new IllegalArgumentException("Wiek minimalny nie może być większy niż maksymalny.");
        }
        ArrayList<Student> filtered = new ArrayList<Student>();
        for (Student student : getStudents()) {
            if (student.getAge() >= minAge && student.getAge() <= maxAge) {
                filtered.add(student);
            }
        }
        return filtered;
    }
}
