package com.campushub;

import com.campushub.auth.AuthService;
import com.campushub.database.DatabaseConnection;
import com.campushub.models.User;
import com.campushub.modules.BuySell;
import com.campushub.modules.CampusFeed;
import com.campushub.modules.Events;
import com.campushub.modules.NoticeBoard;
import com.campushub.modules.SkillExchange;
import com.campushub.utils.DisplayHelper;
import com.campushub.utils.InputHelper;

import java.sql.SQLException;
import java.util.NoSuchElementException;

/**
 * Main is where the program starts.
 * It shows the welcome menu (register / login) and, after login,
 * the main dashboard that opens the five modules.
 */
public class Main {

    public static void main(String[] args) {
        DisplayHelper.printTitle("CAMPUS HUB - Helping Platform For Students");

        // Check the database settings before doing anything else
        try {
            DatabaseConnection.testConnection();
        } catch (SQLException e) {
            System.out.println("\nCould not connect to the MySQL database.");
            System.out.println("Reason: " + e.getMessage());
            System.out.println("\nPlease check:");
            System.out.println("  1. MySQL is running.");
            System.out.println("  2. You ran database/schema.sql.");
            System.out.println("  3. src/main/resources/db.properties has the correct username and password.");
            return;
        }

        try {
            runApplication();
        } catch (NoSuchElementException e) {
            // This happens only if the keyboard input is closed (for example Ctrl+D)
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    /** The welcome menu: register, login or exit. */
    private static void runApplication() {
        AuthService authService = new AuthService();
        boolean running = true;

        while (running) {
            DisplayHelper.printTitle("WELCOME");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    authService.register();
                    break;
                case 2:
                    User user = authService.login();
                    if (user != null) {
                        showDashboard(user);   // returns when the student logs out
                    }
                    break;
                case 3:
                    System.out.println("\nThank you for using Campus Hub. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    /** The main menu shown after login. Each option opens one module. */
    private static void showDashboard(User user) {
        boolean loggedIn = true;

        while (loggedIn) {
            DisplayHelper.printTitle("MAIN MENU  -  Hello, " + user.getName());
            System.out.println("1. Campus Feed");
            System.out.println("2. Buy & Sell");
            System.out.println("3. Skill Exchange");
            System.out.println("4. Events");
            System.out.println("5. Notice Board");
            System.out.println("6. Logout");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    new CampusFeed(user).showMenu();
                    break;
                case 2:
                    new BuySell(user).showMenu();
                    break;
                case 3:
                    new SkillExchange(user).showMenu();
                    break;
                case 4:
                    new Events(user).showMenu();
                    break;
                case 5:
                    new NoticeBoard().showMenu();
                    break;
                case 6:
                    System.out.println("\n  You have been logged out.");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter a number from 1 to 6.");
            }
        }
    }
}
