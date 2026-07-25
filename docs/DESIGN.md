# System Design — StandupSync

## Architecture

```
┌─────────────────┐         ┌──────────────────────┐        ┌──────────────┐
│   Static JS App   │  REST   │   Spring Boot API     │  JDBC  │   MySQL DB    │
│  (Frontend)       │◄──────►│   (Backend, JWT auth) │◄──────►│               │
└─────────────────┘  HTTPS  └──────────────────────┘        └──────────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │  Spring Scheduler │
                              │  (daily digest,   │
                              │   reminders)       │
                              └──────────────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │  Email Service     │
                              │ (JavaMailSender)   │
                              └──────────────────┘
```

**Style:** Monolith backend, decoupled static frontend (two separately
deployed apps, CORS-enabled). Appropriate for MVP scale (NFR2: 50 teams /
500 users) — no need for microservices at this stage.

## Database Schema (MySQL)

```sql
users
------
id (PK)
name
email (unique)
password_hash
created_at

teams
------
id (PK)
name
admin_id (FK -> users.id)
standup_cutoff_time
timezone
standup_days (e.g. "MON,TUE,WED,THU,FRI")
created_at

team_members
------------
id (PK)
team_id (FK -> teams.id)
user_id (FK -> users.id)
role (ENUM: 'ADMIN', 'MEMBER')
joined_at

invites
--------
id (PK)
team_id (FK -> teams.id)
email (the specific person being invited)
token (unique, single-use)
invited_by (FK -> users.id)
status (ENUM: 'PENDING', 'ACCEPTED', 'REVOKED', 'EXPIRED')
expires_at (TIMESTAMP)
created_at (TIMESTAMP)

standup_updates
----------------
id (PK)
team_id (FK -> teams.id)
user_id (FK -> users.id)
update_date (DATE)
yesterday_text (TEXT)
today_text (TEXT)
blockers_text (TEXT)
is_blocked (BOOLEAN, derived)
submitted_at (TIMESTAMP)
edited_at (TIMESTAMP)

blocker_status
---------------
id (PK)
standup_update_id (FK -> standup_updates.id)
status (ENUM: 'OPEN', 'RESOLVED')
resolved_by (FK -> users.id, nullable)
resolved_at (TIMESTAMP, nullable)

digests
--------
id (PK)
team_id (FK -> teams.id)
digest_date (DATE)
summary_text (TEXT)
generated_at (TIMESTAMP)
```

**Relationships:**
- `users` 1—N `team_members` N—1 `teams` (many-to-many via join table)
- `teams` 1—N `standup_updates`
- `standup_updates` 1—1 `blocker_status` (only if blocked)
- `teams` 1—N `digests`

## API Design (REST)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login, returns JWT |
| POST | `/api/teams` | Create team |
| POST | `/api/teams/{teamId}/invites` | **[ADMIN only]** Invite a specific person by email — creates a single-use token tied to that email, expires in 7 days |
| GET | `/api/teams/{teamId}/invites` | **[ADMIN only]** List pending/expired invites for the team |
| DELETE | `/api/teams/{teamId}/invites/{inviteId}` | **[ADMIN only]** Revoke a pending invite |
| POST | `/api/teams/join/{inviteToken}` | Accept an invite — only succeeds if the registering/logged-in email matches the invite's email and it hasn't expired |
| GET | `/api/teams/{teamId}/members` | List team members |
| PUT | `/api/teams/{teamId}/config` | **[ADMIN only]** Update cutoff/timezone/days |
| POST | `/api/standups` | Submit today's update |
| PUT | `/api/standups/{id}` | Edit update (before cutoff) |
| GET | `/api/standups/team/{teamId}/date/{date}` | Get all updates for a team on a date |
| GET | `/api/standups/user/{userId}/history` | Get a user's update history |
| GET | `/api/digests/team/{teamId}/date/{date}` | Get digest for a date |
| PUT | `/api/blockers/{id}/resolve` | Mark blocker resolved |

Response envelope:
```json
{
  "success": true,
  "data": { },
  "error": null
}
```

## Tech Stack

- **Frontend:** HTML + CSS + vanilla JavaScript (static, framework-free)
- **Backend:** Spring Boot (Web, Security, Data JPA, Validation, Scheduler)
- **Database:** MySQL
- **Auth:** JWT (Spring Security)
- **Email:** JavaMailSender (SMTP)
- **Build tools:** Maven (backend)
- **Deployment:** Docker + docker-compose locally; cloud host for MVP

## Design System (Frontend)

- **Palette:** slate background `#EEF1F5`, ink `#12151C`, sidebar indigo
  `#1B2440`, accent coral-orange `#FF6B35`, success `#1F9D55`, danger `#E5484D`
- **Type:** Space Grotesk (headings), Inter (body), IBM Plex Mono (timestamps/data)
- **Signature element:** "Daylight Rail" — a horizontal timezone strip on the
  dashboard placing each teammate by their local time of day
