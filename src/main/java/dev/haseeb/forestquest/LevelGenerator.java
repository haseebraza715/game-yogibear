package dev.haseeb.forestquest;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class LevelGenerator {

    private final int width;
    private final int height;
    private final Random random = new Random();

    public LevelGenerator(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public record GeneratedLevel(Level level, List<Ranger> rangers) {
    }

    public GeneratedLevel generate(int levelIndex) {
        int maxRetries = 20;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            Level level = new Level(width, height);

            int entranceX = 1;
            int entranceY = 1;
            level.setEntrance(entranceX, entranceY);

            int basketCount = 5 + Math.min(levelIndex - 1, 5);
            int obstacleCount = 40 + (levelIndex - 1) * 5;
            int rangerCount = 2 + Math.min(levelIndex - 1, 3);

            placeRandomTiles(level, TileType.BASKET, basketCount);
            placeRandomTiles(level, TileType.TREE, obstacleCount / 2);
            placeRandomTiles(level, TileType.MOUNTAIN, obstacleCount / 2);

            List<Ranger> rangers = createRangers(level, rangerCount);

            if (allBasketsReachable(level, entranceX, entranceY)) {
                return new GeneratedLevel(level, rangers);
            }
        }
        Level fallback = new Level(width, height);
        fallback.setEntrance(1, 1);
        List<Ranger> rangers = createRangers(fallback, 1);
        return new GeneratedLevel(fallback, rangers);
    }

    private void placeRandomTiles(Level level, TileType type, int count) {
        int placed = 0;
        int attempts = 0;
        int maxAttempts = count * 10 + 100;
        while (placed < count && attempts < maxAttempts) {
            attempts++;
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            if (x == level.getEntranceX() && y == level.getEntranceY()) {
                continue;
            }
            if (level.getTile(x, y) == TileType.EMPTY) {
                level.setTile(x, y, type);
                placed++;
            }
        }
    }

    private List<Ranger> createRangers(Level level, int count) {
        List<Ranger> rangers = new ArrayList<>();
        int attempts = 0;
        int maxAttempts = count * 20 + 100;
        while (rangers.size() < count && attempts < maxAttempts) {
            attempts++;
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            if (!level.isWalkable(x, y)) {
                continue;
            }
            if (Math.abs(x - level.getEntranceX()) + Math.abs(y - level.getEntranceY()) < 3) {
                continue;
            }
            boolean horizontal = random.nextBoolean();
            rangers.add(new Ranger(x, y, horizontal));
        }
        return rangers;
    }

    private boolean allBasketsReachable(Level level, int startX, int startY) {
        Deque<int[]> queue = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();

        queue.add(new int[]{startX, startY});
        visited.add(key(startX, startY));

        int foundBaskets = 0;
        int totalBaskets = level.getRemainingBaskets();

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] pos = queue.removeFirst();
            int x = pos[0];
            int y = pos[1];
            if (level.getTile(x, y) == TileType.BASKET) {
                foundBaskets++;
            }

            for (int i = 0; i < 4; i++) {
                int nx = x + dx[i];
                int ny = y + dy[i];
                if (nx < 0 || nx >= width || ny < 0 || ny >= height) {
                    continue;
                }
                if (!level.isWalkable(nx, ny) && level.getTile(nx, ny) != TileType.BASKET) {
                    continue;
                }
                long key = key(nx, ny);
                if (!visited.contains(key)) {
                    visited.add(key);
                    queue.addLast(new int[]{nx, ny});
                }
            }
        }
        return foundBaskets == totalBaskets;
    }

    private long key(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }
}

