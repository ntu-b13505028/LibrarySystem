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

public class MyBorrowedBooksFrame extends JFrame {
    private User user;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel tableModel;
    private JTable borrowedBooksTable;

    public MyBorrowedBooksFrame(User user) {
        this.user = user;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - My Borrowed Books");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton returnButton = new JButton("Return Selected Book");
        JButton backButton = new JButton("Back");

        topPanel.add(refreshButton);
        topPanel.add(returnButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Record ID", "Book ID", "Title", "Borrow Date",
                "Due Date", "Borrow Days", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        borrowedBooksTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(borrowedBooksTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadBorrowedBooks());
        returnButton.addActionListener(e -> returnSelectedBook());
        backButton.addActionListener(e -> backToDashboard());

        loadBorrowedBooks();
    }

    private void loadBorrowedBooks() {
        List<Object[]> records = borrowRecordDAO.getCurrentBorrowedBooks(user);

        tableModel.setRowCount(0);

        for (Object[] record : records) {
            tableModel.addRow(record);
        }
    }

    private void returnSelectedBook() {
        int selectedRow = borrowedBooksTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record first");
            return;
        }

        int recordId = (int) tableModel.getValueAt(selectedRow, 0);
        int bookId = (int) tableModel.getValueAt(selectedRow, 1);

        boolean success = borrowRecordDAO.returnBook(recordId, bookId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Return successful");
            loadBorrowedBooks();
        }
    }

    private void backToDashboard() {
        dispose();

        UserDashboardFrame dashboardFrame = new UserDashboardFrame(user);
        dashboardFrame.setVisible(true);
    }
}
