package com.campushub.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

/**
 * InputHelper reads and checks what the user types in the terminal.
 * Every method keeps asking until the user gives a valid answer,
 * so the rest of the program never has to worry about bad input.
 */
public class InputHelper {

    // One Scanner is shared by the whole program (reads from the keyboard)
    private static final Scanner scanner = new Scanner(System.in);

    /** Reads one line of text (can be empty). Extra spaces at the ends are removed. */
    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Reads text that must not be empty and must not be longer than maxLength. */
    public static String readRequired(String prompt, int maxLength) {
        while (true) {
            String text = readString(prompt);
            if (text.isEmpty()) {
                System.out.println("  This field cannot be empty. Please try again.");
            } else if (text.length() > maxLength) {
                System.out.println("  Too long. Please use at most " + maxLength + " characters.");
            } else {
                return text;
            }
        }
    }

    /** Reads a whole number. Asks again if the user types letters. */
    public static int readInt(String prompt) {
        while (true) {
            String text = readString(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    /** Reads a price greater than 0 (for example 250 or 99.50). */
    public static BigDecimal readPrice(String prompt) {
        while (true) {
            String text = readString(prompt);
            try {
                BigDecimal price = new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
                if (price.signum() <= 0) {
                    System.out.println("  Price must be greater than 0.");
                } else if (price.compareTo(new BigDecimal("99999999.99")) > 0) {
                    System.out.println("  Price is too large.");
                } else {
                    return price;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid price, e.g. 250 or 99.50");
            }
        }
    }

    /** Waits until the user presses Enter (so the output stays on screen). */
    public static void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
