package com.campushub.modules;

import com.campushub.database.DatabaseConnection;
import com.campushub.models.User;
import com.campushub.utils.DisplayHelper;
import com.campushub.utils.InputHelper;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Module 2: Buy & Sell
 * Students can list items for sale, view and search all items,
 * and delete their own listings. Data is stored in the "items" table.
 */
public class BuySell {

    // This SELECT is reused by every method that shows items.
    // It also fetches the seller's name from the "users" table.
    private static final String SELECT_ITEMS =
            "SELECT i.item_id, i.name, i.description, i.price, i.created_at, u.name AS seller "
            + "FROM items i JOIN users u ON i.seller_id = u.user_id ";

    private final User user;

    public BuySell(User user) {
        this.user = user;
    }

    /** Shows the Buy & Sell menu until the student chooses to go back. */
    public void showMenu() {
        boolean running = true;
        while (running) {
            DisplayHelper.printTitle("BUY & SELL");
            System.out.println("1. View all items for sale");
            System.out.println("2. Add an item for sale");
            System.out.println("3. Search items");
            System.out.println("4. Delete my listing");
            System.out.println("5. Back to main menu");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewAllItems();
                    break;
                case 2:
                    addItem();
                    break;
                case 3:
                    searchItems();
                    break;
                case 4:
                    deleteMyItem();
                    break;
                case 5:
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter a number from 1 to 5.");
            }
        }
    }

    /** Shows every item that is for sale. */
    private void viewAllItems() {
        String sql = SELECT_ITEMS + "ORDER BY i.created_at DESC, i.item_id DESC";

        DisplayHelper.printTitle("ITEMS FOR SALE");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (printItems(result) == 0) {
                System.out.println("No items are for sale right now.");
            }

        } catch (SQLException e) {
            System.out.println("  Could not load items: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Lets the student add a new item. */
    private void addItem() {
        DisplayHelper.printTitle("ADD ITEM FOR SALE");
        String name = InputHelper.readRequired("Product name           : ", 100);
        String description = InputHelper.readRequired("Description            : ", 255);
        BigDecimal price = InputHelper.readPrice("Price (in Rs.)         : ");

        String sql = "INSERT INTO items (seller_id, name, description, price) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getId());
            statement.setString(2, name);
            statement.setString(3, description);
            statement.setBigDecimal(4, price);
            statement.executeUpdate();
            System.out.println("  Your item has been listed for sale!");

        } catch (SQLException e) {
            System.out.println("  Could not add the item: " + e.getMessage());
        }
    }

    /** Searches items by a word in the name or description. */
    private void searchItems() {
        String keyword = InputHelper.readRequired("Enter a word to search: ", 100);

        // % means "anything", so %book% finds "Java book", "Notebook", etc.
        String sql = SELECT_ITEMS
                + "WHERE i.name LIKE ? OR i.description LIKE ? "
                + "ORDER BY i.created_at DESC, i.item_id DESC";

        DisplayHelper.printTitle("SEARCH RESULTS");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, "%" + keyword + "%");
            try (ResultSet result = statement.executeQuery()) {
                if (printItems(result) == 0) {
                    System.out.println("No items found for \"" + keyword + "\".");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Search failed: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Shows the student's own listings and deletes the one they choose. */
    private void deleteMyItem() {
        String listSql = SELECT_ITEMS + "WHERE i.seller_id = ? ORDER BY i.item_id";
        String deleteSql = "DELETE FROM items WHERE item_id = ? AND seller_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Step 1: show only this student's items
            DisplayHelper.printTitle("MY LISTINGS");
            try (PreparedStatement listStatement = connection.prepareStatement(listSql)) {
                listStatement.setInt(1, user.getId());
                try (ResultSet result = listStatement.executeQuery()) {
                    if (printItems(result) == 0) {
                        System.out.println("You have no listings to delete.");
                        return;
                    }
                }
            }

            // Step 2: ask which one to delete
            int itemId = InputHelper.readInt("Enter the Item ID to delete (0 to cancel): ");
            if (itemId == 0) {
                System.out.println("  Cancelled.");
                return;
            }

            // "AND seller_id = ?" makes sure a student can delete only their own items
            try (PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {
                deleteStatement.setInt(1, itemId);
                deleteStatement.setInt(2, user.getId());
                int rows = deleteStatement.executeUpdate();
                if (rows > 0) {
                    System.out.println("  Listing deleted.");
                } else {
                    System.out.println("  No listing of yours has that ID.");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Could not delete the item: " + e.getMessage());
        }
    }

    /** Prints every row in the result and returns how many items were printed. */
    private int printItems(ResultSet result) throws SQLException {
        int count = 0;
        while (result.next()) {
            count++;
            System.out.println("Item ID     : " + result.getInt("item_id"));
            System.out.println("Product     : " + result.getString("name"));
            System.out.println("Description : " + result.getString("description"));
            System.out.println("Price       : Rs. " + result.getBigDecimal("price"));
            System.out.println("Seller      : " + result.getString("seller"));
            System.out.println("Listed on   : " + DisplayHelper.formatDateTime(result.getTimestamp("created_at")));
            DisplayHelper.printLine();
        }
        return count;
    }
}
