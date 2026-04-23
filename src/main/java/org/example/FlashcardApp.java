package org.example;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingAnswer = false;
    private Label cardIndexLabel;
    private Label cardTextLabel;

    @Override
    public void start(Stage stage) {
        loadCards();

        VBox vBox = new VBox(16);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-padding: 30;");

        if(cards.isEmpty()) {
            Label message = new Label("No cards found. Add cards to cards.txt and restart");
            vBox.getChildren().add(message);

            Scene scene = new Scene(vBox, 480, 300);
            stage.setTitle("Flashcard App");
            stage.setScene(scene);
            stage.show();
            return;
        }

        cardIndexLabel = new Label();
        cardIndexLabel.setFont(Font.font(14));
        cardTextLabel = new Label();
        cardTextLabel.setFont(Font.font(20));
        cardTextLabel.setWrapText(true);
        cardTextLabel.setAlignment(Pos.CENTER);
        cardTextLabel.setStyle("-fx-background-color: lightblue;" + "-fx-font-weight: bold;" +  "-fx-padding: 20;" + "-fx-border-color: black;" + "-fx-border-width: 1;" + "-fx-alignment: center;");

        Button previousButton = new Button("Previous");
        Button flipButton = new Button("Flip");
        Button nextButton = new Button("Next");

        previousButton.setOnAction(e -> showPreviousCard());
        flipButton.setOnAction(e -> flipCard());
        nextButton.setOnAction(e -> showNextCard());

        HBox hBox = new HBox(12, previousButton, flipButton, nextButton);
        hBox.setAlignment(Pos.CENTER);
        updateCardDisplay();

        vBox.getChildren().addAll(cardIndexLabel, cardTextLabel, hBox);

        Scene scene = new Scene(vBox, 480, 300);
        stage.setTitle("Flashcard App");
        stage.setScene(scene);
        stage.show();
    }

    private void loadCards() {
        try(BufferedReader br = new BufferedReader(new FileReader("cards.txt"))) {
            String line;
            while((line = br.readLine()) != null) {
                if(!line.trim().isEmpty()) {
                    String[] parts = line.split("\\|", 2);
                    if(parts.length == 2) {
                        cards.add(parts);
                    }
                }
            }
        }catch(IOException e) {
            System.out.println("Error");
        }
    }

    private void updateCardDisplay() {
        String[] currentCard = cards.get(currentIndex);
        cardIndexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if(showingAnswer) {
            cardTextLabel.setText(currentCard[1]);
            cardTextLabel.setStyle("-fx-background-color: lightgreen;" + "-fx-font-weight: bold;" + "-fx-padding: 20;" + "-fx-border-color: black;" + "-fx-border-width: 1;" + "-fx-alignment: center;");
        }else {
            cardTextLabel.setText(currentCard[0]);
            cardTextLabel.setStyle("-fx-background-color: lightblue;" + "-fx-font-weight: bold;" + "-fx-padding: 20;" + "-fx-border-color: black;" + "-fx-border-width: 1;" + "-fx-alignment: center;");
        }
    }

    private void flipCard() {
        showingAnswer = !showingAnswer;
        updateCardDisplay();
    }

    private void showNextCard() {
        currentIndex = (currentIndex + 1) % cards.size();
        showingAnswer = false;
        updateCardDisplay();
    }

    private void showPreviousCard() {
        currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
        showingAnswer = false;
        updateCardDisplay();
    }

    public static void main(String[] args) {
        launch(args);
    }
}