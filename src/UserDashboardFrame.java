import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class UserDashboardFrame extends JFrame {
    private User user;
    private BorrowRecordDAO borrowRecordDAO;

    public UserDashboardFrame(User user) {
        this.user = user;
        borrowRecordDAO = new BorrowRecordDAO();

        setTitle("Library System - User Dashboard");
        setSize(420, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getName() + " (" + user.getRoleLevel() + ")");
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(welcomeLabel, gbc);

        JLabel reminderLabel = new JLabel("Books due soon: " + borrowRecordDAO.getDueReminders(user).size());
        gbc.gridy = 1;
        add(reminderLabel, gbc);

        JLabel borrowCountLabel = new JLabel("Current borrowed books: " + borrowRecordDAO.getCurrentBorrowCount(user));
        gbc.gridy = 2;
        add(borrowCountLabel, gbc);

        JButton searchBooksButton = new JButton("Search Books");
        gbc.gridy = 3;
        add(searchBooksButton, gbc);

        JButton myBorrowedBooksButton = new JButton("My Borrowed Books");
        gbc.gridy = 4;
        add(myBorrowedBooksButton, gbc);

        JButton borrowHistoryButton = new JButton("Borrow History");
        gbc.gridy = 5;
        add(borrowHistoryButton, gbc);

        JButton dueRemindersButton = new JButton("Due Reminders");
        gbc.gridy = 6;
        add(dueRemindersButton, gbc);

        JButton myReservationsButton = new JButton("My Reservations");
        gbc.gridy = 7;
        add(myReservationsButton, gbc);

        JButton logoutButton = new JButton("Logout");
        gbc.gridy = 8;
        add(logoutButton, gbc);

        searchBooksButton.addActionListener(e -> openBookSearch());

        myBorrowedBooksButton.addActionListener(e -> openMyBorrowedBooks());

        borrowHistoryButton.addActionListener(e -> openBorrowHistory());

        dueRemindersButton.addActionListener(e -> openDueReminders());

        myReservationsButton.addActionListener(e -> openMyReservations());

        logoutButton.addActionListener(e -> logout());
    }

    private void logout() {
        dispose();

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
    }

    private void openBookSearch() {
        dispose();

        BookSearchFrame bookSearchFrame = new BookSearchFrame(user);
        bookSearchFrame.setVisible(true);
    }

    private void openMyBorrowedBooks() {
        dispose();

        MyBorrowedBooksFrame myBorrowedBooksFrame = new MyBorrowedBooksFrame(user);
        myBorrowedBooksFrame.setVisible(true);
    }

    private void openBorrowHistory() {
        dispose();

        BorrowHistoryFrame borrowHistoryFrame = new BorrowHistoryFrame(user);
        borrowHistoryFrame.setVisible(true);
    }

    private void openDueReminders() {
        dispose();

        DueReminderFrame dueReminderFrame = new DueReminderFrame(user);
        dueReminderFrame.setVisible(true);
    }

    private void openMyReservations() {
        dispose();

        MyReservationsFrame myReservationsFrame = new MyReservationsFrame(user);
        myReservationsFrame.setVisible(true);
    }
}
