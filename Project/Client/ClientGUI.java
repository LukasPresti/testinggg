package Client;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import Client.Views.ConnectionPanel;
import Client.Views.GamePanel;
import Common.Constants;

public class ClientGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private ConnectionPanel connectionPanel;
    private GamePanel gamePanel;

    public ClientGUI() {
        super("Rock Paper Scissors - Milestone 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(800, 600));

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                Client.INSTANCE.close();
            }
        });

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        connectionPanel = new ConnectionPanel(this);
        gamePanel = new GamePanel(this);

        mainPanel.add(connectionPanel, "CONNECTION");
        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void showGamePanel() {
        cardLayout.show(mainPanel, "GAME");
    }

    public void showConnectionPanel() {
        cardLayout.show(mainPanel, "CONNECTION");
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientGUI());
    }
}
