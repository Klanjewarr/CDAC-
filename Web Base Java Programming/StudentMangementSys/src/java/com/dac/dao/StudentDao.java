package com.dac.dao;

import com.dac.dbUtil.DBUtil;
import com.dac.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    // 1. CREATE: Insert a new student
    public void saveStud(Student stud) {
        String sql = "INSERT INTO students (name, email, city) VALUES (?, ?, ?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, stud.getName());
            pst.setString(2, stud.getEmail());
            pst.setString(3, stud.getCity());

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Student Registered");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 2. READ ALL: Fetch all students for the main table
    public List<Student> getAllStuds() {
        List<Student> studs = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                studs.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("city")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return studs;
    }

    // 3. READ ONE: Fetch one student by id (used to pre-fill the Edit form)
    public Student getStud(int id) {
        Student student = null;
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    student = new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("city")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return student;
    }

    // 4. UPDATE: Modify an existing student's details
    public void updateStud(Student stud) {
        String sql = "UPDATE students SET name = ?, email = ?, city = ? WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, stud.getName());
            pst.setString(2, stud.getEmail());
            pst.setString(3, stud.getCity());
            pst.setInt(4, stud.getId());

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Student Updated");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 5. DELETE: Remove a student by id
    public void deleteStud(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Student Deleted");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}