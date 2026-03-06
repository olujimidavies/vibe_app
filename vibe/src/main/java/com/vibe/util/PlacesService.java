package com.vibe.util;

import com.google.gson.*;
import com.vibe.model.Place;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Calls Google Places API (Nearby Search) to fetch places and activities.
 *
 * Set environment variable: GOOGLE_PLACES_API_KEY=your_key
 * Get a key at: https://console.cloud.google.com → APIs → Places API
 */
public class PlacesService {
    private static final Logger log = LoggerFactory.getLogger(PlacesService.class);
    private static final String API_KEY = getEnv("GOOGLE_PLACES_API_KEY", "YOUR_PLACES_API_KEY");
    private static final String BASE    = "https://maps.googleapis.com/maps/api/place/nearbysearch/json";

    private static String getEnv(String k, String d) {
        String v = System.getenv(k);
        return (v != null && !v.isBlank()) ? v : d;
    }

    /**
     * Fetch PLACES (physical venues) near coordinates for a given personality.
     */
    public static List<Place> fetchPlaces(double lat, double lng, String personality) {
        List<String> types = PersonalityEngine.getPlaceTypesForPersonality(personality);
        List<Place> results = new ArrayList<>();
        for (String type : types.subList(0, Math.min(2, types.size()))) {
            results.addAll(searchNearby(lat, lng, type, 5000, "place", personality));
            if (results.size() >= 10) break;
        }
        results.sort(Comparator.comparingInt(Place::getPersonalityMatchScore).reversed());
        return results.subList(0, Math.min(10, results.size()));
    }

    /**
     * Fetch ACTIVITIES (events/things to do) near coordinates for a given personality.
     */
    public static List<Place> fetchActivities(double lat, double lng, String personality) {
        List<String> keywords = PersonalityEngine.getActivityKeywordsForPersonality(personality);
        List<Place> results = new ArrayList<>();
        for (String keyword : keywords.subList(0, Math.min(2, keywords.size()))) {
            results.addAll(searchNearby(lat, lng, null, 10000, "activity", personality, keyword));
            if (results.size() >= 10) break;
        }
        results.sort(Comparator.comparingInt(Place::getPersonalityMatchScore).reversed());
        return results.subList(0, Math.min(10, results.size()));
    }

    private static List<Place> searchNearby(double lat, double lng, String type,
                                             int radius, String feedType, String personality) {
        return searchNearby(lat, lng, type, radius, feedType, personality, null);
    }

    private static List<Place> searchNearby(double lat, double lng, String type,
                                             int radius, String feedType, String personality, String keyword) {
        List<Place> places = new ArrayList<>();
        try {
            StringBuilder urlStr = new StringBuilder(BASE);
            urlStr.append("?location=").append(lat).append(",").append(lng);
            urlStr.append("&radius=").append(radius);
            urlStr.append("&key=").append(API_KEY);
            if (type != null) urlStr.append("&type=").append(URLEncoder.encode(type, "UTF-8"));
            if (keyword != null) urlStr.append("&keyword=").append(URLEncoder.encode(keyword, "UTF-8"));

            URL url = new URL(urlStr.toString());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }

            JsonObject root = JsonParser.parseString(sb.toString()).getAsJsonObject();
            JsonArray results = root.has("results") ? root.getAsJsonArray("results") : new JsonArray();

            for (JsonElement el : results) {
                JsonObject r = el.getAsJsonObject();
                Place p = new Place();
                p.setPlaceId(getStr(r, "place_id"));
                p.setName(getStr(r, "name"));
                p.setAddress(getStr(r, "vicinity"));
                p.setType(feedType);
                p.setCategory(type != null ? type : keyword);
                p.setRating(r.has("rating") ? r.get("rating").getAsDouble() : 0.0);
                p.setUserRatingsTotal(r.has("user_ratings_total") ? r.get("user_ratings_total").getAsInt() : 0);

                if (r.has("geometry")) {
                    JsonObject loc = r.getAsJsonObject("geometry").getAsJsonObject("location");
                    p.setLat(loc.get("lat").getAsDouble());
                    p.setLng(loc.get("lng").getAsDouble());
                    p.setDistance(haversine(lat, lng, p.getLat(), p.getLng()));
                }

                if (r.has("opening_hours")) {
                    boolean open = r.getAsJsonObject("opening_hours").has("open_now")
                        && r.getAsJsonObject("opening_hours").get("open_now").getAsBoolean();
                    p.setOpenNow(open ? "Open" : "Closed");
                }

                if (r.has("photos")) {
                    String photoRef = r.getAsJsonArray("photos").get(0).getAsJsonObject()
                        .get("photo_reference").getAsString();
                    p.setPhotoUrl("https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photoreference="
                        + photoRef + "&key=" + API_KEY);
                }

                p.setMatchingPersonalities(List.of(personality));
                p.setPersonalityMatchScore(80 + (int)(p.getRating() * 4));
                places.add(p);
            }
        } catch (Exception e) {
            log.warn("Places API call failed for type={}, keyword={}: {}", type, keyword, e.getMessage());
            // Return mock data if API key not set
            if (API_KEY.equals("YOUR_PLACES_API_KEY")) {
                return getMockPlaces(feedType, personality, lat, lng);
            }
        }
        return places;
    }

    private static List<Place> getMockPlaces(String feedType, String personality, double lat, double lng) {
        List<Place> mocks = new ArrayList<>();
        String[][] data = feedType.equals("place") ? new String[][]{
            {"mock-1","Gathering Place","100 E Reconciliation Way","park","4.8"},
            {"mock-2","Blue Dome District","E 2nd St","bar","4.5"},
            {"mock-3","Philbrook Museum","2727 S Rockford Rd","museum","4.7"},
            {"mock-4","Woodward Park","2435 S Peoria Ave","park","4.6"},
            {"mock-5","Whole Foods Market","1401 E 41st St","grocery_or_supermarket","4.3"}
        } : new String[][]{
            {"mock-a1","Kayaking on the Arkansas River","River Parks","kayaking","4.9"},
            {"mock-a2","Gilcrease Museum Tour","1400 N Gilcrease Museum Rd","museum","4.7"},
            {"mock-a3","Urban Air Trampoline Park","8383 E 71st St","amusement_park","4.4"},
            {"mock-a4","Tulsa Art Classes","111 E 2nd St","art_gallery","4.6"},
            {"mock-a5","Trivia Night at McNellie's","409 E 1st St","bar","4.5"}
        };
        for (String[] d : data) {
            Place p = new Place();
            p.setPlaceId(d[0]); p.setName(d[1]); p.setAddress(d[2]);
            p.setType(feedType); p.setCategory(d[3]);
            p.setRating(Double.parseDouble(d[4]));
            p.setLat(lat + (Math.random() - 0.5) * 0.05);
            p.setLng(lng + (Math.random() - 0.5) * 0.05);
            p.setDistance(Math.random() * 5);
            p.setOpenNow("Open");
            p.setMatchingPersonalities(List.of(personality));
            p.setPersonalityMatchScore((int)(Double.parseDouble(d[4]) * 20));
            mocks.add(p);
        }
        return mocks;
    }

    private static double haversine(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) +
                   Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*
                   Math.sin(dLng/2)*Math.sin(dLng/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    private static String getStr(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsString() : "";
    }
}
