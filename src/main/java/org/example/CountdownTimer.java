package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private TextField minutesField;
    private Label timeLabel;
    private Label statusLabel;
    private Timeline timeline;
    private FadeTransition fadeTransition;
    private int remainingSeconds = 0;

    @Override
    public void start(Stage stage) {

        minutesField = new TextField();

        Button startButton = new Button("Start");
        Button pauseResumeButton = new Button("Pause / Resume");
        Button resetButton = new Button("Reset");

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", 52));
        timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");
        statusLabel = new Label();

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if(remainingSeconds > 0) {
                remainingSeconds--;
                updateTimeLabel();
            }

            if(remainingSeconds == 0) {
                timeline.stop();
                startFadeEffect();
            }
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);

        startButton.setOnAction(e -> startTimer());
        pauseResumeButton.setOnAction(e -> {
            if(timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                statusLabel.setText("Paused");
            }else if(timeline.getStatus() == Animation.Status.PAUSED) {
                timeline.play();
                statusLabel.setText("Running");
            }
        });

        resetButton.setOnAction(e -> resetTimer());

        VBox vBox = new VBox(16);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-padding: 30;");
        vBox.getChildren().addAll(minutesField, startButton, pauseResumeButton, resetButton, timeLabel, statusLabel);

        Scene scene = new Scene(vBox, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void startTimer() {
        try {
            int minutes = Integer.parseInt(minutesField.getText().trim());

            if(minutes <= 0) {
                statusLabel.setText("Enter a number greater than 0");
                return;
            }

            remainingSeconds = minutes * 60;
            updateTimeLabel();
            statusLabel.setText("Running");
            timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

            if(fadeTransition != null) {
                fadeTransition.stop();
                timeLabel.setOpacity(1.0);
            }

            timeline.stop();
            timeline.play();
        }catch(NumberFormatException ex) {
            statusLabel.setText("Invalid input");
        }
    }

    private void resetTimer() {
        timeline.stop();
        remainingSeconds = 0;
        timeLabel.setText("00:00");
        statusLabel.setText("");
        timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

        if(fadeTransition != null) {
            fadeTransition.stop();
            timeLabel.setOpacity(1.0);
        }
    }

    private void updateTimeLabel() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void startFadeEffect() {
        timeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        fadeTransition = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.play();
        statusLabel.setText("Time is up!");
    }

    public static void main(String[] args) {
        launch(args);
    }
}