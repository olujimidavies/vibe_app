package com.vibe.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibe.model.Place;
import com.vibe.model.User;
import com.vibe.util.PlacesService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST endpoint: GET /api/places?lat=XX&lng=XX
 * Returns JSON array of nearby places for the logged-in user's personality.
 */
@WebServlet("/api/places")
public class PlacesApiServlet extends HttpServlet {

    private final PlacesService placesService = new PlacesService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        User user = getUser(req);
        if (user == null) {
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"Not authenticated\"}");
            return;
        }

        String latStr = req.getParameter("lat");
        String lngStr = req.getParameter("lng");

        if (latStr == null || lngStr == null) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"lat and lng required\"}");
            return;
        }

        try {
            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);
            User.PersonalityType personality = user.getPersonalityType();

            List<Place> places = placesService.getNearbyPlaces(lat, lng, personality);
            resp.getWriter().write(mapper.writeValueAsString(places));

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"Invalid coordinates\"}");
        } catch (Exception e) {
            getServletContext().log("Places API error: " + e.getMessage(), e);
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"Failed to fetch places\"}");
        }
    }

    private User getUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null ? (User) s.getAttribute("user") : null;
    }
}
