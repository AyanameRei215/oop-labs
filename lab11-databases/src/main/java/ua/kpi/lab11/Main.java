package ua.kpi.lab11;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        ConnectionFactory factory = new ConnectionFactory("db.properties");

        try (Connection connection = factory.getConnection()) {
            System.out.println("З'єднання з базою даних встановлено.");
            run(new EmployeeDao(connection), new TaskDao(connection));
        } catch (SQLException e) {
            System.out.println("Помилка бази даних: " + e.getMessage());
        }
    }

    private static void run(EmployeeDao employees, TaskDao tasks) throws SQLException {
        while (true) {
            System.out.println("""

                    1 - всі співробітники
                    2 - всі завдання
                    3 - співробітники відділу
                    4 - додати завдання співробітнику
                    5 - завдання співробітника
                    6 - видалити співробітника
                    0 - вихід""");

            switch (readInt("Ваш вибір: ")) {
                case 1 -> print(employees.findAll());
                case 2 -> print(tasks.findAll());
                case 3 -> print(employees.findByDepartment(readInt("Номер відділу: ")));
                case 4 -> addTask(tasks);
                case 5 -> print(tasks.findByEmployee(readInt("Номер співробітника: ")));
                case 6 -> {
                    boolean deleted = employees.delete(readInt("Номер співробітника: "));
                    System.out.println(deleted ? "Співробітника видалено." : "Такого співробітника немає.");
                }
                case 0 -> {
                    return;
                }
                default -> System.out.println("Невідома команда.");
            }
        }
    }

    private static void addTask(TaskDao tasks) throws SQLException {
        int employeeId = readInt("Номер співробітника: ");
        System.out.print("Опис завдання: ");
        String description = IN.nextLine().trim();
        if (description.isEmpty() || description.length() > 50) {
            System.out.println("Опис має містити від 1 до 50 символів.");
            return;
        }
        try {
            tasks.add(description, employeeId);
            System.out.println("Завдання додано.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Такого співробітника немає.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(IN.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Введіть ціле число.");
            }
        }
    }

    private static void print(List<?> rows) {
        if (rows.isEmpty()) {
            System.out.println("Нічого не знайдено.");
        } else {
            rows.forEach(System.out::println);
        }
    }
}
