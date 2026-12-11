package lab1;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;


public abstract class Student extends Person {

    private final Map<Course, Double> grades = new LinkedHashMap<>();

    protected Student(int id, String name, String email) {
        super(id, name, email);

        if (getEmail() == null) throw new IllegalArgumentException("Email is required for a student.");
    }

    public static Student create(String level, int id, String name, String email) {
        if (level == null) throw new IllegalArgumentException("Student level is required.");
        return switch (level.trim().toUpperCase()) {
            case "UNDERGRADUATE" -> new UndergraduateStudent(id, name, email);
            case "GRADUATE" -> new GraduateStudent(id, name, email);
            default -> throw new IllegalArgumentException(
                    "Unknown level '" + level + "' (use UNDERGRADUATE or GRADUATE).");
        };
    }

    public abstract double calculateGPA();

    public abstract String getLevel();

    @Override
    public String getRole() { return "Student"; }


    public void enroll(Course course) {
        if (course == null) throw new IllegalArgumentException("Course cannot be null.");
        grades.putIfAbsent(course, null);
        course.addToRoster(this);
    }

    public void drop(Course course) {
        grades.remove(course);
        course.removeFromRoster(this);
    }

    public void recordGrade(Course course, double percentage) {
        if (!grades.containsKey(course)) {
            throw new IllegalArgumentException(getName() + " is not enrolled in " + course.getCode() + ".");
        }
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        grades.put(course, percentage);
    }

    public boolean isEnrolledIn(Course course) { return grades.containsKey(course); }

    public Map<Course, Double> getGrades() { return Collections.unmodifiableMap(grades); }

    protected double weightedGpa(DoubleUnaryOperator percentToPoints) {
        double points = 0;
        int credits = 0;
        for (Map.Entry<Course, Double> e : grades.entrySet()) {
            if (e.getValue() == null) continue;
            points += percentToPoints.applyAsDouble(e.getValue()) * e.getKey().getCredits();
            credits += e.getKey().getCredits();
        }
        return credits == 0 ? 0 : points / credits;
    }

    @Override
    public String toString() {
        return super.toString() + " " + getLevel() + " GPA=" + String.format("%.2f", calculateGPA());
    }
}
