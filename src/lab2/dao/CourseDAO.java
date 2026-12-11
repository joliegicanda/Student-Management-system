package lab2.dao;

import lab1.Course;
import lab1.Instructor;
import lab2.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CourseDAO implements Dao<Course> {
    private static final String COLUMNS = "id, code, title, credits, instructor_name";

    @Override
    public void add(Course course) throws SQLException {
        String sql = "INSERT INTO courses (code, title, credits, instructor_name) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, course);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) course.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Optional<Course> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM courses WHERE id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs, new HashMap<>())) : Optional.empty();
            }
        }
    }

    @Override
    public List<Course> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM courses ORDER BY id";
        List<Course> courses = new ArrayList<>();
        Map<String, Instructor> instructors = new HashMap<>(); // one Instructor object per name
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) courses.add(map(rs, instructors));
        }
        return courses;
    }

    @Override
    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE courses SET code = ?, title = ?, credits = ?, instructor_name = ? WHERE id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, course);
            ps.setInt(5, course.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void bind(PreparedStatement ps, Course course) throws SQLException {
        ps.setString(1, course.getCode());
        ps.setString(2, course.getTitle());
        ps.setInt(3, course.getCredits());
        ps.setString(4, course.getInstructor() == null ? null : course.getInstructor().getName());
    }

    private static Course map(ResultSet rs, Map<String, Instructor> instructors) throws SQLException {
        String teacher = rs.getString("instructor_name");
        Instructor instructor = teacher == null ? null : instructors.computeIfAbsent(teacher, Instructor::new);
        return new Course(rs.getInt("id"), rs.getString("code"), rs.getString("title"),
                rs.getInt("credits"), instructor);
    }
}
