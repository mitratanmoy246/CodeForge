# CodeForge

A lightweight Java 21 desktop application for competitive programming teams to manage rosters, track live Codeforces statistics, and collaborate via a Messenger-style in-app team chat.

Built as an Object-Oriented Programming (CSE 202) project using pure Java Swing, JDBC, Gson, and `HttpClient`—without heavy frameworks.

---

## Features

- **Authentication & Profiles:** Register, log in, update email/Codeforces handle/password, and view live KPI cards on the dashboard.
- **Team Management:** Create teams, search/discover existing teams, send join requests, accept/reject requests, invite members by username, remove members, leave teams, and transfer leadership.
- **Codeforces Integration:** Sync live rating, max rating, rank, contribution, and unique solved problem count via the official Codeforces REST API (`user.info` & `user.status`) and cache them in PostgreSQL.
- **Leaderboards:** Compare teammates or all registered users sorted by Codeforces rating.
- **Messenger-Style Team Chat:**
  - Private group chat per team with persistent history in PostgreSQL.
  - Incremental ID-based polling (`WHERE team_id = ? AND id > ?`) with `SwingWorker` and `Timer` so the UI never freezes.
  - Multi-line input (`Enter` to send, `Shift+Enter` for a new line).
  - `\cq 2295A` command to share clickable Codeforces problem links.
  - `\code` command to send formatted monospace code blocks with a one-click **Copy** button.

---

## Tech Stack

- **Language & Build:** Java 21, Maven
- **GUI:** Java Swing (`CardLayout`, custom `Graphics2D` rounded chat bubbles)
- **Database:** Supabase PostgreSQL (Session Pooler + JDBC)
- **API & JSON:** `java.net.http.HttpClient`, Google Gson

---

## Project Structure

```text
CodeForge/
├── pom.xml
├── sql/
│   └── schema.sql
└── src/main/
    ├── java/com/codeforge/
    │   ├── Main.java          # Entry point & Swing EDT startup
    │   ├── DB.java            # Shared PostgreSQL JDBC connection
    │   ├── User.java          # User data model
    │   ├── Team.java          # Team data model
    │   ├── Message.java       # Chat message model
    │   ├── Auth.java          # Registration, login & profile updates
    │   ├── CF.java            # Codeforces API sync & leaderboards
    │   ├── Teams.java         # Team CRUD, invites, requests & roles
    │   ├── Chat.java          # Message persistence & incremental fetch
    │   ├── UI.java            # Dark theme styling & rounded bubble helper
    │   ├── LoginWindow.java   # Login & registration window
    │   ├── AppWindow.java     # Main shell, sidebar & dashboard
    │   ├── TeamView.java      # Team management interface
    │   ├── ChatView.java      # Real-time team messenger interface
    │   └── BoardView.java     # Global & team leaderboard view
    └── resources/
        └── db.properties      # Database credentials (ignored by Git)