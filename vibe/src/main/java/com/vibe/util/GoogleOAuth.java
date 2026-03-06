package com.vibe.util;

import com.google.gson.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Handles Google OAuth 2.0 flow.
 *
 * SETUP REQUIRED (Google Cloud Console):
 *   1. Create a project at https://console.cloud.google.com
 *   2. Enable "Google+ API" or "Google Identity"
 *   3. Create OAuth 2.0 credentials → Web Application
 *   4. Add redirect URI: http://localhost:8080/vibe/auth/callback
 *   5. Set environment variables:
 *      GOOGLE_CLIENT_ID=your_client_id
 *      GOOGLE_CLIENT_SECRET=your_client_secret
 *      VIBE_BASE_URL=http://localhost:8080/vibe
 */
public class GoogleOAuth {
    private static final Logger log = LoggerFactory.getLogger(GoogleOAuth.class);

    private static final String CLIENT_ID     = getEnv("GOOGLE_CLIENT_ID", "YOUR_GOOGLE_CLIENT_ID");
    private static final String CLIENT_SECRET = getEnv("GOOGLE_CLIENT_SECRET", "YOUR_GOOGLE_CLIENT_SECRET");
    private static final String BASE_URL      = getEnv("VIBE_BASE_URL", "http://localhost:8080/vibe");
    private static final String REDIRECT_URI  = BASE_URL + "/auth/callback";

    private static final String AUTH_URL    = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL   = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL= "https://www.googleapis.com/oauth2/v3/userinfo";

    private static String getEnv(String key, String def) {
        String v = System.getenv(key);
        return (v != null && !v.isBlank()) ? v : def;
    }

    /** Build the Google login redirect URL */
    public static String buildAuthUrl(String state) throws UnsupportedEncodingException {
        return AUTH_URL
            + "?client_id=" + encode(CLIENT_ID)
            + "&redirect_uri=" + encode(REDIRECT_URI)
            + "&response_type=code"
            + "&scope=" + encode("openid email profile")
            + "&state=" + encode(state)
            + "&access_type=offline"
            + "&prompt=select_account";
    }

    /** Exchange code for access token */
    public static String exchangeCodeForToken(String code) throws IOException {
        String params = "code=" + encode(code)
            + "&client_id=" + encode(CLIENT_ID)
            + "&client_secret=" + encode(CLIENT_SECRET)
            + "&redirect_uri=" + encode(REDIRECT_URI)
            + "&grant_type=authorization_code";

        URL url = new URL(TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(params.getBytes(StandardCharsets.UTF_8));
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }

        JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();
        return json.get("access_token").getAsString();
    }

    /** Fetch user info from Google using access token */
    public static Map<String, String> getUserInfo(String accessToken) throws IOException {
        URL url = new URL(USERINFO_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }

        JsonObject json = JsonParser.parseString(sb.toString()).getAsJsonObject();
        Map<String, String> info = new java.util.HashMap<>();
        info.put("sub",     getStr(json, "sub"));
        info.put("name",    getStr(json, "name"));
        info.put("email",   getStr(json, "email"));
        info.put("picture", getStr(json, "picture"));
        return info;
    }

    private static String getStr(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : "";
    }

    private static String encode(String s) throws UnsupportedEncodingException {
        return URLEncoder.encode(s, "UTF-8");
    }

    public static String getClientId() { return CLIENT_ID; }
}
