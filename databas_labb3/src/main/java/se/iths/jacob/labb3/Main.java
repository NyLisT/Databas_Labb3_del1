package se.iths.jacob.labb3;

import se.iths.jacob.labb3.model.Person;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    static void main() {
        boolean running = true;
        while (running) {
            IO.println("--- MENY ---");
            IO.println("1. Skapa en ny person");
            IO.println("2. Visa alla personer");
            IO.println("3. Ta bort person");
            IO.println("4. Avsluta");
            IO.print("Välj ett alternativ: ");

            String choice = IO.readln();


            switch (choice) {
                case "1":
                    System.out.print("Förnamn: ");
                    String firstName = IO.readln();

                    System.out.print("Efternamn: ");
                    String lastName = IO.readln();

                    System.out.print("Inkomst (t.ex. 38500.0): ");
                    double income = Double.parseDouble(IO.readln());

                    System.out.print("Födelsedatum (ÅÅÅÅ-MM-DD): ");
                    LocalDate dob = LocalDate.parse(IO.readln());

                    savePerson(firstName, lastName, income, dob);
                    System.out.println("Personen har sparats!");
                    break;
                case "2":
                    List<Person> persons = getAllPersons();
                    for (Person person : persons) {
                        System.out.println(person);
                    }
                    break;

                case "3":
                    IO.print("Ange ID för person som ska tas bort från listan:");
                    int deleted = Integer.parseInt(IO.readln());
                    deletePerson(deleted);
                    break;
                case "4":
                    running = false;
                    System.out.println("Avslutar applikationen...");
                    break;

                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
            if (running) {
                IO.println("Tryck Enter för att fortsätta: ");
                IO.readln();
            }
        }
    }

    private static List<Person> getAllPersons() {
        List<Person> persons = new ArrayList<>();
        String sql = "SELECT person_id, first_name, last_name, dob, income FROM person";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/labb3", "jacob", "lösenord");
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("person_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                LocalDate dob = rs.getDate("dob").toLocalDate();
                double income = rs.getDouble("income");

                Person person = new Person(id, firstName, lastName, dob, income);
                persons.add(person);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return persons;
    }

    private static void savePerson(String firstName, String lastName, Double income, LocalDate dob) {
        String sql = "INSERT INTO person (first_name, last_name, income, dob) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/labb3", "jacob", "lösenord");
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setDouble(3, income);
            stmt.setDate(4, Date.valueOf(dob));

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void deletePerson(int id) {
        String sql = "DELETE FROM person WHERE person_id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/labb3", "jacob", "lösenord");
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Personen med ID " + id + " har tagits bort!");
            } else {
                System.out.println("Ingen person hittades med ID " + id + ".");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}



