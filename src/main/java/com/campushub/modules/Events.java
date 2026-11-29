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
 * Module 4: Events
 * Students can see upcoming events, register for them and view their registrations.
 * Data is stored in the "events" and "event_registrations" tables.
 * A student cannot register twice for the same event.
 */
public class Events {

    private final User user;

    public Events(User user) {
        this.user = user;
    }

    /** Shows the Events menu until the student chooses to go back. */
    public void showMenu() {
        boolean running = true;
        while (running) {
            DisplayHelper.printTitle("EVENTS");
            System.out.println("1. View upcoming events");
            System.out.println("2. Register for an event");
            System.out.println("3. View my registrations");
            System.out.println("4. Back to main menu");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewUpcomingEvents();
                    InputHelper.waitForEnter();
                    break;
                case 2:
                    registerForEvent();
                    break;
                case 3:
                    viewMyRegistrations();
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter a number from 1 to 4.");
            }
        }
    }

    /** Shows events whose date is today or later (soonest first). Returns how many were shown. */
    private int viewUpcomingEvents() {
        // The sub-query counts how many students have registered for each event
        String sql = "SELECT e.event_id, e.title, e.description, e.event_date, e.venue, "
                + "(SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.event_id) AS registered "
                + "FROM events e WHERE e.event_date >= CURDATE() ORDER BY e.event_date, e.event_id";

        DisplayHelper.printTitle("UPCOMING EVENTS");
        int count = 0;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                count++;
                System.out.println("Event ID    : " + result.getInt("event_id"));
                System.out.println("Title       : " + result.getString("title"));
                System.out.println("Description : " + result.getString("description"));
                System.out.println("Date        : " + DisplayHelper.formatDate(result.getDate("event_date")));
                System.out.println("Venue       : " + result.getString("venue"));
                System.out.println("Registered  : " + result.getInt("registered") + " student(s)");
                DisplayHelper.printLine();
            }
            if (count == 0) {
                System.out.println("There are no upcoming events right now.");
            }

        } catch (SQLException e) {
            System.out.println("  Could not load events: " + e.getMessage());
        }
        return count;
    }

    /** Registers the logged-in student for an event (duplicates are not allowed). */
    private void registerForEvent() {
        // Show the events first so the student can see the IDs
        if (viewUpcomingEvents() == 0) {
            return;
        }
        int eventId = InputHelper.readInt("Enter the Event ID to register (0 to cancel): ");
        if (eventId == 0) {
            System.out.println("  Cancelled.");
            return;
        }

        String findEventSql = "SELECT title FROM events WHERE event_id = ? AND event_date >= CURDATE()";
        String duplicateSql = "SELECT 1 FROM event_registrations WHERE event_id = ? AND user_id = ?";
        String insertSql = "INSERT INTO event_registrations (event_id, user_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Check 1: does this upcoming event exist?
            String title;
            try (PreparedStatement statement = connection.prepareStatement(findEventSql)) {
                statement.setInt(1, eventId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        System.out.println("  No upcoming event has that ID.");
                        return;
                    }
                    title = result.getString("title");
                }
            }

            // Check 2: is the student already registered? (duplicate prevention)
            try (PreparedStatement statement = connection.prepareStatement(duplicateSql)) {
                statement.setInt(1, eventId);
                statement.setInt(2, user.getId());
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        System.out.println("  You are already registered for \"" + title + "\".");
                        return;
                    }
                }
            }

            // Everything is fine, so save the registration
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setInt(1, eventId);
                statement.setInt(2, user.getId());
                statement.executeUpdate();
                System.out.println("  Success! You are registered for \"" + title + "\".");
            }

        } catch (SQLException e) {
            // Error code 1062 means "duplicate entry": the database's own safety net
            if (e.getErrorCode() == 1062) {
                System.out.println("  You are already registered for this event.");
            } else {
                System.out.println("  Could not register: " + e.getMessage());
            }
        }
    }

    /** Shows all events the logged-in student has registered for. */
    private void viewMyRegistrations() {
        String sql = "SELECT e.title, e.event_date, e.venue, r.registered_at "
                + "FROM event_registrations r JOIN events e ON r.event_id = e.event_id "
                + "WHERE r.user_id = ? ORDER BY e.event_date";

        DisplayHelper.printTitle("MY EVENT REGISTRATIONS");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getId());
            try (ResultSet result = statement.executeQuery()) {
                int count = 0;
                while (result.next()) {
                    count++;
                    System.out.println("Event          : " + result.getString("title"));
                    System.out.println("Date           : " + DisplayHelper.formatDate(result.getDate("event_date")));
                    System.out.println("Venue          : " + result.getString("venue"));
                    System.out.println("Registered on  : " + DisplayHelper.formatDateTime(result.getTimestamp("registered_at")));
                    DisplayHelper.printLine();
                }
                if (count == 0) {
                    System.out.println("You have not registered for any event yet.");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Could not load your registrations: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }
}
