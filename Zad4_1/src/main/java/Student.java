public class Student {
    private String firstName;
    private String lastName;
    private int age;
    private String birthDate;

    public Student() {
    }

    public Student(String firstName, String lastName, int age, String birthDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.birthDate = birthDate;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public static Student Parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split(";");
        String firstName = parts.length > 0 ? parts[0].trim() : "";
        String lastName = parts.length > 1 ? parts[1].trim() : "";
        int age = 0;
        if (parts.length > 2 && !parts[2].trim().isEmpty()) {
            age = Integer.parseInt(parts[2].trim());
        }
        String birthDate = parts.length > 3 ? parts[3].trim() : "";
        return new Student(firstName, lastName, age, birthDate);
    }

    @Override
    public String toString() {
        return firstName + ";" + lastName + ";" + age + ";" + birthDate;
    }
}