package com.campushub.utils;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * DisplayHelper has small methods that make the terminal output look neat
 * (titles, separator lines and date formatting).
 */
public class DisplayHelper {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    /** Prints a title inside a box made of "=" characters. */
    public static void printTitle(String title) {
        String line = "=".repeat(title.length() + 8);
        System.out.println();
        System.out.println(line);
        System.out.println("    " + title);
        System.out.println(line);
    }

    /** Prints a thin separator line. */
    public static void printLine() {
        System.out.println("-".repeat(55));
    }

    /** Example result: 05 Mar 2026, 04:30 PM */
    public static String formatDateTime(Timestamp timestamp) {
        return timestamp.toLocalDateTime().format(DATE_TIME_FORMAT);
    }

    /** Example result: 05 Mar 2026 */
    public static String formatDate(Date date) {
        return date.toLocalDate().format(DATE_FORMAT);
    }
}
