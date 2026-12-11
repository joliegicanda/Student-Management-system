package lab1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Instructor extends Person {
    private final List<Course> courses = new ArrayList<>();

    public Instructor(String name) { this(0, name, null); }

    public Instructor(int id, String name, String email) { super(id, name, email); }

    @Override
    public String getRole() { return "Instructor"; }

    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }

    void addCourse(Course course) {
        if (!courses.contains(course)) courses.add(course);
    }

    void removeCourse(Course course) { courses.remove(course); }

    @Override
    public String toString() { return super.toString() + " teaches " + courses.size() + " course(s)"; }
}
