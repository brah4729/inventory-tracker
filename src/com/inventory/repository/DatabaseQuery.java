
import com.inventory.service.DatabaseConnection;
import java.io.IOException;
import java.sql.*;

public class DatabaseQuery {

    public static void GetItem(String[] args) {

        String sql = "SELECT i.id, i.name, i.quantity, i.price, c.name AS category_name FROM items AS i, INNER JOIN categories AS c ON i.category_id = c.id";

        // Try-with-resources automatically closes the connection and statements
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}
