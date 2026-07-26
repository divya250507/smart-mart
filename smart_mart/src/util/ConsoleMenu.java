package util;

import model.Customer;
import model.Order;
import model.Product;
import model.User;

import java.util.List;
import java.util.Map;

/**
 * Utility class for displaying interactive console menus and ASCII formatted tables.
 */
public class ConsoleMenu {

    public static void printHeader(String title) {
        System.out.println("\n=========================================================================");
        System.out.println("  " + title.toUpperCase());
        System.out.println("=========================================================================");
    }

    public static void printMainMenu(User currentUser) {
        System.out.println("\n┌───────────────────────────────────────────────────────────────────────┐");
        System.out.println("│              SMARTMART SALES & INVENTORY MANAGEMENT                   │");
        System.out.println("└───────────────────────────────────────────────────────────────────────┘");
        if (currentUser != null) {
            System.out.printf(" 👤 Active User: %s (%s)%n", currentUser.getUsername(), currentUser.getRole());
        }
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        System.out.println("  1. 👤 Customer Management");
        System.out.println("  2. 📦 Product & Inventory Management");
        System.out.println("  3. 🛒 Order Management & Billing");
        System.out.println("  4. 📊 Sales & Business Reports");
        System.out.println("  5. 🔔 Check Low Stock Alerts");
        System.out.println("  6. 🔑 Logout / Switch User");
        System.out.println("  0. 🚪 Exit Application");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
    }

    public static void printCustomerMenu() {
        printHeader("Customer Management Sub-Menu");
        System.out.println("  1. ➕ Add New Customer");
        System.out.println("  2. ✏️  Update Customer Details");
        System.out.println("  3. 🗑️  Delete Customer");
        System.out.println("  4. 🔍 Search Customer (ID, Name, City, Phone)");
        System.out.println("  5. 📋 View All Customers");
        System.out.println("  0. ⬅️  Back to Main Menu");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
    }

    public static void printProductMenu() {
        printHeader("Product & Inventory Management Sub-Menu");
        System.out.println("  1. ➕ Add New Product");
        System.out.println("  2. ✏️  Update Product (Price / Stock / Info)");
        System.out.println("  3. 🗑️  Delete Product");
        System.out.println("  4. 🔍 Search Product (ID, Name, Category)");
        System.out.println("  5. 📋 View All Products");
        System.out.println("  0. ⬅️  Back to Main Menu");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
    }

    public static void printOrderMenu() {
        printHeader("Order Management & Billing Sub-Menu");
        System.out.println("  1. 🛒 Create New Order");
        System.out.println("  2. 🔍 View Order Details & Print Invoice");
        System.out.println("  3. 📋 View Order History");
        System.out.println("  0. ⬅️  Back to Main Menu");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
    }

    public static void printReportsMenu() {
        printHeader("Sales & Analytics Reports Sub-Menu");
        System.out.println("  1. 💰 Total Sales Summary (COUNT, SUM, AVG, MIN, MAX)");
        System.out.println("  2. 🏆 Best Selling Products (GROUP BY, SUM)");
        System.out.println("  3. 👥 Customer Purchase Report (INNER JOIN)");
        System.out.println("  4. 🚫 Customers Without Orders (LEFT JOIN)");
        System.out.println("  5. 🌟 Top Spending Customers (VIPs)");
        System.out.println("  6. 📅 Monthly Sales Breakdown (Bonus Report)");
        System.out.println("  0. ⬅️  Back to Main Menu");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
    }

    // ============================================================
    // TABLE RENDERERS
    // ============================================================

    public static void renderCustomerTable(List<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("ℹ️  No customer records found.");
            return;
        }
        System.out.println("┌──────┬──────────────────────┬─────────────┬──────────────────────────┬──────────────┐");
        System.out.println("│ ID   │ Name                 │ Phone       │ Email                    │ City         │");
        System.out.println("├──────┼──────────────────────┼─────────────┼──────────────────────────┼──────────────┤");
        for (Customer c : customers) {
            System.out.printf("│ %-4d │ %-20s │ %-11s │ %-24s │ %-12s │%n",
                    c.getCustomerId(),
                    truncate(c.getCustomerName(), 20),
                    truncate(c.getPhone(), 11),
                    truncate(c.getEmail(), 24),
                    truncate(c.getCity(), 12));
        }
        System.out.println("└──────┴──────────────────────┴─────────────┴──────────────────────────┴──────────────┘");
    }

    public static void renderProductTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("ℹ️  No product records found.");
            return;
        }
        System.out.println("┌──────┬──────────────────────────────┬──────────────┬──────────────┬────────┐");
        System.out.println("│ ID   │ Product Name                 │ Category     │ Price (₹)    │ Stock  │");
        System.out.println("├──────┼──────────────────────────────┼──────────────┼──────────────┼────────┤");
        for (Product p : products) {
            String stockDisplay = p.getStock() <= 5 ? p.getStock() + " ⚠️" : String.valueOf(p.getStock());
            System.out.printf("│ %-4d │ %-28s │ %-12s │ %-12.2f │ %-6s │%n",
                    p.getProductId(),
                    truncate(p.getProductName(), 28),
                    truncate(p.getCategory(), 12),
                    p.getPrice(),
                    stockDisplay);
        }
        System.out.println("└──────┴──────────────────────────────┴──────────────┴──────────────┴────────┘");
    }

    public static void renderOrderTable(List<Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("ℹ️  No order records found.");
            return;
        }
        System.out.println("┌──────────┬─────────────┬──────────────────────┬─────────────────────┬──────────────┬────────────┐");
        System.out.println("│ Order ID │ Cust ID     │ Customer Name        │ Order Date          │ Total (₹)    │ Status     │");
        System.out.println("├──────────┼─────────────┼──────────────────────┼─────────────────────┼──────────────┼────────────┤");
        for (Order o : orders) {
            System.out.printf("│ %-8d │ %-11d │ %-20s │ %-19s │ %-12.2f │ %-10s │%n",
                    o.getOrderId(),
                    o.getCustomerId(),
                    truncate(o.getCustomerName(), 20),
                    o.getOrderDate() != null ? o.getOrderDate().toString().substring(0, 19) : "N/A",
                    o.getTotalAmount(),
                    o.getStatus());
        }
        System.out.println("└──────────┴─────────────┴──────────────────────┴─────────────────────┴──────────────┴────────────┘");
    }

    public static void renderReportTable(List<Map<String, Object>> rows, String[] headers, String[] keys) {
        if (rows.isEmpty()) {
            System.out.println("ℹ️  No data available for this report.");
            return;
        }
        System.out.println("-----------------------------------------------------------------------------------------");
        for (String h : headers) {
            System.out.printf("%-20s ", h);
        }
        System.out.println("\n-----------------------------------------------------------------------------------------");

        for (Map<String, Object> row : rows) {
            for (String key : keys) {
                Object val = row.get(key);
                if (val instanceof Double || val instanceof Float) {
                    System.out.printf("%-20.2f ", (Double) val);
                } else {
                    System.out.printf("%-20s ", val != null ? truncate(val.toString(), 19) : "N/A");
                }
            }
            System.out.println();
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    private static String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 2) + "..";
    }
}
