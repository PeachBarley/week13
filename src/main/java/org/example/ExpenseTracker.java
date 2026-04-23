package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;

public class ExpenseTracker extends Application {

    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private Label statusLabel;
    private TextArea summaryArea;
    private final String fileName = "expenses.txt";

    @Override
    public void start(Stage stage) {

        categoryField = new TextField();
        amountField = new TextField();
        noteField = new TextField();

        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(20));
        gridPane.add(new Label("Category:"), 0, 0);
        gridPane.add(categoryField, 1, 0);
        gridPane.add(new Label("Amount:"), 0, 1);
        gridPane.add(amountField, 1, 1);
        gridPane.add(new Label("Note:"), 0, 2);
        gridPane.add(noteField, 1, 2);

        Button addButton = new Button("Add Expense");
        Button showButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        statusLabel = new Label();

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(180);

        addButton.setOnAction(e -> addExpense());
        showButton.setOnAction(e -> showSummary());
        clearButton.setOnAction(e -> clearFields());

        VBox vBox = new VBox(12);
        vBox.setPadding(new Insets(20));
        vBox.getChildren().addAll(gridPane, addButton, showButton, clearButton, statusLabel, summaryArea);

        Scene scene = new Scene(vBox, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String note = noteField.getText().trim();

        if(category.isEmpty() || amountText.isEmpty()) {
            statusLabel.setText("Category and amount cannot be empty");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        }catch(NumberFormatException e) {
            statusLabel.setText("Amount must be a number");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try(BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, true))) {
            bw.write(category + "|" + amount + "|" + note);
            bw.newLine();
            statusLabel.setText("Saved!");
            statusLabel.setStyle("-fx-text-fill: green;");
        }catch(IOException e) {
            statusLabel.setText("Error");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void showSummary() {
        StringBuilder stringBuilder = new StringBuilder();
        double total = 0;

        try(BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;

            while((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                if(parts.length >= 3) {
                    String category = parts[0];
                    double amount = Double.parseDouble(parts[1]);
                    String note = parts[2];
                    total += amount;

                    if(note.isEmpty()) {
                        stringBuilder.append(String.format("%s --- $%.2f%n", category, amount));
                    }else {
                        stringBuilder.append(String.format("%s --- $%.2f (%s)%n", category, amount, note));
                    }
                }
            }

            stringBuilder.append(String.format("Total: $%.2f", total));
            summaryArea.setText(stringBuilder.toString());
        }catch(FileNotFoundException e) {
            summaryArea.setText("");
            statusLabel.setText("File not found");
            statusLabel.setStyle("-fx-text-fill: red;");
        }catch(IOException | NumberFormatException e) {
            statusLabel.setText("Error reading expenses");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("");
    }

    public static void main(String[] args) {
        launch(args);
    }
}