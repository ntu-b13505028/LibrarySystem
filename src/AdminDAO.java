import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public User loginAdmin(String username, String password) {
        String sql = "SELECT admin_id, username, password "
                + "FROM admins "
                + "WHERE username = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("admin_id"),
                            rs.getString("username"),
                            rs.getString("username"),
                            rs.getString("password"),
                            "ADMIN",
                            "ACTIVE");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
