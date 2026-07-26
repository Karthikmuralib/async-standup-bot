# StandupSync Backend

Spring Boot REST API for the StandupSync async standup bot. See
`../docs/DESIGN.md` for the architecture, DB schema, and full API reference.

## Prerequisites

- Java 17+
- Maven 3.9+
- MySQL 8+ running locally (or via Docker — see below)

## 1. Set up MySQL

Easiest local option — create the database (Spring will auto-create tables
via `spring.jpa.hibernate.ddl-auto=update`, you just need the schema to exist):

```sql
CREATE DATABASE standupsync;
```

Or with Docker instead of installing MySQL locally:

```bash
docker run --name standupsync-mysql -e MYSQL_ROOT_PASSWORD=yourpassword \
  -e MYSQL_DATABASE=standupsync -p 3306:3306 -d mysql:8
```

## 2. Configure `application.properties`

Open `src/main/resources/application.properties` and replace every
`CHANGE_ME` placeholder:

| Property | What to put |
|---|---|
| `spring.datasource.password` | Your MySQL root (or app user) password |
| `app.jwt.secret` | A long random string (32+ chars) — used to sign JWTs |
| `spring.mail.username` / `spring.mail.password` | An email account for sending invite/digest emails (for Gmail, use an **App Password**, not your normal password) |

For local dev without email set up yet, you can leave the mail settings as
placeholders — `EmailService` logs a warning and skips sending rather than
crashing the request.

## 3. Run it

```bash
cd backend
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

## 4. Point the frontend at it

Make sure `app.cors.allowed-origin` in `application.properties` matches
wherever you're serving `frontend/` from (e.g. `http://localhost:5500` for
VS Code Live Server's default port).

The frontend's dummy-data calls (`js/dummy-data.js`) will need to be replaced
with real `fetch()` calls to these endpoints — that's the next phase
(Frontend ↔ Backend integration).

## API quick reference

See `../docs/DESIGN.md` for the full list. A few to try first with curl or
Postman:

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ravi Kumar","email":"ravi@company.com","password":"password123"}'

# Login (returns a JWT — use it as a Bearer token for everything else)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ravi@company.com","password":"password123"}'

# Create a team (replace TOKEN with the JWT from login/register)
curl -X POST http://localhost:8080/api/teams \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN" \
  -d '{"name":"Team Alpha","timezone":"IST"}'
```

## Notes / known MVP simplifications

- The digest scheduler compares server-local time against each team's stored
  cutoff time — it doesn't yet convert using the team's stored timezone
  string. Fine for a single-region MVP; flagged for a future pass.
- Overlap detection is simple shared-keyword matching on the "today" field,
  matching the MVP scope in `docs/SRS.md` (no semantic/LLM matching).
- `spring.jpa.hibernate.ddl-auto=update` is convenient for development but
  should be replaced with a proper migration tool (e.g. Flyway) before
  production use.
