package Client.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import Client.Client;
import Client.ClientGUI;
import Common.Constants;

public class GamePanel extends JPanel {
    private ClientGUI parent;
    private UserListPanel userListPanel;
    private JTextArea eventLog;
    private JLabel timerLabel;
    private JPanel controlsPanel;
    private JButton readyButton;
    private JButton[] rpsButtons;
    private JButton awayButton;
    private JButton spectatorButton;
    private JTextField chatField;
    private JPanel gameControlsPanel;
    private JLabel roomNameLabel;

    public GamePanel(ClientGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());

        // Left: User List
        userListPanel = new UserListPanel();
        userListPanel.setPreferredSize(new Dimension(200, 0));
        add(userListPanel, BorderLayout.WEST);

        // Center: Chat & Events
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Room Name Header
        roomNameLabel = new JLabel("Room: Lobby");
        roomNameLabel.setFont(roomNameLabel.getFont().deriveFont(16f));
        roomNameLabel.setHorizontalAlignment(JLabel.CENTER);
        roomNameLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        centerPanel.add(roomNameLabel, BorderLayout.NORTH);

        eventLog = new JTextArea();
        eventLog.setEditable(false);
        eventLog.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(eventLog);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chat & Events"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Top: Timer
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        timerLabel = new JLabel("Time: --");
        timerLabel.setFont(timerLabel.getFont().deriveFont(20f));
        topPanel.add(timerLabel);
        add(topPanel, BorderLayout.NORTH);

        // Bottom: Controls & Chat
        controlsPanel = new JPanel(new BorderLayout());

        // Game Controls (RPS + Status) - Wrapped in a panel to toggle visibility
        gameControlsPanel = new JPanel(new BorderLayout());

        // RPS Buttons
        JPanel rpsPanel = new JPanel(new FlowLayout());
        String[] choices = { Constants.ROCK, Constants.PAPER, Constants.SCISSORS, Constants.LIZARD, Constants.SPOCK };
        rpsButtons = new JButton[choices.length];
        for (int i = 0; i < choices.length; i++) {
            String choice = choices[i];
            JButton btn = new JButton(choice);
            btn.addActionListener(e -> sendPick(choice));
            rpsButtons[i] = btn;
            rpsPanel.add(btn);
        }
        gameControlsPanel.add(rpsPanel, BorderLayout.CENTER);

        // Status Buttons
        JPanel statusPanel = new JPanel(new FlowLayout());
        readyButton = new JButton("Ready");
        readyButton.addActionListener(e -> sendReady());
        statusPanel.add(readyButton);

        awayButton = new JButton("Toggle Away");
        awayButton.addActionListener(e -> toggleAway());
        statusPanel.add(awayButton);

        spectatorButton = new JButton("Toggle Spectator");
        spectatorButton.addActionListener(e -> toggleSpectator());
        statusPanel.add(spectatorButton);

        gameControlsPanel.add(statusPanel, BorderLayout.SOUTH);

        controlsPanel.add(gameControlsPanel, BorderLayout.NORTH);

        // Chat Input
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatField = new JTextField();
        chatField.addActionListener(e -> handleInput());
        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> handleInput());
        chatPanel.add(new JLabel("Chat/Command: "), BorderLayout.WEST);
        chatPanel.add(chatField, BorderLayout.CENTER);
        chatPanel.add(sendButton, BorderLayout.EAST);

        controlsPanel.add(chatPanel, BorderLayout.SOUTH);

        add(controlsPanel, BorderLayout.SOUTH);

        // Default to Lobby Mode (Game Controls Hidden)
        setLobbyMode(true);
    }

    private void handleInput() {
        String text = chatField.getText().trim();
        if (text.isEmpty())
            return;
        chatField.setText("");

        try {
            if (text.startsWith("/createroom ")) {
                String roomName = text.substring(12).trim();
                Client.INSTANCE.sendCreateRoom(roomName);
            } else if (text.startsWith("/joinroom ")) {
                String roomName = text.substring(10).trim();
                Client.INSTANCE.sendJoinRoom(roomName);
            } else {
                Client.INSTANCE.sendMessage(text);
            }
        } catch (IOException e) {
            log("Error sending message/command: " + e.getMessage());
        }
    }

    public void setLobbyMode(boolean isLobby) {
        SwingUtilities.invokeLater(() -> {
            gameControlsPanel.setVisible(!isLobby);
            if (isLobby) {
                timerLabel.setText("Lobby - Use /createroom or /joinroom");
            } else {
                timerLabel.setText("Time: --");
            }
        });
    }

    public void setRoomName(String roomName) {
        SwingUtilities.invokeLater(() -> {
            roomNameLabel.setText("Room: " + roomName);
        });
    }

    public void clearChat() {
        SwingUtilities.invokeLater(() -> {
            eventLog.setText("");
        });
    }

    private void sendPick(String choice) {
        try {
            Client.INSTANCE.sendPick(choice);
        } catch (IOException e) {
            log("Error sending pick: " + e.getMessage());
        }
    }

    private void sendReady() {
        try {
            Client.INSTANCE.sendReady();
        } catch (IOException e) {
            log("Error sending ready: " + e.getMessage());
        }
    }

    private void toggleAway() {
        try {
            boolean currentAway = Client.INSTANCE.getMyUser().isAway();
            Client.INSTANCE.sendStatus(!currentAway, Client.INSTANCE.getMyUser().isSpectator());
        } catch (IOException e) {
            log("Error toggling away: " + e.getMessage());
        }
    }

    private void toggleSpectator() {
        try {
            boolean currentSpec = Client.INSTANCE.getMyUser().isSpectator();
            Client.INSTANCE.sendStatus(Client.INSTANCE.getMyUser().isAway(), !currentSpec);
        } catch (IOException e) {
            log("Error toggling spectator: " + e.getMessage());
        }
    }

    public void log(String message) {
        SwingUtilities.invokeLater(() -> {
            eventLog.append(message + "\n");
            eventLog.setCaretPosition(eventLog.getDocument().getLength());
        });
    }

    public UserListPanel getUserListPanel() {
        return userListPanel;
    }

    public void setTimerText(String text) {
        SwingUtilities.invokeLater(() -> timerLabel.setText(text));
    }

    public void setControlsEnabled(boolean enabled) {
        SwingUtilities.invokeLater(() -> {
            for (JButton btn : rpsButtons) {
                btn.setEnabled(enabled);
            }
            readyButton.setEnabled(enabled);
        });
    }
}
