package dev.haseeb.forestquest;

public class Level {

    private final int width;
    private final int height;
    private final TileType[][] tiles;
    private int entranceX;
    private int entranceY;
    private int remainingBaskets;

    public Level(int width, int height) {
        this.width = width;
        this.height = height;
        this.tiles = new TileType[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = TileType.EMPTY;
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public TileType getTile(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return TileType.MOUNTAIN;
        }
        return tiles[y][x];
    }

    public void setTile(int x, int y, TileType type) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }
        TileType previous = tiles[y][x];
        tiles[y][x] = type;
        if (previous == TileType.BASKET) {
            remainingBaskets--;
        }
        if (type == TileType.BASKET) {
            remainingBaskets++;
        }
    }

    public boolean isWalkable(int x, int y) {
        TileType t = getTile(x, y);
        return t == TileType.EMPTY || t == TileType.BASKET || t == TileType.ENTRANCE;
    }

    public int getEntranceX() {
        return entranceX;
    }

    public int getEntranceY() {
        return entranceY;
    }

    public void setEntrance(int x, int y) {
        entranceX = x;
        entranceY = y;
        setTile(x, y, TileType.ENTRANCE);
    }

    public int getRemainingBaskets() {
        return remainingBaskets;
    }
}

