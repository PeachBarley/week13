package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.util.ArrayList;

public class ContactBook extends Application {

    private Stage stage;
    private Scene listScene;
    private Scene addScene;
    private ListView<String> contactListView;
    private ObservableList<String> contactItems;
    private Label listErrorLabel;
    private Label addErrorLabel;
    private TextField nameField;
    private TextField phoneField;
    private TextField emailField;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        buildListScene();
        buildAddScene();
        loadContacts();

        stage.setTitle("Contact Book");
        stage.setScene(listScene);
        stage.show();
    }

    private void buildListScene() {
        contactItems = FXCollections.observableArrayList();
        contactListView = new ListView<>(contactItems);

        Button addNewButton = new Button("Add New");
        Button deleteButton = new Button("Delete Selected");
        Button refreshButton = new Button("Refresh");

        listErrorLabel = new Label();
        listErrorLabel.setStyle("-fx-text-fill: red;");

        addNewButton.setOnAction(e -> {
            clearAddFields();
            addErrorLabel.setText("");
            stage.setScene(addScene);
    });

        deleteButton.setOnAction(e -> deleteSelectedContact());
        refreshButton.setOnAction(e -> loadContacts());

        VBox vBox = new VBox(12);
        vBox.setPadding(new Insets(20));
        vBox.getChildren().addAll(contactListView, addNewButton, deleteButton, refreshButton, listErrorLabel);

        listScene = new Scene(vBox, 480, 380);
    }

    private void buildAddScene() {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20));

        Label nameLabel = new Label("Name:");
        Label phoneLabel = new Label("Phone:");
        Label emailLabel = new Label("Email:");

        nameField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();

        gridPane.add(nameLabel, 0, 0);
        gridPane.add(nameField, 1, 0);
        gridPane.add(phoneLabel, 0, 1);
        gridPane.add(phoneField, 1, 1);
        gridPane.add(emailLabel, 0, 2);
        gridPane.add(emailField, 1, 2);

        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        addErrorLabel = new Label();
        addErrorLabel.setStyle("-fx-text-fill: red;");

        saveButton.setOnAction(e -> saveContact());
        cancelButton.setOnAction(e -> {
            addErrorLabel.setText("");
            stage.setScene(listScene);
        });

        VBox vBox = new VBox(12);
        vBox.setPadding(new Insets(20));
        vBox.getChildren().addAll(gridPane, saveButton, cancelButton, addErrorLabel);

        addScene = new Scene(vBox, 480, 380);
    }

    private void loadContacts() {
        contactItems.clear();
        listErrorLabel.setText("");

        try(BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if(parts.length == 3) {
                    String display = parts[0] + " --- " + parts[1] + "@" + parts[2];
                    contactItems.add(display);
                }
            }
        }catch(IOException e) {
            listErrorLabel.setText("Error reading a file");
        }
    }

    private void saveContact() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if(name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            addErrorLabel.setText("Fields should not be empty");
            return;
        }

        try(BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt", true))) {
            bw.write(name + "|" + phone + "|" + email);
            bw.newLine();

            loadContacts();
            clearAddFields();
            addErrorLabel.setText("");
            stage.setScene(listScene);
        }catch(IOException e) {
            addErrorLabel.setText("Error writing to a file");
        }
    }

    private void deleteSelectedContact() {
        String selected = contactListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            listErrorLabel.setText("Please select a contact to delete");
            return;
        }

        ArrayList<String> remainingLines = new ArrayList<>();
        listErrorLabel.setText("");

        try(BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if(parts.length == 3) {
                    String display = parts[0] + " --- " + parts[1] + "@" + parts[2];
                    if(!display.equals(selected)) {
                        remainingLines.add(line);
                    }
                }
            }
        }catch (IOException e) {
            listErrorLabel.setText("Error reading a file");
            return;
        }

        try(BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt"))) {
            for(String line : remainingLines) {
                bw.write(line);
                bw.newLine();
            }
            loadContacts();
        }catch(IOException e) {
            listErrorLabel.setText("Error updating a file");
        }
    }

    private void clearAddFields() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
    }

    public static void main(String[] args) {
        launch(args);
    }
}