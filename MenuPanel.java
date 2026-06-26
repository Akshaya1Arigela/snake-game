import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class MenuPanel extends JPanel implements ActionListener {
    private final SnakeGame mainFrame;
    private final Timer menuTimer;

    // Wandering background snake parameters
    private final ArrayList<Point> bgSnake;
    private int bgDirection = 0; // 0: Right, 1: Down, 2: Left, 3: Up
    private final Random rand = new Random();
    private static final int CELL_SIZE = 25;
    private int cols, rows;

    // Colors
    private static final Color BG_COLOR = new Color(10, 15, 29);
    private static final Color CYAN_NEON = new Color(0, 242, 254);
    private static final Color PINK_NEON = new Color(255, 42, 109);
    private static final Color SNEAKY_GREEN = new Color(50, 255, 120, 30); // Very transparent for background effect

    public MenuPanel(SnakeGame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        // Initialize background snake
        bgSnake = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            bgSnake.add(new Point(10 - i, 12));
        }

        // Layout Components
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // Title spacer
        centerPanel.add(Box.createVerticalStrut(150));

        // Buttons
        SettingsPanel.NeonButton playBtn = new SettingsPanel.NeonButton("PLAY GAME", false);
        playBtn.setMaximumSize(new Dimension(240, 55));
        playBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        playBtn.addActionListener(e -> {
            SoundManager.playClickSound();
            stopMenuAnimation();
            mainFrame.startGame();
        });

        SettingsPanel.NeonButton settingsBtn = new SettingsPanel.NeonButton("SETTINGS", true);
        settingsBtn.setMaximumSize(new Dimension(240, 55));
        settingsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        settingsBtn.addActionListener(e -> {
            SoundManager.playClickSound();
            stopMenuAnimation();
            mainFrame.showSettings();
        });

        SettingsPanel.NeonButton quitBtn = new SettingsPanel.NeonButton("QUIT GAME", false);
        quitBtn.setMaximumSize(new Dimension(240, 55));
        quitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitBtn.addActionListener(e -> {
            SoundManager.playClickSound();
            System.exit(0);
        });

        centerPanel.add(playBtn);
        centerPanel.add(Box.createVerticalStrut(25));
        centerPanel.add(settingsBtn);
        centerPanel.add(Box.createVerticalStrut(25));
        centerPanel.add(quitBtn);

        add(centerPanel, BorderLayout.CENTER);

        // Start background animation timer (120ms steps)
        menuTimer = new Timer(120, this);
        menuTimer.start();
    }

    public void startMenuAnimation() {
        if (!menuTimer.isRunning()) {
            menuTimer.start();
        }
    }

    public void stopMenuAnimation() {
        menuTimer.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        cols = getWidth() / CELL_SIZE;
        rows = getHeight() / CELL_SIZE;

        // Draw wandering background snake
        drawBackgroundSnake(g2);

        // Draw Title with double neon glow layers
        String title = "NEON SNAKE";
        g2.setFont(new Font("Segoe UI", Font.BOLD, 68));
        FontMetrics fm = g2.getFontMetrics();
        int titleX = (getWidth() - fm.stringWidth(title)) / 2;
        int titleY = 100;

        // Cyan glow
        g2.setColor(new Color(0, 242, 254, 30));
        for (int i = 1; i <= 6; i++) {
            g2.drawString(title, titleX - i, titleY - i);
            g2.drawString(title, titleX + i, titleY + i);
        }

        // Pink secondary highlights on glow edge
        g2.setColor(new Color(255, 42, 109, 30));
        g2.drawString(title, titleX - 8, titleY + 4);
        g2.drawString(title, titleX + 8, titleY - 4);

        // Foreground text
        g2.setColor(CYAN_NEON);
        g2.drawString(title, titleX, titleY);

        // Subtitle/Developer tag
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(139, 148, 158));
        String devText = "CREATED BY ANTIGRAVITY";
        FontMetrics fmDev = g2.getFontMetrics();
        g2.drawString(devText, (getWidth() - fmDev.stringWidth(devText)) / 2, titleY + 30);
    }

    private void drawBackgroundSnake(Graphics2D g2) {
        g2.setColor(SNEAKY_GREEN);
        for (int i = 0; i < bgSnake.size(); i++) {
            Point p = bgSnake.get(i);
            int size = CELL_SIZE - 2;
            int x = p.x * CELL_SIZE + 1;
            int y = p.y * CELL_SIZE + 1;

            if (i == 0) { // Head
                g2.setColor(new Color(0, 242, 254, 45));
                g2.fillRoundRect(x, y, size, size, 10, 10);
                g2.setColor(SNEAKY_GREEN);
            } else { // Body
                g2.fillRoundRect(x, y, size, size, 8, 8);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Wandering snake movement logic
        if (cols <= 0 || rows <= 0) return;

        // Occasionally change direction randomly (25% chance per step)
        if (rand.nextInt(4) == 0) {
            int newDir = rand.nextInt(4);
            // Don't turn 180 degrees backwards
            if (Math.abs(newDir - bgDirection) != 2) {
                bgDirection = newDir;
            }
        }

        Point head = bgSnake.get(0);
        Point newHead = new Point(head);

        switch (bgDirection) {
            case 0: newHead.x++; break; // Right
            case 1: newHead.y++; break; // Down
            case 2: newHead.x--; break; // Left
            case 3: newHead.y--; break; // Up
        }

        // Wrap around menu borders
        if (newHead.x >= cols) newHead.x = 0;
        else if (newHead.x < 0) newHead.x = cols - 1;

        if (newHead.y >= rows) newHead.y = 0;
        else if (newHead.y < 0) newHead.y = rows - 1;

        // Move body segments
        bgSnake.add(0, newHead);
        bgSnake.remove(bgSnake.size() - 1);

        repaint();
    }
}
