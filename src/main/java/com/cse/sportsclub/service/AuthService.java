package com.cse.sportsclub.service;

import com.cse.sportsclub.model.Role;
import com.cse.sportsclub.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/** Authenticates application users against the stored credentials. */
public class AuthService {

    private final List<User> users = new ArrayList<>();

    public AuthService() {
        this(defaultUsers());
    }

    /** Authenticates against the users stored in the club data file. */
    public AuthService(List<User> existing) {
        users.addAll(existing);
    }

    private static List<User> defaultUsers() {
        List<User> seeded = new ArrayList<>();
        seeded.add(new User("admin", hash("admin123"), "Club Administrator", Role.ADMIN));
        seeded.add(new User("staff", hash("staff123"), "Reception Staff", Role.STAFF));
        return seeded;
    }

    public List<User> getUsers() {
        return List.copyOf(users);
    }

    /**
     * Verifies the credentials.
     *
     * @throws com.cse.sportsclub.exception.AuthenticationException when they do not match
     */
    public User login(String username, String password) throws com.cse.sportsclub.exception.AuthenticationException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new com.cse.sportsclub.exception.AuthenticationException("Username and password are required.");
        }
        String candidate = hash(password);
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                if (user.getPasswordHash().equals(candidate)) {
                    return user;
                }
                throw new com.cse.sportsclub.exception.AuthenticationException("Incorrect password. Please try again.");
            }
        }
        throw new com.cse.sportsclub.exception.AuthenticationException("Unknown username \"" + username + "\".");
    }

    /** SHA-256 of the password; the plain text is never stored. */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available in this JVM.", ex);
        }
    }
}
