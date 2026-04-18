package com.srms.dao;

import com.srms.db.DatabaseManager;
import com.srms.model.Grade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeDAO {

    private static final String SELECT_WITH_JOINS =
            "SELECT g.id, g.student_id, g.course_id, g.grade, g.semester, " +
            "s.name AS student_name, c.code AS course_code, c.name AS course_name " +
            "FROM grades g " +
            "JOIN students s ON g.student_id = s.id " +
            "JOIN courses  c ON g.course_id  = c.id ";

    private Connection conn() throws SQLException {
        return DatabaseManager.getInstance().getConnection();
    }

    public Grade create(Grade grade) throws SQLException {
        String sql = "INSERT INTO grades (student_id, course_id, grade, semester) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, grade.getStudentId());
            ps.setInt(2, grade.getCourseId());
            ps.setString(3, grade.getGrade());
            ps.setString(4, grade.getSemester());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) grade.setId(keys.getInt(1));
            }
        }
        return grade;
    }

    public List<Grade> findAll() throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + "ORDER BY s.name, g.semester";
        try (Statement stmt = conn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<Grade> findById(int id) throws SQLException {
        String sql = SELECT_WITH_JOINS + "WHERE g.id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Grade> findByStudent(int studentId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + "WHERE g.student_id = ? ORDER BY g.semester";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Grade> findByCourse(int courseId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = SELECT_WITH_JOINS + "WHERE g.course_id = ? ORDER BY s.name";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(Grade grade) throws SQLException {
        String sql = "UPDATE grades SET grade=?, semester=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, grade.getGrade());
            ps.setString(2, grade.getSemester());
            ps.setInt(3, grade.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM grades WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public double calculateGPA(int studentId) throws SQLException {
        String sql = "SELECT grade FROM grades WHERE student_id = ?";
        double total = 0;
        int count = 0;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double points = gradeToPoints(rs.getString("grade"));
                    if (points >= 0) { total += points; count++; }
                }
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    private double gradeToPoints(String grade) {
        return switch (grade.toUpperCase()) {
            case "A+", "A"  -> 4.0;
            case "A-"       -> 3.7;
            case "B+"       -> 3.3;
            case "B"        -> 3.0;
            case "B-"       -> 2.7;
            case "C+"       -> 2.3;
            case "C"        -> 2.0;
            case "C-"       -> 1.7;
            case "D+"       -> 1.3;
            case "D"        -> 1.0;
            case "F"        -> 0.0;
            default         -> -1;
        };
    }

    private Grade map(ResultSet rs) throws SQLException {
        Grade g = new Grade(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("course_id"),
                rs.getString("grade"),
                rs.getString("semester")
        );
        g.setStudentName(rs.getString("student_name"));
        g.setCourseCode(rs.getString("course_code"));
        g.setCourseName(rs.getString("course_name"));
        return g;
    }
}
