import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class DueReminderFrame extends JFrame {
    private User user;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel tableModel;

    public DueReminderFrame(User user) {
        this.user = user;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - Due Reminders");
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
                "Record ID", "Book ID", "Title", "Borrow Date",
                "Due Date", "Borrow Days", "Status", "Reminder"
        };
        tableModel = new DefaultTableModel(columns, 0);
        JTable reminderTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(reminderTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadReminders());
        backButton.addActionListener(e -> backToDashboard());

        loadReminders();
    }

    private void loadReminders() {
        List<Object[]> records = borrowRecordDAO.getDueReminders(user);

        tableModel.setRowCount(0);

        for (Object[] record : records) {
            tableModel.addRow(record);
        }
    }

    private void backToDashboard() {
        dispose();

        UserDashboardFrame dashboardFrame = new UserDashboardFrame(user);
        dashboardFrame.setVisible(true);
    }
}
