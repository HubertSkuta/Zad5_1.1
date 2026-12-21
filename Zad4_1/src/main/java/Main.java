/*
Kod bazowy programu Commit4_0: 
• Program dodaje do prostej bazy danych (pliku db.txt) dane odnośnie Studentów.
• Studenci dodawani są w klasie Main.
• Wszyscy studenci są wypisywani na końcu klasy Main.
• Klasa Service obsługuje odczyt i zapis do pliku bazy danych.
• Klasa Student reprezentuje pojedynczego studenta (Imię, Wiek).
*/

import java.io.IOException;
import java.util.Collection;
import java.util.Scanner;

class Main {
    public static void main(String[] args) throws IOException {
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
            System.out.println("0 - Wyjdź");

            int userChoice = scanner.nextInt();
            scanner.nextLine();

            switch (userChoice) {
                case 1:
                    case1(scanner, service);
                    break;
                case 2:
                    case2(service);
                    break;
                case 3:
                    case3(scanner, service);
                    break;
                case 4:
                    case4(scanner, service);
                    break;
                case 5:
                    case5(scanner, service);
                    break;
                case 0:
                    System.out.println("Żegnaj!");
                    shouldContinue = false;
                    break;
                default:
                    System.out.println("Niepoprawna opcja, spróbuj ponownie.\n");
                    break;
            }
        }
        scanner.close();
    }

    private static void case1(Scanner scanner, Service service) throws IOException {
        System.out.println("Podaj numer albumu studenta:");
        String albumNumber = scanner.nextLine();

        System.out.println("Podaj imie studenta:");
        String firstName = scanner.nextLine();

        System.out.println("Podaj nazwisko studenta:");
        String lastName = scanner.nextLine();

        System.out.println("Podaj wiek studenta:");
        int age = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Podaj date urodzenia studenta:");
        String birthDate = scanner.nextLine();

        try {
            service.addStudent(new Student(albumNumber, firstName, lastName, age, birthDate));
            System.out.println("Dodano studenta, powrót do menu\n");
        } catch (IllegalArgumentException e) {
            System.out.println("Błąd: " + e.getMessage() + "\n");
        }
    }

    private static void case2(Service service) throws IOException {
        Collection<Student> students = service.getStudents();
        if (students.isEmpty()) {
            System.out.println("Brak studentów w bazie.\n");
            return;
        }
        for (Student current : students) {
            System.out.println(current.toString());
        }
        System.out.println();
    }

    private static void case3(Scanner scanner, Service service) throws IOException {
        System.out.println("Podaj numer albumu szukanego studenta:");
        String albumNumber = scanner.nextLine();
        Student found = service.findStudentByAlbumNumber(albumNumber);
        if (found == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.\n");
        } else {
            System.out.println(found.toString() + "\n");
        }
    }

    private static void case4(Scanner scanner, Service service) throws IOException {
        System.out.println("Podaj numer albumu studenta do usunięcia:");
        String albumNumber = scanner.nextLine();
        if (service.deleteStudentByAlbumNumber(albumNumber)) {
            System.out.println("Usunięto studenta.\n");
        } else {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.\n");
        }
    }

    private static void case5(Scanner scanner, Service service) throws IOException {
        System.out.println("Podaj numer albumu studenta do aktualizacji:");
        String currentAlbumNumber = scanner.nextLine();
        Student existing = service.findStudentByAlbumNumber(currentAlbumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.\n");
            return;
        }
        System.out.println("Aktualne dane: " + existing.toString());

        System.out.println("Podaj nowy numer albumu (lub obecny):");
        String newAlbumNumber = scanner.nextLine();

        System.out.println("Podaj nowe imie studenta:");
        String firstName = scanner.nextLine();

        System.out.println("Podaj nowe nazwisko studenta:");
        String lastName = scanner.nextLine();

        System.out.println("Podaj nowy wiek studenta:");
        int age = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Podaj nową datę urodzenia studenta:");
        String birthDate = scanner.nextLine();

        try {
            if (service.updateStudent(currentAlbumNumber, new Student(newAlbumNumber, firstName, lastName, age, birthDate))) {
                System.out.println("Zaktualizowano dane studenta.\n");
            } else {
                System.out.println("Nie znaleziono studenta o podanym numerze albumu.\n");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Błąd: " + e.getMessage() + "\n");
        }
    }
}
