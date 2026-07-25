# StandupSync — Async Standup Bot for Remote Teams

Replaces live daily standup meetings with async check-ins. Teammates submit
"Yesterday / Today / Blockers" updates on their own time; the system
aggregates updates, flags blockers, detects overlapping work, and generates
a daily digest for the team.

**Why this project:** most standup tools just digitize the same live-meeting
format. StandupSync is async-first from the ground up — no one has to be
online at the same time, and the "Daylight Rail" view shows at a glance who's
starting their day vs. wrapping up, across time zones.

## Features
- 🔐 Team-based accounts with Admin/Member roles
- ✏️ Daily async standup submission (Yesterday / Today / Blockers), editable until a team-configured cutoff
- 🚫 Automatic blocker flagging in the team feed
- ⚡ Overlap detection — flags teammates who may be working on the same thing
- 🕐 "Daylight Rail" — a visual timezone strip showing each teammate's local time of day
- ✉️ Admin-only, single-use, expiring email invites (no open shareable links)
- 📩 Daily digest generation for managers

## Screenshots

> <img width="714" height="778" alt="Async1" src="https://github.com/user-attachments/assets/29a774bc-e300-4e90-b20e-24c30b552283" />
<img width="1600" height="738" alt="Async2" src="https://github.com/user-attachments/assets/2a6180d1-c884-4dd2-af8f-92acc4350cfc" />

<img width="1600" height="746" alt="Async3" src="https://github.com/user-attachments/assets/3fe0defd-80a7-487f-ba4a-154636eaf789" />

<img width="1600" height="754" alt="Async5" src="https://github.com/user-attachments/assets/75227826-f69d-4ab0-837c-66a0cc4cf73e" />

## Project structure

```
async-standup-bot/
├── frontend/     Plain HTML/CSS/JS client (static, framework-free)
├── backend/      Spring Boot REST API (Java + MySQL)
└── docs/         SRS, architecture, API design, and other project docs
```

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | HTML, CSS, vanilla JavaScript |
| Backend | Java, Spring Boot (Web, Security, Data JPA, Scheduler) |
| Database | MySQL |
| Auth | JWT |
| Build tool | Maven (backend) |

## Status

- [x] Requirements (SRS/BRD) — see `docs/`
- [x] System design (ER diagram, API contracts) — see `docs/`
- [x] Frontend UI (static, dummy data)
- [ ] Backend REST API
- [ ] Frontend ↔ backend integration
- [ ] Testing
- [ ] Deployment (Docker)

## Prerequisites

- **Frontend only (current state):** any modern browser, plus optionally Python 3 or Node.js to serve it locally
- **Once the backend is added, you'll also need:**
  - Java 17+
  - Maven 3.9+
  - MySQL 8+

## Running the frontend

```bash
cd frontend
# any static server works, e.g.:
python3 -m http.server 8000
# then open http://localhost:8000
```

## Running the backend

See `backend/README.md` (added once the backend is scaffolded).

## Documentation

- [`docs/SRS.md`](docs/SRS.md) — requirements, user stories
- [`docs/DESIGN.md`](docs/DESIGN.md) — architecture, ER diagram, API design


## Author

Built by Murali Karthik as a full end-to-end SDLC practice project — from
requirements through design, frontend, backend, and deployment.
