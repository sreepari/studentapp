package com.studentapp.studentapp;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.PrintStream;
import java.io.OutputStream;

public class Main extends Application {
    // Set to true to show console output in the application
    private boolean showConsole = true;

    @Override
    public void start(Stage stage) throws IOException {
        System.out.println("Starting application...");

        // Load the main FXML
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("student.fxml"));

        // Create BorderPane as root to potentially add console at bottom
        BorderPane root = new BorderPane();
        root.setCenter(fxmlLoader.load());

        // Create console area if enabled
        if (showConsole) {
            TextArea consoleOutput = createConsoleArea();
            root.setBottom(consoleOutput);
        }

        // Configure and show the stage
        Scene scene = new Scene(root, 600, showConsole ? 600 : 400);
        stage.setTitle("Student Management");
        stage.setScene(scene);

        // Print active database info before showing window
        System.out.println("Database URL: jdbc:mysql://localhost:3306/student");
        System.out.println("JavaFX Version: " + System.getProperty("javafx.version"));

        stage.show();

        // Log after window is shown
        System.out.println("Application window displayed");
    }

    private TextArea createConsoleArea() {
        // Create console TextArea
        TextArea consoleOutput = new TextArea();
        consoleOutput.setEditable(false);
        consoleOutput.setPrefHeight(200);
        consoleOutput.setStyle("-fx-font-family: monospace;");

        // Redirect System.out to TextArea
        Console console = new Console(consoleOutput);
        System.setOut(new PrintStream(console, true));

        return consoleOutput;
    }

    // Console class to redirect output to TextArea
    private static class Console extends OutputStream {
        private TextArea output;
        private StringBuilder buffer = new StringBuilder();

        public Console(TextArea textArea) {
            this.output = textArea;
        }

        @Override
        public void write(int b) {
            // Append character to buffer
            buffer.append((char)b);

            // If newline or carriage return, flush buffer to TextArea
            if (b == '\n' || b == '\r') {
                final String text = buffer.toString();
                Platform.runLater(() -> {
                    output.appendText(text);
                    // Auto-scroll to bottom
                    output.setScrollTop(Double.MAX_VALUE);
                });
                buffer.setLength(0);
            }
        }
    }

    public static void main(String[] args) {
        // Enable these properties for additional JavaFX debug info
        System.setProperty("javafx.verbose", "true");
        System.setProperty("prism.verbose", "true");

        launch();
    }
}