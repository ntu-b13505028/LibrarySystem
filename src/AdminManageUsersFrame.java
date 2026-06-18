import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AdminManageUsersFrame extends JFrame {
    private User adminUser;
    private UserDAO userDAO;
    private DefaultTableModel tableModel;
    private JTable usersTable;

    public AdminManageUsersFrame(User adminUser) {
        this.adminUser = adminUser;
        userDAO = new UserDAO();

        setTitle("Library System - Manage Users");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton suspendButton = new JButton("Suspend Selected User");
        JButton reactivateButton = new JButton("Reactivate Selected User");
        JButton backButton = new JButton("Back");

        topPanel.add(refreshButton);
        topPanel.add(suspendButton);
        topPanel.add(reactivateButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "User ID", "Student No", "Name", "Role Level", "Status", "Created At"
        };
        tableModel = new DefaultTableModel(columns, 0);
        usersTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(usersTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadUsers());
        suspendButton.addActionListener(e -> suspendSelectedUser());
        reactivateButton.addActionListener(e -> reactivateSelectedUser());
        backButton.addActionListener(e -> backToDashboard());

        loadUsers();
    }

    private void loadUsers() {
        List<Object[]> users = userDAO.getAllUsers();

        tableModel.setRowCount(0);

        for (Object[] user : users) {
            tableModel.addRow(user);
        }
    }

    private void suspendSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user first");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if (status.equals("SUSPENDED")) {
            JOptionPane.showMessageDialog(this, "User is already suspended");
            return;
        }

        boolean success = userDAO.suspendUser(userId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Update successful");
            loadUsers();
        }
    }

    private void reactivateSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user first");
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if (status.equals("ACTIVE")) {
            JOptionPane.showMessageDialog(this, "User is already active");
            return;
        }

        boolean success = userDAO.reactivateUser(userId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Update successful");
            loadUsers();
        }
    }

    private void backToDashboard() {
        dispose();

        AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(adminUser);
        adminDashboardFrame.setVisible(true);
    }
}
