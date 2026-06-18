import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImportBooks {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public static void main(String[] args) {
        String jsonFile = "data/Books.json";

        String sql = "INSERT INTO books "
                + "(title, authors, subjects, publisher, publish_year, edition, "
                + "format_desc, source, isbn, note, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            String json = Files.readString(Paths.get(jsonFile));
            Pattern objectPattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher matcher = objectPattern.matcher(json);

            Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement(sql);

            int count = 0;
            while (matcher.find()) {
                String bookJson = matcher.group(1);

                stmt.setString(1, getStringValue(bookJson, "題名"));
                stmt.setString(2, getArrayValue(bookJson, "作者"));
                stmt.setString(3, getArrayValue(bookJson, "主題"));
                stmt.setString(4, getStringValue(bookJson, "出版者"));
                stmt.setInt(5, getIntValue(bookJson, "出版年"));
                stmt.setString(6, getStringValue(bookJson, "版本"));
                stmt.setString(7, getStringValue(bookJson, "格式"));
                stmt.setString(8, getStringValue(bookJson, "資料來源"));
                stmt.setString(9, getArrayValue(bookJson, "識別號"));
                stmt.setString(10, getStringValue(bookJson, "附註"));
                stmt.setString(11, "AVAILABLE");

                stmt.executeUpdate();
                count++;
            }

            stmt.close();
            conn.close();

            System.out.println("Imported books: " + count);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getStringValue(String jsonObject, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"(.*?)\"");
        Matcher matcher = pattern.matcher(jsonObject);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    private static int getIntValue(String jsonObject, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(jsonObject);

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        return 0;
    }

    private static String getArrayValue(String jsonObject, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[(.*?)\\]");
        Matcher matcher = pattern.matcher(jsonObject);

        if (matcher.find()) {
            String arrayText = matcher.group(1);
            return arrayText.replace("\"", "").trim();
        }

        return "";
    }
}
