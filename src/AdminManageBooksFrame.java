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

public class AdminManageBooksFrame extends JFrame {
    private User adminUser;
    private BookDAO bookDAO;
    private DefaultTableModel tableModel;
    private JTable booksTable;

    public AdminManageBooksFrame(User adminUser) {
        this.adminUser = adminUser;
        bookDAO = new BookDAO();

        setTitle("Library System - Manage Books");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add Book");
        JButton removeButton = new JButton("Remove Selected Book");
        JButton backButton = new JButton("Back");

        topPanel.add(refreshButton);
        topPanel.add(addButton);
        topPanel.add(removeButton);
        topPanel.add(backButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Book ID", "Title", "Authors", "Subjects", "Publisher",
                "Publish Year", "Edition", "ISBN", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0);
        booksTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(booksTable);
        add(scrollPane, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadBooks());
        addButton.addActionListener(e -> addBook());
        removeButton.addActionListener(e -> removeSelectedBook());
        backButton.addActionListener(e -> backToDashboard());

        loadBooks();
    }

    private void loadBooks() {
        List<Object[]> books = bookDAO.getAllBooks();

        tableModel.setRowCount(0);

        for (Object[] book : books) {
            tableModel.addRow(book);
        }
    }

    private void addBook() {
        String title = JOptionPane.showInputDialog(this, "Title (required):");

        if (title == null) {
            return;
        }

        title = title.trim();

        if (title.equals("")) {
            JOptionPane.showMessageDialog(this, "Please fill in required fields");
            return;
        }

        String authors = getOptionalInput("Authors:");
        String subjects = getOptionalInput("Subjects:");
        String publisher = getOptionalInput("Publisher:");
        String publishYearText = getOptionalInput("Publish Year:");
        int publishYear = 0;

        if (!publishYearText.equals("")) {
            try {
                publishYear = Integer.parseInt(publishYearText);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Publish year must be a number");
                return;
            }
        }

        String edition = getOptionalInput("Edition:");
        String formatDesc = getOptionalInput("Format Description:");
        String source = getOptionalInput("Source:");
        String isbn = getOptionalInput("ISBN:");
        String note = getOptionalInput("Note:");

        boolean success = bookDAO.addBook(title, authors, subjects, publisher,
                publishYear, edition, formatDesc, source, isbn, note);

        if (success) {
            JOptionPane.showMessageDialog(this, "Book added successfully");
            loadBooks();
        }
    }

    private String getOptionalInput(String message) {
        String value = JOptionPane.showInputDialog(this, message);

        if (value == null) {
            return "";
        }

        return value.trim();
    }

    private void removeSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first");
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 8);

        if (status.equals("REMOVED")) {
            JOptionPane.showMessageDialog(this, "Book is already removed");
            return;
        }

        if (status.equals("BORROWED")) {
            JOptionPane.showMessageDialog(this, "Borrowed books cannot be removed");
            return;
        }

        boolean success = bookDAO.removeBook(bookId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Update successful");
            loadBooks();
        } else {
            JOptionPane.showMessageDialog(this, "Update failed");
        }
    }

    private void backToDashboard() {
        dispose();

        AdminDashboardFrame adminDashboardFrame = new AdminDashboardFrame(adminUser);
        adminDashboardFrame.setVisible(true);
    }
}
