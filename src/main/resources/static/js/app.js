const API = '/api';

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
function fmtDate(d) {
  if (Array.isArray(d)) d = new Date(d[0], d[1] - 1, d[2], d[3] || 0, d[4] || 0);
  return new Date(d).toLocaleString();
}

// ---- login state (kept in the browser) ----
function getUser() { try { return JSON.parse(localStorage.getItem('rq_user')); } catch (e) { return null; } }
function setUser(u) { localStorage.setItem('rq_user', JSON.stringify(u)); }
function logout() { localStorage.removeItem('rq_user'); location.href = 'login.html'; }

// ---- one function for every API call; adds the JWT automatically ----
async function api(path, options = {}) {
  const user = getUser();
  const headers = { ...(options.headers || {}) };
  // For file uploads the browser sets the Content-Type itself
  if (!(options.body instanceof FormData)) headers['Content-Type'] = 'application/json';
  if (user && user.token) headers['Authorization'] = 'Bearer ' + user.token;

  const res = await fetch(API + path, { ...options, headers });
  const text = await res.text();
  let data = null;
  if (text) { try { data = JSON.parse(text); } catch (e) { data = text; } }

  if (!res.ok) {
    if (res.status === 401 && user && !path.startsWith('/auth')) {
      localStorage.removeItem('rq_user');
      location.href = 'login.html';
      throw new Error('Session expired. Please log in again.');
    }
    let msg = 'Request failed (' + res.status + ')';
    if (data && typeof data === 'object') {
      msg = data.message || Object.values(data).join(', ') || msg;
    }
    throw new Error(msg);
  }
  return data;
}

// ---- navbar ----
function renderNavbar(active) {
  const u = getUser();
  const link = (href, label, key) =>
    `<li class="nav-item"><a class="nav-link ${active === key ? 'active' : ''}" href="${href}">${label}</a></li>`;
  const items = u ? link('index.html', 'Analyze', 'analyze') + link('history.html', 'History', 'history') : '';
  const right = u
    ? `<span class="navbar-text me-3">Hi, ${esc(u.name)}</span>
       <button class="btn btn-outline-light btn-sm" onclick="logout()">Logout</button>`
    : `<a class="btn btn-outline-light btn-sm" href="login.html">Login / Register</a>`;

  document.getElementById('nav').innerHTML = `
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4"><div class="container">
      <a class="navbar-brand" href="index.html">ResumeIQ</a>
      <button class="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#menu">
        <span class="navbar-toggler-icon"></span></button>
      <div class="collapse navbar-collapse" id="menu">
        <ul class="navbar-nav me-auto">${items}</ul>${right}
      </div></div></nav>`;
}

// ---- showing an analysis result (used by the Analyze and History pages) ----
function scoreColor(s) { return s >= 75 ? 'success' : s >= 50 ? 'warning' : 'danger'; }

function chips(list, color) {
  return (list || []).map(x => `<span class="badge text-bg-${color} me-1 mb-1">${esc(x)}</span>`).join('')
    || '<span class="text-muted">None</span>';
}
function bullets(list) {
  return (list || []).length
    ? '<ul class="mb-0">' + list.map(x => `<li>${esc(x)}</li>`).join('') + '</ul>'
    : '<span class="text-muted">None</span>';
}

function renderResult(res) {
  const r = res.result;
  if (!r) return '<div class="alert alert-warning">This result could not be loaded.</div>';
  const c = scoreColor(r.matchScore);

  const questions = (r.interviewQuestions || []).map(q => `
    <details class="border rounded p-2 mb-2 bg-white">
      <summary class="fw-semibold">${esc(q.question)}</summary>
      <div class="mt-2">
        <textarea class="form-control mb-2" rows="3"
          placeholder="Practice: type your answer here (not saved)"></textarea>
        <details><summary class="text-primary small">Show tip</summary>
          <div class="small text-muted mt-1">${esc(q.tip)}</div></details>
      </div>
    </details>`).join('') || '<span class="text-muted">None</span>';

  return `
    <div class="card shadow-sm mb-3"><div class="card-body">
      <div class="d-flex justify-content-between align-items-center">
        <h5 class="mb-0">${esc(res.jobTitle)}</h5>
        <span class="fs-3 fw-bold text-${c}">${r.matchScore}%</span>
      </div>
      <div class="progress my-3" style="height:12px">
        <div class="progress-bar bg-${c}" style="width:${r.matchScore}%"></div></div>
      <p class="mb-0">${esc(r.summary)}</p>
    </div></div>

    <div class="row g-3 mb-3">
      <div class="col-md-6"><div class="card h-100 shadow-sm"><div class="card-body">
        <h6>Matched skills</h6>${chips(r.matchedSkills, 'success')}</div></div></div>
      <div class="col-md-6"><div class="card h-100 shadow-sm"><div class="card-body">
        <h6>Missing skills</h6>${chips(r.missingSkills, 'danger')}</div></div></div>
      <div class="col-md-6"><div class="card h-100 shadow-sm"><div class="card-body">
        <h6>Strengths</h6>${bullets(r.strengths)}</div></div></div>
      <div class="col-md-6"><div class="card h-100 shadow-sm"><div class="card-body">
        <h6>How to improve your resume</h6>${bullets(r.improvements)}</div></div></div>
    </div>

    <div class="card shadow-sm mb-4"><div class="card-body">
      <h6>Interview questions (practice mode)</h6>${questions}
    </div></div>`;
}
