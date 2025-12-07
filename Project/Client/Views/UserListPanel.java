package Client.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;

import Common.User;

public class UserListPanel extends JPanel {
    private JList<User> userList;
    private DefaultListModel<User> listModel;

    public UserListPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Players"));

        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        userList.setCellRenderer(new UserCellRenderer());

        add(new JScrollPane(userList), BorderLayout.CENTER);
    }

    public void updateUserList(List<User> users) {
        listModel.clear();
        // Sort by points (desc), then name (asc)
        users.sort((u1, u2) -> {
            int pointDiff = u2.getPoints() - u1.getPoints();
            if (pointDiff != 0) {
                return pointDiff;
            }
            return u1.getClientName().compareToIgnoreCase(u2.getClientName());
        });

        for (User user : users) {
            listModel.addElement(user);
        }
    }

    private class UserCellRenderer extends JLabel implements ListCellRenderer<User> {
        public UserCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends User> list, User user, int index,
                boolean isSelected, boolean cellHasFocus) {

            String status = "";
            if (user.isSpectator())
                status += " [SPEC]";
            else if (user.isAway())
                status += " [AWAY]";
            else if (user.isEliminated())
                status += " [ELIM]";
            else if (user.isReady())
                status += " [READY]";

            setText(String.format("%s (%d) - %d pts %s", user.getClientName(), user.getClientId(), user.getPoints(),
                    status));

            if (user.isEliminated()) {
                setForeground(Color.GRAY);
            } else if (user.isAway()) {
                setForeground(Color.ORANGE);
            } else if (user.isSpectator()) {
                setForeground(Color.BLUE);
            } else {
                setForeground(Color.BLACK);
            }

            if (isSelected) {
                setBackground(list.getSelectionBackground());
            } else {
                setBackground(list.getBackground());
            }

            return this;
        }
    }
}
