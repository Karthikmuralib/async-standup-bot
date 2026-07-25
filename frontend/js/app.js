/**
 * app.js — shared helpers used across every page.
 * Once Spring Boot backend exists, real fetch() wrappers go in api.js;
 * this file stays UI-utility-only.
 */

function showToast(message) {
  let toast = document.querySelector('.toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.className = 'toast';
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.classList.add('show');
  clearTimeout(toast._timer);
  toast._timer = setTimeout(() => toast.classList.remove('show'), 2400);
}

function setActiveNav(pageId) {
  document.querySelectorAll('.nav-item').forEach(el => {
    el.classList.toggle('active', el.dataset.page === pageId);
  });
}

function initials(name) {
  return name.split(' ').map(p => p[0]).join('').slice(0, 2).toUpperCase();
}

// Renders the "Daylight Rail" — the signature timezone visualization.
// Expects containerEl to contain: .rail-axis, .rail-track, .rail-dots (empty)
function renderDaylightRail(containerEl, members) {
  const axis = containerEl.querySelector('.rail-axis');
  const dotsLayer = containerEl.querySelector('.rail-dots');
  if (!axis || !dotsLayer) return;

  axis.innerHTML = ['12AM', '6AM', '12PM', '6PM', '12AM']
    .map(t => `<span>${t}</span>`).join('');

  dotsLayer.innerHTML = '';

  const sorted = [...members].sort((a, b) => a.localHour - b.localHour);
  const STAGGER_THRESHOLD_PCT = 9; // dots closer than this (%) get staggered vertically
  let lastPct = -999;

  sorted.forEach(member => {
    const pct = (member.localHour / 24) * 100;
    const needsStagger = (pct - lastPct) < STAGGER_THRESHOLD_PCT;
    lastPct = pct;

    const dot = document.createElement('div');
    dot.className = 'rail-dot'
      + (member.id === CURRENT_USER.id ? ' active' : '')
      + (needsStagger ? ' stagger' : '');
    dot.style.left = pct + '%';
    dot.title = `${member.name} — ${formatHour(member.localHour)} local (${member.timezone})`;
    dot.innerHTML = `
      <div class="avatar">${member.initials}</div>
      <div class="time-label">${formatHour(member.localHour)}</div>
    `;
    dotsLayer.appendChild(dot);
  });
}

function formatHour(h) {
  const period = h >= 12 ? 'PM' : 'AM';
  let hour = h % 12;
  if (hour === 0) hour = 12;
  return `${hour}${period}`;
}
