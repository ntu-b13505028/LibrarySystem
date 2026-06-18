import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImportBorrowRecords {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public static void main(String[] args) {
        String jsonFile = "data/Borrow_records.json";

        String sql = "INSERT INTO borrow_records "
                + "(user_id, book_id, borrow_date, due_date, return_date, "
                + "borrow_days, created_at, record_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            String json = Files.readString(Paths.get(jsonFile));
            Pattern objectPattern = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher matcher = objectPattern.matcher(json);
            LocalDateTime now = LocalDateTime.now();

            Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
            PreparedStatement stmt = conn.prepareStatement(sql);

            int count = 0;
            while (matcher.find()) {
                String recordJson = matcher.group(1);

                Timestamp borrowDate = parseRelativeDate(getStringValue(recordJson, "borrow_date"), now);
                Timestamp dueDate = parseRelativeDate(getStringValue(recordJson, "due_date"), now);
                Timestamp returnDate = getNullableDate(recordJson, "return_date", now);
                Timestamp createdAt = parseRelativeDate(getStringValue(recordJson, "created_at"), now);

                stmt.setInt(1, getIntValue(recordJson, "user_id"));
                stmt.setInt(2, getIntValue(recordJson, "book_id"));
                stmt.setTimestamp(3, borrowDate);
                stmt.setTimestamp(4, dueDate);

                if (returnDate == null) {
                    stmt.setNull(5, Types.TIMESTAMP);
                } else {
                    stmt.setTimestamp(5, returnDate);
                }

                stmt.setInt(6, getIntValue(recordJson, "borrow_days"));
                stmt.setTimestamp(7, createdAt);
                stmt.setString(8, getRecordStatus(returnDate, dueDate, now));

                stmt.executeUpdate();
                count++;
            }

            stmt.close();
            conn.close();

            System.out.println("Imported borrow records: " + count);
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

    private static Timestamp getNullableDate(String jsonObject, String key, LocalDateTime now) {
        if (jsonObject.contains("\"" + key + "\": null")) {
            return null;
        }

        String value = getStringValue(jsonObject, key);
        if (value.equals("")) {
            return null;
        }

        return parseRelativeDate(value, now);
    }

    private static Timestamp parseRelativeDate(String text, LocalDateTime now) {
        Pattern pattern = Pattern.compile("(-?\\d+)\\s+days");
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            int days = Integer.parseInt(matcher.group(1));
            return Timestamp.valueOf(now.plusDays(days));
        }

        return Timestamp.valueOf(now);
    }

    private static String getRecordStatus(Timestamp returnDate, Timestamp dueDate, LocalDateTime now) {
        if (returnDate != null) {
            return "RETURNED";
        }

        if (dueDate.before(Timestamp.valueOf(now))) {
            return "OVERDUE";
        }

        return "BORROWING";
    }
}
