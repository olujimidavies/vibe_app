package com.vibe.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibe.dao.ReviewDAO;
import com.vibe.model.Review;
import com.vibe.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Handles place and activity reviews.
 *
 * GET  /api/reviews?type=place&id=123          → fetch reviews
 * GET  /api/reviews?type=place&id=123&personality=EXPLORER → filtered
 * POST /api/reviews  body: {type, targetId, rating, text}  → submit review
 */
@WebServlet("/api/reviews")
public class ReviewsApiServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String type = req.getParameter("type");
        String idStr = req.getParameter("id");
        String personality = req.getParameter("personality");

        try {
            if ("place".equalsIgnoreCase(type) && idStr != null) {
                long placeId = Long.parseLong(idStr);
                List<Review> reviews = personality != null
                        ? reviewDAO.getReviewsForPlaceByPersonality(placeId, personality.toUpperCase())
                        : reviewDAO.getReviewsForPlace(placeId);
                resp.getWriter().write(mapper.writeValueAsString(reviews));

            } else if ("activity".equalsIgnoreCase(type) && idStr != null) {
                long activityId = Long.parseLong(idStr);
                List<Review> reviews = reviewDAO.getReviewsForActivity(activityId);
                resp.getWriter().write(mapper.writeValueAsString(reviews));

            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"type and id required\"}");
            }
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"Database error\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        User user = getUser(req);
        if (user == null) {
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"Not authenticated\"}");
            return;
        }

        try {
            Map<?, ?> body = mapper.readValue(req.getReader(), Map.class);
            String type = (String) body.get("type");
            long targetId = Long.parseLong(body.get("targetId").toString());
            int rating = Integer.parseInt(body.get("rating").toString());
            String text = (String) body.getOrDefault("text", "");
            String personality = user.getPersonalityType() != null
                    ? user.getPersonalityType().name() : null;

            if (rating < 1 || rating > 5) {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"Rating must be 1-5\"}");
                return;
            }

            if ("place".equalsIgnoreCase(type)) {
                reviewDAO.saveOrUpdatePlaceReview(user.getId(), targetId, rating, text, personality);
            } else if ("activity".equalsIgnoreCase(type)) {
                reviewDAO.saveOrUpdateActivityReview(user.getId(), targetId, rating, text, personality);
            } else {
                resp.setStatus(400);
                resp.getWriter().write("{\"error\":\"type must be place or activity\"}");
                return;
            }

            resp.getWriter().write("{\"success\":true}");

        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"Failed to save review\"}");
        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Invalid request body\"}");
        }
    }

    private User getUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null ? (User) s.getAttribute("user") : null;
    }
}
