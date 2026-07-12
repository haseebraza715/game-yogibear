package dev.haseeb.forestquest;

public class Ranger {

    private int x;
    private int y;
    private int dx;
    private int dy;

    public Ranger(int x, int y, boolean horizontal) {
        this.x = x;
        this.y = y;
        if (horizontal) {
            this.dx = 1;
            this.dy = 0;
        } else {
            this.dx = 0;
            this.dy = 1;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void update(Level level) {
        int nextX = x + dx;
        int nextY = y + dy;
        if (!level.isWalkable(nextX, nextY)) {
            dx = -dx;
            dy = -dy;
            nextX = x + dx;
            nextY = y + dy;
            if (!level.isWalkable(nextX, nextY)) {
                return;
            }
        }
        x = nextX;
        y = nextY;
    }

    public boolean isNear(Player player) {
        int dist = Math.abs(player.getX() - x) + Math.abs(player.getY() - y);
        return dist == 1;
    }
}

