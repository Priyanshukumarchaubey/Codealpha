import java.util.ArrayList;
import java.util.Scanner;

class Student {
    private String name;
    private double grade;

    public Student(String name, double grade) {
        this.name = name;
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }
}

public class StudentGradeTracker {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();
        String choice;

        do {
            System.out.println("Enter student name:");
            String name = scanner.nextLine();
            System.out.println("Enter student grade:");
            double grade = scanner.nextDouble();
            scanner.nextLine();

            students.add(new Student(name, grade));

            System.out.println("Do you want to add another student? (yes/no)");
            choice = scanner.nextLine();
        } while (choice.equalsIgnoreCase("yes"));

        if (students.isEmpty()) {
            System.out.println("No students entered.");
            return;
        }

        double total = 0;
        double highest = students.get(0).getGrade();
        double lowest = students.get(0).getGrade();

        System.out.println("\n--- Student Grades Summary ---");
        for (Student s : students) {
            double grade = s.getGrade();
            System.out.println("Student: " + s.getName() + ", Grade: " + grade);
            total += grade;
            if (grade > highest) highest = grade;
            if (grade < lowest) lowest = grade;
        }

        double average = total / students.size();
        System.out.printf("\nAverage Grade: %.2f\n", average);
        System.out.println("Highest Grade: " + highest);
        System.out.println("Lowest Grade: " + lowest);
    }
}
