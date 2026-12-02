package com.inventory.repository;

import com.inventory.model.Category;
import com.inventory.model.Item;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseQuery {
    public List<Item> getAll() throws SQLException, IOException {
        String sql = "SELECT i.id, i.name, i.quantity, i.price, i.category_id, c.name AS category_name, c.description AS category_description FROM items AS i INNER JOIN categories AS c ON i.category_id = c.id ORDER BY i.id";
        List<Item> items = new ArrayList<>();
        // Try-with-resources automatically closes the connection and statements
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Category category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("category_description"));
                items.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        category));
            }
        }
        return items;
    }

    public List<Category> getAllCategories() throws SQLException, IOException {
        String sql = "SELECT * FROM categories ORDER BY id";
        List<Category> categories = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")));
            }
        }
        return categories;
    }

    public void savetoDatabase(Item item) throws SQLException, IOException {
        String sql = "INSERT INTO items (name, quantity, price, category_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getName());
            pstmt.setInt(2, item.getQuantity());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setInt(4, item.getCategory().getId());
            pstmt.executeUpdate();
        }
    }

    public void saveCategoryToDatabase(Category category) throws SQLException, IOException {
        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category.getName());
            pstmt.setString(2, category.getDescription());
            pstmt.executeUpdate();
        }
    }

    public void removeItemFromDatabase(int id) throws SQLException, IOException {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public void updateItemInDatabase(Item item) throws SQLException, IOException {
        String sql = "UPDATE items SET name = ?, quantity = ?, price = ?, category_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getName());
            pstmt.setInt(2, item.getQuantity());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setInt(4, item.getCategory().getId());
            pstmt.setInt(5, item.getId());
            pstmt.executeUpdate();
        }
    }
}
