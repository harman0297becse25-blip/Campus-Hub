package com.campushub.auth;

import com.campushub.database.DatabaseConnection;
import com.campushub.models.User;
import com.campushub.utils.DisplayHelper;
import com.campushub.utils.InputHelper;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.regex.Pattern;

/**
 * AuthService handles student registration and login.
 * Passwords are NEVER stored as plain text. We store a salted PBKDF2 hash:
 *   - salt = random bytes, different for every student
 *   - hash = scrambled password made from (password + salt)
 */
public class AuthService {

    private static final int SALT_LENGTH = 16;      // bytes
    private static final int ITERATIONS = 65536;    // makes guessing passwords slower
    private static final int KEY_LENGTH = 256;      // bits

    // A simple pattern for a valid-looking email, e.g. name@college.edu
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // ------------------------------------------------------------------
    //  REGISTRATION
    // ------------------------------------------------------------------

    /** Asks for name, email and password, then saves the new student. */
    public void register() {
        DisplayHelper.printTitle("STUDENT REGISTRATION");

        String name = InputHelper.readRequired("Full name        : ", 100);

        // Keep asking until the email looks valid
        String email;
        while (true) {
            email = InputHelper.readRequired("Email            : ", 150).toLowerCase();
            if (EMAIL_PATTERN.matcher(email).matches()) {
                break;
            }
            System.out.println("  Please enter a valid email, e.g. student@college.edu");
        }

        // Keep asking until the password is long enough
        String password;
        while (true) {
            password = InputHelper.readRequired("Password (min 6) : ", 50);
            if (password.length() >= 6) {
                break;
            }
            System.out.println("  Password must be at least 6 characters long.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Step 1: make sure this email is not already used
            if (emailExists(connection, email)) {
                System.out.println("\n  This email is already registered. Please log in instead.");
                return;
            }

            // Step 2: save the student with a hashed password
            String sql = "INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name);
                statement.setString(2, email);
                statement.setString(3, hashPassword(password));
                statement.executeUpdate();
            }
            System.out.println("\n  Registration successful! You can now log in.");

        } catch (SQLException e) {
            System.out.println("\n  Registration failed: " + e.getMessage());
        }
    }

    /** Returns true if a student with this email already exists. */
    private boolean emailExists(Connection connection, String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // ------------------------------------------------------------------
    //  LOGIN
    // ------------------------------------------------------------------

    /** Asks for email and password. Returns the logged-in User, or null if login failed. */
    public User login() {
        DisplayHelper.printTitle("STUDENT LOGIN");

        String email = InputHelper.readRequired("Email    : ", 150).toLowerCase();
        String password = InputHelper.readRequired("Password : ", 50);

        String sql = "SELECT user_id, name, email, password_hash FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                // If no row is found, the email is not registered.
                // We show the same message for a wrong email or a wrong password.
                if (result.next() && verifyPassword(password, result.getString("password_hash"))) {
                    User user = new User(result.getInt("user_id"),
                            result.getString("name"),
                            result.getString("email"));
                    System.out.println("\n  Login successful. Welcome, " + user.getName() + "!");
                    return user;
                }
            }
            System.out.println("\n  Wrong email or password.");

        } catch (SQLException e) {
            System.out.println("\n  Login failed: " + e.getMessage());
        }
        return null;
    }

    // ------------------------------------------------------------------
    //  PASSWORD HASHING
    // ------------------------------------------------------------------

    /** Turns a password into the text "salt:hash" (both parts are Base64 text). */
    private String hashPassword(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);          // random salt
        byte[] hash = pbkdf2(password, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /** Checks if the typed password matches the stored "salt:hash" text. */
    private boolean verifyPassword(String password, String storedValue) {
        String[] parts = storedValue.split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
        byte[] actualHash = pbkdf2(password, salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    /** Runs the PBKDF2 algorithm that is built into Java. */
    private byte[] pbkdf2(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            // This should never happen on a normal Java installation
            throw new IllegalStateException("Password hashing is not available: " + e.getMessage(), e);
        }
    }
}
