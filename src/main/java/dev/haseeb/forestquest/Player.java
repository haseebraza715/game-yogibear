package dev.haseeb.forestquest;

public class Player {

    private int x;
    private int y;
    private int lives;

    public Player(int startX, int startY, int lives) {
        this.x = startX;
        this.y = startY;
        this.lives = lives;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getLives() {
        return lives;
    }

    public void moveTo(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public boolean isAlive() {
        return lives > 0;
    }
}

