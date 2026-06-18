import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public boolean borrowBook(User user, int bookId) {
        int currentBorrowCount = getCurrentBorrowCount(user);
        int borrowLimit = getBorrowLimit(user);

        if (currentBorrowCount >= borrowLimit) {
            return false;
        }

        String insertSql = "INSERT INTO borrow_records "
                + "(user_id, book_id, borrow_date, due_date, return_date, "
                + "borrow_days, created_at, record_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE books SET status = 'BORROWED' "
                + "WHERE book_id = ? AND status = 'AVAILABLE'";

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            conn.setAutoCommit(false);

            LocalDateTime now = LocalDateTime.now();
            int borrowDays = 7;

            if ("VIP".equals(user.getRoleLevel())) {
                borrowDays = 14;
            }

            Timestamp borrowDate = Timestamp.valueOf(now);
            Timestamp dueDate = Timestamp.valueOf(now.plusDays(borrowDays));

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

                updateStmt.setInt(1, bookId);
                int updatedBooks = updateStmt.executeUpdate();

                if (updatedBooks == 0) {
                    conn.rollback();
                    return false;
                }

                insertStmt.setInt(1, user.getUserId());
                insertStmt.setInt(2, bookId);
                insertStmt.setTimestamp(3, borrowDate);
                insertStmt.setTimestamp(4, dueDate);
                insertStmt.setNull(5, java.sql.Types.TIMESTAMP);
                insertStmt.setInt(6, borrowDays);
                insertStmt.setTimestamp(7, borrowDate);
                insertStmt.setString(8, "BORROWING");
                insertStmt.executeUpdate();
            }

            conn.commit();

            return true;
        } catch (SQLException e) {
            rollback(conn);
            e.printStackTrace();
        } catch (Exception e) {
            rollback(conn);
            e.printStackTrace();
        } finally {
            closeConnection(conn);
        }

        return false;
    }

    public int getCurrentBorrowCount(User user) {
        String sql = "SELECT COUNT(*) AS borrow_count "
                + "FROM borrow_records "
                + "WHERE user_id = ? AND return_date IS NULL";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getUserId());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("borrow_count");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getBorrowLimit(User user) {
        if ("VIP".equals(user.getRoleLevel())) {
            return 5;
        }

        return 3;
    }

    public List<Object[]> getCurrentBorrowedBooks(User user) {
        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, br.book_id, b.title, br.borrow_date, "
                + "br.due_date, br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN books b ON br.book_id = b.book_id "
                + "WHERE br.user_id = ? AND br.return_date IS NULL "
                + "ORDER BY br.borrow_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, user.getUserId());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getInt("record_id"),
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getTimestamp("borrow_date"),
                            rs.getTimestamp("due_date"),
                            rs.getInt("borrow_days"),
                            rs.getString("record_status")
                    };

                    records.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public boolean returnBook(int recordId, int bookId) {
        String updateRecordSql = "UPDATE borrow_records "
                + "SET return_date = ?, record_status = 'RETURNED' "
                + "WHERE record_id = ? AND book_id = ? AND return_date IS NULL";

        String updateBookSql = "UPDATE books SET status = ? WHERE book_id = ?";
        String fulfillReservationSql = "UPDATE reservations "
                + "SET status = 'FULFILLED' "
                + "WHERE book_id = ? AND status = 'WAITING' "
                + "ORDER BY reservation_time ASC "
                + "LIMIT 1";

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            conn.setAutoCommit(false);
            Timestamp now = Timestamp.valueOf(LocalDateTime.now());

            try (PreparedStatement recordStmt = conn.prepareStatement(updateRecordSql);
                    PreparedStatement bookStmt = conn.prepareStatement(updateBookSql);
                    PreparedStatement reservationStmt = conn.prepareStatement(fulfillReservationSql)) {

                recordStmt.setTimestamp(1, now);
                recordStmt.setInt(2, recordId);
                recordStmt.setInt(3, bookId);
                int updatedRecords = recordStmt.executeUpdate();

                if (updatedRecords == 0) {
                    conn.rollback();
                    return false;
                }

                reservationStmt.setInt(1, bookId);
                int fulfilledReservations = reservationStmt.executeUpdate();

                if (fulfilledReservations > 0) {
                    bookStmt.setString(1, "RESERVED");
                } else {
                    bookStmt.setString(1, "AVAILABLE");
                }

                bookStmt.setInt(2, bookId);
                int updatedBooks = bookStmt.executeUpdate();

                if (updatedBooks == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();

            return true;
        } catch (SQLException e) {
            rollback(conn);
            e.printStackTrace();
        } catch (Exception e) {
            rollback(conn);
            e.printStackTrace();
        } finally {
            closeConnection(conn);
        }

        return false;
    }

    public List<Object[]> getBorrowHistory(User user) {
        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, br.book_id, b.title, br.borrow_date, "
                + "br.due_date, br.return_date, br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN books b ON br.book_id = b.book_id "
                + "WHERE br.user_id = ? "
                + "ORDER BY br.borrow_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, user.getUserId());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getInt("record_id"),
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getTimestamp("borrow_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getInt("borrow_days"),
                            rs.getString("record_status")
                    };

                    records.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public List<Object[]> getAllBorrowRecords() {
        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, u.student_no, u.name, br.book_id, b.title, "
                + "br.borrow_date, br.due_date, br.return_date, "
                + "br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN users u ON br.user_id = u.user_id "
                + "JOIN books b ON br.book_id = b.book_id "
                + "ORDER BY br.borrow_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("record_id"),
                        rs.getString("student_no"),
                        rs.getString("name"),
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getTimestamp("borrow_date"),
                        rs.getTimestamp("due_date"),
                        rs.getTimestamp("return_date"),
                        rs.getInt("borrow_days"),
                        rs.getString("record_status")
                };

                records.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public List<Object[]> getBorrowRecordsByStudent(String keyword) {
        if (keyword == null || keyword.trim().equals("")) {
            return getAllBorrowRecords();
        }

        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, u.student_no, u.name, br.book_id, b.title, "
                + "br.borrow_date, br.due_date, br.return_date, "
                + "br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN users u ON br.user_id = u.user_id "
                + "JOIN books b ON br.book_id = b.book_id "
                + "WHERE u.student_no LIKE ? OR u.name LIKE ? "
                + "ORDER BY br.borrow_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchText = "%" + keyword.trim() + "%";
            stmt.setString(1, searchText);
            stmt.setString(2, searchText);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getInt("record_id"),
                            rs.getString("student_no"),
                            rs.getString("name"),
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getTimestamp("borrow_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getInt("borrow_days"),
                            rs.getString("record_status")
                    };

                    records.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public List<Object[]> getTopBorrowedBooks() {
        List<Object[]> books = new ArrayList<Object[]>();

        String sql = "SELECT br.book_id, b.title, COUNT(*) AS borrow_count "
                + "FROM borrow_records br "
                + "JOIN books b ON br.book_id = b.book_id "
                + "GROUP BY br.book_id, b.title "
                + "ORDER BY borrow_count DESC, br.book_id ASC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getInt("borrow_count")
                };

                books.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }

    public List<Object[]> getTopBorrowedSubjects() {
        List<Object[]> subjects = new ArrayList<Object[]>();

        String sql = "SELECT b.subjects, COUNT(*) AS borrow_count "
                + "FROM borrow_records br "
                + "JOIN books b ON br.book_id = b.book_id "
                + "GROUP BY b.subjects "
                + "ORDER BY borrow_count DESC, b.subjects ASC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getString("subjects"),
                        rs.getInt("borrow_count")
                };

                subjects.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return subjects;
    }

    public List<Object[]> getDueReminders(User user) {
        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, br.book_id, b.title, br.borrow_date, "
                + "br.due_date, br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN books b ON br.book_id = b.book_id "
                + "WHERE br.user_id = ? AND br.return_date IS NULL AND br.due_date <= ? "
                + "ORDER BY br.due_date ASC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            LocalDateTime now = LocalDateTime.now();
            stmt.setInt(1, user.getUserId());
            stmt.setTimestamp(2, Timestamp.valueOf(now.plusDays(3)));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp dueDate = rs.getTimestamp("due_date");

                    Object[] row = {
                            rs.getInt("record_id"),
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getTimestamp("borrow_date"),
                            dueDate,
                            rs.getInt("borrow_days"),
                            rs.getString("record_status"),
                            getReminderText(dueDate, now)
                    };

                    records.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public List<Object[]> getBookBorrowHistory(int bookId) {
        List<Object[]> records = new ArrayList<Object[]>();
        updateOverdueRecords();

        String sql = "SELECT br.record_id, u.student_no, u.name, br.borrow_date, "
                + "br.due_date, br.return_date, br.borrow_days, br.record_status "
                + "FROM borrow_records br "
                + "JOIN users u ON br.user_id = u.user_id "
                + "WHERE br.book_id = ? "
                + "ORDER BY br.borrow_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getInt("record_id"),
                            rs.getString("student_no"),
                            rs.getString("name"),
                            rs.getTimestamp("borrow_date"),
                            rs.getTimestamp("due_date"),
                            rs.getTimestamp("return_date"),
                            rs.getInt("borrow_days"),
                            rs.getString("record_status")
                    };

                    records.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    private void updateOverdueRecords() {
        String sql = "UPDATE borrow_records "
                + "SET record_status = 'OVERDUE' "
                + "WHERE return_date IS NULL AND due_date < ? AND record_status = 'BORROWING'";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String getReminderText(Timestamp dueDate, LocalDateTime now) {
        LocalDateTime dueDateTime = dueDate.toLocalDateTime();

        if (dueDateTime.isBefore(now)) {
            return "Overdue";
        }

        long days = ChronoUnit.DAYS.between(now.toLocalDate(), dueDateTime.toLocalDate());

        if (days == 0) {
            return "Due today";
        } else if (days == 1) {
            return "Due in 1 day";
        }

        return "Due in " + days + " days";
    }
}
