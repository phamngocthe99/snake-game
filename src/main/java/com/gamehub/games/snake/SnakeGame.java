package com.gamehub.games.snake;

import com.gamehub.dao.ScoreDAO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.swing.SwingUtilities;
import java.util.List;

public class SnakeGame extends Application {
    private static final String GAME_CODE = "SNAKE";

    private SnakePanel snakePanel;
    private ListView<String> leaderboardList;
    private int currentUserId = 1;

    public Node createGameView(int userId) {
        this.currentUserId = userId;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #181825;");

        Label diffLabel = new Label("Độ khó:");
        diffLabel.setStyle("-fx-text-fill: #cdd6f4; -fx-font-weight: bold;");

        ComboBox<String> difficultyBox = new ComboBox<>();
        difficultyBox.getItems().addAll("Dễ", "Trung bình", "Khó");
        difficultyBox.setValue("Trung bình");

        Button startBtn = new Button("Bắt đầu / Chơi lại");
        startBtn.setStyle("-fx-background-color: #a6e3a1; -fx-text-fill: #11111b; -fx-font-weight: bold; -fx-cursor: hand;");

        HBox topBar = new HBox(12, diffLabel, difficultyBox, startBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12));
        topBar.setStyle("-fx-background-color: #11111b;");
        root.setTop(topBar);

        SwingNode swingNode = new SwingNode();
        SwingUtilities.invokeLater(() -> {
            snakePanel = new SnakePanel(null, this::handleGameOver);
            swingNode.setContent(snakePanel);
        });
        swingNode.setOnMouseClicked(e -> {
            if (snakePanel != null) {
                SwingUtilities.invokeLater(() -> snakePanel.requestFocusInWindow());
            }
        });

        StackPane centerPane = new StackPane(swingNode);
        centerPane.setPadding(new Insets(10));
        root.setCenter(centerPane);

        Label rankTitle = new Label("TOP 5 BẢNG XẾP HẠNG");
        rankTitle.setStyle("-fx-text-fill: #f9e2af; -fx-font-weight: bold; -fx-font-size: 14px;");

        leaderboardList = new ListView<>();
        leaderboardList.setPrefWidth(210);
        leaderboardList.setPrefHeight(220);
        leaderboardList.setStyle("-fx-control-inner-background: #1e1e2e; -fx-text-fill: white;");

        Label guide = new Label("HƯỚNG DẪN:\n• W/A/S/D hoặc Mũi tên: Di chuyển\n• P: Tạm dừng\n• SPACE: Chơi lại khi thua");
        guide.setWrapText(true);
        guide.setStyle("-fx-text-fill: #bac2de; -fx-font-size: 12px;");

        VBox rightBox = new VBox(12, rankTitle, leaderboardList, guide);
        rightBox.setPadding(new Insets(12));
        rightBox.setPrefWidth(230);
        rightBox.setStyle("-fx-background-color: #11111b;");
        root.setRight(rightBox);

        startBtn.setOnAction(e -> {
            int delay = switch (difficultyBox.getValue()) {
                case "Dễ" -> 150;
                case "Khó" -> 75;
                default -> 115;
            };
            if (snakePanel != null) {
                SwingUtilities.invokeLater(() -> snakePanel.startNewGame(delay));
            }
        });

        refreshLeaderboard();
        return root;
    }

    private void handleGameOver(int finalScore) {
        new Thread(() -> {
            ScoreDAO.saveScore(currentUserId, GAME_CODE, finalScore);
            refreshLeaderboard();
        }).start();
    }

    private void refreshLeaderboard() {
        new Thread(() -> {
            List<ScoreDAO.LeaderboardEntry> top = ScoreDAO.getTopScores(GAME_CODE, 5);
            Platform.runLater(() -> {
                leaderboardList.getItems().clear();
                if (top.isEmpty()) {
                    leaderboardList.getItems().add("Chưa có dữ liệu điểm");
                } else {
                    int rank = 1;
                    for (var entry : top) {
                        leaderboardList.getItems().add(rank++ + ". " + entry.username() + " — " + entry.score() + " đ");
                    }
                }
            });
        }).start();
    }

    public void stopGame() {
        if (snakePanel != null) {
            SwingUtilities.invokeLater(() -> snakePanel.stopGame());
        }
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene((BorderPane) createGameView(1), 860, 585);
        stage.setTitle("Game Rắn Săn Mồi - JavaFX 21 & MySQL");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setOnCloseRequest(e -> stopGame());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}