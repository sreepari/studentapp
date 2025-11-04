package com.studentapp.studentapp;

public class Student {
    private int id;
    private String name;
    private String gender;
    private double grade; // New attribute

    // Constructor with name and gender
    public Student(String name, String gender) {
        this.name = name;
        this.gender = gender;
        this.grade = 0.0;
    }

    // Constructor with name, gender and grade
    public Student(String name, String gender, double grade) {
        this.name = name;
        this.gender = gender;
        this.grade = grade;
    }

    // Constructor with all fields
    public Student(int id, String name, String gender, double grade) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.grade = grade;
    }

    // Original constructor for backward compatibility
    public Student(int id, String name, String gender) {
        this(id, name, gender, 0.0);
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public double getGrade() { return grade; }
    public void setGrade(double grade) { this.grade = grade; }

    @Override
    public String toString() {
        return name + " (" + gender + ") - Grade: " + grade;
    }
}