// CareConnect Interactive Web Preview — mirrors Kotlin domain logic (MatchScorer, ScamDetector, mutual-accept chat lock).

const STARTERS = [
  "What song instantly takes you back to your happiest memory?",
  "What small habit has made your mornings better lately?",
  "If you could teach one skill in 10 minutes, what would it be?",
  "What is a simple recipe or meal that reminds you of home?",
  "What advice would you give your 20-year-old self today?"
];

const RISK_PATTERNS = [
  { re: /\b(otp|one[- ]time password|cvv|pin number|bank account|ifsc|upi|wire transfer|gift card|western union)\b/i, msg: "Never share OTPs, PINs, bank, or UPI details." },
  { re: /\b(send money|transfer \d+|loan me|urgent cash|need money|pay me)\b/i, msg: "Possible money request detected. Report if suspicious." },
  { re: /https?:\/\/\S+|www\.\S+|\b(whatsapp me|telegram me|text me on)\b/i, msg: "External link or off-app contact request. Stay inside CareConnect for safety." }
];

function detectScam(text) {
  const hits = RISK_PATTERNS.filter(p => p.re.test(text)).map(p => p.msg);
  return hits.length ? [...new Set(hits)].join(" ") : null;
}

function overlapRatio(a, b) {
  if (!a.length || !b.length) return 0;
  const setB = new Set(b);
  return a.filter(x => setB.has(x)).length / Math.min(a.length, b.length);
}

function scorePair(me, myP, other, otherP, friendMode = false) {
  const sharedInterests = myP.interests.filter(x => otherP.interests.includes(x));
  const sharedPurposes = myP.purposes.filter(x => otherP.purposes.includes(x));
  const sharedAvail = myP.availability.filter(x => otherP.availability.includes(x));
  const sharedLangs = myP.languages.filter(x => otherP.languages.includes(x));

  const interestS = overlapRatio(myP.interests, otherP.interests);
  let purposeS = overlapRatio(myP.purposes, otherP.purposes);
  if (friendMode && otherP.purposes.includes("Friendship")) purposeS = Math.max(purposeS, 0.8);
  const traitS = overlapRatio(myP.traits, otherP.traits);
  const styleS = (myP.style === otherP.style || myP.style === "Text & Voice" || otherP.style === "Text & Voice") ? 1 : 0.3;
  const availS = overlapRatio(myP.availability, otherP.availability);
  const langS = overlapRatio(myP.languages, otherP.languages);
  const ageFit = (other.age >= 18 && me.age >= 18) ? 1 : 0;

  const score = interestS * 0.30 + purposeS * 0.25 + ((traitS + styleS) / 2) * 0.15 + availS * 0.15 + langS * 0.10 + ageFit * 0.05;
  const reasons = [];
  if (sharedInterests.length) reasons.push(`You both enjoy ${sharedInterests.slice(0, 2).join(" and ").toLowerCase()}.`);
  if (sharedPurposes.length) reasons.push(`Shared goal: ${sharedPurposes.slice(0, 2).join(", ").toLowerCase()}.`);
  if (sharedAvail.length) reasons.push(`Available together: ${sharedAvail.slice(0, 2).join(", ").toLowerCase()}.`);
  if (!reasons.length) reasons.push("Verified community member open to a new connection.");
  return { user: other, score, percent: Math.round(score * 100), reasons, sharedInterests };
}

function initialState() {
  const now = Date.now();
  return {
    users: [
      { id: "u_meera", name: "Meera Iyer", category: "ELDERLY", age: 64, area: "Chennai, Adyar", bio: "Retired music teacher who loves terrace gardening and warm evening chats.", verified: true, status: "ACTIVE", showAge: true, showArea: true },
      { id: "u_arjun", name: "Arjun Nair", category: "YOUNG", age: 21, area: "Chennai, Velachery", bio: "Final-year student learning guitar, urban gardening, and life perspective.", verified: true, status: "ACTIVE", showAge: true, showArea: true },
      { id: "u_sundaram", name: "Sundaram Rao", category: "ELDERLY", age: 71, area: "Bengaluru, Jayanagar", bio: "Former civil engineer, chess enthusiast, and storyteller.", verified: true, status: "ACTIVE", showAge: true, showArea: true },
      { id: "u_kavya", name: "Kavya Menon", category: "YOUNG", age: 24, area: "Kochi, Panampilly", bio: "Designer seeking calm conversations, books, and cooking tips.", verified: true, status: "ACTIVE", showAge: true, showArea: true },
      { id: "u_mentor_rao", name: "Dr. Ananya Rao", category: "MENTOR", age: 56, area: "Hyderabad, Jubilee Hills", bio: "25+ years in software leadership and university career mentoring.", verified: true, status: "ACTIVE", showAge: true, showArea: true },
      { id: "u_admin", name: "CareConnect Moderator", category: "ADMIN", age: 34, area: "India", bio: "Platform safety and moderation team.", verified: true, status: "ACTIVE", showAge: false, showArea: false }
    ],
    prefs: {
      u_meera: { interests: ["Music", "Gardening", "Cooking", "Sharing Experiences"], purposes: ["Companionship", "Conversation", "Storytelling"], traits: ["Warm", "Calm"], style: "Text & Voice", availability: ["Evenings", "Weekends"], languages: ["English", "Tamil"] },
      u_arjun: { interests: ["Music", "Gardening", "Sharing Experiences"], purposes: ["Companionship", "Conversation", "Guidance"], traits: ["Warm", "Reflective"], style: "Text & Voice", availability: ["Evenings", "Weekends"], languages: ["English", "Tamil"] },
      u_sundaram: { interests: ["Chess", "History", "Reading"], purposes: ["Storytelling", "Friendship"], traits: ["Calm", "Reflective"], style: "Slow & thoughtful", availability: ["Mornings", "Evenings"], languages: ["English", "Hindi"] },
      u_kavya: { interests: ["Cooking", "Reading", "Music"], purposes: ["Companionship", "Friendship"], traits: ["Warm", "Calm"], style: "Text", availability: ["Evenings", "Weekends"], languages: ["English", "Malayalam"] },
      u_mentor_rao: { interests: ["Technology", "Reading", "Sharing Experiences"], purposes: ["Guidance", "Conversation"], traits: ["Calm", "Warm"], style: "Text & Voice", availability: ["Weekends"], languages: ["English", "Hindi"] }
    },
    mentors: [
      { userId: "u_mentor_rao", expertise: ["Career Planning", "Software Engineering", "Leadership"], education: "Ph.D. Computer Science", status: "APPROVED" }
    ],
    mentorshipRequests: [],
    connections: [
      { id: "c_meera_arjun", userA: "u_meera", userB: "u_arjun", requestedBy: "u_arjun", status: "ACCEPTED", favs: ["u_meera"] },
      { id: "c_kavya_meera", userA: "u_kavya", userB: "u_meera", requestedBy: "u_kavya", status: "PENDING", favs: [] }
    ],
    messages: [
      { id: "m1", connectionId: "c_meera_arjun", senderId: "u_arjun", type: "TEXT", content: "Hello Meera ji! I saw we both love music and gardening.", ts: now - 200000, warn: null },
      { id: "m2", connectionId: "c_meera_arjun", senderId: "u_meera", type: "TEXT", content: "Welcome Arjun! My jasmine plant just bloomed this morning.", ts: now - 100000, warn: null }
    ],
    stories: [
      { id: "s1", authorId: "u_meera", authorName: "Meera Iyer", theme: "Childhood", title: "Sundays on the Veranda with Radio Ceylon", body: "Our whole street gathered around one wooden radio every Sunday morning.", status: "PUBLISHED" },
      { id: "s2", authorId: "u_sundaram", authorName: "Sundaram Rao", theme: "Life Lesson", title: "The Bridge That Taught Me Humility", body: "A senior mason spotted a drainage flaw I missed. Good ideas never care about titles.", status: "PUBLISHED" }
    ],
    blocks: [],
    reports: [],
    meId: null,
    tab: "home",
    discoverMode: "matches",
    connTab: "active",
    adminTab: "reports",
    overlay: null, // null | "chat:<id>" | "stories" | "admin"
    interestFilter: ""
  };
}

// Export for Node smoke test without touching DOM
if (typeof module !== "undefined") {
  module.exports = { detectScam, scorePair, initialState };
} else {
  const S = initialState();
  const appEl = document.getElementById("app");
  const navEl = document.getElementById("bottom-nav");
  const toastEl = document.getElementById("toast");
  let toastTimer = null;

  const esc = str => String(str).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const initials = name => name.split(" ").filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join("");
  const userById = id => S.users.find(u => u.id === id);
  const me = () => userById(S.meId);
  const isBlocked = (a, b) => S.blocks.some(x => (x.a === a && x.b === b) || (x.a === b && x.b === a));
  const dailyStarter = () => STARTERS[Math.floor(Date.now() / 86400000) % STARTERS.length];

  function toast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.add("hidden"), 2800);
  }

  function render() {
    const cur = me();
    navEl.classList.toggle("hidden", !cur || !!S.overlay);
    navEl.querySelectorAll(".nav-btn").forEach(b => b.classList.toggle("active", b.dataset.tab === S.tab));

    if (!cur) return renderAuth();
    if (S.overlay === "stories") return renderStories();
    if (S.overlay === "admin" && cur.category === "ADMIN") return renderAdmin();
    if (S.overlay && S.overlay.startsWith("chat:")) return renderChat(S.overlay.slice(5));

    if (S.tab === "home") renderHome();
    else if (S.tab === "discover") renderDiscover();
    else if (S.tab === "connections") renderConnections();
    else if (S.tab === "messages") renderMessages();
    else renderProfile();
  }

  function renderAuth() {
    appEl.innerHTML = `
      <h1 class="sage-text">CareConnect</h1>
      <p class="muted">Connecting Generations. Creating Belonging.</p>
      <div class="card sage">
        <h3>Two people. Two generations. One meaningful connection.</h3>
        <p class="muted">Safe, verified companionship & mentorship with mutual consent. Adults 18+ only. No swipe cards or popularity rankings.</p>
      </div>
      <h3>Choose a Demo Account</h3>
      <div class="card">
        ${[
          ["u_meera", "Meera Iyer (64 • Elderly)", "Music, gardening, evening chats"],
          ["u_arjun", "Arjun Nair (21 • Young)", "Student seeking guidance & music"],
          ["u_mentor_rao", "Dr. Ananya Rao (Mentor)", "Verified career mentor"],
          ["u_admin", "Admin Moderator", "Reports, verification & moderation"]
        ].map(([id, title, sub]) => `
          <button onclick="login('${id}')" style="text-align:left">
            <div>${esc(title)}</div>
            <div class="muted" style="font-weight:400">${esc(sub)}</div>
          </button>
        `).join("")}
      </div>
    `;
  }

  function renderHome() {
    const cur = me();
    const active = S.connections.filter(c => c.status === "ACCEPTED" && (c.userA === cur.id || c.userB === cur.id)).length;
    const pending = S.connections.filter(c => c.status === "PENDING" && c.requestedBy !== cur.id && (c.userA === cur.id || c.userB === cur.id)).length;
    appEl.innerHTML = `
      <div class="row">
        <div class="avatar">${initials(cur.name)}</div>
        <div>
          <h1>Hello, ${esc(cur.name.split(" ")[0])}</h1>
          <div class="muted">${esc(cur.category)} • Verified</div>
        </div>
      </div>
      <div class="card sage">
        <h2>Ready for a meaningful conversation?</h2>
        <p class="muted">Matched by shared interests, purpose, and availability — never by appearance.</p>
        <button class="primary" onclick="goDiscover('matches')">FIND MY CONNECTION</button>
      </div>
      <div class="grid-2">
        <div class="card"><div class="sage-text" style="font-size:26px">${active}</div><div class="muted">Active connections</div></div>
        <div class="card"><div class="peach-text" style="font-size:26px">${pending}</div><div class="muted">Pending requests</div></div>
      </div>
      <div class="card peach">
        <h3>Daily Conversation Starter</h3>
        <p>“${esc(dailyStarter())}”</p>
      </div>
      <div class="grid-2">
        <button onclick="goDiscover('mentors')">Mentors</button>
        <button onclick="S_set('overlay','stories')">Stories</button>
      </div>
      ${cur.category === "ADMIN" ? `<button class="primary" onclick="S_set('overlay','admin')">Open Admin Console</button>` : ""}
      <h3>Stories Across Generations</h3>
      ${S.stories.filter(s => s.status === "PUBLISHED").slice(0, 2).map(s => `
        <div class="card">
          <div class="sage-text">${esc(s.theme)}</div>
          <h3>${esc(s.title)}</h3>
          <p class="muted">${esc(s.body)}</p>
          <p class="muted">By ${esc(s.authorName)}</p>
        </div>
      `).join("")}
    `;
  }

  function renderDiscover() {
    const cur = me();
    const myP = S.prefs[cur.id] || { interests: [], purposes: [], traits: [], style: "Text & Voice", availability: [], languages: ["English"] };
    let body = "";
    if (S.discoverMode === "mentors") {
      body = S.mentors.filter(m => m.status === "APPROVED").map(m => {
        const u = userById(m.userId);
        return `<div class="card">
          <div class="row"><div class="avatar">${initials(u.name)}</div><div><h3>${esc(u.name)}</h3><div class="sage-text">Verified Mentor</div></div></div>
          <p>${esc(u.bio)}</p>
          <div class="row wrap">${m.expertise.map(e => `<span class="pill">${esc(e)}</span>`).join("")}</div>
          ${cur.category === "YOUNG" ? `<button class="primary" onclick="requestMentor('${u.id}')">Request Mentorship</button>` : `<p class="muted">Mentorship requests are for Young Adult accounts.</p>`}
        </div>`;
      }).join("");
    } else {
      const list = S.users
        .filter(u => u.id !== cur.id && u.category !== "ADMIN" && u.status === "ACTIVE" && u.verified && !isBlocked(cur.id, u.id))
        .map(u => scorePair(cur, myP, u, S.prefs[u.id] || myP, S.discoverMode === "friends"))
        .filter(r => !S.interestFilter || (S.prefs[r.user.id]?.interests || []).includes(S.interestFilter))
        .sort((a, b) => b.score - a.score);

      body = `
        <div class="row wrap">
          ${["", "Music", "Gardening", "Cooking", "Reading", "Chess"].map(tag => `
            <button class="chip ${S.interestFilter === tag ? "active" : ""}" onclick="setFilter('${tag}')">${tag || "All"}</button>
          `).join("")}
        </div>
        ${list.map(r => {
          const conn = S.connections.find(c => (c.userA === cur.id || c.userB === cur.id) && (c.userA === r.user.id || c.userB === r.user.id) && ["PENDING", "ACCEPTED"].includes(c.status));
          const btn = conn?.status === "ACCEPTED"
            ? `<button class="primary" onclick="openChat('${conn.id}')">Open Chat</button>`
            : conn?.status === "PENDING"
              ? `<button disabled>${conn.requestedBy === cur.id ? "Request Pending" : "Respond in Connections"}</button>`
              : `<button class="primary" onclick="sendReq('${r.user.id}')">Send Connection Request</button>`;
          return `<div class="card">
            <div class="row between">
              <div class="row">
                <div class="avatar ${r.user.category === "ELDERLY" ? "peach" : ""}">${initials(r.user.name)}</div>
                <div><h3>${esc(r.user.name)}</h3><div class="muted">${esc(r.user.category)}${r.user.showAge ? ` • ${r.user.age}` : ""}${r.user.showArea ? ` • ${esc(r.user.area)}` : ""}</div></div>
              </div>
              <span class="pill sage-text">${r.percent}%</span>
            </div>
            <p>${esc(r.user.bio)}</p>
            ${r.reasons.slice(0, 2).map(x => `<div class="sage-text" style="font-weight:500">• ${esc(x)}</div>`).join("")}
            ${btn}
            <div class="row" style="justify-content:flex-end">
              <button class="link" onclick="reportUser('${r.user.id}')">Report</button>
              <button class="link danger" onclick="blockUser('${r.user.id}')">Block</button>
            </div>
          </div>`;
        }).join("") || `<div class="card">No matches for this filter.</div>`}
      `;
    }
    appEl.innerHTML = `
      <h1>Discover</h1>
      <div class="seg">
        ${["matches", "friends", "mentors"].map(m => `<button class="${S.discoverMode === m ? "active" : ""}" onclick="S_set('discoverMode','${m}')">${m[0].toUpperCase() + m.slice(1)}</button>`).join("")}
      </div>
      ${body}
    `;
  }

  function renderConnections() {
    const cur = me();
    const mine = S.connections.filter(c => c.userA === cur.id || c.userB === cur.id);
    const list = mine.filter(c =>
      S.connTab === "active" ? c.status === "ACCEPTED"
        : S.connTab === "requests" ? c.status === "PENDING"
          : S.connTab === "saved" ? (c.status === "ACCEPTED" && c.favs.includes(cur.id))
            : ["DECLINED", "REMOVED"].includes(c.status)
    );
    appEl.innerHTML = `
      <h1>Connections</h1>
      <div class="seg">
        ${["active", "requests", "saved", "history"].map(t => `<button class="${S.connTab === t ? "active" : ""}" onclick="S_set('connTab','${t}')">${t[0].toUpperCase() + t.slice(1)}</button>`).join("")}
      </div>
      ${list.map(c => {
        const other = userById(c.userA === cur.id ? c.userB : c.userA);
        return `<div class="card">
          <div class="row between">
            <div class="row"><div class="avatar">${initials(other.name)}</div><div><h3>${esc(other.name)}</h3><div class="muted">${esc(other.category)} • ${c.status}</div></div></div>
            ${c.status === "ACCEPTED" ? `<button class="link" onclick="toggleFav('${c.id}')">${c.favs.includes(cur.id) ? "★ Saved" : "☆ Save"}</button>` : ""}
          </div>
          ${c.status === "PENDING" && c.requestedBy !== cur.id ? `
            <div class="grid-2"><button class="primary" onclick="respondReq('${c.id}',true)">Accept</button><button onclick="respondReq('${c.id}',false)">Decline</button></div>
          ` : c.status === "ACCEPTED" ? `
            <div class="grid-2"><button class="primary" onclick="openChat('${c.id}')">Message</button><button class="danger" onclick="removeConn('${c.id}')">Remove</button></div>
          ` : `<p class="muted">${c.status === "PENDING" ? "Waiting for response." : "Messaging closed."}</p>`}
        </div>`;
      }).join("") || `<div class="card">No connections in this view yet.</div>`}
    `;
  }

  function renderMessages() {
    const cur = me();
    const active = S.connections.filter(c => c.status === "ACCEPTED" && (c.userA === cur.id || c.userB === cur.id));
    appEl.innerHTML = `
      <h1>Messages</h1>
      ${active.map(c => {
        const other = userById(c.userA === cur.id ? c.userB : c.userA);
        const last = S.messages.filter(m => m.connectionId === c.id).slice(-1)[0];
        return `<div class="card"><div class="row between">
          <div class="row grow"><div class="avatar">${initials(other.name)}</div><div><h3>${esc(other.name)}</h3><div class="muted">${esc(last ? last.content : "Start a conversation")}</div></div></div>
          <button class="primary" onclick="openChat('${c.id}')">Chat</button>
        </div></div>`;
      }).join("") || `<div class="card">Messaging unlocks only after mutual acceptance.</div>`}
    `;
  }

  function renderChat(connId) {
    const cur = me();
    const c = S.connections.find(x => x.id === connId);
    if (!c) { S.overlay = null; return render(); }
    const other = userById(c.userA === cur.id ? c.userB : c.userA);
    const msgs = S.messages.filter(m => m.connectionId === connId);
    appEl.innerHTML = `
      <div class="row between">
        <button class="link" onclick="S_set('overlay',null)">← Back</button>
        <h3>${esc(other.name)}</h3>
        <button class="link danger" onclick="blockUser('${other.id}')">Block</button>
      </div>
      <div class="card peach"><div class="row between"><span>Starter: ${esc(dailyStarter())}</span><button class="link" onclick="useStarter()">Use</button></div></div>
      <div class="msg-list grow">
        ${msgs.map(m => `
          <div class="bubble ${m.senderId === cur.id ? "mine" : ""}">
            ${m.type === "VOICE" ? `<div class="sage-text">Voice note (0:12)</div>` : ""}
            <div>${esc(m.content)}</div>
            ${m.warn ? `<div class="warn">⚠ ${esc(m.warn)}</div>` : ""}
          </div>
        `).join("")}
      </div>
      <div class="row">
        <button onclick="sendMsg('${connId}','VOICE')" title="Send voice note">🎤</button>
        <input id="chat-input" placeholder="Try typing 'send OTP' to test scam warning..." />
        <button class="primary" onclick="sendMsg('${connId}','TEXT')">Send</button>
      </div>
    `;
  }

  function renderStories() {
    appEl.innerHTML = `
      <div class="row between"><button class="link" onclick="S_set('overlay',null)">← Back</button><h2>Stories</h2><button class="link" onclick="addStory()">+ Write</button></div>
      ${S.stories.filter(s => s.status === "PUBLISHED").map(s => `
        <div class="card">
          <div class="sage-text">${esc(s.theme)}</div>
          <h3>${esc(s.title)}</h3>
          <p>${esc(s.body)}</p>
          <p class="muted">By ${esc(s.authorName)}</p>
        </div>
      `).join("")}
    `;
  }

  function renderProfile() {
    const cur = me();
    appEl.innerHTML = `
      <h1>Profile & Safety</h1>
      <div class="card sage"><div class="row"><div class="avatar">${initials(cur.name)}</div><div><h2>${esc(cur.name)}</h2><div class="muted">${cur.category} • Age ${cur.age} • Verified</div></div></div></div>
      <div class="card">
        <h3>Safety Centre</h3>
        <p class="muted">• Never share OTPs, passwords, bank/UPI details, or send money.</p>
        <p class="muted">• Use Report or Block anytime inside a profile or chat.</p>
      </div>
      ${cur.category === "ADMIN" ? `<button class="primary" onclick="S_set('overlay','admin')">Open Admin Console</button>` : ""}
      <button onclick="logout()">Log Out / Switch Demo Account</button>
    `;
  }

  function renderAdmin() {
    appEl.innerHTML = `
      <div class="row between"><button class="link" onclick="S_set('overlay',null)">← Back</button><h2>Admin Console</h2><span></span></div>
      <div class="card">
        <h3>Reports Queue (${S.reports.length})</h3>
        ${S.reports.map(r => `<p>${esc(r.targetId)} — ${esc(r.reason)} (${r.status})</p>`).join("") || `<p class="muted">No open reports.</p>`}
      </div>
      <div class="card">
        <h3>Users</h3>
        ${S.users.filter(u => u.category !== "ADMIN").map(u => `
          <div class="row between"><span>${esc(u.name)} (${u.status})</span><button class="link ${u.status === "ACTIVE" ? "danger" : ""}" onclick="toggleSuspend('${u.id}')">${u.status === "ACTIVE" ? "Suspend" : "Activate"}</button></div>
        `).join("")}
      </div>
    `;
  }

  // Global handlers
  window.login = id => { S.meId = id; S.tab = "home"; S.overlay = userById(id).category === "ADMIN" ? "admin" : null; render(); toast(`Signed in as ${userById(id).name}`); };
  window.logout = () => { S.meId = null; S.overlay = null; render(); };
  window.S_set = (k, v) => { S[k] = v; render(); };
  window.goDiscover = m => { S.discoverMode = m; S.tab = "discover"; S.overlay = null; render(); };
  window.setFilter = f => { S.interestFilter = f; render(); };
  window.openChat = id => { S.overlay = `chat:${id}`; render(); };
  window.sendReq = toId => {
    S.connections.push({ id: `c_${Date.now()}`, userA: S.meId, userB: toId, requestedBy: S.meId, status: "PENDING", favs: [] });
    toast("Connection request sent."); render();
  };
  window.respondReq = (id, accept) => {
    const c = S.connections.find(x => x.id === id);
    if (c) c.status = accept ? "ACCEPTED" : "DECLINED";
    toast(accept ? "Connected! Messaging unlocked." : "Request declined."); render();
  };
  window.removeConn = id => {
    const c = S.connections.find(x => x.id === id);
    if (c) c.status = "REMOVED";
    toast("Connection removed."); render();
  };
  window.toggleFav = id => {
    const c = S.connections.find(x => x.id === id);
    if (!c) return;
    c.favs = c.favs.includes(S.meId) ? c.favs.filter(x => x !== S.meId) : [...c.favs, S.meId];
    render();
  };
  window.useStarter = () => { const el = document.getElementById("chat-input"); if (el) el.value = dailyStarter(); };
  window.sendMsg = (connId, type) => {
    const c = S.connections.find(x => x.id === connId);
    if (!c || c.status !== "ACCEPTED") return toast("Messaging locked until accepted.");
    const el = document.getElementById("chat-input");
    const content = type === "VOICE" ? "Voice note recorded" : (el?.value || "").trim();
    if (!content) return;
    const warn = type === "TEXT" ? detectScam(content) : null;
    S.messages.push({ id: `m_${Date.now()}`, connectionId: connId, senderId: S.meId, type, content, ts: Date.now(), warn });
    if (warn) toast(`Safety warning: ${warn}`);
    render();
  };
  window.blockUser = id => {
    S.blocks.push({ a: S.meId, b: id });
    S.connections.forEach(c => { if ((c.userA === S.meId && c.userB === id) || (c.userB === S.meId && c.userA === id)) c.status = "REMOVED"; });
    S.overlay = null; toast("User blocked."); render();
  };
  window.reportUser = id => {
    S.reports.unshift({ id: `r_${Date.now()}`, targetId: id, reason: "Reported by user", status: "OPEN" });
    toast("Report submitted to moderation team.");
  };
  window.requestMentor = id => {
    S.mentorshipRequests.push({ mentorId: id, menteeId: S.meId, status: "PENDING" });
    toast("Mentorship request sent.");
  };
  window.addStory = () => {
    const title = prompt("Story title:");
    if (!title) return;
    const body = prompt("Share your memory or life lesson:");
    if (!body) return;
    S.stories.unshift({ id: `s_${Date.now()}`, authorId: S.meId, authorName: me().name, theme: "Life Lesson", title, body, status: "PUBLISHED" });
    toast("Story shared!"); render();
  };
  window.toggleSuspend = id => {
    const u = userById(id);
    u.status = u.status === "ACTIVE" ? "SUSPENDED" : "ACTIVE";
    toast(`${u.name} is now ${u.status}.`); render();
  };

  navEl.querySelectorAll(".nav-btn").forEach(btn => btn.addEventListener("click", () => { S.tab = btn.dataset.tab; S.overlay = null; render(); }));
  render();
}
