package com.campushub.modules;

import com.campushub.database.DatabaseConnection;
import com.campushub.models.User;
import com.campushub.utils.DisplayHelper;
import com.campushub.utils.InputHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Module 1: Campus Feed
 * Students can post short messages and read what other students have posted.
 * Data is stored in the "activities" table.
 */
public class CampusFeed {

    private final User user;   // the student who is logged in

    public CampusFeed(User user) {
        this.user = user;
    }

    /** Shows the Campus Feed menu until the student chooses to go back. */
    public void showMenu() {
        boolean running = true;
        while (running) {
            DisplayHelper.printTitle("CAMPUS FEED");
            System.out.println("1. View recent posts");
            System.out.println("2. Post a message");
            System.out.println("3. Back to main menu");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewPosts();
                    break;
                case 2:
                    addPost();
                    break;
                case 3:
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    /** Displays the 20 latest posts with the name of the student who posted. */
    private void viewPosts() {
        // JOIN connects each post with the student (user) who wrote it
        String sql = "SELECT u.name, a.message, a.created_at "
                + "FROM activities a JOIN users u ON a.user_id = u.user_id "
                + "ORDER BY a.created_at DESC, a.activity_id DESC LIMIT 20";

        DisplayHelper.printTitle("RECENT POSTS");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            int count = 0;
            while (result.next()) {
                count++;
                System.out.println(result.getString("name") + "  ("
                        + DisplayHelper.formatDateTime(result.getTimestamp("created_at")) + ")");
                System.out.println("  " + result.getString("message"));
                DisplayHelper.printLine();
            }
            if (count == 0) {
                System.out.println("No posts yet. Be the first to post something!");
            }

        } catch (SQLException e) {
            System.out.println("  Could not load posts: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Saves a new post written by the logged-in student. */
    private void addPost() {
        String message = InputHelper.readRequired("Write your message (max 500 characters): ", 500);

        String sql = "INSERT INTO activities (user_id, message) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getId());
            statement.setString(2, message);
            statement.executeUpdate();
            System.out.println("  Your message has been posted!");

        } catch (SQLException e) {
            System.out.println("  Could not save your post: " + e.getMessage());
        }
    }
}
