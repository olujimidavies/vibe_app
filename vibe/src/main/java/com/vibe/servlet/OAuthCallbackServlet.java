package com.vibe.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibe.dao.UserDAO;
import com.vibe.model.User;
import com.vibe.util.AppConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.util.stream.Collectors;

/**
 * Handles the redirect back from Google after user approves login.
 * Exchanges the auth code for user info, upserts the user in DB,
 * saves user to session, and redirects to quiz or dashboard.
 * URL: /auth/callback
 */
@WebServlet("/auth/callback")
public class OAuthCallbackServlet extends HttpServlet {

    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Validate state to prevent CSRF
        String returnedState = req.getParameter("state");
        String sessionState = (String) req.getSession(false) != null
                ? (String) req.getSession(false).getAttribute("oauth_state")
                : null;

        if (returnedState == null || !returnedState.equals(sessionState)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid OAuth state");
            return;
        }

        // 2. Check for error from Google
        String error = req.getParameter("error");
        if (error != null) {
            resp.sendRedirect(req.getContextPath() + "/?error=oauth_" + error);
            return;
        }

        // 3. Exchange auth code for tokens
        String code = req.getParameter("code");
        String tokenJson = exchangeCodeForToken(code);
        JsonNode tokenNode = MAPPER.readTree(tokenJson);

        String accessToken = tokenNode.path("access_token").asText();
        if (accessToken.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/?error=token_failed");
            return;
        }

        // 4. Fetch user info from Google
        JsonNode userInfo = fetchUserInfo(accessToken);
        String googleId = userInfo.path("sub").asText();
        String email    = userInfo.path("email").asText();
        String name     = userInfo.path("name").asText();
        String picture  = userInfo.path("picture").asText();

        // 5. Upsert user in database
        try {
            User user = userDAO.upsert(googleId, email, name, picture);

            // 6. Save user in session
            HttpSession session = req.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(
                    AppConfig.getInt("session.timeout.minutes", 60) * 60);

            // 7. Redirect: if quiz not done → quiz page, else → dashboard
            if (!user.isQuizCompleted()) {
                resp.sendRedirect(req.getContextPath() + "/quiz");
            } else {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }

        } catch (Exception e) {
            getServletContext().log("Login failed: " + e.getMessage(), e);
            resp.sendRedirect(req.getContextPath() + "/?error=db_error");
        }
    }

    private String exchangeCodeForToken(String code) throws IOException, InterruptedException {
        String clientId     = AppConfig.get("google.client.id");
        String clientSecret = AppConfig.get("google.client.secret");
        String redirectUri  = AppConfig.get("google.redirect.uri");

        String body = "code=" + code
                + "&client_id=" + clientId
                + "&client_secret=" + clientSecret
                + "&redirect_uri=" + redirectUri
                + "&grant_type=authorization_code";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return HTTP.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    private JsonNode fetchUserInfo(String accessToken) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(USERINFO_URL))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        String body = HTTP.send(request, HttpResponse.BodyHandlers.ofString()).body();
        return MAPPER.readTree(body);
    }
}
