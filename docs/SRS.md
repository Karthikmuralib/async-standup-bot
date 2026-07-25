# SRS — StandupSync (Async Standup Bot for Remote Teams)

## Business Problem
Remote/distributed teams struggle to hold live daily standups across time
zones. Live meetings interrupt deep work, exclude async workers, and updates
get lost in chat. Teams need a lightweight system to capture daily updates
asynchronously, surface blockers automatically, and give managers a quick
digest — without a live call.

## Business Objectives
- Reduce time spent in live standup meetings
- Ensure every team member's update is captured daily, regardless of time zone
- Automatically surface blockers and overlapping work to save manager review time
- Provide a historical record of team progress for retrospectives/reporting

## Target Users
- Remote/hybrid software teams (5–15 members per team)
- Team leads / Engineering managers
- Individual contributors (developers, designers, QA)

## Functional Requirements

| ID | Requirement |
|----|-------------|
| FR1 | Users can register/login and belong to one or more Teams |
| FR2 | Team admin can invite specific members by company email (single-use, expiring invite tied to that email); only the admin role can send/revoke invites |
| FR3 | Each user can submit a daily update: "Yesterday", "Today", "Blockers" |
| FR4 | Users can edit their update until a configurable daily cutoff time |
| FR5 | System aggregates all team updates into a single daily view |
| FR6 | System auto-flags updates containing blockers (keyword/tag-based) |
| FR7 | System detects overlapping work by comparing "Today" text across members (basic keyword/tag similarity) |
| FR8 | System generates a daily digest (summary) visible to the team and emailed to the manager |
| FR9 | Users get a reminder notification if they haven't submitted by a set time |
| FR10 | Historical view: browse past standups by date/team member |
| FR11 | Admin can configure team standup schedule (which days, cutoff time, timezone) |
| FR12 | Manager can mark a blocker as "resolved" |

## Non-Functional Requirements

| ID | Requirement |
|----|-------------|
| NFR1 | Response time < 500ms for standard API calls |
| NFR2 | System supports at least 50 teams / 500 users for MVP |
| NFR3 | All passwords stored hashed (bcrypt); JWT-based auth |
| NFR4 | Mobile-responsive UI |
| NFR5 | 99% uptime target (self-hosted MVP, single region) |
| NFR6 | Data isolated per team (no cross-team data leakage) |
| NFR7 | Invite links are single-use, tied to a specific email, and expire after 7 days; only users with role ADMIN can create, view, or revoke invites for a team |

## Out of Scope (MVP)
- Video/voice standups
- Slack/Teams integration (future phase)
- AI-based (LLM) summarization — MVP uses rule-based keyword flagging instead

## User Personas
- **Ravi — Engineering Manager**: leads a 10-person distributed team across 3
  time zones, wants a 2-minute morning read of what's blocked.
- **Sneha — Backend Developer**: works async hours, wants to log her update
  in under a minute from her phone.
- **Team Admin**: sets up the team, configures standup timing, manages members.

## User Stories

**Epic: Team & User Management**
- *As a user, I want to sign up and create/join a team, so that my updates are grouped with my teammates.*
  AC: User can register with email/password; can create a team or join via invite link; team has a unique ID.

**Epic: Daily Updates**
- *As a team member, I want to submit my daily update (Yesterday/Today/Blockers), so my progress is tracked without a live meeting.*
  AC: Form has 3 fields; submission timestamped; editable until cutoff time; one submission per user per day.

**Epic: Blocker Detection**
- *As a manager, I want blockers to be automatically highlighted, so I don't have to read every update line by line.*
  AC: Any update where "Blockers" field is non-empty (or contains keywords like "stuck", "blocked", "waiting on") is flagged in the digest with a red indicator.

**Epic: Digest Generation**
- *As a manager, I want a daily digest of all updates, so I get a quick team overview.*
  AC: Digest auto-generated after cutoff time; shows all members' updates, flagged blockers, and non-submitters; emailed + viewable in-app.

**Epic: Overlap Detection**
- *As a manager, I want to see if two people are working on similar tasks, so I can avoid duplicate work.*
  AC: System compares "Today" text across team members using keyword/tag matching; flags pairs with high similarity score.
