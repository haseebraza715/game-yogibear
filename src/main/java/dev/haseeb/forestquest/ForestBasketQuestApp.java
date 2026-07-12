package dev.haseeb.forestquest;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.Optional;

public class ForestBasketQuestApp extends Application {

    public static final int TILE_SIZE = 32;
    public static final int GRID_WIDTH = 20;
    public static final int GRID_HEIGHT = 15;
    public static final int CANVAS_WIDTH = GRID_WIDTH * TILE_SIZE;
    public static final int CANVAS_HEIGHT = GRID_HEIGHT * TILE_SIZE;

    private Game game;
    private AnimationTimer timer;

    private Label livesLabel;
    private Label basketsLabel;
    private Label levelLabel;
    private Label timeLabel;

    @Override
    public void start(Stage primaryStage) {
        LevelGenerator generator = new LevelGenerator(GRID_WIDTH, GRID_HEIGHT);
        game = new Game(generator);

        BorderPane root = new BorderPane();

        MenuBar menuBar = new MenuBar();
        Menu gameMenu = new Menu("Game");
        MenuItem restartItem = new MenuItem("Restart");
        MenuItem highscoresItem = new MenuItem("Highscores");
        MenuItem exitItem = new MenuItem("Exit");
        gameMenu.getItems().addAll(restartItem, highscoresItem, exitItem);
        menuBar.getMenus().add(gameMenu);

        HBox hud = new HBox(15);
        livesLabel = new Label();
        basketsLabel = new Label();
        levelLabel = new Label();
        timeLabel = new Label();
        hud.getChildren().addAll(livesLabel, basketsLabel, levelLabel, timeLabel);

        BorderPane top = new BorderPane();
        top.setTop(menuBar);
        top.setCenter(hud);

        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        root.setTop(top);
        root.setCenter(canvas);

        Scene scene = new Scene(root);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case W -> game.tryMovePlayer(0, -1);
                case S -> game.tryMovePlayer(0, 1);
                case A -> game.tryMovePlayer(-1, 0);
                case D -> game.tryMovePlayer(1, 0);
                default -> {
                }
            }
        });

        restartItem.setOnAction(e -> {
            game.startNewGame();
        });

        exitItem.setOnAction(e -> primaryStage.close());

        highscoresItem.setOnAction(e -> HighScoreTable.showHighScoresWindow());

        timer = new AnimationTimer() {
            private long lastNanos = -1;

            @Override
            public void handle(long now) {
                if (lastNanos < 0) {
                    lastNanos = now;
                    return;
                }
                double delta = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;

                game.update(delta);

                if (game.isLevelComplete()) {
                    game.startNextLevel();
                }

                if (game.isGameOver()) {
                    stop();
                    handleGameOver();
                    return;
                }

                updateHud();
                draw(gc);
            }
        };

        updateHud();
        draw(gc);
        timer.start();

        primaryStage.setTitle("Forest Basket Quest");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void updateHud() {
        livesLabel.setText("Lives: " + game.getPlayer().getLives());
        int levelTotal = game.getLevel().getRemainingBaskets() + game.getLevelBasketsCollected();
        basketsLabel.setText("Baskets: " + game.getLevelBasketsCollected() + "/" + levelTotal);
        levelLabel.setText("Level: " + game.getCurrentLevelIndex());
        timeLabel.setText(String.format("Time: %.1fs", game.getElapsedTimeSeconds()));
    }

    private void draw(GraphicsContext gc) {
        Level level = game.getLevel();
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                TileType type = level.getTile(x, y);
                switch (type) {
                    case EMPTY -> gc.setFill(Color.GREEN);
                    case TREE -> gc.setFill(Color.DARKGREEN);
                    case MOUNTAIN -> gc.setFill(Color.GREY);
                    case BASKET -> gc.setFill(Color.YELLOW);
                    case ENTRANCE -> gc.setFill(Color.BLUE);
                    default -> gc.setFill(Color.GREEN);
                }
                gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        gc.setFill(Color.BROWN);
        Player player = game.getPlayer();
        gc.fillRect(player.getX() * TILE_SIZE, player.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);

        gc.setFill(Color.RED);
        for (Ranger ranger : game.getRangers()) {
            gc.fillRect(ranger.getX() * TILE_SIZE, ranger.getY() * TILE_SIZE, TILE_SIZE, TILE_SIZE);
        }
    }

    private void handleGameOver() {
        int score = game.getTotalBasketsCollected();
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Game Over");
        dialog.setHeaderText("You lost all lives.\nYour score: " + score);
        dialog.setContentText("Enter your name:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.isBlank()) {
                HighScoreTable.addScore(name.trim(), score);
            }
        });

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(null);
        alert.setContentText("Game over. You can restart from the Game menu.");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
