module com.studentapp.studentapp {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;


    opens com.studentapp.studentapp to javafx.fxml;
    exports com.studentapp.studentapp;
}