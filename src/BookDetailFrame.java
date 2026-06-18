import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class BookDetailFrame extends JFrame {
    private User user;
    private BookDAO bookDAO;

    public BookDetailFrame(User user, int bookId) {
        this.user = user;
        bookDAO = new BookDAO();

        setTitle("Library System - Book Details");
        setSize(650, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Book book = bookDAO.getBookById(bookId);

        JPanel detailPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        if (book == null) {
            JLabel messageLabel = new JLabel("Book not found");
            detailPanel.add(messageLabel, gbc);
        } else {
            addDetailRow(detailPanel, gbc, 0, "Book ID", String.valueOf(book.getBookId()));
            addDetailRow(detailPanel, gbc, 1, "Title", book.getTitle());
            addDetailRow(detailPanel, gbc, 2, "Authors", book.getAuthors());
            addDetailRow(detailPanel, gbc, 3, "Subjects", book.getSubjects());
            addDetailRow(detailPanel, gbc, 4, "Publisher", book.getPublisher());
            addDetailRow(detailPanel, gbc, 5, "Publish Year", String.valueOf(book.getPublishYear()));
            addDetailRow(detailPanel, gbc, 6, "Edition", book.getEdition());
            addDetailRow(detailPanel, gbc, 7, "Format Description", book.getFormatDesc());
            addDetailRow(detailPanel, gbc, 8, "Source", book.getSource());
            addDetailRow(detailPanel, gbc, 9, "ISBN", book.getIsbn());
            addDetailRow(detailPanel, gbc, 10, "Note", book.getNote());
            addDetailRow(detailPanel, gbc, 11, "Status", book.getStatus());
        }

        JScrollPane scrollPane = new JScrollPane(detailPanel);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton backButton = new JButton("Back");
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> backToSearch());
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label + ":"), gbc);

        JTextArea valueArea = new JTextArea(getDisplayText(value));
        valueArea.setLineWrap(true);
        valueArea.setWrapStyleWord(true);
        valueArea.setEditable(false);
        valueArea.setOpaque(false);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(valueArea, gbc);
    }

    private String getDisplayText(String value) {
        if (value == null || value.trim().equals("")) {
            return "";
        }

        return value;
    }

    private void backToSearch() {
        dispose();

        BookSearchFrame bookSearchFrame = new BookSearchFrame(user);
        bookSearchFrame.setVisible(true);
    }
}
