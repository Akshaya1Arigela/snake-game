import javax.swing.*;
import java.awt.*;

public class SnakeGame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    
    private final MenuPanel menuPanel;
    private final SettingsPanel settingsPanel;
    private final GamePanel gamePanel;

    public SnakeGame() {
        setTitle("Neon Snake");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Initialize panels
        settingsPanel = new SettingsPanel(this);
        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);

        // Add to card layout container
        mainContainer.add(menuPanel, "Menu");
        mainContainer.add(settingsPanel, "Settings");
        mainContainer.add(gamePanel, "Game");

        add(mainContainer);
        pack();
        setLocationRelativeTo(null); // Center window
    }

    public void showMainMenu() {
        cardLayout.show(mainContainer, "Menu");
        menuPanel.startMenuAnimation();
        menuPanel.requestFocusInWindow();
    }

    public void showSettings() {
        cardLayout.show(mainContainer, "Settings");
        settingsPanel.requestFocusInWindow();
    }

    public void startGame() {
        cardLayout.show(mainContainer, "Game");
        gamePanel.initGame();
    }

    public SettingsPanel getSettingsPanel() {
        return settingsPanel;
    }

    public static void main(String[] args) {
        // Run on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            SnakeGame game = new SnakeGame();
            game.setVisible(true);
            game.showMainMenu();
        });
    }
}
