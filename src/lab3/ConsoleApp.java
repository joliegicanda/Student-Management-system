package lab3;

import lab1.Course;
import lab1.Student;
import lab3.exception.UniversityException;
import lab3.exception.ValidationException;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


public class ConsoleApp {
    private final UniversityService service;
    private final Scanner in;
    private final PrintStream out;

    private static final class EndOfInputException extends RuntimeException {
        EndOfInputException() { super("end of input", null, false, false); }
    }

    public ConsoleApp(UniversityService service, Scanner in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public static void main(String[] args) {
        new ConsoleApp(new UniversityService(), new Scanner(System.in), System.out).run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                running = handle(ask("Choose an option"));
            } catch (UniversityException e) {
                out.println("Error: " + e.getMessage());
            } catch (EndOfInputException e) {
                running = false;
            } catch (RuntimeException e) {
                out.println("Unexpected error: " + e);
            }
        }
        out.println("Goodbye!");
    }


    private boolean handle(String choice) {
        switch (choice) {
            case "1" -> addStudent();
            case "2" -> addCourse();
            case "3" -> printAll(service.listStudents(), "No students yet.");
            case "4" -> printAll(service.listCourses(), "No courses yet.");
            case "5" -> {
                service.enroll(askInt("Student id"), askInt("Course id"));
                out.println("Enrolled.");
            }
            case "6" -> {
                service.updateGrade(askInt("Student id"), askInt("Course id"), askDouble("Grade (0-100)"));
                out.println("Grade updated.");
            }
            case "7" -> {
                service.unenroll(askInt("Student id"), askInt("Course id"));
                out.println("Student removed from the course.");
            }
            case "8" -> removeStudent();
            case "9" -> removeCourse();
            case "10" -> showStudentsWithCourses();
            case "0" -> { return false; }
            default -> out.println("Unknown option '" + choice + "'. Please choose a number from the menu.");
        }
        return true;
    }

    private void addStudent() {
        String name = ask("Name");
        String email = ask("Email");
        String level = switch (ask("Level (U = undergraduate, G = graduate)").toUpperCase()) {
            case "U", "UNDERGRADUATE" -> "UNDERGRADUATE";
            case "G", "GRADUATE" -> "GRADUATE";
            default -> throw new ValidationException("Level must be U (undergraduate) or G (graduate).");
        };
        out.println("Added: " + service.addStudent(name, email, level));
    }

    private void addCourse() {
        String code = ask("Course code");
        String title = ask("Title");
        int credits = askInt("Credits");
        String instructor = ask("Instructor name (optional)");
        out.println("Added: " + service.addCourse(code, title, credits, instructor));
    }

    private void removeStudent() {
        int id = askInt("Student id");
        if (confirm("Remove student " + id + " and all of their enrolments?")) {
            service.removeStudent(id);
            out.println("Student removed.");
        } else {
            out.println("Cancelled.");
        }
    }

    private void removeCourse() {
        int id = askInt("Course id");
        if (confirm("Remove course " + id + " and all of its enrolments?")) {
            service.removeCourse(id);
            out.println("Course removed.");
        } else {
            out.println("Cancelled.");
        }
    }


    private void showStudentsWithCourses() {
        List<Student> list = service.studentsWithCourses();
        if (list.isEmpty()) {
            out.println("No students yet.");
            return;
        }
        for (Student s : list) {
            out.println(s);
            if (s.getGrades().isEmpty()) out.println("    (not enrolled in any course)");
            for (Map.Entry<Course, Double> e : s.getGrades().entrySet()) {
                Course c = e.getKey();
                String grade = e.getValue() == null ? "not graded" : String.format("%.1f", e.getValue());
                out.println("    " + c.getCode() + " - " + c.getTitle() + " (" + c.getCredits() + " cr) | grade: " + grade);
            }
        }
    }

    private void printAll(List<?> items, String emptyMessage) {
        if (items.isEmpty()) out.println(emptyMessage);
        items.forEach(out::println);
    }

    private void printMenu() {
        out.println("""

                === University Management  ===
                 1  Add student 
                 2  Add course
                 3  List students 
                 4  List courses
                 5  Enroll student  
                 6  Update grade       
                 7  Unenroll
                 8  Remove student    
                 9  Remove course
                10  Students with their courses (JOIN)
                 0  Exit""");
    }


    private String ask(String label) {
        out.print(label + ": ");
        out.flush();
        if (!in.hasNextLine()) throw new EndOfInputException();
        return in.nextLine().trim();
    }

    private int askInt(String label) {
        String text = ask(label);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException("'" + text + "' is not a valid whole number.", e);
        }
    }

    private double askDouble(String label) {
        String text = ask(label);
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new ValidationException("'" + text + "' is not a valid number.", e);
        }
    }

    private boolean confirm(String question) {
        String answer = ask(question + " (y/n)");
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }
}
