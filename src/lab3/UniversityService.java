package lab3;

import lab1.Course;
import lab1.Instructor;
import lab1.Student;
import lab2.dao.CourseDAO;
import lab2.dao.EnrollmentDAO;
import lab2.dao.StudentDAO;
import lab3.exception.DataAccessException;
import lab3.exception.DuplicateEntryException;
import lab3.exception.NotFoundException;
import lab3.exception.UniversityException;
import lab3.exception.ValidationException;

import java.sql.SQLException;
import java.util.List;


public class UniversityService {
    private final StudentDAO students;
    private final CourseDAO courses;
    private final EnrollmentDAO enrollments;

    public UniversityService() { this(new StudentDAO(), new CourseDAO(), new EnrollmentDAO()); }

    public UniversityService(StudentDAO students, CourseDAO courses, EnrollmentDAO enrollments) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
    }



    public Student addStudent(String name, String email, String level) {
        Student student;
        try {
            student = Student.create(level, 0, name, email);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage(), e);
        }
        db(() -> students.add(student));
        return student;
    }

    public List<Student> listStudents() { return db(students::findAll); }

    public void removeStudent(int id) {
        if (!db(() -> students.delete(id))) throw new NotFoundException("There is no student with id " + id + ".");
    }



    public Course addCourse(String code, String title, int credits, String instructorName) {
        Course course;
        try {
            Instructor instructor = instructorName == null || instructorName.isBlank()
                    ? null : new Instructor(instructorName);
            course = new Course(0, code, title, credits, instructor);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage(), e);
        }
        db(() -> courses.add(course));
        return course;
    }

    public List<Course> listCourses() { return db(courses::findAll); }

    public void removeCourse(int id) {
        if (!db(() -> courses.delete(id))) throw new NotFoundException("There is no course with id " + id + ".");
    }


    public void enroll(int studentId, int courseId) {
        requireStudent(studentId);
        requireCourse(courseId);
        db(() -> enrollments.enroll(studentId, courseId));
    }

    public void updateGrade(int studentId, int courseId, double grade) {
        if (Double.isNaN(grade) || grade < 0 || grade > 100) {
            throw new ValidationException("Grade must be a number between 0 and 100.");
        }
        if (!db(() -> enrollments.updateGrade(studentId, courseId, grade))) {
            throw new NotFoundException("Student " + studentId + " is not enrolled in course " + courseId + ".");
        }
    }

    public void unenroll(int studentId, int courseId) {
        if (!db(() -> enrollments.unenroll(studentId, courseId))) {
            throw new NotFoundException("Student " + studentId + " is not enrolled in course " + courseId + ".");
        }
    }

    public List<Student> studentsWithCourses() { return db(enrollments::findStudentsWithCourses); }



    private void requireStudent(int id) {
        if (db(() -> students.findById(id)).isEmpty()) throw new NotFoundException("There is no student with id " + id + ".");
    }

    private void requireCourse(int id) {
        if (db(() -> courses.findById(id)).isEmpty()) throw new NotFoundException("There is no course with id " + id + ".");
    }

    @FunctionalInterface
    private interface SqlAction<T> { T run() throws SQLException; }

    @FunctionalInterface
    private interface SqlVoidAction { void run() throws SQLException; }

    private void db(SqlVoidAction action) {
        db(() -> { action.run(); return null; });
    }

    private <T> T db(SqlAction<T> action) {
        try {
            return action.run();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    static UniversityException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String text = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        return switch (state) {
            case "23505" -> new DuplicateEntryException(describeDuplicate(text), e);
            case "23503" -> new NotFoundException("The student or course you referred to does not exist.", e);
            case "23514", "23502" -> new ValidationException("The database rejected the value (a required or out-of-range field).", e);
            case "42P01" -> new DataAccessException("The database tables are missing - run sql/schema.sql first.", e);
            default -> {
                if (state.startsWith("22")) {
                    yield new ValidationException("A value is too long or has the wrong format.", e);
                }
                if (state.startsWith("08") || state.startsWith("28")) {
                    yield new DataAccessException("Cannot connect to the database. Is PostgreSQL running and are "
                            + "the details in db.properties correct?", e);
                }
                yield new DataAccessException("Database error: " + e.getMessage(), e);
            }
        };
    }

    private static String describeDuplicate(String sqlMessage) {
        if (sqlMessage.contains("email")) return "A student with that e-mail address already exists.";
        if (sqlMessage.contains("code")) return "A course with that code already exists.";
        if (sqlMessage.contains("student_id")) return "That student is already enrolled in that course.";
        return "That entry already exists.";
    }
}
