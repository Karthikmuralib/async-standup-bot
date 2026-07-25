# StandupSync — Async Standup Bot for Remote Teams

Replaces live daily standup meetings with async check-ins. Teammates submit
"Yesterday / Today / Blockers" updates on their own time; the system
aggregates updates, flags blockers, detects overlapping work, and generates
a daily digest for the team.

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
