import java.sql.*;
import java.util.*;

public class Main {

    static TreeMap<Integer, Double> salaryMap = new TreeMap<>();

    // 1. Retrieve employee ID and salary from MySQL
    static void loadEmployees() {

        salaryMap.clear();

        String sql = "SELECT employee_id, salary FROM employees";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("employee_id");
                double salary = rs.getDouble("salary");

                salaryMap.put(id, salary);
            }

            System.out.println("Employee records loaded successfully!");

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 2. Display all employee salaries
    static void displayAll() {

        if (salaryMap.isEmpty()) {
            System.out.println("No employee records found.");
            return;
        }

        System.out.println("\nEmployee ID\tSalary");

        for (Map.Entry<Integer, Double> entry : salaryMap.entrySet()) {
            System.out.println(entry.getKey() + "\t\tRs. " + entry.getValue());
        }
    }

    // 3. Search employee salary
    static void searchSalary(Scanner sc) {

        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();

        if (salaryMap.containsKey(id)) {
            System.out.println("Employee ID: " + id);
            System.out.println("Salary: Rs. " + salaryMap.get(id));
        } else {
            System.out.println("Employee ID not found.");
        }
    }

    // 4. Display highest and lowest salary
    static void displayHighestLowest() {

        if (salaryMap.isEmpty()) {
            System.out.println("No salary records.");
            return;
        }

        double highest = Collections.max(salaryMap.values());
        double lowest = Collections.min(salaryMap.values());

        System.out.println("Highest Salary: Rs. " + highest);
        System.out.println("Lowest Salary: Rs. " + lowest);
    }

    // 5. Calculate average salary
    static void calculateAverage() {

        if (salaryMap.isEmpty()) {
            System.out.println("No salary records.");
            return;
        }

        double total = 0;

        for (double salary : salaryMap.values()) {
            total += salary;
        }

        double average = total / salaryMap.size();

        System.out.println("Average Salary: Rs. " + average);
    }

    // 6. Display employees earning above 50000
    static void displayAbove50000() {

        System.out.println("\nEmployees earning above Rs. 50000:");

        boolean found = false;

        for (Map.Entry<Integer, Double> entry : salaryMap.entrySet()) {

            if (entry.getValue() > 50000) {
                System.out.println(
                    "Employee ID: " + entry.getKey()
                    + " | Salary: Rs. " + entry.getValue()
                );
                found = true;
            }
        }

        if (!found) {
            System.out.println("No employees found.");
        }
    }

    // 7. Update employee salary in MySQL and TreeMap
    static void updateSalary(Scanner sc) {

        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();

        if (!salaryMap.containsKey(id)) {
            System.out.println("Employee ID not found.");
            return;
        }

        System.out.print("Enter New Salary: ");
        double newSalary = sc.nextDouble();

        if (newSalary < 0) {
            System.out.println("Salary cannot be negative.");
            return;
        }

        String sql = "UPDATE employees SET salary = ? WHERE employee_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, newSalary);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                // Update TreeMap also
                salaryMap.put(id, newSalary);

                System.out.println("Salary updated successfully!");
                System.out.println("Updated Salary: Rs. " + salaryMap.get(id));
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Main method
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        loadEmployees();

        int choice;

        do {
            System.out.println("\n===== EMPLOYEE SALARY RANKING =====");
            System.out.println("1. Display All Salaries");
            System.out.println("2. Search Employee Salary");
            System.out.println("3. Display Highest and Lowest Salary");
            System.out.println("4. Calculate Average Salary");
            System.out.println("5. Display Employees Above Rs. 50000");
            System.out.println("6. Update Employee Salary");
            System.out.println("7. Display Salary Records");
            System.out.println("8. Reload Employee Records");
            System.out.println("9. Close");
            System.out.print("Enter Your Choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    displayAll();
                    break;

                case 2:
                    searchSalary(sc);
                    break;

                case 3:
                    displayHighestLowest();
                    break;

                case 4:
                    calculateAverage();
                    break;

                case 5:
                    displayAbove50000();
                    break;

                case 6:
                    updateSalary(sc);
                    break;

                case 7:
                    displayAll();
                    break;

                case 8:
                    loadEmployees();
                    break;

                case 9:
                    System.out.println("Program Closed.");
                    break;

                default:
                    System.out.println("Invalid Choice.");
            }

        } while (choice != 9);

        sc.close();
    }
}
