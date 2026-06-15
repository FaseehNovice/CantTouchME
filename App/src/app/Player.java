package app;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;

/**
 *
 * @author EDEN COMPUTERS
 */
public class Player {

    private int height = 50;
    private int width  = 30;

    private float x = Panel.PLAYER_START;
    private float y = Panel.GROUND - height;
    private float dx;
    private float dy;

    private boolean[] keys = new boolean[256];
    private final float SPEED = 5f;

    private final float GRAVITY    = Panel.GRAVITY;
    private final float JUMP_FORCE = -18f;
    private int jumped = 0;
    private boolean spacePressed = false;

    private float knockbackX = 0f;
    private float knockbackY = 0f;
    private int knockbackFrames = 0;
    private final int KNOCKBACK_DURATION = 12;

    private float targetX, targetY;
    private boolean teleporting = false;
    private long lastTeleport = 0;
    private final long TELEPORT_COOLDOWN = 1300;
    private final float TELEPORT_SPEED = 0.4f;
    private final float TELEPORT_RANGE = Panel.SCREEN_WIDTH / 3.5f;
    private final int TELEPORT_EDGE_HANDLE = 2;
    private float circleRotation = 0f;
    
    private Slash slash = new Slash();
    private int slashCooldown = 0;
    private final int SLASH_COOLDOWN = 22;
    private boolean kPressed = false;

    private int hp = 100;
    private int maxHp = 100;

    public float getX(){ return x; }
    public float getY(){ return y; }
    public int getHeight(){ return height; }
    public int getWidth(){ return width; }
    public int getHp(){ return hp; }

    public void takeDamage(int amount){
        hp -= amount;
        if (hp < 0) hp = 0;
    }
    
    Direction dir = Direction.RIGHT;
    Direction lastDir = Direction.RIGHT;

    public boolean isDead(){ return hp <= 0; }

    public void setKey(int keyCode, boolean pressed){
        if (keyCode < keys.length) keys[keyCode] = pressed;
    }

    public void applyKnockback(float vx, float vy){
        knockbackX = vx;
        knockbackY = vy;
        knockbackFrames = KNOCKBACK_DURATION;
        
        dy = vy;
    }

    public void update(){
    
    if(teleporting){
        x += (targetX - x) * TELEPORT_SPEED;
        y += (targetY - y) * TELEPORT_SPEED;
        if(Math.abs(targetX - x) < 1f && Math.abs(targetY - y) < 1f){
            x = targetX;
            y = targetY;
            teleporting = false;
//            if(y < Panel.GROUND - height) jumped++;
        }
    }
    else{
        if(keys[KeyEvent.VK_LEFT] || keys[KeyEvent.VK_A]){
            dx = -SPEED;
            dir = Direction.LEFT;
            lastDir = dir;
        }
        else if(keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]){
             dx = SPEED;
             dir = Direction.RIGHT;
             lastDir = dir;
        }
        else dx = 0;

        boolean spaceNow = keys[KeyEvent.VK_SPACE] || keys[KeyEvent.VK_J];
        if(spaceNow && !spacePressed && jumped < 2){
            dy = JUMP_FORCE;
            jumped++;
        }
        spacePressed = spaceNow;

        if(dy < 14f) dy += GRAVITY;
        y += dy;
        x += dx;

        if(x < 0) x = 0;
        else if(x > Panel.SCREEN_WIDTH - width) x = Panel.SCREEN_WIDTH - width - 1;
        if(y < 0) y = 0;
        if(y >= Panel.GROUND - height){ y = Panel.GROUND - height; dy = 0; jumped = 0; }

        circleRotation += 0.2f;
        if(circleRotation >= 360f) circleRotation = 0f;
    }

    slash.updatePosition(x, y);
    slash.update();
    if(slashCooldown > 0) slashCooldown--;

    boolean kNow = keys[KeyEvent.VK_K];
    if(kNow && !kPressed && slashCooldown == 0){
        
        if (keys[KeyEvent.VK_UP] || keys[KeyEvent.VK_W]) dir = Direction.UP;
        else if(keys[KeyEvent.VK_DOWN] || keys[KeyEvent.VK_S]) dir = Direction.DOWN;

        
        slash.trigger(x, y, width, height, dir);
        dir = lastDir;
        slashCooldown = SLASH_COOLDOWN;
    }
    kPressed = kNow;
}

    private void clamp(){
        if(x < 0) x = 0;
        else if(x > Panel.SCREEN_WIDTH - width) x = Panel.SCREEN_WIDTH - width - 1;
        
        if(y < 0){ 
            y = 0;
            dy = 0;
        }
        
        if(y >= Panel.GROUND - height){
            y  = Panel.GROUND - height;
            dy = 0;
            jumped = 0;
            knockbackFrames = 0;
        }
    }

    public void teleportTo(int location_x, int location_y){
        if (location_x < 0 || location_x > Panel.SCREEN_WIDTH || location_y < 0 || location_y >= Panel.GROUND) return;

        float distX = location_x - x;
        float distY = location_y - y;
        float distance = (float) Math.sqrt(distX * distX + distY * distY);
        if (distance > TELEPORT_RANGE) return;

        long now = System.currentTimeMillis();
        if (now - lastTeleport < TELEPORT_COOLDOWN) return;

        targetX = location_x - width  / TELEPORT_EDGE_HANDLE;
        targetY = location_y - height / TELEPORT_EDGE_HANDLE;

        if(targetY + height > Panel.GROUND) targetY -= height / TELEPORT_EDGE_HANDLE;
        else if(targetY - height < 0) targetY += height / TELEPORT_EDGE_HANDLE;
        
        if(targetX + width > Panel.SCREEN_WIDTH) targetX -= width / TELEPORT_EDGE_HANDLE;
        else if(targetX - width < 0) targetX += width / TELEPORT_EDGE_HANDLE;

        teleporting  = true;
        lastTeleport = now;
    }
    
    public Slash getSlash(){
        return slash;
    }

    public void draw(Graphics g){
    Graphics2D pg = (Graphics2D) g.create();
    pg.translate(x, y);

    // Player rect
    pg.setColor(Color.GREEN);
    pg.drawRect(0, 0, width, height);

    // Teleport range circle
    AffineTransform saved = pg.getTransform();
    int centerX = width / 2;
    int centerY = height / 2;
    int r = (int) TELEPORT_RANGE;
    pg.rotate(Math.toRadians(circleRotation), centerX, centerY);
    boolean ready = System.currentTimeMillis() - lastTeleport >= TELEPORT_COOLDOWN;
    if(ready){
        pg.setColor(new Color(255, 255, 255, 120));
        pg.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{30f, 20f, 10f, 20f}, 0f));
    } else {
        pg.setColor(Color.LIGHT_GRAY);
        pg.setStroke(new BasicStroke(1f));
    }
    pg.drawOval(centerX - r, centerY - r, r * 2, r * 2);
    pg.setTransform(saved);

    // HP bar
    pg.setColor(Color.DARK_GRAY);
    pg.fillRect(0 - width / 4, -20, width + width / 2, 6);
    pg.setColor(Color.WHITE);
    pg.fillRect(0 - width / 4, -20, (int)(hp / (float) maxHp * (width + width / 2)), 6);

    pg.dispose();

    // Slash drawn in world space AFTER dispose
    slash.draw(g);
}
    
    public void pogo() {
        dy = JUMP_FORCE;  // bounce up, slightly weaker than full jump
        jumped = 0;               // reset jumps so you can jump again after pogo
        System.out.println("Pogo Called");
    }

    public Direction getDir(){ 
        return dir;
    }
    
}