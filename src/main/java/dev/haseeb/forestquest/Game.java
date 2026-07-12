package dev.haseeb.forestquest;

import java.util.ArrayList;
import java.util.List;

public class Game {

    private final LevelGenerator levelGenerator;

    private Level level;
    private Player player;
    private List<Ranger> rangers = new ArrayList<>();

    private int currentLevelIndex = 1;
    private int totalBasketsCollected;
    private int levelBasketsCollected;
    private double elapsedTimeSeconds;

    public Game(LevelGenerator levelGenerator) {
        this.levelGenerator = levelGenerator;
        startNewGame();
    }

    public void startNewGame() {
        currentLevelIndex = 1;
        totalBasketsCollected = 0;
        levelBasketsCollected = 0;
        elapsedTimeSeconds = 0;
        LevelGenerator.GeneratedLevel generated = levelGenerator.generate(currentLevelIndex);
        this.level = generated.level();
        this.rangers = new ArrayList<>(generated.rangers());
        this.player = new Player(level.getEntranceX(), level.getEntranceY(), 3);
    }

    public void startNextLevel() {
        currentLevelIndex++;
        levelBasketsCollected = 0;
        elapsedTimeSeconds = 0;
        LevelGenerator.GeneratedLevel generated = levelGenerator.generate(currentLevelIndex);
        this.level = generated.level();
        this.rangers = new ArrayList<>(generated.rangers());
        player.moveTo(level.getEntranceX(), level.getEntranceY());
    }

    public void update(double deltaSeconds) {
        elapsedTimeSeconds += deltaSeconds;
        for (Ranger ranger : rangers) {
            ranger.update(level);
        }
        for (Ranger ranger : rangers) {
            if (ranger.isNear(player)) {
                player.loseLife();
                if (player.isAlive()) {
                    player.moveTo(level.getEntranceX(), level.getEntranceY());
                }
                break;
            }
        }
    }

    public boolean tryMovePlayer(int dx, int dy) {
        int newX = player.getX() + dx;
        int newY = player.getY() + dy;
        if (!level.isWalkable(newX, newY)) {
            return false;
        }
        TileType tile = level.getTile(newX, newY);
        player.moveTo(newX, newY);
        if (tile == TileType.BASKET) {
            level.setTile(newX, newY, TileType.EMPTY);
            levelBasketsCollected++;
            totalBasketsCollected++;
        }
        return true;
    }

    public boolean isLevelComplete() {
        return level.getRemainingBaskets() == 0;
    }

    public boolean isGameOver() {
        return !player.isAlive();
    }

    public Level getLevel() {
        return level;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Ranger> getRangers() {
        return rangers;
    }

    public int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public int getTotalBasketsCollected() {
        return totalBasketsCollected;
    }

    public int getLevelBasketsCollected() {
        return levelBasketsCollected;
    }

    public double getElapsedTimeSeconds() {
        return elapsedTimeSeconds;
    }
}

