import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class SettingsPanel extends JPanel {
    private final SnakeGame mainFrame;
    private String speed = "Medium";
    private boolean wrapAround = false;

    // Premium Color Palette
    private static final Color BG_COLOR = new Color(10, 15, 29);
    private static final Color PANEL_BG = new Color(20, 25, 45);
    private static final Color TEXT_COLOR = new Color(240, 246, 252);
    private static final Color CYAN_NEON = new Color(0, 242, 254);
    private static final Color PINK_NEON = new Color(255, 42, 109);
    private static final Color BORDER_COLOR = new Color(48, 54, 75);

    public SettingsPanel(SnakeGame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        // Header Panel
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 42));
                
                // Draw Title with Neon Glow
                String text = "SETTINGS";
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = 70;

                // Glow layers
                g2.setColor(new Color(0, 242, 254, 50));
                g2.drawString(text, x - 2, y - 2);
                g2.drawString(text, x + 2, y + 2);
                g2.drawString(text, x - 1, y + 1);
                g2.drawString(text, x + 1, y - 1);

                // Foreground text
                g2.setColor(CYAN_NEON);
                g2.drawString(text, x, y);
            }
        };
        headerPanel.setPreferredSize(new Dimension(800, 120));
        headerPanel.setOpaque(false);
        add(headerPanel, BorderLayout.NORTH);

        // Settings Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Speed Setting (Difficulty)
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel speedLabel = createStyledLabel("DIFFICULTY", 18);
        contentPanel.add(speedLabel, gbc);

        gbc.gridx = 1;
        JPanel speedButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        speedButtons.setOpaque(false);
        
        NeonToggleButton easyBtn = new NeonToggleButton("EASY");
        NeonToggleButton medBtn = new NeonToggleButton("MEDIUM");
        NeonToggleButton hardBtn = new NeonToggleButton("HARD");
        
        ButtonGroup speedGroup = new ButtonGroup();
        speedGroup.add(easyBtn);
        speedGroup.add(medBtn);
        speedGroup.add(hardBtn);
        
        // Default selected speed
        medBtn.setSelected(true);

        easyBtn.addActionListener(e -> { speed = "Easy"; SoundManager.playClickSound(); });
        medBtn.addActionListener(e -> { speed = "Medium"; SoundManager.playClickSound(); });
        hardBtn.addActionListener(e -> { speed = "Hard"; SoundManager.playClickSound(); });

        speedButtons.add(easyBtn);
        speedButtons.add(medBtn);
        speedButtons.add(hardBtn);
        contentPanel.add(speedButtons, gbc);

        // Wall Mode Setting
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel wallLabel = createStyledLabel("WALL COLLISION", 18);
        contentPanel.add(wallLabel, gbc);

        gbc.gridx = 1;
        JPanel wallButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        wallButtons.setOpaque(false);
        
        NeonToggleButton deathBtn = new NeonToggleButton("DEATH");
        NeonToggleButton wrapBtn = new NeonToggleButton("WRAP AROUND");
        
        ButtonGroup wallGroup = new ButtonGroup();
        wallGroup.add(deathBtn);
        wallGroup.add(wrapBtn);
        
        deathBtn.setSelected(true);

        deathBtn.addActionListener(e -> { wrapAround = false; SoundManager.playClickSound(); });
        wrapBtn.addActionListener(e -> { wrapAround = true; SoundManager.playClickSound(); });

        wallButtons.add(deathBtn);
        wallButtons.add(wrapBtn);
        contentPanel.add(wallButtons, gbc);

        // Sound Setting
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel soundLabel = createStyledLabel("SOUND EFFECTS", 18);
        contentPanel.add(soundLabel, gbc);

        gbc.gridx = 1;
        JPanel soundButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        soundButtons.setOpaque(false);

        NeonToggleButton soundOnBtn = new NeonToggleButton("ON");
        NeonToggleButton soundOffBtn = new NeonToggleButton("OFF");
        
        ButtonGroup soundGroup = new ButtonGroup();
        soundGroup.add(soundOnBtn);
        soundGroup.add(soundOffBtn);

        if (SoundManager.isSoundEnabled()) {
            soundOnBtn.setSelected(true);
        } else {
            soundOffBtn.setSelected(true);
        }

        soundOnBtn.addActionListener(e -> { SoundManager.setSoundEnabled(true); SoundManager.playClickSound(); });
        soundOffBtn.addActionListener(e -> { SoundManager.setSoundEnabled(false); });

        soundButtons.add(soundOnBtn);
        soundButtons.add(soundOffBtn);
        contentPanel.add(soundButtons, gbc);

        add(contentPanel, BorderLayout.CENTER);

        // Footer / Control Panel
        JPanel footerPanel = new JPanel();
        footerPanel.setPreferredSize(new Dimension(800, 120));
        footerPanel.setOpaque(false);
        
        NeonButton backBtn = new NeonButton("BACK TO MENU", true);
        backBtn.setPreferredSize(new Dimension(220, 50));
        backBtn.addActionListener(e -> {
            SoundManager.playClickSound();
            mainFrame.showMainMenu();
        });
        
        footerPanel.add(backBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JLabel createStyledLabel(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    public String getGameSpeed() {
        return speed;
    }

    public boolean isWrapAround() {
        return wrapAround;
    }

    // Custom Button with Neon Glow and Hover Effects
    public static class NeonButton extends JButton {
        private final boolean isPink;
        private boolean isHovered = false;

        public NeonButton(String text, boolean isPink) {
            super(text);
            this.isPink = isPink;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(TEXT_COLOR);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color accent = isPink ? PINK_NEON : CYAN_NEON;
            
            // Draw background glow on hover
            if (isHovered) {
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
                g2.fill(new RoundRectangle2D.Float(5, 5, getWidth() - 10, getHeight() - 10, 15, 15));
            } else {
                g2.setColor(PANEL_BG);
                g2.fill(new RoundRectangle2D.Float(5, 5, getWidth() - 10, getHeight() - 10, 15, 15));
            }

            // Draw glowing border
            int alpha = isHovered ? 255 : 120;
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha));
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Float(5, 5, getWidth() - 10, getHeight() - 10, 15, 15));

            // Draw label
            g2.setColor(isHovered ? accent : TEXT_COLOR);
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }

    // Custom Toggle Button representing Radio Button/Toggle style selection
    public static class NeonToggleButton extends JToggleButton {
        private boolean isHovered = false;

        public NeonToggleButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(TEXT_COLOR);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            boolean selected = isSelected();
            Color accent = selected ? CYAN_NEON : BORDER_COLOR;
            
            // Draw background fill
            if (selected) {
                g2.setColor(new Color(CYAN_NEON.getRed(), CYAN_NEON.getGreen(), CYAN_NEON.getBlue(), 30));
            } else if (isHovered) {
                g2.setColor(new Color(PANEL_BG.getRed(), PANEL_BG.getGreen(), PANEL_BG.getBlue(), 120));
            } else {
                g2.setColor(PANEL_BG);
            }
            g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, 10, 10));

            // Draw border
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(selected ? 2.5f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, 10, 10));

            // Draw Text
            g2.setColor(selected ? CYAN_NEON : (isHovered ? TEXT_COLOR : new Color(160, 170, 190)));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }
}
