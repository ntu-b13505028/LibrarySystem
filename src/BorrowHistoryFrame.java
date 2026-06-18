import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class BorrowHistoryFrame extends JFrame {
    private User user;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel tableModel;

    public BorrowHistoryFrame(User user) {
        this.user = user;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - Borrow History");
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
                "Due Date", "Return Date", "Borrow Days", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        JTable historyTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadBorrowHistory());
        backButton.addActionListener(e -> backToDashboard());

        loadBorrowHistory();
    }

    private void loadBorrowHistory() {
        List<Object[]> records = borrowRecordDAO.getBorrowHistory(user);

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
