package com.campushub.models;

/**
 * User represents one logged-in student.
 * It only stores data (id, name, email) and has getter methods to read it.
 */
public class User {

    private final int id;
    private final String name;
    private final String email;

    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
