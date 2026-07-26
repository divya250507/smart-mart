package util;

import java.util.Scanner;

/**
 * Utility class providing robust input validation and user prompt parsing.
 */
public class InputValidator {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final String PHONE_REGEX = "^[0-9]{10,15}$";

    /**
     * Reads a mandatory non-empty string from console.
     */
    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("⚠️  Input cannot be empty! Please try again.");
        }
    }

    /**
     * Reads a valid Email address.
     */
    public static String readValidEmail(Scanner scanner, String prompt) {
        while (true) {
            String input = readNonEmptyString(scanner, prompt);
            if (input.matches(EMAIL_REGEX)) {
                return input;
            }
            System.out.println("⚠️  Invalid email format (e.g., user@domain.com)! Please try again.");
        }
    }

    /**
     * Reads a valid 10 to 15-digit Phone number.
     */
    public static String readValidPhone(Scanner scanner, String prompt) {
        while (true) {
            String input = readNonEmptyString(scanner, prompt);
            if (input.matches(PHONE_REGEX)) {
                return input;
            }
            System.out.println("⚠️  Invalid phone number (must be 10-15 digits)! Please try again.");
        }
    }

    /**
     * Reads an integer within specified minimum and maximum range.
     */
    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("⚠️  Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Invalid integer input! Please try again.");
            }
        }
    }

    /**
     * Reads a non-negative double value (e.g. price).
     */
    public static double readDouble(Scanner scanner, String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= min) {
                    return value;
                }
                System.out.printf("⚠️  Value must be greater than or equal to %.2f.%n", min);
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Invalid numeric decimal input! Please try again.");
            }
        }
    }
}
