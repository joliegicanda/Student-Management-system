package lab1;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Course {
    private int id;
    private String code;
    private String title;
    private int credits;
    private Instructor instructor;
    private final Set<Student> roster = new LinkedHashSet<>();

    public Course(int id, String code, String title, int credits, Instructor instructor) {
        this.id = id;
        setCode(code);
        setTitle(title);
        setCredits(credits);
        setInstructor(instructor);
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }

    public final void setCode(String code) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Course code cannot be empty.");
        this.code = code.trim().toUpperCase();
    }

    public String getTitle() { return title; }

    public final void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Course title cannot be empty.");
        this.title = title.trim();
    }

    public int getCredits() { return credits; }

    public final void setCredits(int credits) {
        if (credits <= 0) throw new IllegalArgumentException("Credits must be positive.");
        this.credits = credits;
    }

    public Instructor getInstructor() { return instructor; }

    public final void setInstructor(Instructor newInstructor) {
        if (instructor != null) instructor.removeCourse(this);
        instructor = newInstructor;
        if (newInstructor != null) newInstructor.addCourse(this);
    }

    public Set<Student> getRoster() { return Collections.unmodifiableSet(roster); }

    void addToRoster(Student student) { roster.add(student); }

    void removeFromRoster(Student student) { roster.remove(student); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof Course c && id != 0 && id == c.id;
    }

    @Override
    public int hashCode() { return id == 0 ? System.identityHashCode(this) : Integer.hashCode(id); }

    @Override
    public String toString() {
        return "[" + id + "] " + code + " - " + title + " (" + credits + " credits)"
                + (instructor == null ? "" : ", instructor: " + instructor.getName());
    }
}
