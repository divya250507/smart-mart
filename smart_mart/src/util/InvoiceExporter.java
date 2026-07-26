package util;

import model.Customer;
import model.Order;
import model.OrderItem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility for rendering, printing, and exporting order invoices to text files.
 */
public class InvoiceExporter {

    private static final String INVOICE_DIR = "invoices";

    /**
     * Exports order receipt to disk and prints formatted invoice to console.
     */
    public static void exportInvoice(Order order, Customer customer) {
        String formattedInvoice = generateInvoiceText(order, customer);

        // 1. Print to Console
        System.out.println("\n" + formattedInvoice);

        // 2. Export to File
        File dir = new File(INVOICE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filePath = INVOICE_DIR + File.separator + "invoice_ORDER_" + order.getOrderId() + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.print(formattedInvoice);
            System.out.println("💾 Invoice successfully saved to file: " + filePath);
        } catch (IOException e) {
            System.err.println("❌ Failed to save invoice file: " + e.getMessage());
        }
    }

    /**
     * Constructs formatted invoice text string.
     */
    public static String generateInvoiceText(Order order, Customer customer) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = order.getOrderDate() != null ? sdf.format(order.getOrderDate()) : sdf.format(new Date());

        double subtotal = 0.0;
        for (OrderItem item : order.getItems()) {
            subtotal += item.getSubtotal();
        }
        double tax = subtotal * 0.05; // 5% Tax
        double grandTotal = subtotal + tax;

        sb.append("========================================================================\n");
        sb.append("                     SMARTMART RETAIL STORE                              \n");
        sb.append("                     TAX INVOICE & RECEIPT                              \n");
        sb.append("========================================================================\n");
        sb.append(String.format(" Invoice No   : INV-%05d                        Date: %s\n", order.getOrderId(), dateStr));
        sb.append(String.format(" Customer ID  : %-10d                        Status: %s\n", customer.getCustomerId(), order.getStatus()));
        sb.append(String.format(" Customer Name: %s\n", customer.getCustomerName()));
        sb.append(String.format(" Phone / Email: %s | %s\n", customer.getPhone(), customer.getEmail()));
        sb.append(String.format(" City         : %s\n", customer.getCity()));
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format(" %-5s %-30s %-8s %-12s %-12s\n", "ID", "Product Name", "Qty", "Unit Price", "Subtotal"));
        sb.append("------------------------------------------------------------------------\n");

        for (OrderItem item : order.getItems()) {
            sb.append(String.format(" %-5d %-30s %-8d ₹%-11.2f ₹%-11.2f\n",
                    item.getProductId(),
                    truncate(item.getProductName(), 30),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getSubtotal()));
        }

        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format("                                       Subtotal    : ₹%.2f\n", subtotal));
        sb.append(String.format("                                       GST (5%%)    : ₹%.2f\n", tax));
        sb.append(String.format("                                       GRAND TOTAL : ₹%.2f\n", grandTotal));
        sb.append("========================================================================\n");
        sb.append("                 Thank you for shopping at SmartMart!                    \n");
        sb.append("========================================================================\n");

        return sb.toString();
    }

    private static String truncate(String text, int maxLength) {
        if (text == null) return "N/A";
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 3) + "...";
    }
}
