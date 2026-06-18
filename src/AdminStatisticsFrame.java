import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AdminStatisticsFrame extends JFrame {
    private User adminUser;
    private BorrowRecordDAO borrowRecordDAO;
    private DefaultTableModel booksTableModel;
    private DefaultTableModel subjectsTableModel;

    public AdminStatisticsFrame(User adminUser) {
        this.adminUser = adminUser;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - Statistics");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        topPanel.add(refreshButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        String[] bookColumns = {"Rank", "Book ID", "Title", "Borrow Count"};
        booksTableModel = new DefaultTableModel(bookColumns, 0);
        JTable booksTable = new JTable(booksTableModel);
        tablesPanel.add(createTablePanel("Top Borrowed Books", booksTable));

        String[] subjectColumns = {"Rank", "Subjects", "Borrow Count"};
        subjectsTableModel = new DefaultTableModel(subjectColumns, 0);
        JTable subjectsTable = new JTable(subjectsTableModel);
        tablesPanel.add(createTablePanel("Top Borrowed Subjects", subjectsTable));

        add(tablesPanel, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadStatistics());
        backButton.addActionListener(e -> backToDashboard());

        loadStatistics();
    }

    private JPanel createTablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void loadStatistics() {
        loadTopBorrowedBooks();
        loadTopBorrowedSubjects();
    }

    private void loadTopBorrowedBooks() {
        List<Object[]> books = borrowRecordDAO.getTopBorrowedBooks();

        booksTableModel.setRowCount(0);

        int rank = 1;
        for (Object[] book : books) {
            Object[] row = {
                    rank,
                    book[0],
                    book[1],
                    book[2]
            };

            booksTableModel.addRow(row);
            rank++;
        }
    }

    private void loadTopBorrowedSubjects() {
        List<Object[]> subjects = borrowRecordDAO.getTopBorrowedSubjects();

        subjectsTableModel.setRowCount(0);

        int rank = 1;
        for (Object[] subject : subjects) {
            Object[] row = {
                    rank,
                    subject[0],
                    subject[1]
            };

            subjectsTableModel.addRow(row);
            rank++;
        }
    }

    private void backToDashboard() {
        dispose();

        AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(adminUser);
        adminDashboardFrame.setVisible(true);
    }
}
