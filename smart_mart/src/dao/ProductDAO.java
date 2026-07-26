package dao;

import db.DBConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Product entities.
 * Handles inventory management, stock updates, and low stock warnings.
 */
public class ProductDAO {

    /**
     * Adds a new product to inventory.
     */
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO Products (product_name, category, price, stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getProductName());
            pstmt.setString(2, product.getCategory());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getStock());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        product.setProductId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (addProduct): " + e.getMessage());
        }
        return false;
    }

    /**
     * Updates an existing product's details.
     */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE Products SET product_name = ?, category = ?, price = ?, stock = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getProductName());
            pstmt.setString(2, product.getCategory());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setInt(5, product.getProductId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Database Error (updateProduct): " + e.getMessage());
        }
        return false;
    }

    /**
     * Deletes a product by ID.
     */
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM Products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Database Error (deleteProduct): " + e.getMessage());
        }
        return false;
    }

    /**
     * Retrieves a product by its ID.
     */
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM Products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getProductById): " + e.getMessage());
        }
        return null;
    }

    /**
     * Searches products by Name or Category.
     */
    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM Products WHERE product_name LIKE ? OR category LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (searchProducts): " + e.getMessage());
        }
        return products;
    }

    /**
     * Retrieves all products in inventory.
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM Products ORDER BY product_id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getAllProducts): " + e.getMessage());
        }
        return products;
    }

    /**
     * BONUS FEATURE: Retrieves products with stock less than or equal to threshold.
     */
    public List<Product> getLowStockProducts(int threshold) {
        List<Product> lowStockList = new ArrayList<>();
        String sql = "SELECT * FROM Products WHERE stock <= ? ORDER BY stock ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, threshold);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lowStockList.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getLowStockProducts): " + e.getMessage());
        }
        return lowStockList;
    }

    /**
     * Updates product stock within a given transaction connection.
     */
    public boolean updateStock(Connection conn, int productId, int quantityToSubtract) throws SQLException {
        String sql = "UPDATE Products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantityToSubtract);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantityToSubtract);

            int updated = pstmt.executeUpdate();
            return updated > 0;
        }
    }

    /**
     * Helper method to map ResultSet row to Product entity.
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getInt("stock"),
                rs.getTimestamp("created_at")
        );
    }
}
