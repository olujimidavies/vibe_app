-- ============================================================
-- VIBE DATABASE SCHEMA
-- Run this once to set up your MySQL database
-- Usage: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS vibe_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe_db;

-- ── USERS ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    google_id       VARCHAR(100) NOT NULL UNIQUE,
    email           VARCHAR(255) NOT NULL UNIQUE,
    name            VARCHAR(255) NOT NULL,
    picture_url     VARCHAR(500),
    personality_type ENUM('EXPLORER','CREATOR','INTROVERT','SOCIALITE','ADVENTURER','THINKER') NULL,
    quiz_completed  BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_google_id (google_id),
    INDEX idx_email (email)
);

-- ── QUIZ QUESTIONS ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_questions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    question    TEXT NOT NULL,
    category    VARCHAR(50) NOT NULL,
    sort_order  INT NOT NULL DEFAULT 0
);

-- ── QUIZ OPTIONS ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_options (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    question_id     INT NOT NULL,
    option_text     TEXT NOT NULL,
    explorer_score  INT DEFAULT 0,
    creator_score   INT DEFAULT 0,
    introvert_score INT DEFAULT 0,
    socialite_score INT DEFAULT 0,
    adventurer_score INT DEFAULT 0,
    thinker_score   INT DEFAULT 0,
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id) ON DELETE CASCADE
);

-- ── USER QUIZ ANSWERS ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS user_quiz_answers (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    question_id INT NOT NULL,
    option_id   INT NOT NULL,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES quiz_questions(id),
    FOREIGN KEY (option_id) REFERENCES quiz_options(id),
    UNIQUE KEY uq_user_question (user_id, question_id)
);

-- ── PLACES (cached from API) ───────────────────────────────
CREATE TABLE IF NOT EXISTS places (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    external_id     VARCHAR(255) NOT NULL UNIQUE,  -- Google Places ID
    name            VARCHAR(255) NOT NULL,
    address         VARCHAR(500),
    latitude        DECIMAL(10, 8) NOT NULL,
    longitude       DECIMAL(11, 8) NOT NULL,
    place_type      VARCHAR(100),
    photo_url       VARCHAR(500),
    google_rating   DECIMAL(2,1),
    price_level     INT,
    website         VARCHAR(500),
    phone           VARCHAR(50),
    cached_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_external_id (external_id),
    INDEX idx_location (latitude, longitude)
);

-- ── ACTIVITIES ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS activities (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    external_id     VARCHAR(255) UNIQUE,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    address         VARCHAR(500),
    latitude        DECIMAL(10, 8),
    longitude       DECIMAL(11, 8),
    activity_type   VARCHAR(100),
    photo_url       VARCHAR(500),
    event_date      DATETIME,
    price           DECIMAL(8,2),
    url             VARCHAR(500),
    cached_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_location (latitude, longitude)
);

-- ── PERSONALITY ↔ PLACE TYPE MAPPING ──────────────────────
CREATE TABLE IF NOT EXISTS personality_place_types (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    personality_type ENUM('EXPLORER','CREATOR','INTROVERT','SOCIALITE','ADVENTURER','THINKER') NOT NULL,
    google_place_type VARCHAR(100) NOT NULL,
    weight           INT DEFAULT 1,
    INDEX idx_personality (personality_type)
);

-- ── PLACE REVIEWS ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS place_reviews (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT NOT NULL,
    place_id         BIGINT NOT NULL,
    rating           TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review_text      TEXT,
    personality_type ENUM('EXPLORER','CREATOR','INTROVERT','SOCIALITE','ADVENTURER','THINKER'),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (place_id) REFERENCES places(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_place (user_id, place_id),
    INDEX idx_place_id (place_id),
    INDEX idx_personality (personality_type)
);

-- ── ACTIVITY REVIEWS ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS activity_reviews (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT NOT NULL,
    activity_id      BIGINT NOT NULL,
    rating           TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    review_text      TEXT,
    personality_type ENUM('EXPLORER','CREATOR','INTROVERT','SOCIALITE','ADVENTURER','THINKER'),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (activity_id) REFERENCES activities(id) ON DELETE CASCADE,
    UNIQUE KEY uq_user_activity (user_id, activity_id),
    INDEX idx_activity_id (activity_id)
);

-- ── APP FEEDBACK ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS app_feedback (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT,
    rating       TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    category     ENUM('GENERAL','UI','RECOMMENDATIONS','QUIZ','BUG','FEATURE') DEFAULT 'GENERAL',
    comment      TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- ── SEED: QUIZ QUESTIONS ───────────────────────────────────
INSERT INTO quiz_questions (question, category, sort_order) VALUES
('On a free Saturday afternoon, what sounds most appealing?', 'lifestyle', 1),
('Your ideal vacation is...', 'travel', 2),
('At a party, you tend to...', 'social', 3),
('Which environment makes you most productive?', 'environment', 4),
('When trying something new, you feel...', 'attitude', 5),
('Your idea of a perfect evening is...', 'lifestyle', 6),
('You prefer making decisions by...', 'thinking', 7),
('When you travel to a new city, you first look for...', 'travel', 8),
('Your friends would describe you as...', 'social', 9),
('Which of these activities excites you most?', 'activity', 10),
('After a long week, you recharge by...', 'recharge', 11),
('You tend to enjoy places that are...', 'environment', 12);

-- ── SEED: QUIZ OPTIONS ─────────────────────────────────────
-- Q1: Free Saturday
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(1, 'Exploring a neighbourhood I''ve never visited', 5, 1, 1, 1, 2, 1),
(1, 'Working on a creative project at home', 1, 5, 3, 0, 0, 2),
(1, 'Reading or learning something new', 0, 1, 4, 0, 0, 5),
(1, 'Meeting friends for food and drinks', 0, 0, 0, 5, 1, 0),
(1, 'Doing something outdoors and physical', 1, 0, 0, 1, 5, 0);

-- Q2: Ideal vacation
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(2, 'Backpacking through multiple countries', 5, 0, 0, 2, 3, 1),
(2, 'A quiet retreat in nature or a small town', 1, 2, 5, 0, 2, 1),
(2, 'A vibrant city with nightlife and culture', 2, 2, 0, 5, 0, 1),
(2, 'An adventure trip — climbing, diving, trekking', 1, 0, 0, 1, 5, 0),
(2, 'A curated trip to museums, history, food scenes', 2, 3, 1, 1, 0, 5);

-- Q3: At a party
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(3, 'Work the room and meet everyone', 1, 0, 0, 5, 1, 0),
(3, 'Find one or two people for a deep conversation', 1, 1, 3, 0, 0, 5),
(3, 'Look for the most interesting story in the room', 5, 1, 0, 1, 1, 1),
(3, 'Stick with friends you already know', 0, 0, 5, 1, 0, 0),
(3, 'Be the one suggesting the next activity or move', 2, 1, 0, 2, 5, 0);

-- Q4: Productive environment
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(4, 'A busy café with ambient noise', 2, 3, 0, 2, 0, 1),
(4, 'A silent library or home office', 0, 2, 5, 0, 0, 4),
(4, 'Outdoors — a park bench or terrace', 3, 2, 2, 0, 3, 1),
(4, 'A co-working space with other people around', 1, 1, 0, 4, 0, 1),
(4, 'Anywhere new — I like changing it up', 5, 1, 0, 1, 3, 0);

-- Q5: Trying something new
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(5, 'Excited — I love novelty', 5, 1, 0, 2, 3, 0),
(5, 'Curious but want to research it first', 1, 2, 1, 0, 0, 5),
(5, 'Happy to try if a friend recommends it', 1, 0, 1, 4, 1, 0),
(5, 'Nervous but I push through anyway', 2, 1, 2, 0, 4, 1),
(5, 'Inspired — new things fuel my creativity', 2, 5, 1, 0, 1, 1);

-- Q6: Perfect evening
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(6, 'Dinner at a new restaurant I''ve been curious about', 4, 1, 1, 2, 0, 1),
(6, 'A quiet night in with a book, film, or project', 0, 3, 5, 0, 0, 2),
(6, 'Live music, a show, or an event with friends', 1, 2, 0, 5, 1, 0),
(6, 'An outdoor adventure — bonfire, hike at dusk, stargazing', 2, 1, 1, 0, 5, 2),
(6, 'A documentary, lecture, or interesting conversation', 1, 2, 2, 0, 0, 5);

-- Q7: Decision making
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(7, 'My gut instinct', 3, 2, 1, 2, 4, 0),
(7, 'Research and data', 1, 1, 2, 0, 0, 5),
(7, 'What feels most exciting in the moment', 5, 1, 0, 2, 3, 0),
(7, 'What other people I trust suggest', 0, 0, 2, 5, 0, 0),
(7, 'My creative or aesthetic sense', 1, 5, 2, 0, 0, 1);

-- Q8: New city — first look for
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(8, 'Hidden gems and off-the-beaten-path spots', 5, 1, 1, 0, 2, 1),
(8, 'Galleries, architecture, and creative spaces', 1, 5, 1, 1, 0, 2),
(8, 'Bars, nightlife, and social scenes', 0, 0, 0, 5, 1, 0),
(8, 'Hiking, parks, and outdoor escapes', 1, 0, 2, 0, 5, 1),
(8, 'Museums, history, and local knowledge', 2, 2, 2, 0, 0, 5);

-- Q9: Friends describe you as
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(9, 'The one who always finds cool new spots', 5, 1, 0, 2, 1, 0),
(9, 'The creative, artsy one', 0, 5, 2, 1, 0, 1),
(9, 'The quiet, thoughtful one', 0, 1, 4, 0, 0, 4),
(9, 'The life of the party', 0, 0, 0, 5, 2, 0),
(9, 'The one who''s always up for an adventure', 2, 0, 0, 1, 5, 0);

-- Q10: Most exciting activity
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(10, 'A surprise road trip to somewhere unknown', 5, 0, 0, 1, 3, 0),
(10, 'An art workshop or creative class', 1, 5, 2, 1, 0, 1),
(10, 'A trivia night or escape room', 1, 1, 1, 2, 1, 5),
(10, 'A rooftop gathering with great people', 0, 0, 0, 5, 1, 0),
(10, 'White-water rafting or rock climbing', 0, 0, 0, 0, 5, 0);

-- Q11: Recharge after long week
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(11, 'Going somewhere I''ve never been', 5, 0, 0, 1, 2, 0),
(11, 'Alone time — no plans, no people', 0, 2, 5, 0, 0, 2),
(11, 'A big social outing with friends', 0, 0, 0, 5, 1, 0),
(11, 'Getting outside and moving', 1, 0, 1, 0, 5, 0),
(11, 'A creative project or deep reading session', 0, 4, 2, 0, 0, 4);

-- Q12: Enjoy places that are
INSERT INTO quiz_options (question_id, option_text, explorer_score, creator_score, introvert_score, socialite_score, adventurer_score, thinker_score) VALUES
(12, 'Unique and hard to find', 5, 2, 1, 0, 1, 1),
(12, 'Visually beautiful or architecturally interesting', 2, 5, 1, 1, 0, 1),
(12, 'Quiet and unhurried', 0, 1, 5, 0, 0, 3),
(12, 'Buzzing with energy and people', 0, 0, 0, 5, 2, 0),
(12, 'Wild, natural, or physically challenging', 1, 0, 1, 0, 5, 0);

-- ── SEED: PERSONALITY → PLACE TYPE MAPPINGS ───────────────
INSERT INTO personality_place_types (personality_type, google_place_type, weight) VALUES
-- EXPLORER
('EXPLORER', 'tourist_attraction', 3),
('EXPLORER', 'museum', 2),
('EXPLORER', 'art_gallery', 2),
('EXPLORER', 'market', 3),
('EXPLORER', 'neighborhood', 3),
('EXPLORER', 'food', 2),
-- CREATOR
('CREATOR', 'art_gallery', 3),
('CREATOR', 'museum', 2),
('CREATOR', 'book_store', 3),
('CREATOR', 'cafe', 2),
('CREATOR', 'library', 2),
('CREATOR', 'movie_theater', 1),
-- INTROVERT
('INTROVERT', 'book_store', 3),
('INTROVERT', 'library', 3),
('INTROVERT', 'cafe', 3),
('INTROVERT', 'park', 2),
('INTROVERT', 'museum', 2),
('INTROVERT', 'spa', 2),
-- SOCIALITE
('SOCIALITE', 'bar', 3),
('SOCIALITE', 'restaurant', 2),
('SOCIALITE', 'night_club', 3),
('SOCIALITE', 'shopping_mall', 2),
('SOCIALITE', 'amusement_park', 2),
('SOCIALITE', 'stadium', 1),
-- ADVENTURER
('ADVENTURER', 'park', 3),
('ADVENTURER', 'campground', 3),
('ADVENTURER', 'gym', 2),
('ADVENTURER', 'stadium', 2),
('ADVENTURER', 'natural_feature', 3),
('ADVENTURER', 'hiking_area', 3),
-- THINKER
('THINKER', 'library', 3),
('THINKER', 'museum', 3),
('THINKER', 'university', 2),
('THINKER', 'book_store', 2),
('THINKER', 'art_gallery', 1),
('THINKER', 'cafe', 2);
