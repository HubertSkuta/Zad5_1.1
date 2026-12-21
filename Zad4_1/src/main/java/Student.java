public class Student {
    private String albumNumber;
    private String firstName;
    private String lastName;
    private int age;
    private String birthDate;

    public Student() {
    }

    public Student(String albumNumber, String firstName, String lastName, int age, String birthDate) {
        this.albumNumber = albumNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.birthDate = birthDate;
    }

    public String getAlbumNumber() {
        return albumNumber;
    }

    public void setAlbumNumber(String albumNumber) {
        this.albumNumber = albumNumber;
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
        if (parts.length < 5) {
            return null;
        }
        String albumNumber = parts[0].trim();
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        int age;
        try {
            age = Integer.parseInt(parts[3].trim());
        } catch (NumberFormatException e) {
            return null;
        }
        String birthDate = parts[4].trim();
        return new Student(albumNumber, firstName, lastName, age, birthDate);
    }

    @Override
    public String toString() {
        return albumNumber + ";" + firstName + ";" + lastName + ";" + age + ";" + birthDate;
    }
}
