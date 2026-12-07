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
        boolean shouldContinue = true;

        while (shouldContinue) {
            System.out.println("Opcje:");
            System.out.println("Aby dodać studenta wpisz 1.");
            System.out.println("Aby wypisać wszystkich studentów wpisz 2.");
            System.out.println("Aby wyjsc 0.");

            int userChoice = scanner.nextInt();
            scanner.nextLine(); // czyści znak nowej linii po nextInt()

            switch (userChoice) {
                case 1:
                    case1(scanner);
                    System.out.println("Dodano studenta, powrót do menu\n");
                    break;
                case 2:
                    case2();
                    System.out.println("Wypisano wszystkich studentów, powrót do menu\n");
                    break;
                case 0:
                    System.out.println("Zegnaj!");
                    shouldContinue = false;
                    break;
                default:
                    System.out.println("Niepoprawna opcja, spróbuj ponownie.\n");
                    break;
            }
        }
        scanner.close();
    }

    private static void case1(Scanner scanner) throws IOException {
        System.out.println("Podaj imie studenta:");
        String firstName = scanner.nextLine();

        System.out.println("Podaj nazwisko studenta:");
        String lastName = scanner.nextLine();

        System.out.println("Podaj wiek studenta:");
        int age = scanner.nextInt();
        scanner.nextLine(); // czyści znak nowej linii po nextInt()

        System.out.println("Podaj date urodzenia studenta:");
        String birthDate = scanner.nextLine();

        Service s = new Service();
        s.addStudent(new Student(firstName, lastName, age, birthDate));
    }

    private static void case2() throws IOException {
        Service s = new Service();
        Collection<Student> students = s.getStudents();
        for (Student current : students) {
            System.out.println(current.toString());
        }
    }
}