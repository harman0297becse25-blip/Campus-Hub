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
 * Module 3: Skill Exchange
 * A student can OFFER a skill (they can teach it) or ask to LEARN a skill.
 * Data is stored in the "skills" table, and the column "type" is OFFER or LEARN.
 */
public class SkillExchange {

    // Reused by every method that shows skills (also fetches the student's name)
    private static final String SELECT_SKILLS =
            "SELECT s.skill_id, s.skill_name, s.description, s.type, s.created_at, u.name AS student "
            + "FROM skills s JOIN users u ON s.user_id = u.user_id ";

    private final User user;

    public SkillExchange(User user) {
        this.user = user;
    }

    /** Shows the Skill Exchange menu until the student chooses to go back. */
    public void showMenu() {
        boolean running = true;
        while (running) {
            DisplayHelper.printTitle("SKILL EXCHANGE");
            System.out.println("1. View all skills (offers and requests)");
            System.out.println("2. View skill OFFERS (students who can teach)");
            System.out.println("3. View skill REQUESTS (students who want to learn)");
            System.out.println("4. Offer a skill");
            System.out.println("5. Request a skill");
            System.out.println("6. Search skills");
            System.out.println("7. Back to main menu");
            int choice = InputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    viewSkills(null);
                    break;
                case 2:
                    viewSkills("OFFER");
                    break;
                case 3:
                    viewSkills("LEARN");
                    break;
                case 4:
                    addSkill("OFFER");
                    break;
                case 5:
                    addSkill("LEARN");
                    break;
                case 6:
                    searchSkills();
                    break;
                case 7:
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid choice. Please enter a number from 1 to 7.");
            }
        }
    }

    /** Shows skills. If type is "OFFER" or "LEARN" only that type is shown; if null, all are shown. */
    private void viewSkills(String type) {
        String title = "ALL SKILLS";
        String sql = SELECT_SKILLS;
        if (type != null) {
            sql += "WHERE s.type = ? ";
            title = type.equals("OFFER") ? "SKILL OFFERS" : "SKILL REQUESTS";
        }
        sql += "ORDER BY s.created_at DESC, s.skill_id DESC";

        DisplayHelper.printTitle(title);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (type != null) {
                statement.setString(1, type);
            }
            try (ResultSet result = statement.executeQuery()) {
                if (printSkills(result) == 0) {
                    System.out.println("Nothing to show yet.");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Could not load skills: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Adds a skill listing. type is "OFFER" (I can teach) or "LEARN" (I want to learn). */
    private void addSkill(String type) {
        DisplayHelper.printTitle(type.equals("OFFER") ? "OFFER A SKILL" : "REQUEST A SKILL");
        String skillName = InputHelper.readRequired("Skill name (e.g. Java, Guitar): ", 100);
        String description = InputHelper.readRequired("Short description             : ", 255);

        String sql = "INSERT INTO skills (user_id, skill_name, description, type) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getId());
            statement.setString(2, skillName);
            statement.setString(3, description);
            statement.setString(4, type);
            statement.executeUpdate();
            System.out.println("  Your skill listing has been added!");

        } catch (SQLException e) {
            System.out.println("  Could not add the skill: " + e.getMessage());
        }
    }

    /** Searches skills by a word in the skill name or description. */
    private void searchSkills() {
        String keyword = InputHelper.readRequired("Enter a word to search: ", 100);
        String sql = SELECT_SKILLS
                + "WHERE s.skill_name LIKE ? OR s.description LIKE ? "
                + "ORDER BY s.created_at DESC, s.skill_id DESC";

        DisplayHelper.printTitle("SEARCH RESULTS");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, "%" + keyword + "%");
            try (ResultSet result = statement.executeQuery()) {
                if (printSkills(result) == 0) {
                    System.out.println("No skills found for \"" + keyword + "\".");
                }
            }

        } catch (SQLException e) {
            System.out.println("  Search failed: " + e.getMessage());
        }
        InputHelper.waitForEnter();
    }

    /** Prints every row in the result and returns how many skills were printed. */
    private int printSkills(ResultSet result) throws SQLException {
        int count = 0;
        while (result.next()) {
            count++;
            // Show a friendly label instead of OFFER / LEARN
            String label = result.getString("type").equals("OFFER") ? "OFFER (can teach)" : "REQUEST (wants to learn)";

            System.out.println("Skill       : " + result.getString("skill_name"));
            System.out.println("Type        : " + label);
            System.out.println("Student     : " + result.getString("student"));
            System.out.println("Description : " + result.getString("description"));
            System.out.println("Posted on   : " + DisplayHelper.formatDateTime(result.getTimestamp("created_at")));
            DisplayHelper.printLine();
        }
        return count;
    }
}
