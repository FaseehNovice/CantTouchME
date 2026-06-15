package app;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 *
 * @author EDEN COMPUTERS
 */
public class Asteroid{
    private int radius;
    private int x;
    private int y;
    private float speed;
    private boolean hit;

    public Asteroid(int radius, int x, int y, float speed){
        this.radius = radius;
        this.x = x;
        this.y = y;
        this.speed  = speed;
    }

    public int getY(){ return y; }
    public int getX(){ return x; }
    public int getRadius(){ return radius; }
    public void setHit(boolean hit) { this.hit = hit; }
    public boolean getHit() { return hit; }

    public void update(){
        speed += 0.1f;
        y     += speed;
    }

    public void draw(Graphics g0){
        Graphics2D ag = (Graphics2D) g0.create();
        ag.setColor(Color.RED);
        ag.fillOval(x, y, radius, radius);
        ag.dispose();
    }
}