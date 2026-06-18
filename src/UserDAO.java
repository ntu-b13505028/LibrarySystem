import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public User login(String studentNo, String password) {
        String sql = "SELECT user_id, student_no, name, password, role_level, status "
                + "FROM users "
                + "WHERE student_no = ? AND password = ? AND status = 'ACTIVE'";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentNo);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("student_no"),
                            rs.getString("name"),
                            rs.getString("password"),
                            rs.getString("role_level"),
                            rs.getString("status"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public int register(String studentNo, String name, String password, String roleLevel) {
        String checkSql = "SELECT user_id FROM users WHERE student_no = ?";
        String insertSql = "INSERT INTO users "
                + "(student_no, name, password, role_level, created_at, status) "
                + "VALUES (?, ?, ?, ?, ?, 'ACTIVE')";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, studentNo);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return 1;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, studentNo);
                insertStmt.setString(2, name);
                insertStmt.setString(3, password);
                insertStmt.setString(4, roleLevel);
                insertStmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                insertStmt.executeUpdate();
            }

            return 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 2;
    }

    public List<Object[]> getAllUsers() {
        List<Object[]> users = new ArrayList<Object[]>();

        String sql = "SELECT user_id, student_no, name, role_level, status, created_at "
                + "FROM users "
                + "ORDER BY user_id ASC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("user_id"),
                        rs.getString("student_no"),
                        rs.getString("name"),
                        rs.getString("role_level"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at")
                };

                users.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    public boolean suspendUser(int userId) {
        return updateUserStatus(userId, "SUSPENDED");
    }

    public boolean reactivateUser(int userId) {
        return updateUserStatus(userId, "ACTIVE");
    }

    private boolean updateUserStatus(int userId, String status) {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, userId);

            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
