package com.campushub.modules;

import com.campushub.database.DatabaseConnection;
import com.campushub.utils.DisplayHelper;
import com.campushub.utils.InputHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 5: Notice Board
 * Students can read college notices grouped by category, filter by one category,
 * or search by a word. Data is stored in the "notices" table.
 * (Only the college administration adds notices, so students can only read them.)
 */
public class NoticeBoard {

    /** Shows the Notice Board menu until the student chooses to go back. */
    public void showMenu() {
        boolean running = true;
        while (running) {
            DisplayHelper.printTitle("NOTICE BOARD");
            System.out.println("1. View all notices (organized by category)");
            System.out.println("2. View notices of one category");
            System.out.println("3. Search notices");
            System.out.println("4. Back to main menu");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewAllNotices();
                    break;
                case 2:
                    viewByCategory();
                    break;
                case 3:
                    searchNotices();
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter a number from 1 to 4.");
            }
        }
    }

    /** Shows all notices. Sorting by category first keeps each category together. */
    private void viewAllNotices() {
        String sql = "SELECT title, category, description, notice_date FROM notices "
                + "ORDER BY category, notice_date DESC, notice_id DESC";

        DisplayHelper.printTitle("ALL NOTICES");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (printNotices(result) == 0) {
                System.out.println("There are no notices right now.");
            }

        } catch (SQLException e) {
            System.out.println("  Could not load notices: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Shows the list of categories and then the notices of the chosen one. */
    private void viewByCategory() {
        try (Connection connection = DatabaseConnection.getConnection()) {

            // Step 1: get the list of categories that exist
            List<String> categories = new ArrayList<>();
            String categorySql = "SELECT DISTINCT category FROM notices ORDER BY category";
            try (PreparedStatement statement = connection.prepareStatement(categorySql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    categories.add(result.getString("category"));
                }
            }
            if (categories.isEmpty()) {
                System.out.println("There are no notices right now.");
                InputHelper.waitForEnter();
                return;
            }

            // Step 2: let the student pick one
            DisplayHelper.printTitle("NOTICE CATEGORIES");
            for (int i = 0; i < categories.size(); i++) {
                System.out.println((i + 1) + ". " + categories.get(i));
            }
            int choice = InputHelper.readInt("Choose a category number: ");
            if (choice < 1 || choice > categories.size()) {
                System.out.println("  Invalid category number.");
                return;
            }
            String category = categories.get(choice - 1);

            // Step 3: show the notices of that category
            String noticeSql = "SELECT title, category, description, notice_date FROM notices "
                    + "WHERE category = ? ORDER BY notice_date DESC, notice_id DESC";
            try (PreparedStatement statement = connection.prepareStatement(noticeSql)) {
                statement.setString(1, category);
                try (ResultSet result = statement.executeQuery()) {
                    DisplayHelper.printTitle("NOTICES: " + category.toUpperCase());
                    printNotices(result);
                }
            }

        } catch (SQLException e) {
            System.out.println("  Could not load notices: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Searches notices by a word in the title, category or description. */
    private void searchNotices() {
        String keyword = InputHelper.readRequired("Enter a word to search: ", 100);
        String sql = "SELECT title, category, description, notice_date FROM notices "
                + "WHERE title LIKE ? OR category LIKE ? OR description LIKE ? "
                + "ORDER BY category, notice_date DESC, notice_id DESC";

        DisplayHelper.printTitle("SEARCH RESULTS");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            try (ResultSet result = statement.executeQuery()) {
                if (printNotices(result) == 0) {
                    System.out.println("No notices found for \"" + keyword + "\".");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Search failed: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /**
     * Prints the notices. A new heading is printed every time the category changes,
     * so the results must already be sorted by category. Returns how many notices were printed.
     */
    private int printNotices(ResultSet result) throws SQLException {
        int count = 0;
        String currentCategory = "";
        while (result.next()) {
            count++;
            String category = result.getString("category");
            if (!category.equals(currentCategory)) {
                currentCategory = category;
                System.out.println();
                System.out.println("[ " + category.toUpperCase() + " ]");
                DisplayHelper.printLine();
            }
            System.out.println("Title       : " + result.getString("title"));
            System.out.println("Date        : " + DisplayHelper.formatDate(result.getDate("notice_date")));
            System.out.println("Description : " + result.getString("description"));
            DisplayHelper.printLine();
        }
        return count;
    }
}
