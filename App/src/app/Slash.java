package app;

import java.awt.*;

public class Slash {

    private float playerX, playerY;
    private int playerW, playerH;
    private int lifetime;
    private final int MAX_LIFE = 12;
    private boolean active = false;
    private Direction dir;
    private static final int REACH = 50;
    private int width, height;

    public void trigger(float playerX, float playerY, int playerW, int playerH, Direction direction) {
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerW = playerW;
        this.playerH = playerH;
        this.dir = direction;
        active = true;
        lifetime = 0;
        switch (dir) {
            case RIGHT, LEFT -> { width = 80; height = 40; }
            case UP, DOWN  -> { width = 40; height = 70; }
        }
    }

    public void updatePosition(float playerX, float playerY) {
        this.playerX = playerX;
        this.playerY = playerY;
    }

    private float getX() {
        float cx = playerX + playerW / 2f;
        return switch (dir) {
            case RIGHT -> cx + REACH - width / 2f;
            case LEFT -> cx - REACH - width / 2f;
            case UP, DOWN -> cx - width / 2f;
        };
    }

    private float getY() {
        float cy = playerY + playerH / 2f;
        return switch (dir) {
            case UP -> cy - REACH - height / 2f;
            case DOWN -> cy + REACH - height / 2f;
            case LEFT, RIGHT -> cy - height / 2f;
        };
    }

    public void update() {
        if (active) {
            lifetime++;
            if (lifetime >= MAX_LIFE) active = false;
        }
    }

    public boolean isActive() { return active; }

    public Rectangle getHitbox() {
        return new Rectangle((int) getX(), (int) getY(), width, height);
    }

    public void draw(Graphics g0) {
        if (!active) return;
        Graphics2D g = (Graphics2D) g0.create();

        float alpha = 1f - (lifetime / (float) MAX_LIFE);
        int a = (int)(alpha * 200);

        g.setColor(new Color(255, 255, 255, a));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect((int) getX(), (int) getY(), width, height, 14, 14);

        g.dispose();
    }
}