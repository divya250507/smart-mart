package dao;

import db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for generating Sales & Customer analytics reports.
 * Implements complex SQL Joins, Aggregate Functions, GROUP BY, and ORDER BY queries.
 */
public class ReportDAO {

    /**
     * Report 1: Total Sales Overview using Aggregate SQL Functions (COUNT, SUM, AVG, MIN, MAX).
     */
    public Map<String, Object> getTotalSalesOverview() {
        Map<String, Object> metrics = new HashMap<>();
        String sql = "SELECT COUNT(order_id) AS total_orders, " +
                     "COALESCE(SUM(total_amount), 0.00) AS grand_total_revenue, " +
                     "COALESCE(AVG(total_amount), 0.00) AS avg_order_value, " +
                     "COALESCE(MIN(total_amount), 0.00) AS min_order_value, " +
                     "COALESCE(MAX(total_amount), 0.00) AS max_order_value " +
                     "FROM Orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                metrics.put("total_orders", rs.getInt("total_orders"));
                metrics.put("grand_total_revenue", rs.getDouble("grand_total_revenue"));
                metrics.put("avg_order_value", rs.getDouble("avg_order_value"));
                metrics.put("min_order_value", rs.getDouble("min_order_value"));
                metrics.put("max_order_value", rs.getDouble("max_order_value"));
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getTotalSalesOverview): " + e.getMessage());
        }
        return metrics;
    }

    /**
     * Report 2: Best Selling Products ranked by Total Quantity Sold.
     * Uses INNER JOIN, SUM(), GROUP BY, and ORDER BY.
     */
    public List<Map<String, Object>> getBestSellingProducts() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT p.product_id, p.product_name, p.category, " +
                     "SUM(oi.quantity) AS total_units_sold, " +
                     "SUM(oi.quantity * oi.price) AS total_revenue_generated " +
                     "FROM Order_Items oi " +
                     "INNER JOIN Products p ON oi.product_id = p.product_id " +
                     "GROUP BY p.product_id, p.product_name, p.category " +
                     "ORDER BY total_units_sold DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("product_id", rs.getInt("product_id"));
                row.put("product_name", rs.getString("product_name"));
                row.put("category", rs.getString("category"));
                row.put("total_units_sold", rs.getInt("total_units_sold"));
                row.put("total_revenue_generated", rs.getDouble("total_revenue_generated"));
                list.add(row);
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getBestSellingProducts): " + e.getMessage());
        }
        return list;
    }

    /**
     * Report 3: Customer Purchase Report.
     * Uses INNER JOIN between Customers and Orders to aggregate spending per active customer.
     */
    public List<Map<String, Object>> getCustomerPurchaseReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.phone, c.city, " +
                     "COUNT(o.order_id) AS total_orders_placed, " +
                     "SUM(o.total_amount) AS total_spent " +
                     "FROM Customers c " +
                     "INNER JOIN Orders o ON c.customer_id = o.customer_id " +
                     "GROUP BY c.customer_id, c.customer_name, c.phone, c.city " +
                     "ORDER BY total_spent DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("customer_id", rs.getInt("customer_id"));
                row.put("customer_name", rs.getString("customer_name"));
                row.put("phone", rs.getString("phone"));
                row.put("city", rs.getString("city"));
                row.put("total_orders_placed", rs.getInt("total_orders_placed"));
                row.put("total_spent", rs.getDouble("total_spent"));
                list.add(row);
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getCustomerPurchaseReport): " + e.getMessage());
        }
        return list;
    }

    /**
     * Report 4: Customers Without Orders.
     * Uses LEFT JOIN between Customers and Orders with WHERE order_id IS NULL.
     */
    public List<Map<String, Object>> getCustomersWithoutOrders() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.phone, c.email, c.city " +
                     "FROM Customers c " +
                     "LEFT JOIN Orders o ON c.customer_id = o.customer_id " +
                     "WHERE o.order_id IS NULL " +
                     "ORDER BY c.customer_id ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("customer_id", rs.getInt("customer_id"));
                row.put("customer_name", rs.getString("customer_name"));
                row.put("phone", rs.getString("phone"));
                row.put("email", rs.getString("email"));
                row.put("city", rs.getString("city"));
                list.add(row);
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getCustomersWithoutOrders): " + e.getMessage());
        }
        return list;
    }

    /**
     * Report 5: Top Spending Customers (VIPs).
     * Uses GROUP BY, SUM(), and ORDER BY.
     */
    public List<Map<String, Object>> getTopCustomers(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.email, " +
                     "SUM(o.total_amount) AS total_spent " +
                     "FROM Customers c " +
                     "INNER JOIN Orders o ON c.customer_id = o.customer_id " +
                     "GROUP BY c.customer_id, c.customer_name, c.email " +
                     "ORDER BY total_spent DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("customer_id", rs.getInt("customer_id"));
                    row.put("customer_name", rs.getString("customer_name"));
                    row.put("email", rs.getString("email"));
                    row.put("total_spent", rs.getDouble("total_spent"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getTopCustomers): " + e.getMessage());
        }
        return list;
    }

    /**
     * BONUS REPORT: Monthly Sales Breakdown (Yearly and Monthly grouping).
     */
    public List<Map<String, Object>> getMonthlySalesReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT YEAR(order_date) AS sales_year, " +
                     "MONTHNAME(order_date) AS sales_month, " +
                     "COUNT(order_id) AS total_orders, " +
                     "SUM(total_amount) AS monthly_revenue " +
                     "FROM Orders " +
                     "GROUP BY YEAR(order_date), MONTH(order_date), MONTHNAME(order_date) " +
                     "ORDER BY sales_year DESC, MONTH(order_date) DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("sales_year", rs.getInt("sales_year"));
                row.put("sales_month", rs.getString("sales_month"));
                row.put("total_orders", rs.getInt("total_orders"));
                row.put("monthly_revenue", rs.getDouble("monthly_revenue"));
                list.add(row);
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getMonthlySalesReport): " + e.getMessage());
        }
        return list;
    }
}
