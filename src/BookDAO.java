import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/library_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345678";

    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<Book>();

        String sql = "SELECT book_id, title, authors, subjects, publisher, publish_year, "
                + "edition, format_desc, source, isbn, note, status "
                + "FROM books "
                + "WHERE status <> 'REMOVED'";

        if (keyword != null && !keyword.trim().equals("")) {
            sql += " AND (title LIKE ? OR authors LIKE ? OR subjects LIKE ? "
                    + "OR publisher LIKE ? OR isbn LIKE ?)";
        }

        sql += " ORDER BY book_id";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (keyword != null && !keyword.trim().equals("")) {
                String searchText = "%" + keyword.trim() + "%";
                stmt.setString(1, searchText);
                stmt.setString(2, searchText);
                stmt.setString(3, searchText);
                stmt.setString(4, searchText);
                stmt.setString(5, searchText);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("authors"),
                            rs.getString("subjects"),
                            rs.getString("publisher"),
                            rs.getInt("publish_year"),
                            rs.getString("edition"),
                            rs.getString("format_desc"),
                            rs.getString("source"),
                            rs.getString("isbn"),
                            rs.getString("note"),
                            rs.getString("status"));

                    books.add(book);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }

    public Book getBookById(int bookId) {
        String sql = "SELECT book_id, title, authors, subjects, publisher, publish_year, "
                + "edition, format_desc, source, isbn, note, status "
                + "FROM books "
                + "WHERE book_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("authors"),
                            rs.getString("subjects"),
                            rs.getString("publisher"),
                            rs.getInt("publish_year"),
                            rs.getString("edition"),
                            rs.getString("format_desc"),
                            rs.getString("source"),
                            rs.getString("isbn"),
                            rs.getString("note"),
                            rs.getString("status"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Object[]> getAllBooks() {
        List<Object[]> books = new ArrayList<Object[]>();

        String sql = "SELECT book_id, title, authors, subjects, publisher, publish_year, "
                + "edition, isbn, status "
                + "FROM books "
                + "ORDER BY book_id ASC";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("authors"),
                        rs.getString("subjects"),
                        rs.getString("publisher"),
                        rs.getInt("publish_year"),
                        rs.getString("edition"),
                        rs.getString("isbn"),
                        rs.getString("status")
                };

                books.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }

    public boolean addBook(String title, String authors, String subjects, String publisher,
            int publishYear, String edition, String formatDesc, String source,
            String isbn, String note) {
        String sql = "INSERT INTO books "
                + "(title, authors, subjects, publisher, publish_year, edition, "
                + "format_desc, source, isbn, note, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'AVAILABLE')";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, authors);
            stmt.setString(3, subjects);
            stmt.setString(4, publisher);
            stmt.setInt(5, publishYear);
            stmt.setString(6, edition);
            stmt.setString(7, formatDesc);
            stmt.setString(8, source);
            stmt.setString(9, isbn);
            stmt.setString(10, note);

            stmt.executeUpdate();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean removeBook(int bookId) {
        String sql = "UPDATE books SET status = 'REMOVED' WHERE book_id = ? AND status <> 'BORROWED'";

        try (Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            int rows = stmt.executeUpdate();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
