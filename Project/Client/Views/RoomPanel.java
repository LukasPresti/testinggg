package Client.Views;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import Client.Client;
import Client.ClientGUI;

public class RoomPanel extends JPanel {
    private JTextField roomNameField;
    private JButton createButton;
    private JButton joinButton;
    private ClientGUI parent;

    public RoomPanel(ClientGUI parent) {
        this.parent = parent;
        setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel("Enter Room Name:");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        roomNameField = new JTextField();
        roomNameField.setMaximumSize(new Dimension(200, 30));
        roomNameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        createButton = new JButton("Create Room");
        joinButton = new JButton("Join Room");

        createButton.addActionListener(e -> {
            String roomName = roomNameField.getText();
            if (!roomName.isEmpty()) {
                try {
                    Client.INSTANCE.sendCreateRoom(roomName);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        joinButton.addActionListener(e -> {
            String roomName = roomNameField.getText();
            if (!roomName.isEmpty()) {
                try {
                    Client.INSTANCE.sendJoinRoom(roomName);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        buttonPanel.add(createButton);
        buttonPanel.add(joinButton);

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(label);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(roomNameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(buttonPanel);
        centerPanel.add(Box.createVerticalGlue());

        add(centerPanel, BorderLayout.CENTER);
    }
}
