package lab1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;


public class UniversityRegistry {
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private final Set<Instructor> instructors = new LinkedHashSet<>();
    private int nextStudentId = 1;
    private int nextCourseId = 1;
    private int nextInstructorId = 1;


    public Student addStudent(String level, String name, String email) {
        Student s = Student.create(level, nextStudentId++, name, email);
        students.put(s.getId(), s);
        return s;
    }

    public Instructor addInstructor(String name, String email) {
        Instructor i = new Instructor(nextInstructorId++, name, email);
        instructors.add(i);
        return i;
    }

    public Course addCourse(String code, String title, int credits) {
        Course c = new Course(nextCourseId++, code, title, credits, null);
        courses.put(c.getId(), c);
        return c;
    }


    public void assignInstructor(Instructor instructor, Course course) {
        if (!instructors.contains(instructor)) throw new IllegalArgumentException("Unknown instructor.");
        course.setInstructor(instructor);
    }

    public void enroll(int studentId, int courseId) {
        Student s = students.get(studentId);
        Course c = courses.get(courseId);
        if (s == null) throw new IllegalArgumentException("No student with id " + studentId);
        if (c == null) throw new IllegalArgumentException("No course with id " + courseId);
        s.enroll(c);
    }


    public Collection<Student> getStudents() { return Collections.unmodifiableCollection(students.values()); }

    public Collection<Course> getCourses() { return Collections.unmodifiableCollection(courses.values()); }

    public Map<String, Set<Student>> getCourseRosters() {
        Map<String, Set<Student>> rosters = new TreeMap<>();
        for (Course c : courses.values()) rosters.put(c.getCode(), c.getRoster());
        return rosters;
    }

    public Map<Instructor, List<Course>> getInstructorAssignments() {
        Map<Instructor, List<Course>> result = new LinkedHashMap<>();
        for (Instructor i : instructors) result.put(i, i.getCourses());
        return result;
    }

    public Map<String, List<Student>> getStudentsByLevel() {
        return students.values().stream()
                .collect(Collectors.groupingBy(Student::getLevel, TreeMap::new, Collectors.toList()));
    }

    public List<Student> getRanking() {
        List<Student> ranking = new ArrayList<>(students.values());
        ranking.sort(Comparator.comparingDouble(Student::calculateGPA).reversed()
                .thenComparing(Student::getName));
        return ranking;
    }

    public List<Student> searchStudents(String text) { return search(students.values(), text); }

    public List<Instructor> searchInstructors(String text) { return search(instructors, text); }

    private static <T extends Person> List<T> search(Collection<T> people, String text) {
        String needle = text.toLowerCase(Locale.ROOT);
        return people.stream()
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }
}
