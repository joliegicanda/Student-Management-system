package lab1;

import java.util.List;
import java.util.Map;
import java.util.Set;


public class Lab1 {

    public static void main(String[] args) {
        UniversityRegistry uni = new UniversityRegistry();

        // --- Exercise 1.1: classes with inheritance + encapsulation ---
        Student ayanda = uni.addStudent("UNDERGRADUATE", "Ayanda Nkosi", "ayanda@uni.edu");
        Student ben = uni.addStudent("GRADUATE", "Ben Carter", "ben@uni.edu");
        Student chloe = uni.addStudent("UNDERGRADUATE", "Chloe Dlamini", "chloe@uni.edu");
        Instructor smith = uni.addInstructor("Dr. Smith", "smith@uni.edu");
        Instructor naidoo = uni.addInstructor("Prof. Naidoo", "naidoo@uni.edu");
        Course java = uni.addCourse("cs101", "Java Programming", 4);
        Course db = uni.addCourse("cs201", "Databases", 3);
        Course algo = uni.addCourse("cs301", "Algorithms", 3);

        uni.assignInstructor(smith, java);
        uni.assignInstructor(smith, algo);
        uni.assignInstructor(naidoo, db);

        uni.enroll(ayanda.getId(), java.getId());
        uni.enroll(ayanda.getId(), db.getId());
        uni.enroll(ben.getId(), db.getId());
        uni.enroll(ben.getId(), algo.getId());
        uni.enroll(chloe.getId(), java.getId());
        uni.enroll(chloe.getId(), java.getId());

        ayanda.recordGrade(java, 85);
        ayanda.recordGrade(db, 72);
        ben.recordGrade(db, 85);
        ben.recordGrade(algo, 72);
        chloe.recordGrade(java, 45);

        System.out.println("== Students (toString + polymorphic calculateGPA) ==");
        uni.getStudents().forEach(System.out::println);

        System.out.println("\n== Same marks (85 and 72), different grading scale ==");
        Student u = new UndergraduateStudent(100, "Demo Undergrad", "u@uni.edu");
        Student g = new GraduateStudent(101, "Demo Grad", "g@uni.edu");
        Course demoA = new Course(900, "DEMO1", "Demo course A", 4, null); // not part of the registry
        Course demoB = new Course(901, "DEMO2", "Demo course B", 3, null);
        for (Student s : List.of(u, g)) {
            s.enroll(demoA);
            s.enroll(demoB);
            s.recordGrade(demoA, 85);
            s.recordGrade(demoB, 72);
            System.out.printf("%-14s %-13s GPA = %.2f%n", s.getName(), s.getLevel(), s.calculateGPA());
        }

        System.out.println("\n== Course rosters (Map<String, Set<Student>>) ==");
        for (Map.Entry<String, Set<Student>> e : uni.getCourseRosters().entrySet()) {
            System.out.println(e.getKey() + " -> " + e.getValue().stream().map(Person::getName).toList());
        }

        System.out.println("\n== Instructor assignments (Map<Instructor, List<Course>>) ==");
        uni.getInstructorAssignments().forEach((i, list) ->
                System.out.println(i.getName() + " -> " + list.stream().map(Course::getCode).toList()));

        System.out.println("\n== Students by level ==");
        uni.getStudentsByLevel().forEach((level, list) ->
                System.out.println(level + " -> " + list.stream().map(Person::getName).toList()));

        System.out.println("\n== GPA ranking ==");
        int rank = 1;
        for (Student s : uni.getRanking()) {
            System.out.printf("%d. %s (%.2f)%n", rank++, s.getName(), s.calculateGPA());
        }

        System.out.println("\n== Search (generic helper) ==");
        System.out.println("students matching 'an': " + uni.searchStudents("an").stream().map(Person::getName).toList());
        System.out.println("instructors matching 'smith': " + uni.searchInstructors("smith").stream().map(Person::getName).toList());

        System.out.println("\n== Encapsulation: invalid data is rejected ==");
        try {
            ayanda.setEmail("not-an-email");
        } catch (IllegalArgumentException e) {
            System.out.println("rejected -> " + e.getMessage());
        }
    }
}
