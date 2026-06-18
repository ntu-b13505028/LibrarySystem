import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AdminReservationsFrame extends JFrame {
    private User adminUser;
    private ReservationDAO reservationDAO;
    private DefaultTableModel tableModel;

    public AdminReservationsFrame(User adminUser) {
        this.adminUser = adminUser;
        reservationDAO = new ReservationDAO();

        setTitle("Library System - All Reservations");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        topPanel.add(refreshButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Reservation ID", "Student No", "User Name", "Book ID",
                "Title", "Reservation Time", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        JTable reservationsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadReservations());
        backButton.addActionListener(e -> backToDashboard());

        loadReservations();
    }

    private void loadReservations() {
        List<Object[]> reservations = reservationDAO.getAllReservations();

        tableModel.setRowCount(0);

        for (Object[] reservation : reservations) {
            tableModel.addRow(reservation);
        }
    }

    private void backToDashboard() {
        dispose();

        AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(adminUser);
        adminDashboardFrame.setVisible(true);
    }
}
