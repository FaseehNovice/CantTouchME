package app;

/**
 *
 * @author EDEN COMPUTERS
 */

import java.awt.*;

public class Boss {
    private float x, y;
    private float dx, dy;
    private final int HEIGHT = 210;
    private final int WIDTH  = 120;

    private int hp = 200;
    private int maxHp = 200;

    private final float GRAVITY = Panel.GRAVITY;
    private final float WALK_SPEED = 5.5f;
    private boolean onGround = false;

    private enum State { PATROL, LEAP, SLAM, VULNERABLE }
    private State state = State.PATROL;

    private int patrolTimer = 0;
    private int patrolDir = 1;
    private final int PATROL_DURATION = 120;

    private int slamTimer = 0;
    private final int SLAM_DURATION = 40;

    private int hangTimer = 0;
    private final int HANG_DURATION = 35;
    private boolean hanging = false;
    private final float HANG_THRESHOLD = 5f;
    private boolean slamDrop = false;
    private final float SLAM_GRAVITY = 6.5f;
    private float leapTargetX = 0f;
    private boolean arcing = false;

    private int vulnerableTimer = 0;
    private final int VULN_DURATION = 180;

    private boolean beamActive  = false;
    private float beamLeftX, beamRightX;
    private float beamOriginX, beamOriginY;
    private final int SLAB_WIDTH = 22;
    private final int SLAB_HEIGHT = 240;
    private final float BEAM_SPEED_MAX = 14f;
    private final float BEAM_SPEED_MIN = 3f;

    private long lastDamageTime = 0;
    private final long IFRAME_MS = 500;

    private int flashTimer = 0;

    public Boss(){
        x = Panel.SCREEN_WIDTH / 2f - WIDTH / 2f;
        y = Panel.GROUND - HEIGHT;
    }

    public float getX(){ return x; }
    public float getY(){ return y; }
    public int getWidth(){ return WIDTH; }
    public int getHeight(){ return HEIGHT; }
    public int getHp(){ return hp; }
    public boolean isDead(){ return hp <= 0; }
    public boolean isBeamActive(){ return beamActive; }
    public float getBeamLeftX(){ return beamLeftX; }
    public float getBeamRightX(){ return beamRightX; }
    public float getBeamOriginY(){ return beamOriginY; }
    public int getSlabWidth(){ return SLAB_WIDTH; }
    public int getSlabHeight(){ return SLAB_HEIGHT; }

    public void takeDamage(int amount){
        if (state != State.VULNERABLE) return;
        long now = System.currentTimeMillis();
        if (now - lastDamageTime < IFRAME_MS) return;
        hp -= amount;
        if (hp < 0) hp = 0;
        lastDamageTime = now;
        flashTimer = 8;
    }

    public boolean beamHits(float px, float py, int pw, int ph){
        if (!beamActive) return false;
        float pr = px + pw, pb = py + ph;
        float slabTop = beamOriginY - SLAB_HEIGHT;

        boolean hitsRight = pr > beamRightX && px < beamRightX + SLAB_WIDTH && pb > slabTop && py < beamOriginY;
        boolean hitsLeft  = pr > beamLeftX - SLAB_WIDTH && px < beamLeftX && pb > slabTop && py < beamOriginY;
        return hitsRight || hitsLeft;
    }

    public void asteroidHit(int amount){
        long now = System.currentTimeMillis();
        if (now - lastDamageTime < IFRAME_MS) return;
        hp -= amount;
        if (hp < 0) hp = 0;
        lastDamageTime = now;
        flashTimer = 8;
    }

    public void update(float playerX, float playerY){
        if (flashTimer > 0) flashTimer--;

        if (!onGround && !hanging){
            float g = slamDrop ? GRAVITY + SLAM_GRAVITY : GRAVITY;
            dy += g;
        }

        y += dy;

        if(y >= Panel.GROUND - HEIGHT){
            y = Panel.GROUND - HEIGHT;
            dy = 0;
            if(!onGround && state == State.LEAP){
                onGround = true;
                enterSlam();
                return;
            }
            onGround = true;
        }
        else{
            onGround = false;
        }

        if(x < 0) { x = 0; dx = 0; patrolDir = 1; }
        if(x > Panel.SCREEN_WIDTH - WIDTH){ 
            x = Panel.SCREEN_WIDTH - WIDTH;
            dx = 0; patrolDir = -1;
        }

        switch(state){
            case PATROL -> updatePatrol(playerX, playerY);
            case LEAP -> updateLeap();
            case SLAM -> updateSlam();
            case VULNERABLE -> updateVulnerable();
        }

        if(beamActive){
            float distRight = beamRightX - beamOriginX;
            float distLeft = beamOriginX - beamLeftX;
            float maxDist = Math.max(distRight, distLeft);

            float t = Math.min(maxDist / Panel.SCREEN_WIDTH, 1f);
            float speed = BEAM_SPEED_MAX + (BEAM_SPEED_MIN - BEAM_SPEED_MAX) * t;

            beamRightX += speed;
            beamLeftX  -= speed;

            boolean rightGone = beamRightX - SLAB_WIDTH > Panel.SCREEN_WIDTH;
            boolean leftGone = beamLeftX + SLAB_WIDTH < 0;
            if(rightGone && leftGone) beamActive = false;
        }
    }

    private void updatePatrol(float playerX, float playerY){
        patrolDir = (playerX > x) ? 1 : -1;
        x += WALK_SPEED * patrolDir;
        patrolTimer++;
        if (patrolTimer >= PATROL_DURATION) {
            patrolTimer = 0;
            enterLeap(playerX, playerY);
        }
    }

    private void enterLeap(float playerX, float playerY){
        state = State.LEAP;
        onGround = false;
        hanging = false;
        hangTimer = 0;
        leapTargetX = playerX;
        dx = 0;
        dy = -28f;
    }

    private void updateLeap(){
        if(hanging){
            hangTimer++;
            dx = 0;
            if(hangTimer >= HANG_DURATION){
                hanging = false;
                arcing  = true;
                float distX = leapTargetX - x;
                dx = distX / 20f;
                slamDrop = true;
                dy = 4f;
            }
            return;
        }

        if(arcing){
            x += dx;
            return;
        }

        if(dy >= 0 && y < Panel.GROUND - HEIGHT - 10){
            hanging = true;
            arcing = false;
            dy = 0;
        }
    }

    private void enterSlam(){
        state = State.SLAM;
        slamTimer = 0;
        dx = 0;
        slamDrop = false;
        arcing = false;

        beamActive  = true;
        beamOriginX = x + WIDTH / 2f;
        beamOriginY = Panel.GROUND;
        beamRightX = beamOriginX;
        beamLeftX = beamOriginX;
    }

    private void updateSlam(){
        slamTimer++;
        if (slamTimer >= SLAM_DURATION) enterVulnerable();
    }

    private void enterVulnerable(){
        state = State.VULNERABLE;
        vulnerableTimer = 0;
        dx = 0;
    }

    private void updateVulnerable(){
        vulnerableTimer++;
        if(vulnerableTimer >= VULN_DURATION){
            state = State.PATROL;
            patrolTimer = 0;
        }
    }

    public void draw(Graphics g0){
        Graphics2D g = (Graphics2D) g0.create();

        if(beamActive){
            int oy = (int) beamOriginY;
            int sw = SLAB_WIDTH;
            int sh = SLAB_HEIGHT;
            
            int rx = (int) beamRightX;
            g.setColor(new Color(255, 140, 0, 80));
            g.fillRect(rx - 4, oy - sh - 6, sw + 8, sh + 10);
            g.setColor(new Color(255, 210, 50, 230));
            g.fillRect(rx, oy - sh, sw, sh);
            g.setColor(new Color(255, 255, 200, 255));
            g.setStroke(new BasicStroke(2f));
            g.drawRect(rx, oy - sh, sw, sh);

            int lx = (int) beamLeftX - sw;
            g.setColor(new Color(255, 140, 0, 80));
            g.fillRect(lx - 4, oy - sh - 6, sw + 8, sh + 10);
            g.setColor(new Color(255, 210, 50, 230));
            g.fillRect(lx, oy - sh, sw, sh);
            g.setColor(new Color(255, 255, 200, 255));
            g.drawRect(lx, oy - sh, sw, sh);
        }

        Color bodyColor = switch(state){
            case PATROL -> Color.BLUE;
            case LEAP -> Color.RED;
            case SLAM -> Color.YELLOW;
            case VULNERABLE -> Color.WHITE;
        };
        if(flashTimer > 0 && flashTimer % 2 == 0) bodyColor = Color.YELLOW;

        g.setColor(bodyColor);
        g.fillRect((int) x, (int) y, WIDTH, HEIGHT);
        g.setColor(bodyColor.darker());
        g.setStroke(new BasicStroke(2f));
        g.drawRect((int) x, (int) y, WIDTH, HEIGHT);

        g.dispose();
    }
}