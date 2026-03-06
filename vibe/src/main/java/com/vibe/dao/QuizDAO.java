package com.vibe.dao;

import com.vibe.model.User;
import com.vibe.util.DBPool;

import java.sql.*;
import java.util.*;

public class QuizDAO {

    public static class QuizQuestion {
        public int id;
        public String question;
        public String category;
        public int sortOrder;
        public List<QuizOption> options = new ArrayList<>();
    }

    public static class QuizOption {
        public int id;
        public int questionId;
        public String optionText;
        public Map<String, Integer> scores = new HashMap<>();
    }

    /**
     * Load all quiz questions with their options from the database.
     */
    public List<QuizQuestion> loadAllQuestions() throws SQLException {
        String qSql = "SELECT * FROM quiz_questions ORDER BY sort_order";
        String oSql = "SELECT * FROM quiz_options WHERE question_id = ? ORDER BY id";

        List<QuizQuestion> questions = new ArrayList<>();

        try (Connection conn = DBPool.getConnection();
             Statement qStmt = conn.createStatement();
             ResultSet qRs = qStmt.executeQuery(qSql)) {

            while (qRs.next()) {
                QuizQuestion q = new QuizQuestion();
                q.id = qRs.getInt("id");
                q.question = qRs.getString("question");
                q.category = qRs.getString("category");
                q.sortOrder = qRs.getInt("sort_order");

                // Load options for this question
                try (PreparedStatement oPs = conn.prepareStatement(oSql)) {
                    oPs.setInt(1, q.id);
                    try (ResultSet oRs = oPs.executeQuery()) {
                        while (oRs.next()) {
                            QuizOption opt = new QuizOption();
                            opt.id = oRs.getInt("id");
                            opt.questionId = q.id;
                            opt.optionText = oRs.getString("option_text");
                            opt.scores.put("EXPLORER", oRs.getInt("explorer_score"));
                            opt.scores.put("CREATOR", oRs.getInt("creator_score"));
                            opt.scores.put("INTROVERT", oRs.getInt("introvert_score"));
                            opt.scores.put("SOCIALITE", oRs.getInt("socialite_score"));
                            opt.scores.put("ADVENTURER", oRs.getInt("adventurer_score"));
                            opt.scores.put("THINKER", oRs.getInt("thinker_score"));
                            q.options.add(opt);
                        }
                    }
                }
                questions.add(q);
            }
        }
        return questions;
    }

    /**
     * Save a user's quiz answers and calculate their personality type.
     * Returns the determined PersonalityType.
     */
    public User.PersonalityType saveAnswersAndCalculate(Long userId, Map<Integer, Integer> questionToOptionId)
            throws SQLException {

        // Tally scores for each personality
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (String p : new String[]{"EXPLORER", "CREATOR", "INTROVERT", "SOCIALITE", "ADVENTURER", "THINKER"}) {
            totals.put(p, 0);
        }

        String optSql = "SELECT * FROM quiz_options WHERE id = ?";
        try (Connection conn = DBPool.getConnection()) {
            // Delete any previous answers
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM user_quiz_answers WHERE user_id = ?")) {
                del.setLong(1, userId);
                del.executeUpdate();
            }

            // Insert new answers and tally scores
            String insSql = """
                INSERT INTO user_quiz_answers (user_id, question_id, option_id) VALUES (?, ?, ?)
                """;
            try (PreparedStatement ins = conn.prepareStatement(insSql);
                 PreparedStatement optPs = conn.prepareStatement(optSql)) {

                for (Map.Entry<Integer, Integer> entry : questionToOptionId.entrySet()) {
                    int questionId = entry.getKey();
                    int optionId = entry.getValue();

                    ins.setLong(1, userId);
                    ins.setInt(2, questionId);
                    ins.setInt(3, optionId);
                    ins.addBatch();

                    // Get scores for this option
                    optPs.setInt(1, optionId);
                    try (ResultSet rs = optPs.executeQuery()) {
                        if (rs.next()) {
                            totals.merge("EXPLORER", rs.getInt("explorer_score"), Integer::sum);
                            totals.merge("CREATOR", rs.getInt("creator_score"), Integer::sum);
                            totals.merge("INTROVERT", rs.getInt("introvert_score"), Integer::sum);
                            totals.merge("SOCIALITE", rs.getInt("socialite_score"), Integer::sum);
                            totals.merge("ADVENTURER", rs.getInt("adventurer_score"), Integer::sum);
                            totals.merge("THINKER", rs.getInt("thinker_score"), Integer::sum);
                        }
                    }
                }
                ins.executeBatch();
            }
        }

        // Find personality with highest score
        String winner = totals.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("EXPLORER");

        return User.PersonalityType.valueOf(winner);
    }
}
