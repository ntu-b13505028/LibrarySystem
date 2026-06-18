import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class BookBorrowHistoryFrame extends JFrame {
    private User user;
    private int bookId;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel tableModel;

    public BookBorrowHistoryFrame(User user, int bookId, String bookTitle) {
        this.user = user;
        this.bookId = bookId;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - Book Borrow History");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel titleLabel = new JLabel("Borrow History - " + bookTitle);
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        topPanel.add(titleLabel);
        topPanel.add(refreshButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Record ID", "Student No", "User Name", "Borrow Date",
                "Due Date", "Return Date", "Borrow Days", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        JTable historyTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadBookBorrowHistory());
        backButton.addActionListener(e -> backToBookSearch());

        loadBookBorrowHistory();
    }

    private void loadBookBorrowHistory() {
        List<Object[]> records = borrowRecordDAO.getBookBorrowHistory(bookId);

        tableModel.setRowCount(0);

        for (Object[] record : records) {
            tableModel.addRow(record);
        }
    }

    private void backToBookSearch() {
        dispose();

        BookSearchFrame bookSearchFrame = new BookSearchFrame(user);
        bookSearchFrame.setVisible(true);
    }
}
