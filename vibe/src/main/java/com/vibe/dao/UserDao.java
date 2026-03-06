package com.vibe.dao;

import com.vibe.model.User;
import com.vibe.util.DBPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserDAO {

    /**
     * Find user by their Google ID. Returns empty if not found.
     */
    public Optional<User> findByGoogleId(String googleId) throws SQLException {
        String sql = "SELECT * FROM users WHERE google_id = ?";
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, googleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Find user by internal ID.
     */
    public Optional<User> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Create a new user (first login via Google).
     */
    public User create(User user) throws SQLException {
        String sql = """
            INSERT INTO users (google_id, email, name, picture_url)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getGoogleId());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getName());
            ps.setString(4, user.getPictureUrl());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
        }
        return user;
    }

    /**
     * Update user's name/picture (in case Google profile changes).
     */
    public void updateProfile(Long userId, String name, String pictureUrl) throws SQLException {
        String sql = "UPDATE users SET name = ?, picture_url = ? WHERE id = ?";
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, pictureUrl);
            ps.setLong(3, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Save a user's personality type after quiz completion.
     */
    public void savePersonalityType(Long userId, User.PersonalityType type) throws SQLException {
        String sql = "UPDATE users SET personality_type = ?, quiz_completed = TRUE WHERE id = ?";
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Upsert: create user if new, update profile if returning.
     */
    public User upsert(String googleId, String email, String name, String pictureUrl) throws SQLException {
        Optional<User> existing = findByGoogleId(googleId);
        if (existing.isPresent()) {
            User user = existing.get();
            updateProfile(user.getId(), name, pictureUrl);
            user.setName(name);
            user.setPictureUrl(pictureUrl);
            return user;
        } else {
            return create(new User(googleId, email, name, pictureUrl));
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setGoogleId(rs.getString("google_id"));
        user.setEmail(rs.getString("email"));
        user.setName(rs.getString("name"));
        user.setPictureUrl(rs.getString("picture_url"));
        user.setQuizCompleted(rs.getBoolean("quiz_completed"));
        String pt = rs.getString("personality_type");
        if (pt != null) {
            user.setPersonalityType(User.PersonalityType.valueOf(pt));
        }
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            user.setCreatedAt(ts.toLocalDateTime());
        }
        return user;
    }
}
