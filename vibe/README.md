# Vibe 🌊 — Personality-Based Place & Activity Finder

A full-stack Java web application that matches users to nearby places and activities based on their personality type.

## ✨ Features

- **Google OAuth 2.0** login — no passwords
- **Personality Quiz** — 12 questions → 6 archetypes
- **Real-time location** → nearby places & activities via Google Places API
- **Separate Places and Activities** tabs (not mixed)
- **Personality-tagged reviews** for places and activities
- **App feedback** system
- Deployable as a WAR on **Apache Tomcat 10**

---

## 🚀 Quick Start

### 1. Prerequisites
- Java 11+
- Maven 3.8+
- MySQL 8+ (or use H2 for dev)
- Apache Tomcat 10
- Google Cloud account (for OAuth + Places API)

### 2. Google Cloud Setup

#### OAuth 2.0
1. Go to https://console.cloud.google.com/apis/credentials
2. Create OAuth 2.0 Client ID → Web Application
3. Authorized redirect URI: `http://localhost:8080/vibe/auth/callback`
4. Copy Client ID and Client Secret

#### Places API
1. Go to https://console.cloud.google.com/apis/library/places-backend.googleapis.com
2. Enable the API
3. Create an API Key under Credentials
4. Restrict the key to Places API only

### 3. Database Setup

```bash
mysql -u root -p < sql/schema.sql
```

This creates the `vibe_db` database, all tables, and seeds the quiz questions.

Create a dedicated DB user:
```sql
CREATE USER 'vibe_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON vibe_db.* TO 'vibe_user'@'localhost';
FLUSH PRIVILEGES;
```

### 4. Configuration

```bash
cp src/main/resources/config.properties.template src/main/resources/config.properties
```

Edit `config.properties` and fill in:
- `google.client.id` and `google.client.secret`
- `google.places.api.key`
- `db.username` and `db.password`

**⚠️ config.properties is in .gitignore — never commit it.**

### 5. Build

```bash
mvn clean package
```

This generates `target/vibe.war`.

### 6. Deploy to Tomcat

```bash
cp target/vibe.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

Open: http://localhost:8080/vibe/

---

## 📁 Project Structure

```
vibe/
├── pom.xml                          # Maven config
├── sql/
│   └── schema.sql                   # DB schema + seed data
├── src/main/
│   ├── java/com/vibe/
│   │   ├── servlet/                 # All servlets (controllers)
│   │   │   ├── LoginServlet.java       → /auth/login
│   │   │   ├── OAuthCallbackServlet    → /auth/callback
│   │   │   ├── LogoutServlet           → /auth/logout
│   │   │   ├── QuizServlet             → /quiz
│   │   │   ├── DashboardServlet        → /dashboard
│   │   │   ├── PlacesApiServlet        → /api/places
│   │   │   ├── ReviewsApiServlet       → /api/reviews
│   │   │   └── FeedbackApiServlet      → /api/feedback
│   │   ├── dao/                     # Database access layer
│   │   │   ├── UserDAO.java
│   │   │   ├── QuizDAO.java
│   │   │   └── ReviewDAO.java
│   │   ├── model/                   # Data models
│   │   │   ├── User.java (+ PersonalityType enum)
│   │   │   ├── Place.java
│   │   │   ├── Activity.java
│   │   │   └── Review.java
│   │   └── util/
│   │       ├── AppConfig.java       # Loads config.properties
│   │       ├── DBPool.java          # HikariCP connection pool
│   │       └── PlacesService.java   # Google Places API client
│   ├── resources/
│   │   └── config.properties.template
│   └── webapp/
│       ├── index.jsp                # Landing page
│       ├── css/
│       │   ├── main.css
│       │   └── dashboard.css
│       └── WEB-INF/
│           ├── web.xml
│           └── views/
│               ├── quiz.jsp
│               ├── dashboard.jsp
│               └── error.jsp
└── .gitignore
```

---

## 🗄️ Database Schema

| Table | Purpose |
|---|---|
| `users` | Google ID, email, name, personality type |
| `quiz_questions` | The 12 quiz questions |
| `quiz_options` | Answer options with personality score weights |
| `user_quiz_answers` | User's individual quiz answers |
| `places` | Cached Google Places API results |
| `activities` | Activity/event listings |
| `personality_place_types` | Personality → place type mapping |
| `place_reviews` | User reviews for places (tagged by personality) |
| `activity_reviews` | User reviews for activities |
| `app_feedback` | In-app ratings and feedback |

---

## 🌐 API Endpoints

| Method | URL | Description |
|---|---|---|
| GET | `/auth/login` | Redirect to Google OAuth |
| GET | `/auth/callback` | OAuth callback, creates session |
| GET | `/auth/logout` | Invalidate session |
| GET | `/quiz` | Show quiz page |
| POST | `/quiz` | Submit quiz answers |
| GET | `/dashboard` | Main dashboard |
| GET | `/api/places?lat=X&lng=Y` | Nearby places (JSON) |
| GET | `/api/reviews?type=place&id=X` | Reviews for a place |
| POST | `/api/reviews` | Submit a review |
| POST | `/api/feedback` | Submit app feedback |

---

## 🔒 Security Notes

- OAuth state token prevents CSRF on login
- `config.properties` is gitignored
- `WEB-INF/` is not directly accessible
- All SQL uses `PreparedStatement` (no injection)
- Passwords are never handled — Google OAuth only
- Enable HTTPS + `<secure>true</secure>` in `web.xml` for production

---

## 🛠️ GitHub Actions (Optional CI)

Create `.github/workflows/build.yml`:

```yaml
name: Build
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with: { java-version: '11', distribution: 'temurin' }
      - run: mvn clean package -DskipTests
```

---

## 📬 Personality Types

| Type | Emoji | Description |
|---|---|---|
| Explorer | 🌊 | Loves novelty and undiscovered places |
| Creator | 🎨 | Seeks beauty, art, and expression |
| Introvert | 🍃 | Prefers quiet, recharging spaces |
| Socialite | 🎉 | Thrives on energy and people |
| Adventurer | ⚡ | Outdoors and adrenaline |
| Thinker | 🔭 | Museums, books, intellectual depth |
