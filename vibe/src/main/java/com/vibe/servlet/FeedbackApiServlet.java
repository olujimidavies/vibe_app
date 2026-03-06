package com.vibe.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibe.dao.ReviewDAO;
import com.vibe.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * POST /api/feedback  → Submit app feedback/rating
 */
@WebServlet("/api/feedback")
public class FeedbackApiServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        User user = getUser(req);

        try {
            Map<?, ?> body = mapper.readValue(req.getReader(), Map.class);
            int rating = Integer.parseInt(body.get("rating").toString());
            String category = (String) body.getOrDefault("category", "GENERAL");
            String comment = (String) body.getOrDefault("comment", "");

            Long userId = user != null ? user.getId() : null;
            reviewDAO.saveAppFeedback(userId, rating, category.toUpperCase(), comment);

            resp.getWriter().write("{\"success\":true,\"message\":\"Thank you for your feedback!\"}");

        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"Failed to save feedback\"}");
        }
    }

    private User getUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null ? (User) s.getAttribute("user") : null;
    }
}
