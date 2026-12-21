/*
Kod bazowy programu Commit4_0: 
• Program dodaje do prostej bazy danych (pliku db.txt) dane odnośnie Studentów.
• Studenci dodawani są w klasie Main.
• Wszyscy studenci są wypisywani na końcu klasy Main.
• Klasa Service obsługuje odczyt i zapis do pliku bazy danych.
• Klasa Student reprezentuje pojedynczego studenta (Imię, Wiek).
*/

import java.io.IOException;
import java.math.BigInteger;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Service service = new Service();
        boolean shouldContinue = true;

        while (shouldContinue) {
            System.out.println("Opcje:");
            System.out.println("1 - Dodaj studenta");
            System.out.println("2 - Wypisz wszystkich studentów");
            System.out.println("3 - Wyszukaj studenta po numerze albumu");
            System.out.println("4 - Usuń studenta po numerze albumu");
            System.out.println("5 - Aktualizuj dane studenta po numerze albumu");
            System.out.println("6 - Wyświetl posortowaną listę studentów");
            System.out.println("7 - Filtruj studentów");
            System.out.println("0 - Wyjdź");

            int userChoice = readInt(scanner, "Wybierz opcję:");

            try {
                switch (userChoice) {
                    case 1:
                        case1(scanner, service);
                        System.out.println("Dodano studenta, powrót do menu\n");
                        break;
                    case 2:
                        case2(service);
                        System.out.println();
                        break;
                    case 3:
                        case3(scanner, service);
                        System.out.println();
                        break;
                    case 4:
                        case4(scanner, service);
                        System.out.println();
                        break;
                    case 5:
                        case5(scanner, service);
                        System.out.println();
                        break;
                    case 6:
                        case6(scanner, service);
                        System.out.println();
                        break;
                    case 7:
                        case7(scanner, service);
                        System.out.println();
                        break;
                    case 0:
                        System.out.println("Żegnaj!");
                        shouldContinue = false;
                        break;
                    default:
                        System.out.println("Niepoprawna opcja, spróbuj ponownie.\n");
                        break;
                }
            } catch (IOException e) {
                System.out.println("Błąd operacji na pliku db.txt: " + e.getMessage() + "\n");
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage() + "\n");
            }
        }
        scanner.close();
    }

    private static void case1(Scanner scanner, Service service) throws IOException {
        String albumNumber = readAlbumNumber(scanner, service, "Podaj numer albumu studenta:", null);
        String firstName = readRequiredText(scanner, service, "Podaj imię studenta:", "Imię");
        String lastName = readRequiredText(scanner, service, "Podaj nazwisko studenta:", "Nazwisko");
        int age = readAge(scanner, service, "Podaj wiek studenta (16-100):");
        String birthDate = readBirthDate(scanner, service, "Podaj datę urodzenia studenta (YYYY-MM-DD):");

        service.addStudent(new Student(albumNumber, firstName, lastName, age, birthDate));
    }

    private static void case2(Service service) throws IOException {
        Collection<Student> students = service.getStudents();
        if (students.isEmpty()) {
            System.out.println("Brak studentów w bazie.");
            return;
        }
        for (Student current : students) {
            System.out.println(current.toString());
        }
    }

    private static void case3(Scanner scanner, Service service) throws IOException {
        String albumNumber = readRequiredText(scanner, service, "Podaj numer albumu szukanego studenta:", "Numer albumu");
        Student found = service.findStudentByAlbumNumber(albumNumber);
        if (found == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
        } else {
            System.out.println(found.toString());
        }
    }

    private static void case4(Scanner scanner, Service service) throws IOException {
        String albumNumber = readRequiredText(scanner, service, "Podaj numer albumu studenta do usunięcia:", "Numer albumu");
        if (service.deleteStudentByAlbumNumber(albumNumber)) {
            System.out.println("Usunięto studenta.");
        } else {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
        }
    }

    private static void case5(Scanner scanner, Service service) throws IOException {
        String currentAlbumNumber = readRequiredText(scanner, service, "Podaj numer albumu studenta do aktualizacji:", "Numer albumu");
        Student existing = service.findStudentByAlbumNumber(currentAlbumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            return;
        }
        System.out.println("Aktualne dane: " + existing.toString());

        String newAlbumNumber = readAlbumNumber(scanner, service, "Podaj nowy numer albumu (lub obecny):", currentAlbumNumber);
        String firstName = readRequiredText(scanner, service, "Podaj nowe imię studenta:", "Imię");
        String lastName = readRequiredText(scanner, service, "Podaj nowe nazwisko studenta:", "Nazwisko");
        int age = readAge(scanner, service, "Podaj nowy wiek studenta (16-100):");
        String birthDate = readBirthDate(scanner, service, "Podaj nową datę urodzenia studenta (YYYY-MM-DD):");

        if (service.updateStudent(currentAlbumNumber, new Student(newAlbumNumber, firstName, lastName, age, birthDate))) {
            System.out.println("Zaktualizowano dane studenta.");
        } else {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
        }
    }

    private static void case6(Scanner scanner, Service service) throws IOException {
        if (service.getStudents().isEmpty()) {
            System.out.println("Brak studentów w bazie.");
            return;
        }

        Comparator<Student> comparator = null;
        while (comparator == null) {
            System.out.println("Kryterium sortowania:");
            System.out.println("1 - Alfabetycznie według imienia i nazwiska");
            System.out.println("2 - Według wieku - rosnąco");
            System.out.println("3 - Według wieku - malejąco");
            System.out.println("4 - Według numeru albumu");
            System.out.println("0 - Powrót do menu");

            int sortChoice = readInt(scanner, "Wybierz kryterium:");
            switch (sortChoice) {
                case 1:
                    Collator collator = Collator.getInstance(Locale.forLanguageTag("pl-PL"));
                    collator.setStrength(Collator.SECONDARY);
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student s1, Student s2) {
                            int firstNameResult = collator.compare(s1.getFirstName(), s2.getFirstName());
                            if (firstNameResult != 0) {
                                return firstNameResult;
                            }
                            return collator.compare(s1.getLastName(), s2.getLastName());
                        }
                    };
                    break;
                case 2:
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student s1, Student s2) {
                            return Integer.compare(s1.getAge(), s2.getAge());
                        }
                    };
                    break;
                case 3:
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student s1, Student s2) {
                            return Integer.compare(s2.getAge(), s1.getAge());
                        }
                    };
                    break;
                case 4:
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student s1, Student s2) {
                            String a = s1.getAlbumNumber();
                            String b = s2.getAlbumNumber();
                            boolean aNum = isNumeric(a);
                            boolean bNum = isNumeric(b);
                            if (aNum && bNum) {
                                return new BigInteger(a).compareTo(new BigInteger(b));
                            }
                            if (aNum != bNum) {
                                return aNum ? -1 : 1;
                            }
                            return a.compareToIgnoreCase(b);
                        }
                    };
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Niepoprawne kryterium, spróbuj ponownie.");
                    break;
            }
        }

        ArrayList<Student> sorted = service.getSortedStudents(comparator);
        for (Student current : sorted) {
            System.out.println(current.toString());
        }
    }

    private static void case7(Scanner scanner, Service service) throws IOException {
        while (true) {
            int minAge = readInt(scanner, "Podaj minimalny wiek:");
            int maxAge = readInt(scanner, "Podaj maksymalny wiek:");
            try {
                ArrayList<Student> filtered = service.filterStudentsByAge(minAge, maxAge);
                if (filtered.isEmpty()) {
                    System.out.println("Brak studentów w podanym przedziale wiekowym.");
                } else {
                    for (Student current : filtered) {
                        System.out.println(current.toString());
                    }
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Błąd: podaj poprawną liczbę całkowitą.");
            }
        }
    }

    private static String readRequiredText(Scanner scanner, Service service, String prompt, String fieldName) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine();
            try {
                service.validateRequiredField(input, fieldName);
                return input.trim();
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private static String readAlbumNumber(Scanner scanner, Service service, String prompt, String excludedAlbumNumber) throws IOException {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine();
            try {
                service.validateUniqueAlbumNumber(input, excludedAlbumNumber);
                return input.trim();
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private static int readAge(Scanner scanner, Service service, String prompt) {
        while (true) {
            int age = readInt(scanner, prompt);
            try {
                service.validateAge(age);
                return age;
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private static String readBirthDate(Scanner scanner, Service service, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine();
            try {
                service.validateBirthDate(input);
                return input.trim();
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    private static boolean isNumeric(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
