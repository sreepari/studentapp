package com.studentapp.studentapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBManager {
    // Database connection parameters
    private final String URL = "jdbc:mysql://localhost:3306/student?serverTimezone=Europe%2FParis";
    private final String USER = "student";
    private final String PASSWORD = "student";

    public Connection Connector() {
        try {
            System.out.println("Connecting to database: " + URL);
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connection successful");
            return connection;
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void close(Connection myConn, Statement myStmt, ResultSet myRs) {
        try {
            if (myStmt != null) myStmt.close();
            if (myRs != null) myRs.close();
            if (myConn != null) myConn.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Student> loadStudents() {
        List<Student> studentAll = new ArrayList<>();
        Connection myConn = this.Connector();
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            if (myConn == null) {
                System.out.println("Cannot load students - database connection failed");
                return studentAll;
            }

            myStmt = myConn.createStatement();
            String sql = "SELECT * FROM studenttable ORDER BY grade DESC"; // Added ORDER BY for grade
            System.out.println("Executing query: " + sql);

            myRs = myStmt.executeQuery(sql);
            System.out.println("Query executed successfully");

            while (myRs.next()) {
                Student s = new Student(
                        myRs.getInt("id"),
                        myRs.getString("name"),
                        myRs.getString("gender"),
                        myRs.getDouble("grade") // Added grade
                );
                studentAll.add(s);
                System.out.println("Loaded student: " + s);
            }

            this.close(myConn, myStmt, myRs);
            return studentAll;
        } catch (SQLException e) {
            System.out.println("Error loading students: " + e.getMessage());
            e.printStackTrace();
        }
        return studentAll;
    }

    public void addStudent(Student student) {
        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = this.Connector();
            if (myConn == null) {
                System.out.println("Cannot add student - database connection failed");
                return;
            }

            // Check if name is unique
            PreparedStatement checkStmt = myConn.prepareStatement("SELECT COUNT(*) FROM studenttable WHERE name = ?");
            checkStmt.setString(1, student.getName());
            ResultSet checkRs = checkStmt.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                throw new SQLException("Student name must be unique");
            }

            String sql = "INSERT INTO studenttable (name, gender, grade) VALUES (?, ?, ?)"; // Added grade
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, student.getName());
            myStmt.setString(2, student.getGender());
            myStmt.setDouble(3, student.getGrade()); // Added grade
            myStmt.execute();
            System.out.println("Student added: " + student.getName());
        } catch (Exception e) {
            System.out.println("Error adding student: " + e.getMessage());
            throw new RuntimeException("Error adding student: " + e.getMessage());
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    public void updateStudent(Student student) {
        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = this.Connector();
            if (myConn == null) {
                System.out.println("Cannot update student - database connection failed");
                return;
            }

            // Check if name is unique (except for this student)
            PreparedStatement checkStmt = myConn.prepareStatement(
                    "SELECT COUNT(*) FROM studenttable WHERE name = ? AND id != ?");
            checkStmt.setString(1, student.getName());
            checkStmt.setInt(2, student.getId());
            ResultSet checkRs = checkStmt.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                throw new SQLException("Student name must be unique");
            }

            String sql = "UPDATE studenttable SET name = ?, gender = ?, grade = ? WHERE id = ?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, student.getName());
            myStmt.setString(2, student.getGender());
            myStmt.setDouble(3, student.getGrade());
            myStmt.setInt(4, student.getId());
            int rowsAffected = myStmt.executeUpdate();
            System.out.println("Student updated: " + student.getName() + ", rows affected: " + rowsAffected);
        } catch (Exception e) {
            System.out.println("Error updating student: " + e.getMessage());
            throw new RuntimeException("Error updating student: " + e.getMessage());
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    public void deleteStudent(int studentId) {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = this.Connector();
            if (myConn == null) {
                System.out.println("Cannot delete student - database connection failed");
                return;
            }

            String sql = "DELETE FROM studenttable WHERE id = ?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, studentId);
            int rowsAffected = myStmt.executeUpdate();
            System.out.println("Student deleted, ID: " + studentId + ", rows affected: " + rowsAffected);
        } catch (Exception e) {
            System.out.println("Error deleting student: " + e.getMessage());
            throw new RuntimeException("Error deleting student: " + e.getMessage());
        } finally {
            close(myConn, myStmt, null);
        }
    }
}