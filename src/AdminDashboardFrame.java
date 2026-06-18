import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class AdminDashboardFrame extends JFrame {
    private User adminUser;

    public AdminDashboardFrame(User adminUser) {
        this.adminUser = adminUser;

        setTitle("Library System - Admin Dashboard");
        setSize(420, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel welcomeLabel = new JLabel("Admin Dashboard - Welcome, " + adminUser.getName());
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(welcomeLabel, gbc);

        JButton viewBorrowRecordsButton = new JButton("View All Borrow Records");
        gbc.gridy = 1;
        add(viewBorrowRecordsButton, gbc);

        JButton viewBooksButton = new JButton("View All Books");
        gbc.gridy = 2;
        add(viewBooksButton, gbc);

        JButton manageUsersButton = new JButton("Manage Users");
        gbc.gridy = 3;
        add(manageUsersButton, gbc);

        JButton viewReservationsButton = new JButton("View Reservations");
        gbc.gridy = 4;
        add(viewReservationsButton, gbc);

        JButton viewStatisticsButton = new JButton("View Statistics");
        gbc.gridy = 5;
        add(viewStatisticsButton, gbc);

        JButton logoutButton = new JButton("Logout");
        gbc.gridy = 6;
        add(logoutButton, gbc);

        viewBorrowRecordsButton.addActionListener(e -> openBorrowRecords());

        viewBooksButton.addActionListener(e -> openManageBooks());

        manageUsersButton.addActionListener(e -> openManageUsers());

        viewReservationsButton.addActionListener(e -> openReservations());

        viewStatisticsButton.addActionListener(e -> openStatistics());

        logoutButton.addActionListener(e -> logout());
    }

    private void openBorrowRecords() {
        dispose();

        AdminBorrowRecordsFrame adminBorrowRecordsFrame = new AdminBorrowRecordsFrame(adminUser);
        adminBorrowRecordsFrame.setVisible(true);
    }

    private void openManageUsers() {
        dispose();

        AdminManageUsersFrame adminManageUsersFrame = new AdminManageUsersFrame(adminUser);
        adminManageUsersFrame.setVisible(true);
    }

    private void openManageBooks() {
        dispose();

        AdminManageBooksFrame adminManageBooksFrame = new AdminManageBooksFrame(adminUser);
        adminManageBooksFrame.setVisible(true);
    }

    private void openReservations() {
        dispose();

        AdminReservationsFrame adminReservationsFrame = new AdminReservationsFrame(adminUser);
        adminReservationsFrame.setVisible(true);
    }

    private void openStatistics() {
        dispose();

        AdminStatisticsFrame adminStatisticsFrame = new AdminStatisticsFrame(adminUser);
        adminStatisticsFrame.setVisible(true);
    }

    private void logout() {
        dispose();

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
    }
}
