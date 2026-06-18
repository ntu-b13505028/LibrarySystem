import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImportUsers {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public static void main(String[] args) {
        String jsonFile = "data/Users.json";

        String sql = "INSERT INTO users "
                + "(student_no, name, password, role_level, created_at, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            String json = Files.readString(Paths.get(jsonFile));
            Pattern objectPattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher matcher = objectPattern.matcher(json);

            Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement(sql);

            int count = 0;
            while (matcher.find()) {
                String userJson = matcher.group(1);

                stmt.setString(1, getValue(userJson, "student_no"));
                stmt.setString(2, getValue(userJson, "name"));
                stmt.setString(3, getValue(userJson, "password"));
                stmt.setString(4, getValue(userJson, "role_level"));
                stmt.setTimestamp(5, Timestamp.valueOf(getValue(userJson, "created_at")));
                stmt.setString(6, getValue(userJson, "status"));

                stmt.executeUpdate();
                count++;
            }

            stmt.close();
            conn.close();

            System.out.println("Imported users: " + count);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getValue(String jsonObject, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"(.*?)\"");
        Matcher matcher = pattern.matcher(jsonObject);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }
}
