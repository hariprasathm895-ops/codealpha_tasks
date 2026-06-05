
/**
 * CodeAlpha Internship - Task 1: Student Grade Tracker (Console-based)
 * Filename: ConsoleGradeTracker.java
 *
 * Requirements Met:
 * - ArrayList to store student data dynamically.
 * - Dynamic grades input system.
 * - Accurate calculations for combined average, highest, and lowest scores.
 * - Full printed summary report of all student states.
 */

import java.util.ArrayList;
import java.util.Scanner;

public class ConsoleGradeTracker {
    
    // Inner structure to manage individual Student scores cleanly (OOP Approach)
    static class Student {
        String name;
        ArrayList<Integer> scores;

        public Student(String name) {
            this.name = name;
            this.scores = new ArrayList<>();
        }

        public void addScore(int score) {
            this.scores.add(score);
        }

        public double calculateAverage() {
            if (scores.isEmpty()) return 0.0;
            int total = 0;
            for (int score : scores) {
                total += score;
            }
            return (double) total / scores.size();
        }

        public int getHighestScore() {
            if (scores.isEmpty()) return 0;
            int high = scores.get(0);
            for (int score : scores) {
                if (score > high) {
                    high = score;
                }
            }
            return high;
        }

        public int getLowestScore() {
            if (scores.isEmpty()) return 0;
            int low = scores.get(0);
            for (int score : scores) {
                if (score < low) {
                    low = score;
                }
            }
            return low;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Student> studentsList = new ArrayList<>();
        
        System.out.println("=============================================");
        System.out.println("  CODEALPHA - STUDENT GRADE TRACKER (CONSOLE) ");
        System.out.println("=============================================");
        
        boolean running = true;
        
        while (running) {
            System.out.println("\n1. Enroll Student & Input Grades");
            System.out.println("2. Generate Class Summary Report");
            System.out.println("3. Exit System");
            System.out.print("Please select an option (1-3): ");
            
            int choice = -1;
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Clear scanner buffer
            } else {
                scanner.nextLine(); // Discard invalid input
                System.out.println("Invalid numeric selection! Please choose between 1 and 3.");
                continue;
            }
            
            switch (choice) {
                case 1:
                    System.out.print("\nEnter Student Name: ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Student Name cannot be left blank.");
                        break;
                    }
                    
                    Student student = new Student(name);
                    
                    System.out.print("Enter number of subjects for " + name + ": ");
                    int count = 0;
                    if (scanner.hasNextInt()) {
                        count = scanner.nextInt();
                        scanner.nextLine();
                    } else {
                        scanner.nextLine();
                        System.out.println("Invalid number of subjects.");
                        break;
                    }
                    
                    for (int i = 1; i <= count; i++) {
                        while (true) {
                            System.out.print("Enter percentage score for Subject " + i + " (0-100): ");
                            if (scanner.hasNextInt()) {
                                int s = scanner.nextInt();
                                scanner.nextLine();
                                if (s >= 0 && s <= 100) {
                                    student.addScore(s);
                                    break;
                                } else {
                                    System.out.println("Score must be between 0 and 100 (inclusive).");
                                }
                            } else {
                                scanner.nextLine();
                                System.out.println("Please provide a valid whole numerical score.");
                            }
                        }
                    }
                    
                    studentsList.add(student);
                    System.out.println("Success: Enrolled " + name + " with " + student.scores.size() + " subject grades!");
                    break;
                    
                case 2:
                    if (studentsList.isEmpty()) {
                        System.out.println("\nAlert: Roster is currently empty. Please enroll students first.");
                        break;
                    }
                    
                    // Displaying complete class ledger math
                    double classTotalSum = 0.0;
                    int overallHighest = Integer.MIN_VALUE;
                    int overallLowest = Integer.MAX_VALUE;
                    String topPerformer = "None";
                    String attentionNeeded = "None";
                    
                    System.out.println("\n=======================================================");
                    System.out.println("             CLASSROOM ACADEMIC PERFORMANCE SUMMARY   ");
                    System.out.println("=======================================================");
                    System.out.printf("%-20s %-15s %-12s %-12s\n", "Student Name", "Average Score", "High Score", "Low Score");
                    System.out.println("-------------------------------------------------------");
                    
                    for (Student s : studentsList) {
                        double avg = s.calculateAverage();
                        int high = s.getHighestScore();
                        int low = s.getLowestScore();
                        
                        classTotalSum += avg;
                        
                        if (high > overallHighest) {
                            overallHighest = high;
                            topPerformer = s.name + " (" + high + "%)";
                        }
                        if (low < overallLowest) {
                            overallLowest = low;
                            attentionNeeded = s.name + " (" + low + "%)";
                        }
                        
                        System.out.printf("%-20s %-15.1f%% %-12d %-12d\n", s.name, avg, high, low);
                    }
                    
                    double classAverage = classTotalSum / studentsList.size();
                    
                    System.out.println("-------------------------------------------------------");
                    System.out.printf("Overall Class Average Score : %.1f%%\n", classAverage);
                    System.out.println("Top Performing Score        : " + (overallHighest == Integer.MIN_VALUE ? "N/A" : topPerformer));
                    System.out.println("Lowest Recorded Score       : " + (overallLowest == Integer.MAX_VALUE ? "N/A" : attentionNeeded));
                    System.out.println("=======================================================");
                    break;
                    
                case 3:
                    running = false;
                    System.out.println("\nThank you for using the CodeAlpha Grade Tracker System.");
                    break;
                    
                default:
                    System.out.println("Please select a valid option (1, 2, or 3).");
                    break;
            }
        }
        scanner.close();
    }
}
