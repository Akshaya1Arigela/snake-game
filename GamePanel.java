import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private final SnakeGame mainFrame;
    private final Timer gameLoopTimer;

    // Grid Dimensions
    private static final int CELL_SIZE = 20;
    private static final int GRID_WIDTH = 40;  // 800px width
    private static final int GRID_HEIGHT = 27; // 540px height
    private static final int HUD_HEIGHT = 60;  // 60px HUD at top
    
    // Game State
    public enum GameState { RUNNING, PAUSED, GAME_OVER }
    private GameState state;

    // Settings
    private int baseSpeedDelay; // in ms
    private int currentSpeedDelay;
    private boolean wrapAround;

    // Snake properties
    private final ArrayList<Point> snake;
    private Direction direction;
    private Direction nextDirection;
    private boolean growSnake;

    // Food properties
    private Point food;
    private final Random rand;

    // Particles
    private final ArrayList<Particle> particles;

    // Score
    private int score;
    private int highScore;
    private static final String HIGH_SCORE_FILE = "high_score.txt";

    // Visual styles
    private static final Color BG_COLOR = new Color(10, 15, 29);
    private static final Color PANEL_BG = new Color(20, 25, 45);
    private static final Color CYAN_NEON = new Color(0, 242, 254);
    private static final Color PINK_NEON = new Color(255, 42, 109);
    private static final Color TEXT_COLOR = new Color(240, 246, 252);
    private static final Color GRID_COLOR = new Color(25, 30, 50);

    // Speed tracking
    private long lastMoveTime;

    public GamePanel(SnakeGame mainFrame) {
        this.mainFrame = mainFrame;
        this.rand = new Random();
        this.snake = new ArrayList<>();
        this.particles = new ArrayList<>();
        
        setPreferredSize(new Dimension(800, 600));
        setBackground(BG_COLOR);
        setFocusable(true);
        addKeyListener(this);

        loadHighScore();

        // 60 FPS animation timer (~16ms)
        gameLoopTimer = new Timer(16, this);
    }

    public void initGame() {
        // Fetch configurations from Settings
        String speedOption = mainFrame.getSettingsPanel().getGameSpeed();
        if (speedOption.equals("Easy")) {
            baseSpeedDelay = 140;
        } else if (speedOption.equals("Hard")) {
            baseSpeedDelay = 60;
        } else { // Medium
            baseSpeedDelay = 95;
        }
        currentSpeedDelay = baseSpeedDelay;
        wrapAround = mainFrame.getSettingsPanel().isWrapAround();

        // Reset state
        state = GameState.RUNNING;
        score = 0;
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        growSnake = false;

        // Reset snake body
        snake.clear();
        int startX = GRID_WIDTH / 2;
        int startY = GRID_HEIGHT / 2;
        snake.add(new Point(startX, startY));
        snake.add(new Point(startX - 1, startY));
        snake.add(new Point(startX - 2, startY));

        spawnFood();
        particles.clear();

        lastMoveTime = System.currentTimeMillis();
        gameLoopTimer.start();
        
        requestFocusInWindow();
    }

    private void spawnFood() {
        while (true) {
            int rx = rand.nextInt(GRID_WIDTH);
            int ry = rand.nextInt(GRID_HEIGHT);
            Point p = new Point(rx, ry);
            
            // Check if food coordinates collide with the snake
            boolean onSnake = false;
            for (Point segment : snake) {
                if (segment.equals(p)) {
                    onSnake = true;
                    break;
                }
            }
            if (!onSnake) {
                food = p;
                break;
            }
        }
    }

    private void loadHighScore() {
        File file = new File(HIGH_SCORE_FILE);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                highScore = Integer.parseInt(reader.readLine().trim());
            } catch (Exception e) {
                highScore = 0;
            }
        } else {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        if (score > highScore) {
            highScore = score;
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
                writer.write(String.valueOf(highScore));
            } catch (Exception e) {
                // Ignore write errors
            }
        }
    }

    // 60 FPS Update Loop
    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.RUNNING) {
            long now = System.currentTimeMillis();
            if (now - lastMoveTime >= currentSpeedDelay) {
                moveSnake();
                lastMoveTime = now;
            }
        }
        
        // Update particles (always run, even if game is paused/over)
        updateParticles();

        repaint();
    }

    private void moveSnake() {
        direction = nextDirection;
        Point head = snake.get(0);
        Point newHead = new Point(head);

        switch (direction) {
            case UP: newHead.y--; break;
            case DOWN: newHead.y++; break;
            case LEFT: newHead.x--; break;
            case RIGHT: newHead.x++; break;
        }

        // Border Collisions
        if (wrapAround) {
            if (newHead.x >= GRID_WIDTH) newHead.x = 0;
            else if (newHead.x < 0) newHead.x = GRID_WIDTH - 1;

            if (newHead.y >= GRID_HEIGHT) newHead.y = 0;
            else if (newHead.y < 0) newHead.y = GRID_HEIGHT - 1;
        } else {
            if (newHead.x >= GRID_WIDTH || newHead.x < 0 || newHead.y >= GRID_HEIGHT || newHead.y < 0) {
                gameOver();
                return;
            }
        }

        // Self Collisions
        for (int i = 0; i < snake.size(); i++) {
            if (snake.get(i).equals(newHead)) {
                gameOver();
                return;
            }
        }

        // Move body
        snake.add(0, newHead);

        // Check Food Collision
        if (newHead.equals(food)) {
            score += 10;
            growSnake = true;
            SoundManager.playEatSound();
            spawnParticles(food.x * CELL_SIZE + CELL_SIZE / 2, food.y * CELL_SIZE + HUD_HEIGHT + CELL_SIZE / 2);
            spawnFood();
            
            // Gradually speed up
            if (currentSpeedDelay > 40) {
                currentSpeedDelay -= 2;
            }
        }

        if (!growSnake) {
            snake.remove(snake.size() - 1);
        } else {
            growSnake = false;
        }
    }

    private void gameOver() {
        state = GameState.GAME_OVER;
        saveHighScore();
        SoundManager.playGameOverSound();
    }

    private void spawnParticles(int x, int y) {
        for (int i = 0; i < 20; i++) {
            particles.add(new Particle(x, y, PINK_NEON));
        }
    }

    private void updateParticles() {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            if (!p.update()) {
                particles.remove(i);
            }
        }
    }

    // Drawing System
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. Draw Grid
        g2.setColor(GRID_COLOR);
        for (int x = 0; x <= GRID_WIDTH; x++) {
            g2.drawLine(x * CELL_SIZE, HUD_HEIGHT, x * CELL_SIZE, getHeight());
        }
        for (int y = 0; y <= GRID_HEIGHT; y++) {
            g2.drawLine(0, HUD_HEIGHT + y * CELL_SIZE, getWidth(), HUD_HEIGHT + y * CELL_SIZE);
        }

        // 2. Draw Food with Pulse Glow
        double time = System.currentTimeMillis() / 150.0;
        double pulseRadius = CELL_SIZE / 2.0 + 4.0 * Math.sin(time);
        
        int foodCenterX = food.x * CELL_SIZE + CELL_SIZE / 2;
        int foodCenterY = food.y * CELL_SIZE + HUD_HEIGHT + CELL_SIZE / 2;

        // Draw radial food glow
        g2.setColor(new Color(PINK_NEON.getRed(), PINK_NEON.getGreen(), PINK_NEON.getBlue(), 40));
        g2.fillOval(foodCenterX - (int)pulseRadius - 5, foodCenterY - (int)pulseRadius - 5, (int)pulseRadius * 2 + 10, (int)pulseRadius * 2 + 10);
        g2.setColor(new Color(PINK_NEON.getRed(), PINK_NEON.getGreen(), PINK_NEON.getBlue(), 120));
        g2.fillOval(foodCenterX - (int)pulseRadius, foodCenterY - (int)pulseRadius, (int)pulseRadius * 2, (int)pulseRadius * 2);

        // Core of Food
        g2.setColor(Color.WHITE);
        g2.fillOval(foodCenterX - 4, foodCenterY - 4, 8, 8);

        // 3. Draw Snake
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            int sx = p.x * CELL_SIZE + 1;
            int sy = p.y * CELL_SIZE + HUD_HEIGHT + 1;
            int size = CELL_SIZE - 2;

            if (i == 0) { // Head
                g2.setColor(CYAN_NEON);
                g2.fillRoundRect(sx, sy, size, size, 12, 12);
                
                // Eyes based on direction
                g2.setColor(Color.BLACK);
                int eyeSize = 4;
                switch (direction) {
                    case RIGHT:
                        g2.fillOval(sx + size - 8, sy + 4, eyeSize, eyeSize);
                        g2.fillOval(sx + size - 8, sy + size - 8, eyeSize, eyeSize);
                        break;
                    case LEFT:
                        g2.fillOval(sx + 4, sy + 4, eyeSize, eyeSize);
                        g2.fillOval(sx + 4, sy + size - 8, eyeSize, eyeSize);
                        break;
                    case UP:
                        g2.fillOval(sx + 4, sy + 4, eyeSize, eyeSize);
                        g2.fillOval(sx + size - 8, sy + 4, eyeSize, eyeSize);
                        break;
                    case DOWN:
                        g2.fillOval(sx + 4, sy + size - 8, eyeSize, eyeSize);
                        g2.fillOval(sx + size - 8, sy + size - 8, eyeSize, eyeSize);
                        break;
                }
            } else { // Body
                // Smooth color gradient from Cyan to Purple/Blue
                float ratio = (float) i / snake.size();
                int r = (int) (CYAN_NEON.getRed() * (1 - ratio) + PINK_NEON.getRed() * ratio);
                int gVal = (int) (CYAN_NEON.getGreen() * (1 - ratio) + PINK_NEON.getGreen() * ratio);
                int b = (int) (CYAN_NEON.getBlue() * (1 - ratio) + PINK_NEON.getBlue() * ratio);
                
                g2.setColor(new Color(r, gVal, b));
                g2.fillRoundRect(sx, sy, size, size, 8, 8);
            }
        }

        // 4. Draw Particles
        for (Particle p : particles) {
            p.draw(g2);
        }

        // 5. Draw HUD Bar at top
        g2.setColor(PANEL_BG);
        g2.fillRect(0, 0, getWidth(), HUD_HEIGHT);
        g2.setColor(CYAN_NEON);
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawLine(0, HUD_HEIGHT, getWidth(), HUD_HEIGHT);

        // HUD Text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.setColor(TEXT_COLOR);
        g2.drawString("SCORE: " + score, 30, 36);
        
        String highText = "HIGH SCORE: " + Math.max(score, highScore);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(highText, getWidth() - fm.stringWidth(highText) - 30, 36);

        // Pause/Controls Hint in HUD
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(139, 148, 158));
        String hint = "ESC to Pause  |  Arrow Keys to Move";
        g2.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2 + 10, 35);

        // 6. Pause Overlay
        if (state == GameState.PAUSED) {
            g2.setColor(new Color(10, 15, 29, 200));
            g2.fillRect(0, HUD_HEIGHT, getWidth(), getHeight() - HUD_HEIGHT);
            
            g2.setFont(new Font("Segoe UI", Font.BOLD, 48));
            g2.setColor(CYAN_NEON);
            String pausedStr = "PAUSED";
            FontMetrics fmP = g2.getFontMetrics();
            g2.drawString(pausedStr, (getWidth() - fmP.stringWidth(pausedStr)) / 2, 280);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(TEXT_COLOR);
            String resumeStr = "Press ESC to Resume";
            FontMetrics fmR = g2.getFontMetrics();
            g2.drawString(resumeStr, (getWidth() - fmR.stringWidth(resumeStr)) / 2, 330);
        }

        // 7. Game Over Overlay
        if (state == GameState.GAME_OVER) {
            g2.setColor(new Color(10, 15, 29, 220));
            g2.fillRect(0, HUD_HEIGHT, getWidth(), getHeight() - HUD_HEIGHT);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 54));
            g2.setColor(PINK_NEON);
            String goStr = "GAME OVER";
            FontMetrics fmGo = g2.getFontMetrics();
            g2.drawString(goStr, (getWidth() - fmGo.stringWidth(goStr)) / 2, 250);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.setColor(TEXT_COLOR);
            String finalScoreStr = "Final Score: " + score;
            FontMetrics fmS = g2.getFontMetrics();
            g2.drawString(finalScoreStr, (getWidth() - fmS.stringWidth(finalScoreStr)) / 2, 310);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g2.setColor(new Color(160, 170, 190));
            String restartStr = "Press SPACE to Restart  |  Press ESC for Main Menu";
            FontMetrics fmRest = g2.getFontMetrics();
            g2.drawString(restartStr, (getWidth() - fmRest.stringWidth(restartStr)) / 2, 380);
        }
    }

    // Key Listeners
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (state == GameState.RUNNING) {
            if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && direction != Direction.RIGHT) {
                nextDirection = Direction.LEFT;
            } else if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && direction != Direction.LEFT) {
                nextDirection = Direction.RIGHT;
            } else if ((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && direction != Direction.DOWN) {
                nextDirection = Direction.UP;
            } else if ((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && direction != Direction.UP) {
                nextDirection = Direction.DOWN;
            } else if (key == KeyEvent.VK_ESCAPE) {
                state = GameState.PAUSED;
                SoundManager.playClickSound();
            }
        } else if (state == GameState.PAUSED) {
            if (key == KeyEvent.VK_ESCAPE) {
                state = GameState.RUNNING;
                SoundManager.playClickSound();
                lastMoveTime = System.currentTimeMillis();
            }
        } else if (state == GameState.GAME_OVER) {
            if (key == KeyEvent.VK_SPACE) {
                SoundManager.playClickSound();
                initGame();
            } else if (key == KeyEvent.VK_ESCAPE) {
                SoundManager.playClickSound();
                gameLoopTimer.stop();
                mainFrame.showMainMenu();
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    // Particle logic inside GamePanel for self-containment
    private static class Particle {
        double x, y;
        double dx, dy;
        int life;
        int maxLife;
        Color color;

        public Particle(double x, double y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            
            Random r = new Random();
            double angle = r.nextDouble() * 2.0 * Math.PI;
            double speed = 1.0 + r.nextDouble() * 4.0;
            this.dx = Math.cos(angle) * speed;
            this.dy = Math.sin(angle) * speed;
            
            this.maxLife = 15 + r.nextInt(15);
            this.life = maxLife;
        }

        public boolean update() {
            x += dx;
            y += dy;
            // Add gravity/drag
            dx *= 0.95;
            dy *= 0.95;
            life--;
            return life > 0;
        }

        public void draw(Graphics2D g2) {
            double alphaRatio = (double) life / maxLife;
            int alpha = (int) (255.0 * alphaRatio);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            
            int size = (int) (3.0 + 3.0 * alphaRatio);
            g2.fillOval((int) x - size / 2, (int) y - size / 2, size, size);
        }
    }
}
