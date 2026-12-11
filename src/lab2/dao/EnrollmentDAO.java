package lab2.dao;

import lab1.Course;
import lab1.Instructor;
import lab1.Student;
import lab2.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EnrollmentDAO {

    public void enroll(int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }


    public boolean updateGrade(int studentId, int courseId, Double grade) throws SQLException {
        String sql = "UPDATE enrollments SET grade = ? WHERE student_id = ? AND course_id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (grade == null) ps.setNull(1, Types.NUMERIC); else ps.setDouble(1, grade);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean unenroll(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Student> findStudentsWithCourses() throws SQLException {
        String sql = """
                SELECT s.id AS student_id, s.name, s.email, s.level,
                       c.id AS course_id, c.code, c.title, c.credits, c.instructor_name,
                       e.grade
                FROM students s
                LEFT JOIN enrollments e ON e.student_id = s.id
                LEFT JOIN courses c     ON c.id = e.course_id
                ORDER BY s.id, c.code
                """;
        Map<Integer, Student> students = new LinkedHashMap<>();
        Map<Integer, Course> courses = new HashMap<>();
        Map<String, Instructor> instructors = new HashMap<>();

        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int studentId = rs.getInt("student_id");
                Student student = students.get(studentId);
                if (student == null) {
                    student = Student.create(rs.getString("level"), studentId,
                            rs.getString("name"), rs.getString("email"));
                    students.put(studentId, student);
                }

                int courseId = rs.getInt("course_id");
                if (rs.wasNull()) continue;

                Course course = courses.get(courseId);
                if (course == null) {
                    String teacher = rs.getString("instructor_name");
                    Instructor instructor = teacher == null ? null : instructors.computeIfAbsent(teacher, Instructor::new);
                    course = new Course(courseId, rs.getString("code"), rs.getString("title"),
                            rs.getInt("credits"), instructor);
                    courses.put(courseId, course);
                }

                student.enroll(course);
                BigDecimal grade = rs.getBigDecimal("grade");
                if (grade != null) student.recordGrade(course, grade.doubleValue());
            }
        }
        return new ArrayList<>(students.values());
    }
}
