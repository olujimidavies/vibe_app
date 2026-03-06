package com.vibe.servlet;

import com.vibe.util.AppConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Redirects user to Google OAuth login page.
 * URL: /auth/login
 */
@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private static final String GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        // Generate state token to prevent CSRF
        String state = UUID.randomUUID().toString();
        req.getSession(true).setAttribute("oauth_state", state);

        String clientId = AppConfig.get("google.client.id");
        String redirectUri = AppConfig.get("google.redirect.uri");

        String authUrl = GOOGLE_AUTH_URL +
                "?client_id=" + encode(clientId) +
                "&redirect_uri=" + encode(redirectUri) +
                "&response_type=code" +
                "&scope=" + encode("openid email profile") +
                "&state=" + encode(state) +
                "&access_type=offline" +
                "&prompt=select_account";

        resp.sendRedirect(authUrl);
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
