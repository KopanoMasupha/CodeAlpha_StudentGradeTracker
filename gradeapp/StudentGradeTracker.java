package za.co.masupha.gradeapp;

import java.util.Scanner;

/**
 * Console-based Student Grade Tracker
 *
 * Requirements
 *  - Uses a switch-driven menu.
 *  - Two arrays: one for student IDs/names and one for student averages.
 *  - Methods operating on an array of 4 marks: calculateAverage, highest, lowest (each returns double).
 *  - Summary includes classification: 0–29 Fail, 30–74 Pass, 75–100 Distinction.
 *  - Highest/lowest across students by average.
 */
public class StudentGradeTracker {

    // ====== Configuration ======
    private static final int MAX_STUDENTS = 50;
    private static final int NUM_MARKS = 4; // each mark contributes 25% to the average

    // ====== Storage (Two arrays: IDs/Names and Averages) ======
    private static String[] studentIds = new String[MAX_STUDENTS];
    private static double[] studentAverages = new double[MAX_STUDENTS];
    private static int studentCount = 0;

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("Choose an option (1-5): ", 1, 5);

            switch (choice) {
                case 1:
                    enterStudentDetails();
                    break;
                case 2:
                    showHighestAverageStudent();
                    break;
                case 3:
                    showLowestAverageStudent();
                    break;
                case 4:
                    displaySummary();
                    break;
                case 5:
                    System.out.println("Exiting... Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        } while (choice != 5);
    }

    // ====== Menu ======
    private static void printMenu() {
        System.out.println("=====================================");
        System.out.println("     STUDENT GRADE TRACKER (Console) ");
        System.out.println("=====================================");
        System.out.println("1) Enter student details (ID + 4 marks)");
        System.out.println("2) Show student with HIGHEST average");
        System.out.println("3) Show student with LOWEST average");
        System.out.println("4) Display summary of ALL students");
        System.out.println("5) Exit");
    }

    // ====== Option 1: Enter Student ======
    private static void enterStudentDetails() {
        if (studentCount >= MAX_STUDENTS) {
            System.out.println("Storage is full. Cannot add more students.");
            return;
        }

        System.out.print("Enter student ID or Name: ");
        String id = sc.nextLine().trim();
        while (id.isEmpty()) {
            System.out.print("ID/Name cannot be empty. Please re-enter: ");
            id = sc.nextLine().trim();
        }

        double[] marks = new double[NUM_MARKS];
        System.out.println("Enter the 4 marks (each between 0 and 100):");
        for (int i = 0; i < NUM_MARKS; i++) {
            marks[i] = readDouble("  Mark " + (i + 1) + ": ", 0, 100);
        }

        // Per-student calculations (each mark counts 25%)
        double avg = calculateAverage(marks);
        double hi = highest(marks);
        double lo = lowest(marks);

        // Persist only ID and average (as required)
        studentIds[studentCount] = id;
        studentAverages[studentCount] = avg;
        studentCount++;

    }

    // ====== Option 2: Highest Average Across Students ======
    private static void showHighestAverageStudent() {
        if (studentCount == 0) {
            System.out.println("No students recorded yet.");
            return;
        }
        int idx = indexOfHighestAverage(studentAverages, studentCount);
        System.out.printf("Highest average: %s -> %.2f%n", studentIds[idx], studentAverages[idx]);
    }

    // ====== Option 3: Lowest Average Across Students ======
    private static void showLowestAverageStudent() {
        if (studentCount == 0) {
            System.out.println("No students recorded yet.");
            return;
        }
        int idx = indexOfLowestAverage(studentAverages, studentCount);
        System.out.printf("Lowest average: %s -> %.2f%n", studentIds[idx], studentAverages[idx]);
    }

    // ====== Option 4: Summary ======
    private static void displaySummary() {
        if (studentCount == 0) {
            System.out.println("No students recorded yet.");
            return;
        }

        System.out.println("--------------------------------------------------");
        System.out.println("                 SUMMARY OF STUDENTS              ");
        System.out.println("--------------------------------------------------");
        System.out.printf("%-20s %-10s %-15s%n", "Student", "Average", "Result");
        System.out.println("--------------------------------------------------");

        for (int i = 0; i < studentCount; i++) {
            String result = classify(studentAverages[i]);
            System.out.printf("%-20s %-10.2f %-15s%n", studentIds[i], studentAverages[i], result);
        }

        int hiIdx = indexOfHighestAverage(studentAverages, studentCount);
        int loIdx = indexOfLowestAverage(studentAverages, studentCount);

        System.out.println("--------------------------------------------------");
        System.out.printf("Top Performer : %s (%.2f)%n", studentIds[hiIdx], studentAverages[hiIdx]);
        System.out.printf("Lowest Average: %s (%.2f)%n", studentIds[loIdx], studentAverages[loIdx]);
        System.out.println("--------------------------------------------------");
    }

    // ====== REQUIRED METHODS (operate on a student's marks) ======
    /** Returns the average of the marks array. */
    public static double calculateAverage(double[] marks) {
        double sum = 0;
        for (double m : marks) sum += m;
        return sum / marks.length; // each of the 4 marks counts 25%
    }

    /** Returns the highest mark in the array. */
    public static double highest(double[] marks) {
        double max = marks[0];
        for (int i = 1; i < marks.length; i++) {
            if (marks[i] > max) max = marks[i];
        }
        return max;
    }

    /** Returns the lowest mark in the array. */
    public static double lowest(double[] marks) {
        double min = marks[0];
        for (int i = 1; i < marks.length; i++) {
            if (marks[i] < min) min = marks[i];
        }
        return min;
    }

    // ====== Helpers for searching across students (by average) ======
    private static int indexOfHighestAverage(double[] averages, int count) {
        int idx = 0;
        for (int i = 1; i < count; i++) {
            if (averages[i] > averages[idx]) idx = i;
        }
        return idx;
    }

    private static int indexOfLowestAverage(double[] averages, int count) {
        int idx = 0;
        for (int i = 1; i < count; i++) {
            if (averages[i] < averages[idx]) idx = i;
        }
        return idx;
    }

    // ====== Classification rule ======
    private static String classify(double avg) {
        if (avg < 0 || avg > 100) return "Invalid";
        if (avg <= 29) return "Fail";     // 0 - 29
        if (avg <= 74) return "Pass";     // 30 - 74
        return "Distinction";             // 75 - 100
    }

    // ====== Input utilities with validation ======
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val < min || val > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Not a valid integer. Try again.");
            }
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val < min || val > max) {
                    System.out.printf("Please enter a value between %.0f and %.0f.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Not a valid number. Try again.");
            }
        }
    }
}

   