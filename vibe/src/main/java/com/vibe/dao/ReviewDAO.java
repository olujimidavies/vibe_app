package com.vibe.dao;

import com.vibe.model.Review;
import com.vibe.util.DBPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewDAO {

    // ── Place Reviews ──────────────────────────────────────

    public void saveOrUpdatePlaceReview(Long userId, Long placeId, int rating,
                                         String text, String personalityType) throws SQLException {
        String sql = """
            INSERT INTO place_reviews (user_id, place_id, rating, review_text, personality_type)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE rating = VALUES(rating), review_text = VALUES(review_text),
                updated_at = CURRENT_TIMESTAMP
            """;
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, placeId);
            ps.setInt(3, rating);
            ps.setString(4, text);
            ps.setString(5, personalityType);
            ps.executeUpdate();
        }
    }

    public List<Review> getReviewsForPlace(Long placeId) throws SQLException {
        String sql = """
            SELECT pr.*, u.name as user_name, u.picture_url
            FROM place_reviews pr
            JOIN users u ON pr.user_id = u.id
            WHERE pr.place_id = ?
            ORDER BY pr.created_at DESC
            LIMIT 20
            """;
        return fetchReviews(sql, placeId);
    }

    public List<Review> getReviewsForPlaceByPersonality(Long placeId, String personalityType)
            throws SQLException {
        String sql = """
            SELECT pr.*, u.name as user_name, u.picture_url
            FROM place_reviews pr
            JOIN users u ON pr.user_id = u.id
            WHERE pr.place_id = ? AND pr.personality_type = ?
            ORDER BY pr.created_at DESC
            """;
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, placeId);
            ps.setString(2, personalityType);
            return mapReviews(ps.executeQuery());
        }
    }

    // ── Activity Reviews ───────────────────────────────────

    public void saveOrUpdateActivityReview(Long userId, Long activityId, int rating,
                                            String text, String personalityType) throws SQLException {
        String sql = """
            INSERT INTO activity_reviews (user_id, activity_id, rating, review_text, personality_type)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE rating = VALUES(rating), review_text = VALUES(review_text)
            """;
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, activityId);
            ps.setInt(3, rating);
            ps.setString(4, text);
            ps.setString(5, personalityType);
            ps.executeUpdate();
        }
    }

    public List<Review> getReviewsForActivity(Long activityId) throws SQLException {
        String sql = """
            SELECT ar.id, ar.user_id, ar.activity_id as target_id, ar.rating,
                   ar.review_text, ar.personality_type, ar.created_at,
                   u.name as user_name, u.picture_url
            FROM activity_reviews ar
            JOIN users u ON ar.user_id = u.id
            WHERE ar.activity_id = ?
            ORDER BY ar.created_at DESC
            LIMIT 20
            """;
        return fetchReviews(sql, activityId);
    }

    // ── App Feedback ───────────────────────────────────────

    public void saveAppFeedback(Long userId, int rating, String category, String comment)
            throws SQLException {
        String sql = """
            INSERT INTO app_feedback (user_id, rating, category, comment)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, userId);
            ps.setInt(2, rating);
            ps.setString(3, category);
            ps.setString(4, comment);
            ps.executeUpdate();
        }
    }

    public double getAverageAppRating() throws SQLException {
        String sql = "SELECT AVG(rating) FROM app_feedback";
        try (Connection conn = DBPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    // ── Helpers ────────────────────────────────────────────

    private List<Review> fetchReviews(String sql, Long id) throws SQLException {
        try (Connection conn = DBPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return mapReviews(ps.executeQuery());
        }
    }

    private List<Review> mapReviews(ResultSet rs) throws SQLException {
        List<Review> list = new ArrayList<>();
        while (rs.next()) {
            Review r = new Review();
            r.setId(rs.getLong("id"));
            r.setUserId(rs.getLong("user_id"));
            r.setUserName(rs.getString("user_name"));
            r.setUserPictureUrl(rs.getString("picture_url"));
            r.setRating(rs.getInt("rating"));
            r.setReviewText(rs.getString("review_text"));
            r.setPersonalityType(rs.getString("personality_type"));
            Timestamp ts = rs.getTimestamp("created_at");
            if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
            list.add(r);
        }
        rs.close();
        return list;
    }
}
