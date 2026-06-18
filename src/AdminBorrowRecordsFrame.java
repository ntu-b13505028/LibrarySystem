import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AdminBorrowRecordsFrame extends JFrame {
    private User adminUser;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel tableModel;
    private JTextField keywordField;

    public AdminBorrowRecordsFrame(User adminUser) {
        this.adminUser = adminUser;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - All Borrow Records");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel keywordLabel = new JLabel("Keyword:");
        keywordField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        topPanel.add(keywordLabel);
        topPanel.add(keywordField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);
        topPanel.add(refreshButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Record ID", "Student No", "User Name", "Book ID", "Book Title",
                "Borrow Date", "Due Date", "Return Date", "Borrow Days", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        JTable recordsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(recordsTable);
        add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchBorrowRecords());
        showAllButton.addActionListener(e -> showAllBorrowRecords());
        refreshButton.addActionListener(e -> searchBorrowRecords());
        backButton.addActionListener(e -> backToDashboard());

        showAllBorrowRecords();
    }

    private void searchBorrowRecords() {
        String keyword = keywordField.getText();
        List<Object[]> records = borrowRecordDAO.getBorrowRecordsByStudent(keyword);

        refreshTable(records);
    }

    private void showAllBorrowRecords() {
        keywordField.setText("");
        List<Object[]> records = borrowRecordDAO.getAllBorrowRecords();

        refreshTable(records);
    }

    private void refreshTable(List<Object[]> records) {
        tableModel.setRowCount(0);

        for (Object[] record : records) {
            tableModel.addRow(record);
        }
    }

    private void backToDashboard() {
        dispose();

        AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(adminUser);
        adminDashboardFrame.setVisible(true);
    }
}
