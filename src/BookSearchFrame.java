import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class BookSearchFrame extends JFrame {
    private User user;
    private BookDAO bookDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private ReservationDAO reservationDAO;
    private JTextField keywordField;
    private DefaultTableModel tableModel;
    private JTable bookTable;

    public BookSearchFrame(User user) {
        this.user = user;
        bookDAO = new BookDAO();
        borrowRecordDAO = new BorrowRecordDAO();
        reservationDAO = new ReservationDAO();

        setTitle("Library System - Search Books");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel keywordLabel = new JLabel("Keyword (title / author / subject / publisher / ISBN):");
        keywordField = new JTextField(25);
        JButton searchButton = new JButton("Search");
        JButton detailButton = new JButton("View Book Details");
        JButton borrowButton = new JButton("Borrow Selected Book");
        JButton reserveButton = new JButton("Reserve Selected Book");
        JButton historyButton = new JButton("View Book Borrow History");
        JButton backButton = new JButton("Back");

        topPanel.add(keywordLabel);
        topPanel.add(keywordField);
        topPanel.add(searchButton);
        topPanel.add(detailButton);
        topPanel.add(borrowButton);
        topPanel.add(reserveButton);
        topPanel.add(historyButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "Authors", "Subjects", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        bookTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchBooks());
        detailButton.addActionListener(e -> viewBookDetails());
        borrowButton.addActionListener(e -> borrowSelectedBook());
        reserveButton.addActionListener(e -> reserveSelectedBook());
        historyButton.addActionListener(e -> viewBookBorrowHistory());
        backButton.addActionListener(e -> backToDashboard());

        searchBooks();
    }

    private void searchBooks() {
        String keyword = keywordField.getText();
        List<Book> books = bookDAO.searchBooks(keyword);

        tableModel.setRowCount(0);

        for (Book book : books) {
            Object[] row = {
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthors(),
                    book.getSubjects(),
                    book.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void backToDashboard() {
        dispose();

        UserDashboardFrame dashboardFrame = new UserDashboardFrame(user);
        dashboardFrame.setVisible(true);
    }

    private void viewBookDetails() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);

        dispose();

        BookDetailFrame bookDetailFrame = new BookDetailFrame(user, bookId);
        bookDetailFrame.setVisible(true);
    }

    private void borrowSelectedBook() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if (status.equals("BORROWED")) {
            JOptionPane.showMessageDialog(this, "This book is not available for borrowing");
            return;
        }

        if (status.equals("REMOVED")) {
            JOptionPane.showMessageDialog(this, "Removed books cannot be borrowed");
            return;
        }

        if (status.equals("RESERVED")) {
            JOptionPane.showMessageDialog(this, "This book is reserved for another user");
            return;
        }

        if (!status.equals("AVAILABLE")) {
            JOptionPane.showMessageDialog(this, "This book is not available for borrowing");
            return;
        }

        if (borrowRecordDAO.getCurrentBorrowCount(user) >= getBorrowLimit()) {
            JOptionPane.showMessageDialog(this, getBorrowLimitMessage());
            return;
        }

        boolean success = borrowRecordDAO.borrowBook(user, bookId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Borrow successful. Borrow period: " + getBorrowDays() + " days");
            searchBooks();
        } else if (borrowRecordDAO.getCurrentBorrowCount(user) >= getBorrowLimit()) {
            JOptionPane.showMessageDialog(this, getBorrowLimitMessage());
        } else {
            JOptionPane.showMessageDialog(this, "Borrow failed");
        }
    }

    private int getBorrowDays() {
        if (user.getRoleLevel().equals("VIP")) {
            return 14;
        }

        return 7;
    }

    private int getBorrowLimit() {
        if (user.getRoleLevel().equals("VIP")) {
            return 5;
        }

        return 3;
    }

    private String getBorrowLimitMessage() {
        if (user.getRoleLevel().equals("VIP")) {
            return "Borrow limit reached. VIP users can borrow up to 5 books.";
        }

        return "Borrow limit reached. NORMAL users can borrow up to 3 books.";
    }

    private void reserveSelectedBook() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 4);

        if (status.equals("AVAILABLE")) {
            JOptionPane.showMessageDialog(this, "Available books do not need reservation");
            return;
        }

        if (status.equals("REMOVED")) {
            JOptionPane.showMessageDialog(this, "Removed books cannot be reserved");
            return;
        }

        if (status.equals("RESERVED")) {
            JOptionPane.showMessageDialog(this, "This book is already reserved");
            return;
        }

        if (!status.equals("BORROWED")) {
            JOptionPane.showMessageDialog(this, "Only borrowed books can be reserved");
            return;
        }

        if (reservationDAO.hasWaitingReservation(user, bookId)) {
            JOptionPane.showMessageDialog(this, "You already reserved this book");
            return;
        }

        boolean success = reservationDAO.reserveBook(user, bookId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Reservation successful");
        } else {
            JOptionPane.showMessageDialog(this, "Reservation failed");
        }
    }

    private void viewBookBorrowHistory() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 1);

        dispose();

        BookBorrowHistoryFrame bookBorrowHistoryFrame = new BookBorrowHistoryFrame(user, bookId, bookTitle);
        bookBorrowHistoryFrame.setVisible(true);
    }
}
