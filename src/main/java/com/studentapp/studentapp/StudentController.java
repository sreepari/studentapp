package com.studentapp.studentapp;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.Initializable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.net.URL;
import java.util.*;

public class StudentController implements Initializable {
    @FXML
    private ListView<Student> lvStudents;
    @FXML
    private TextField txtName;
    @FXML
    private ComboBox<String> cmbGender;
    @FXML
    private TextField txtGrade;
    @FXML
    private TextField txtAverage;
    @FXML
    private Button btnAdd;
    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;
    @FXML
    private Button btnDelete;

    private DBManager manager;
    private Student currentStudent;
    private boolean isEditing = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("StudentController initializing...");

        try {
            // Initialize gender values
            List<String> gvalues = new ArrayList<>();
            gvalues.add("Male");
            gvalues.add("Female");
            ObservableList<String> gender = FXCollections.observableArrayList(gvalues);
            cmbGender.setItems(gender);

            // Initialize database manager
            manager = new DBManager();

            // Load students
            fetchStudents();

        } catch (Exception e) {
            System.out.println("Error in initialize: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", null, "Initialization failed: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void fetchStudents() {
        try {
            // Load students from database
            List<Student> dbStudents = manager.loadStudents();

            if (dbStudents == null || dbStudents.isEmpty()) {
                // Use default data if database is empty
                dbStudents = new ArrayList<>();
                dbStudents.add(new Student(1, "Test Student 1", "Male", 15.5));
                dbStudents.add(new Student(2, "Test Student 2", "Female", 17.0));
            }

            // Sort students by grade (descending)
            dbStudents.sort((s1, s2) -> Double.compare(s2.getGrade(), s1.getGrade()));

            ObservableList<Student> students = FXCollections.observableArrayList(dbStudents);

            // Set cell factory to display student name and grade
            lvStudents.setCellFactory(param -> new ListCell<Student>() {
                @Override
                protected void updateItem(Student item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getName() + " - Grade: " + item.getGrade());
                    }
                }
            });

            lvStudents.setItems(students);

            // Add selection listener
            lvStudents.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                displayStudentDetails(newValue);
            });

            // Select first item by default
            if (!students.isEmpty()) {
                lvStudents.getSelectionModel().select(0);
            }

            // Calculate and display average grade
            updateAverageGrade();

        } catch (Exception e) {
            System.out.println("Error fetching students: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", null, "Could not load student data: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void updateAverageGrade() {
        List<Student> students = lvStudents.getItems();
        if (students.isEmpty()) {
            txtAverage.setText("0.0");
            return;
        }

        double sum = 0.0;
        for (Student s : students) {
            sum += s.getGrade();
        }
        double average = sum / students.size();
        txtAverage.setText(String.format("%.2f", average));
    }

    @FXML
    public void onNew() {
        isEditing = false;
        currentStudent = null;
        lvStudents.getSelectionModel().clearSelection();
        txtName.setText("");
        cmbGender.setValue(null);
        txtGrade.setText("");
        txtName.requestFocus();
    }

    @FXML
    public void onCancel() {
        if (!lvStudents.getItems().isEmpty()) {
            lvStudents.getSelectionModel().selectFirst();
        } else {
            clearFields();
        }
    }

    @FXML
    public void onSave() {
        try {
            // Validate input
            String name = txtName.getText().trim();
            String gender = cmbGender.getValue();
            String gradeText = txtGrade.getText().trim();

            if (name.isEmpty()) {
                showAlert("Error", null, "Name is required", Alert.AlertType.ERROR);
                txtName.requestFocus();
                return;
            }

            if (gender == null || gender.isEmpty()) {
                showAlert("Error", null, "Gender is required", Alert.AlertType.ERROR);
                cmbGender.requestFocus();
                return;
            }

            double grade;
            try {
                grade = Double.parseDouble(gradeText);
                if (grade < 0 || grade > 20) {
                    showAlert("Error", null, "Grade must be between 0 and 20", Alert.AlertType.ERROR);
                    txtGrade.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Error", null, "Please enter a valid number for grade", Alert.AlertType.ERROR);
                txtGrade.requestFocus();
                return;
            }

            try {
                if (isEditing && currentStudent != null) {
                    // Update existing student
                    currentStudent.setName(name);
                    currentStudent.setGender(gender);
                    currentStudent.setGrade(grade);
                    manager.updateStudent(currentStudent);
                    showAlert("Success", null, "Student updated successfully", Alert.AlertType.INFORMATION);
                } else {
                    // Add new student
                    Student newStudent = new Student(name, gender, grade);
                    manager.addStudent(newStudent);
                    showAlert("Success", null, "Student added successfully", Alert.AlertType.INFORMATION);
                }

                // Refresh the list
                fetchStudents();

            } catch (Exception e) {
                showAlert("Error", null, e.getMessage(), Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showAlert("Error", null, "Error saving student: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onDelete() {
        Student selectedStudent = lvStudents.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            showAlert("Error", null, "Please select a student to delete", Alert.AlertType.ERROR);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Are you sure you want to delete " + selectedStudent.getName() + "?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                manager.deleteStudent(selectedStudent.getId());
                showAlert("Success", null, "Student deleted successfully", Alert.AlertType.INFORMATION);
                fetchStudents();
            } catch (Exception e) {
                showAlert("Error", null, "Error deleting student: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void displayStudentDetails(Student selectedStudent) {
        currentStudent = selectedStudent;
        isEditing = (selectedStudent != null);

        if (selectedStudent != null) {
            txtName.setText(selectedStudent.getName());
            cmbGender.setValue(selectedStudent.getGender());
            txtGrade.setText(String.valueOf(selectedStudent.getGrade()));
        } else {
            clearFields();
        }
    }

    private void clearFields() {
        txtName.setText("");
        cmbGender.setValue(null);
        txtGrade.setText("");
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}