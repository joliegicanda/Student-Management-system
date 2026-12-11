package lab2;

import lab1.Course;
import lab1.Instructor;
import lab1.Student;
import lab2.dao.CourseDAO;
import lab2.dao.EnrollmentDAO;
import lab2.dao.StudentDAO;

import java.sql.SQLException;
import java.util.List;

public class Lab2 {

    public static void main(String[] args) {
        StudentDAO studentDao = new StudentDAO();
        CourseDAO courseDao = new CourseDAO();
        EnrollmentDAO enrollmentDao = new EnrollmentDAO();

        String tag = Long.toString(System.currentTimeMillis() % 1_000_000);
        Student ada = Student.create("UNDERGRADUATE", 0, "Ada Demo", "ada" + tag + "@uni.edu");
        Student alan = Student.create("GRADUATE", 0, "Alan Demo", "alan" + tag + "@uni.edu");
        Course course = new Course(0, "DEMO" + tag, "Demo Databases", 3, new Instructor("Dr. Demo"));

        try {
            // 1. Create tables and sample data if not already present
            DatabaseSetup.insertSampleData();

            // 2. Insert demo student and course records
            System.out.println("== INSERT student / course ==");
            studentDao.add(ada);
            studentDao.add(alan);
            courseDao.add(course);
            System.out.println(ada);
            System.out.println(alan);
            System.out.println(course);

            // 3. List all courses
            System.out.println("\n== LIST courses ==");
            courseDao.findAll().forEach(System.out::println);

            // 4. Update a student's name
            System.out.println("\n== UPDATE student ==");
            ada.setName("Ada Lovelace-Demo");
            boolean updated = studentDao.update(ada);
            System.out.println("updated: " + updated + " -> " + studentDao.findById(ada.getId()).orElseThrow());

            // 5. Enroll students and update grade
            System.out.println("\n== ENROLL + UPDATE grade ==");
            enrollmentDao.enroll(ada.getId(), course.getId());
            enrollmentDao.enroll(alan.getId(), course.getId());
            enrollmentDao.updateGrade(ada.getId(), course.getId(), 78.5);
            System.out.println("grade updated: " + enrollmentDao.updateGrade(ada.getId(), course.getId(), 82.0));

            // 6. Join students with courses
            System.out.println("\n== JOIN: students with their courses ==");
            for (Student s : enrollmentDao.findStudentsWithCourses()) {
                if (!s.getEmail().endsWith(tag + "@uni.edu")) {
                    continue;
                }
                System.out.println(s);
                s.getGrades().forEach((c, g) ->
                        System.out.println("    " + c.getCode() + " grade=" + g));
            }

            // 7. Test PreparedStatement against SQL injection
            System.out.println("\n== PreparedStatement vs SQL injection ==");
            String attack = "x'; DROP TABLE students; --";
            List<Student> found = studentDao.searchByName(attack);
            System.out.println("search for \"" + attack + "\" -> " + found.size() + " result(s)");
            System.out.println("students table still exists, rows: " + studentDao.findAll().size());

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanup(studentDao, courseDao, ada, alan, course);
        }
    }

    private static void cleanup(StudentDAO studentDao, CourseDAO courseDao,
                                Student ada, Student alan, Course course) {
        try {
            System.out.println("\n== DELETE demo rows ==");
            for (Student s : List.of(ada, alan)) {
                if (s.getId() != 0) {
                    System.out.println("deleted student " + s.getId() + ": " + studentDao.delete(s.getId()));
                }
            }
            if (course.getId() != 0) {
                System.out.println("deleted course " + course.getId() + ": " + courseDao.delete(course.getId()));
            }
        } catch (SQLException e) {
            System.err.println("Cleanup failed: " + e.getMessage());
        }
    }
}