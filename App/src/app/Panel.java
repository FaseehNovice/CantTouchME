package app;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;

public class Panel extends JPanel implements ActionListener, KeyListener, MouseListener{

    public static final int SCREEN_WIDTH  = 1300;
    public static final int SCREEN_HEIGHT = 720;
    public static final float GRAVITY = 0.9f;
    public static final int GROUND = 620;
    public static final int PLAYER_START = 80;

    
    private GameState gameState = GameState.START;

    private Player player;
    private Boss boss;

    ArrayList<Asteroid> asteroids = new ArrayList<>();
    private int asteroidSpawnTimer = 0;

    Timer game_timer;

    private int shakeDuration  = 0;
    private float shakeIntensity = 0f;

    private static final Font FONT_TITLE = new Font("Courier New", Font.BOLD,  72);
    private static final Font FONT_SUB = new Font("Courier New", Font.PLAIN, 28);
    private static final Font FONT_HINT = new Font("Courier New", Font.PLAIN, 18);

    public Panel(){
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        addKeyListener(this);
        addMouseListener(this);
        setFocusable(true);

        game_timer = new Timer(16, this);
        game_timer.start();
    }

    private void startGame(){
        player = new Player();
        boss = new Boss();
        asteroids.clear();
        asteroidSpawnTimer = 0;
        shakeDuration  = 0;
        shakeIntensity = 0f;
        gameState = GameState.PLAYING;
    }

    private void triggerShake(int duration, float intensity){
        shakeDuration  = duration;
        shakeIntensity = intensity;
    }

    @Override
    protected void paintComponent(Graphics g0){
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        switch (gameState){
            case START -> drawStartScreen(g);
            case PLAYING -> drawGame(g);
            case WIN -> drawWinScreen(g);
            case LOSE -> drawLoseScreen(g);
        }
    }

    private void drawGame(Graphics2D g){
        if(shakeDuration > 0){
            float intensity = shakeIntensity * (shakeDuration / 20f);
            int sx = (int)(Math.random() * intensity * 2 - intensity);
            int sy = (int)(Math.random() * intensity * 2 - intensity);
            g.translate(sx, sy);
            shakeDuration--;
        }

        g.setColor(Color.WHITE);
        g.drawLine(0, GROUND, SCREEN_WIDTH, GROUND);

        player.draw(g);
        boss.draw(g);
        for(Asteroid a : asteroids) 
            a.draw(g);

        drawBossHpBar(g);
    }

    private void drawBossHpBar(Graphics2D g){
        int barW = 400, barH = 16;
        int barX = SCREEN_WIDTH / 2 - barW / 2;
        int barY = 20;

        g.setColor(new Color(60, 0, 0));
        g.fillRect(barX, barY, barW, barH);

        float ratio = Math.max(0, (float) boss.getHp() / 200f);
        Color fill  = ratio > 0.5f  ? new Color(220, 50, 50) : ratio > 0.25f ? new Color(220, 140, 30) : new Color(255, 60, 60);
        
        g.setColor(fill);
        g.fillRect(barX, barY, (int)(barW * ratio), barH);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(barX, barY, barW, barH);

        g.setFont(new Font("Courier New", Font.BOLD, 13));
        g.setColor(Color.WHITE);
        String label = "BOSS";
        g.drawString(label, barX + barW / 2 - g.getFontMetrics().stringWidth(label) / 2, barY + barH - 2);
    }

    private void drawStartScreen(Graphics2D g){
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        g.setColor(new Color(255, 255, 255, 8));
        for(int i = 0; i < SCREEN_HEIGHT; i += 4) g.drawLine(0, i, SCREEN_WIDTH, i);

        g.setFont(FONT_TITLE);
        String title = "CANT TOUCH ME";
        int tw = g.getFontMetrics().stringWidth(title);
        g.setColor(new Color(255, 50, 50, 180));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2 + 4, 240);
        g.setColor(new Color(50, 255, 200, 180));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2 - 4, 244);
        g.setColor(Color.WHITE);
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2, 242);

        g.setFont(FONT_SUB);
        String sub = "Survive the boss. Don't get hit.";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.setColor(new Color(180, 180, 180));
        g.drawString(sub, SCREEN_WIDTH / 2 - sw / 2, 310);

        g.setFont(FONT_HINT);
        g.setColor(new Color(120, 120, 120));
        String[] hints = {
            "A / D or ← → move",
            "SPACE / J jump",
            "CLICK teleport",
            "K slash",
        };
        int hy = 390;
        for(String h : hints){
            int hw = g.getFontMetrics().stringWidth(h);
            g.drawString(h, SCREEN_WIDTH / 2 - hw / 2, hy);
            hy += 30;
        }

        drawPrompt(g, "PRESS  ENTER  TO  BEGIN", 560);
    }

    private void drawWinScreen(Graphics2D g){
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        g.setColor(new Color(255, 200, 50, 18));
        for(int i = 0; i < SCREEN_HEIGHT; i += 6) g.drawLine(0, i, SCREEN_WIDTH, i);

        g.setFont(FONT_TITLE);
        String title = "YOU WIN";
        int tw = g.getFontMetrics().stringWidth(title);
        g.setColor(new Color(255, 180, 0, 160));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2 + 3, 283);
        g.setColor(new Color(255, 240, 100));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2, 280);

        g.setFont(FONT_SUB);
        String sub = "The Boss has been Defeated";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.setColor(new Color(200, 200, 200));
        g.drawString(sub, SCREEN_WIDTH / 2 - sw / 2, 360);

        drawPrompt(g, "PRESS ENTER TO PLAY AGAIN", 460);
    }

    private void drawLoseScreen(Graphics2D g){
        g.setColor(new Color(10, 0, 0));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        g.setColor(new Color(200, 0, 0, 20));
        for(int i = 0; i < SCREEN_HEIGHT; i += 4) g.drawLine(0, i, SCREEN_WIDTH, i);

        g.setFont(FONT_TITLE);
        String title = "YOU DIED";
        int tw = g.getFontMetrics().stringWidth(title);
        g.setColor(new Color(180, 0, 0, 200));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2 + 5, 285);
        g.setColor(new Color(255, 60, 60));
        g.drawString(title, SCREEN_WIDTH / 2 - tw / 2, 280);

        g.setFont(FONT_SUB);
        String sub = "The Boss was Too Hard. Gonna Cry? :(";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.setColor(new Color(180, 100, 100));
        g.drawString(sub, SCREEN_WIDTH / 2 - sw / 2, 360);

        drawPrompt(g, "PRESS ENTER TO TRY AGAIN", 460);
    }

    private long blinkBase = System.currentTimeMillis();
    private void drawPrompt(Graphics2D g, String text, int y){
        long elapsed = System.currentTimeMillis() - blinkBase;
        if((elapsed / 600) % 2 == 0){
            g.setFont(FONT_HINT);
            int w = g.getFontMetrics().stringWidth(text);
            g.setColor(new Color(255, 255, 255, 200));
            g.drawString(text, SCREEN_WIDTH / 2 - w / 2, y);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(gameState != GameState.PLAYING){ repaint(); return; }

        player.update();
        
        asteroidSpawnTimer++;
        if(asteroidSpawnTimer >= 30){
            int randX = (int)(Math.random() * SCREEN_WIDTH);
            int randSpeed = (int)(4f + Math.random() * 3f);
            int randLen = (int)(40f + Math.random() * 30f);
            if(randX + randLen > SCREEN_WIDTH) randX -= randLen;
            asteroids.add(new Asteroid(randLen, randX, -randLen * 5, randSpeed));
            asteroidSpawnTimer = 0;
        }

        for(Asteroid a : asteroids) a.update();

        boss.update(player.getX(), player.getY());

        Rectangle playerRect = new Rectangle(
            (int) player.getX(), (int) player.getY(),
            player.getWidth(), player.getHeight()
        );
        Rectangle bossRect = new Rectangle(
            (int) boss.getX(), (int) boss.getY(),
            boss.getWidth(), boss.getHeight()
        );

        if(player.getSlash().isActive()){
            Rectangle slashRect = player.getSlash().getHitbox();
            for(Asteroid a : asteroids){
                if(a.getHit()) continue;
                int r = a.getRadius();
                Rectangle aRect = new Rectangle(a.getX(), a.getY(), r, r);
                if(slashRect.intersects(aRect)){
                    a.setHit(true);
                    if(player.getDir() == Direction.DOWN){
                        player.pogo();
                    } else {
                        float pushX = player.getX() < a.getX() ? -5f : 5f;
                        player.applyKnockback(pushX, -3f);
                    }
                }
            }
        }

        if(player.getSlash().isActive()){
            Rectangle slashRect = player.getSlash().getHitbox();
            if(slashRect.intersects(bossRect)){
                boss.takeDamage(25);
                if(player.getDir() == Direction.DOWN){
                    player.pogo();
                } else {
                    float pushX = player.getX() < boss.getX() ? -6f : 6f;
                    player.applyKnockback(pushX, -3f);
                }
            }
        }
        
        for(Asteroid a : asteroids){
            if(a.getHit()) continue;
            int r = a.getRadius() - a.getRadius() / 6;
            Rectangle aRect = new Rectangle(a.getX(), a.getY(), r, r);
            if(playerRect.intersects(aRect)){
                player.takeDamage(20);
                applyKnockback(player, a.getX() + r / 2f, a.getY() + r / 2f, 10f, -6f);
                triggerShake(18, 14f);
                a.setHit(true);
            }
        }

        for(Asteroid a : asteroids){
            int r = a.getRadius() - a.getRadius() / 6;
            Rectangle aRect = new Rectangle(a.getX(), a.getY(), r, r);
            if(!a.getHit() && bossRect.intersects(aRect)){
                boss.asteroidHit(15);
                a.setHit(true);
            }
        }

        asteroids.removeIf(a -> a.getHit() || a.getY() > SCREEN_HEIGHT);

        if(playerRect.intersects(bossRect)){
            player.takeDamage(1);
            float bCenterX = boss.getX() + boss.getWidth()  / 2f;
            float bCenterY = boss.getY() + boss.getHeight() / 2f;
            applyKnockback(player, bCenterX, bCenterY, 12f, -8f);
            triggerShake(14, 12f);
        }
        
        if(boss.beamHits(player.getX(), player.getY(), player.getWidth(), player.getHeight())){
            player.takeDamage(1);
            float bOriginX = (boss.getBeamRightX() + (boss.getBeamLeftX() - boss.getSlabWidth())) / 2f;
            applyKnockback(player, bOriginX, boss.getBeamOriginY(), 14f, -10f);
            triggerShake(20, 18f);
        }

        if(player.isDead()){ gameState = GameState.LOSE; blinkBase = System.currentTimeMillis(); }
        if(boss.isDead())  { gameState = GameState.WIN;  blinkBase = System.currentTimeMillis(); }

        repaint();
    }

    private void applyKnockback(Player p, float sourceX, float sourceY, float horizForce, float vertForce){
        float px  = p.getX() + p.getWidth() / 2f;
        float py  = p.getY() + p.getHeight() / 2f;
        float dirX = px - sourceX;
        float dirY = py - sourceY;
        float len = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        if(len == 0){ dirX = 1; len = 1; }
        p.applyKnockback((dirX / len) * horizForce, vertForce);
    }

    @Override
    public void keyPressed(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_ENTER){
            if(gameState == GameState.START || gameState == GameState.WIN || gameState == GameState.LOSE){
                startGame();
                return;
            }
        }
        if(gameState == GameState.PLAYING) player.setKey(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e){
        if(gameState == GameState.PLAYING) player.setKey(e.getKeyCode(), false);
    }

    @Override
    public void mousePressed(MouseEvent e){
        if(gameState == GameState.PLAYING) player.teleportTo(e.getX(), e.getY());
    }

    @Override public void keyTyped(KeyEvent e){}
    @Override public void mouseClicked(MouseEvent e){}
    @Override public void mouseReleased(MouseEvent e){}
    @Override public void mouseEntered(MouseEvent e){}
    @Override public void mouseExited(MouseEvent e){}
}