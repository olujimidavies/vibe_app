package com.vibe.util;

import java.util.*;

/**
 * Scores a quiz submission and returns a personality type.
 *
 * Questions map to 6 personality dimensions:
 *   E = Explorer, C = Creator, I = Introvert,
 *   S = Socialite, A = Adventurer, T = Thinker
 *
 * Each question answer is scored 1–5.
 * The dimension with the highest total wins.
 */
public class PersonalityEngine {

    public static final List<Map<String, Object>> QUESTIONS = new ArrayList<>();

    static {
        addQ(1,  "You arrive in a new city. What's the first thing you do?",
             "Book a famous restaurant", "Wander and see what you find", "Find a quiet café", "Call friends to meet up", "Look for hiking or outdoor spots", "Visit a museum or historical site",
             "S","E","I","S","A","T");
        addQ(2,  "Your ideal weekend involves:",
             "Discovering hidden gems in your city", "Creating something — art, music, writing", "A cozy day indoors with a book", "A big social gathering", "A physically challenging outdoor activity", "Attending a lecture or exhibition");
        addQ(3,  "Which environment energizes you most?",
             "Bustling streets, new sounds and smells", "A studio or creative workspace", "A library or bookshop", "A lively party or event", "Mountains, forests, or open water", "A debate or intellectual discussion");
        addQ(4,  "How do you prefer to make decisions?",
             "Follow your gut and explore", "Let your emotions and aesthetics guide you", "Think it through alone first", "Ask your social circle", "Just go for it — decide fast", "Research thoroughly before deciding");
        addQ(5,  "What do you value most in an experience?",
             "Novelty — something I've never seen", "Beauty and inspiration", "Depth and calm", "Connection with others", "Adrenaline and challenge", "Learning something new");
        addQ(6,  "After a long week, you recharge by:",
             "Exploring a new neighborhood", "Working on a personal project", "Having alone time", "Going out with friends", "Doing something physically demanding", "Diving deep into an interesting topic");
        addQ(7,  "Your dream travel destination:",
             "A remote, undiscovered place", "A city famous for art and culture", "A peaceful retreat in nature", "A vibrant, social city like Tokyo or NYC", "A trekking expedition or extreme destination", "A historically rich place like Athens or Cairo");
        addQ(8,  "People who know you would describe you as:",
             "Curious and restless", "Imaginative and sensitive", "Thoughtful and private", "Fun and outgoing", "Fearless and energetic", "Analytical and insightful");
        addQ(9,  "When you review a place, you focus on:",
             "How unique and different it was", "The aesthetic and atmosphere", "How peaceful and personal it felt", "The social vibe and how lively it was", "The physical experience or thrill", "The quality and depth of what you learned");
        addQ(10, "The activity that sounds most fun right now:",
             "Exploring a secret trail in the woods", "A pottery or painting class", "Reading at a tucked-away café", "A rooftop bar with your whole friend group", "Rock climbing or kayaking", "A chess tournament or trivia night");
    }

    private static final String[] DIM_KEYS = {"E","C","I","S","A","T"};
    private static final String[] DIM_NAMES = {
        "The Explorer","The Creator","The Introvert","The Socialite","The Adventurer","The Thinker"
    };

    private static void addQ(int id, String text,
                              String a, String b, String c, String d, String e, String f,
                              String... dims) {
        // dims not used in this simplified version — each option maps index to dimension
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("id", id);
        q.put("text", text);
        List<Map<String,String>> opts = new ArrayList<>();
        String[] labels = {a,b,c,d,e,f};
        for (int i = 0; i < 6; i++) {
            Map<String,String> opt = new LinkedHashMap<>();
            opt.put("value", String.valueOf(i));
            opt.put("label", labels[i]);
            opt.put("dim", DIM_KEYS[i]);
            opts.add(opt);
        }
        q.put("options", opts);
        QUESTIONS.add(q);
    }

    private static void addQ(int id, String text,
                              String a, String b, String c, String d, String e, String f) {
        addQ(id, text, a, b, c, d, e, f, new String[]{});
    }

    /**
     * @param answers Map of questionId -> optionValue (0-5, maps to E/C/I/S/A/T)
     * @return personality type name string
     */
    public static String score(Map<Integer, Integer> answers) {
        int[] scores = new int[6];
        for (Map.Entry<Integer, Integer> entry : answers.entrySet()) {
            int val = entry.getValue();
            if (val >= 0 && val < 6) scores[val]++;
        }
        int maxIdx = 0;
        for (int i = 1; i < 6; i++) {
            if (scores[i] > scores[maxIdx]) maxIdx = i;
        }
        return DIM_NAMES[maxIdx];
    }

    /**
     * Returns which Google Places types / keywords map to each personality.
     */
    public static List<String> getPlaceTypesForPersonality(String personality) {
        return switch (personality) {
            case "The Explorer"   -> Arrays.asList("tourist_attraction","point_of_interest","neighborhood","market","street_food");
            case "The Creator"    -> Arrays.asList("art_gallery","museum","book_store","craft_store","movie_theater");
            case "The Introvert"  -> Arrays.asList("cafe","library","book_store","park","spa","garden");
            case "The Socialite"  -> Arrays.asList("bar","night_club","restaurant","event_venue","stadium");
            case "The Adventurer" -> Arrays.asList("park","campground","gym","rock_climbing","sports_complex","natural_feature");
            case "The Thinker"    -> Arrays.asList("museum","library","university","aquarium","science_museum","planetarium");
            default               -> Arrays.asList("tourist_attraction","restaurant","park");
        };
    }

    public static List<String> getActivityKeywordsForPersonality(String personality) {
        return switch (personality) {
            case "The Explorer"   -> Arrays.asList("food tour","walking tour","urban exploration","pop-up event","hidden gems");
            case "The Creator"    -> Arrays.asList("art class","pottery workshop","photography walk","open mic","craft fair");
            case "The Introvert"  -> Arrays.asList("yoga","meditation","film screening","reading club","silent disco");
            case "The Socialite"  -> Arrays.asList("trivia night","dance class","comedy show","social mixer","rooftop party");
            case "The Adventurer" -> Arrays.asList("hiking","kayaking","rock climbing","zip line","obstacle course");
            case "The Thinker"    -> Arrays.asList("lecture","chess club","escape room","debate","science fair","trivia");
            default               -> Arrays.asList("local event","outdoor activity","workshop");
        };
    }
}
