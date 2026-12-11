package lab2.dao;

import lab1.Student;
import lab2.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


public class StudentDAO implements Dao<Student> {

    @Override
    public void add(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, email, level) VALUES (?, ?, ?) RETURNING id";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getLevel());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
        }
    }

    @Override
    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT id, name, email, level FROM students WHERE id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, name, email, level FROM students ORDER BY id";
        List<Student> students = new ArrayList<>();
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) students.add(map(rs));
        }
        return students;
    }

    public List<Student> searchByName(String text) throws SQLException {
        String sql = "SELECT id, name, email, level FROM students WHERE LOWER(name) LIKE ? ORDER BY id";
        List<Student> students = new ArrayList<>();
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + text.toLowerCase(Locale.ROOT) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) students.add(map(rs));
            }
        }
        return students;
    }

    @Override
    public boolean update(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, level = ? WHERE id = ?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getLevel());
            ps.setInt(4, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Student map(ResultSet rs) throws SQLException {
        return Student.create(rs.getString("level"), rs.getInt("id"), rs.getString("name"), rs.getString("email"));
    }
}
