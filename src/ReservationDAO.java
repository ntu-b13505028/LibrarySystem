import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public boolean reserveBook(User user, int bookId) {
        if (hasWaitingReservation(user, bookId)) {
            return false;
        }

        String checkBookSql = "SELECT status FROM books WHERE book_id = ?";
        String insertSql = "INSERT INTO reservations "
                + "(user_id, book_id, reservation_time, status) "
                + "VALUES (?, ?, ?, 'WAITING')";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement checkStmt = conn.prepareStatement(checkBookSql)) {

            checkStmt.setInt(1, bookId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next() || !"BORROWED".equals(rs.getString("status"))) {
                    return false;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, user.getUserId());
                insertStmt.setInt(2, bookId);
                insertStmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                insertStmt.executeUpdate();
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean hasWaitingReservation(User user, int bookId) {
        String sql = "SELECT reservation_id "
                + "FROM reservations "
                + "WHERE user_id = ? AND book_id = ? AND status = 'WAITING'";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getUserId());
            stmt.setInt(2, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean hasAnyWaitingReservation(int bookId) {
        String sql = "SELECT reservation_id "
                + "FROM reservations "
                + "WHERE book_id = ? AND status = 'WAITING'";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<Object[]> getUserReservations(User user) {
        List<Object[]> reservations = new ArrayList<Object[]>();

        String sql = "SELECT r.reservation_id, r.book_id, b.title, "
                + "r.reservation_time, r.status "
                + "FROM reservations r "
                + "JOIN books b ON r.book_id = b.book_id "
                + "WHERE r.user_id = ? "
                + "ORDER BY r.reservation_time DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getUserId());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getInt("reservation_id"),
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getTimestamp("reservation_time"),
                            rs.getString("status")
                    };

                    reservations.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return reservations;
    }

    public List<Object[]> getAllReservations() {
        List<Object[]> reservations = new ArrayList<Object[]>();

        String sql = "SELECT r.reservation_id, u.student_no, u.name, r.book_id, b.title, "
                + "r.reservation_time, r.status "
                + "FROM reservations r "
                + "JOIN users u ON r.user_id = u.user_id "
                + "JOIN books b ON r.book_id = b.book_id "
                + "ORDER BY r.reservation_time DESC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("reservation_id"),
                        rs.getString("student_no"),
                        rs.getString("name"),
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getTimestamp("reservation_time"),
                        rs.getString("status")
                };

                reservations.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return reservations;
    }

    public boolean fulfillOldestWaitingReservation(int bookId) {
        String sql = "UPDATE reservations "
                + "SET status = 'FULFILLED' "
                + "WHERE book_id = ? AND status = 'WAITING' "
                + "ORDER BY reservation_time ASC "
                + "LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
