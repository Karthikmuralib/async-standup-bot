/**
 * dummy-data.js
 * Stand-in for real API responses (Phase: Frontend-first with dummy data).
 * Once the Spring Boot backend is ready, replace usages of this file with
 * fetch() calls in api.js — the shape of this data mirrors the planned
 * API response envelope from the SRS/API design.
 */

const CURRENT_USER = {
  id: 1,
  name: "You",
  email: "you@standupsync.dev",
  role: "ADMIN"
};

const CURRENT_TEAM = {
  id: 101,
  name: "Team Alpha",
  cutoffTime: "10:30",
  timezone: "IST",
  standupDays: ["MON", "TUE", "WED", "THU", "FRI"]
};

// Invites are targeted to a specific email and single-use — no open shareable link.
// Only ADMIN role can create/view/revoke these (enforced by the backend once built).
const PENDING_INVITES = [
  { id: 1, email: "priya.nair@company.com", status: "PENDING", invitedOn: "2026-07-23", expiresOn: "2026-07-30" },
  { id: 2, email: "tom.reyes@company.com", status: "PENDING", invitedOn: "2026-07-22", expiresOn: "2026-07-29" },
  { id: 3, email: "wrong.email@company.com", status: "REVOKED", invitedOn: "2026-07-18", expiresOn: "2026-07-25" }
];

// localHour: each member's current local hour (0-23), used to place them on the Daylight Rail
const TEAM_MEMBERS = [
  { id: 1, name: "You", initials: "YO", timezone: "IST (UTC+5:30)", localHour: 10, role: "ADMIN" },
  { id: 2, name: "Sneha Rao", initials: "SR", timezone: "IST (UTC+5:30)", localHour: 10, role: "MEMBER" },
  { id: 3, name: "Ravi Kumar", initials: "RK", timezone: "IST (UTC+5:30)", localHour: 10, role: "MEMBER" },
  { id: 4, name: "Alex Chen", initials: "AC", timezone: "SGT (UTC+8)", localHour: 12, role: "MEMBER" },
  { id: 5, name: "Maria Lopez", initials: "ML", timezone: "CET (UTC+1)", localHour: 6, role: "MEMBER" },
  { id: 6, name: "Jordan Blake", initials: "JB", timezone: "EST (UTC-5)", localHour: 0, role: "MEMBER" }
];

const TODAY_UPDATES = [
  {
    id: 1,
    userId: 2,
    name: "Sneha Rao",
    initials: "SR",
    timezone: "IST",
    yesterday: "Finished the payment gateway API integration and wrote unit tests for the checkout flow.",
    today: "Working on the authentication module — adding refresh token support.",
    blockers: "Waiting on API keys from the DevOps team to test in staging.",
    isBlocked: true,
    submittedAt: "09:12 AM"
  },
  {
    id: 2,
    userId: 3,
    name: "Ravi Kumar",
    initials: "RK",
    timezone: "IST",
    yesterday: "Reviewed 4 open pull requests and merged the dashboard redesign branch.",
    today: "Leading sprint planning and starting work on the authentication module refresh flow.",
    blockers: "",
    isBlocked: false,
    submittedAt: "09:40 AM"
  },
  {
    id: 3,
    userId: 4,
    name: "Alex Chen",
    initials: "AC",
    timezone: "SGT",
    yesterday: "Set up the CI pipeline for the frontend repo.",
    today: "Adding end-to-end tests for the submission flow.",
    blockers: "",
    isBlocked: false,
    submittedAt: "11:05 AM"
  }
];

// Members who have not submitted yet today (for the status bar / pending list)
const PENDING_MEMBERS = [
  { id: 5, name: "Maria Lopez", initials: "ML" },
  { id: 6, name: "Jordan Blake", initials: "JB" }
];

// Simple overlap detection result (would come from backend keyword-matching logic)
const OVERLAP_WARNINGS = [
  {
    members: ["Ravi Kumar", "Sneha Rao"],
    reason: "Both mention working on the \"authentication module\" today."
  }
];

const RECENT_DIGESTS = [
  { date: "2026-07-24", submittedCount: 5, totalCount: 6, blockerCount: 1 },
  { date: "2026-07-23", submittedCount: 6, totalCount: 6, blockerCount: 0 },
  { date: "2026-07-22", submittedCount: 4, totalCount: 6, blockerCount: 2 }
];
