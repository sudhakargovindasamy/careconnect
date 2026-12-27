// CareConnect Web App — persistent localStorage edition.
// Mirrors Kotlin domain rules: 18+ gate, weighted MatchScorer (30/25/15/15/10/5),
// mutual-accept chat lock, ScamDetector, Report/Block, Mentorship, Stories, Admin Console.

const STORAGE_KEY = "careconnect_state_v1";
const DEMO_OTP = "123456";

const CATALOG = {
  interests: ["Music", "Gardening", "Cooking", "Reading", "Walking", "History", "Art", "Chess", "Technology", "Travel", "Sharing Experiences", "Learning Life Experiences"],
  purposes: ["Companionship", "Conversation", "Guidance", "Hobby Sharing", "Friendship", "Storytelling"],
  styles: ["Text", "Voice notes", "Text & Voice", "Slow & thoughtful"],
  availability: ["Mornings", "Afternoons", "Evenings", "Weekends"],
  languages: ["English", "Tamil", "Hindi", "Telugu", "Malayalam", "Kannada"],
  storyThemes: ["Childhood", "Life Lesson", "Achievement", "Tradition", "Gratitude"],
  reportReasons: ["Money / scam request", "Fake or misleading profile", "Harassment or disrespect", "Inappropriate content", "Spam"],
  starters: [
    "What song instantly takes you back to your happiest memory?",
    "What small habit has made your mornings better lately?",
    "If you could teach one skill in 10 minutes, what would it be?",
    "What is a simple recipe or meal that reminds you of home?",
    "What advice would you give your 20-year-old self today?"
  ]
};

const RISK_PATTERNS = [
  { re: /\b(otp|one[- ]time password|cvv|pin number|bank account|ifsc|upi|wire transfer|gift card|western union)\b/i, msg: "Never share OTPs, PINs, bank, or UPI details." },
  { re: /\b(send money|transfer \d+|loan me|urgent cash|need money|pay me)\b/i, msg: "Possible money request detected. Report if suspicious." },
  { re: /https?:\/\/\S+|www\.\S+|\b(whatsapp me|telegram me|text me on)\b/i, msg: "External link or off-app contact request. Stay inside CareConnect for safety." }
];

function detectScam(text) {
  if (!text || !text.trim()) return null;
  const hits = RISK_PATTERNS.filter(p => p.re.test(text)).map(p => p.msg);
  return hits.length ? [...new Set(hits)].join(" ") : null;
}

function calcAge(isoDob, today = new Date()) {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec((isoDob || "").trim());
  if (!m) return null;
  const dob = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]));
  if (Number.isNaN(dob.getTime()) || dob > today) return null;
  let age = today.getFullYear() - dob.getFullYear();
  const md = today.getMonth() - dob.getMonth();
  if (md < 0 || (md === 0 && today.getDate() < dob.getDate())) age--;
  return age;
}

function isValidEmail(email) {
  const t = (email || "").trim();
  if (t.length < 6 || /\s/.test(t)) return false;
  const parts = t.split("@");
  return parts.length === 2 && parts[0].length > 0 && parts[1].includes(".") && !parts[1].startsWith(".") && !parts[1].endsWith(".");
}

function isValidPhone(phone) {
  const t = (phone || "").trim();
  if (/[^\d+\-() ]/.test(t)) return false;
  const digits = t.replace(/\D/g, "");
  return digits.length >= 10 && digits.length <= 13;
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
  const traitS = overlapRatio(myP.traits || [], otherP.traits || []);
  const styleS = (myP.style === otherP.style || myP.style === "Text & Voice" || otherP.style === "Text & Voice") ? 1 : 0.3;
  const availS = overlapRatio(myP.availability, otherP.availability);
  const langS = overlapRatio(myP.languages, otherP.languages);
  const ageFit = (other.age >= 18 && me.age >= 18) ? 1 : 0;

  const score = interestS * 0.30 + purposeS * 0.25 + ((traitS + styleS) / 2) * 0.15 + availS * 0.15 + langS * 0.10 + ageFit * 0.05;
  const reasons = [];
  if (sharedInterests.length) reasons.push(`You both enjoy ${sharedInterests.slice(0, 2).join(" and ").toLowerCase()}.`);
  if (sharedPurposes.length) reasons.push(`Shared goal: ${sharedPurposes.slice(0, 2).join(", ").toLowerCase()}.`);
  if (sharedAvail.length) reasons.push(`Available together: ${sharedAvail.slice(0, 2).join(", ").toLowerCase()}.`);
  if (sharedLangs.length) reasons.push(`Common language: ${sharedLangs[0]}.`);
  if (!reasons.length) reasons.push("Verified community member open to a new connection.");
  return { user: other, score, percent: Math.round(score * 100), reasons, sharedInterests };
}

function seedState() {
  const now = Date.now();
  const hr = 3600 * 1000;
  return {
    users: [
      { id: "u_meera", name: "Meera Iyer", email: "meera@example.com", phone: "9876543210", category: "ELDERLY", age: 64, dob: "1962-05-12", area: "Chennai, Adyar", bio: "Retired music teacher who loves terrace gardening and warm evening chats.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_arjun", name: "Arjun Nair", email: "arjun@example.com", phone: "9876543211", category: "YOUNG", age: 21, dob: "2005-03-08", area: "Chennai, Velachery", bio: "Final-year student learning guitar, urban gardening, and life perspective.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_sundaram", name: "Sundaram Rao", email: "sundaram@example.com", phone: "9876543212", category: "ELDERLY", age: 71, dob: "1955-08-20", area: "Bengaluru, Jayanagar", bio: "Former civil engineer, chess enthusiast, and storyteller.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_kavya", name: "Kavya Menon", email: "kavya@example.com", phone: "9876543213", category: "YOUNG", age: 24, dob: "2002-11-15", area: "Kochi, Panampilly", bio: "Designer seeking calm conversations, books, and cooking tips.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_mentor_rao", name: "Dr. Ananya Rao", email: "ananya.rao@example.com", phone: "9876543214", category: "MENTOR", age: 56, dob: "1970-01-25", area: "Hyderabad, Jubilee Hills", bio: "25+ years in software leadership and university career mentoring.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_mentor_karthik", name: "Karthik Subramanian", email: "karthik@example.com", phone: "9876543215", category: "MENTOR", age: 49, dob: "1977-07-04", area: "Coimbatore, RS Puram", bio: "Renewable energy engineer hoping to guide young graduates.", verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true },
      { id: "u_admin", name: "CareConnect Moderator", email: "admin@careconnect.org", phone: "9000000000", category: "ADMIN", age: 34, dob: "1992-02-10", area: "India", bio: "Platform safety and moderation team.", verified: true, status: "ACTIVE", showAge: false, showArea: false, allowFriends: false }
    ],
    prefs: {
      u_meera: { interests: ["Music", "Gardening", "Cooking", "Sharing Experiences"], purposes: ["Companionship", "Conversation", "Storytelling"], traits: ["Warm", "Calm"], style: "Text & Voice", availability: ["Evenings", "Weekends"], languages: ["English", "Tamil"] },
      u_arjun: { interests: ["Music", "Gardening", "Sharing Experiences", "Learning Life Experiences"], purposes: ["Companionship", "Conversation", "Guidance"], traits: ["Warm", "Reflective"], style: "Text & Voice", availability: ["Evenings", "Weekends"], languages: ["English", "Tamil"] },
      u_sundaram: { interests: ["Chess", "History", "Reading", "Walking"], purposes: ["Storytelling", "Hobby Sharing", "Friendship"], traits: ["Calm", "Reflective"], style: "Slow & thoughtful", availability: ["Mornings", "Evenings"], languages: ["English", "Hindi", "Kannada"] },
      u_kavya: { interests: ["Cooking", "Reading", "Art", "Music"], purposes: ["Companionship", "Friendship", "Guidance"], traits: ["Warm", "Calm"], style: "Text", availability: ["Evenings", "Weekends"], languages: ["English", "Malayalam"] },
      u_mentor_rao: { interests: ["Technology", "Reading", "Sharing Experiences"], purposes: ["Guidance", "Conversation"], traits: ["Calm", "Warm"], style: "Text & Voice", availability: ["Weekends"], languages: ["English", "Hindi", "Telugu"] },
      u_mentor_karthik: { interests: ["Technology", "Walking", "Gardening"], purposes: ["Guidance", "Hobby Sharing"], traits: ["Reflective"], style: "Text", availability: ["Evenings"], languages: ["English", "Tamil"] }
    },
    mentors: [
      { userId: "u_mentor_rao", expertise: ["Career Planning", "Software Engineering", "Leadership"], experience: "25 years building engineering teams and mentoring graduates.", education: "Ph.D. Computer Science", status: "APPROVED" },
      { userId: "u_mentor_karthik", expertise: ["Clean Energy", "Higher Studies", "Project Management"], experience: "18 years in solar infrastructure projects.", education: "M.Tech Electrical Engineering", status: "PENDING" }
    ],
    mentorshipRequests: [],
    connections: [
      { id: "c_meera_arjun", userA: "u_meera", userB: "u_arjun", requestedBy: "u_arjun", status: "ACCEPTED", requestedAt: now - 48 * hr, acceptedAt: now - 36 * hr, favs: ["u_meera"] },
      { id: "c_kavya_meera", userA: "u_kavya", userB: "u_meera", requestedBy: "u_kavya", status: "PENDING", requestedAt: now - 6 * hr, acceptedAt: null, favs: [] }
    ],
    messages: [
      { id: "m1", connectionId: "c_meera_arjun", senderId: "u_arjun", type: "TEXT", content: "Hello Meera ji! I saw we both love music and gardening.", ts: now - 30 * hr, warn: null },
      { id: "m2", connectionId: "c_meera_arjun", senderId: "u_meera", type: "TEXT", content: "Welcome Arjun! My jasmine plant just bloomed this morning. Do you grow herbs?", ts: now - 28 * hr, warn: null }
    ],
    stories: [
      { id: "s1", authorId: "u_meera", authorName: "Meera Iyer", authorCategory: "ELDERLY", theme: "Childhood", title: "Sundays on the Veranda with Radio Ceylon", body: "Before playlists existed, our whole street gathered around one wooden radio every Sunday morning. We learned patience by waiting for our favourite song.", status: "PUBLISHED", ts: now - 72 * hr },
      { id: "s2", authorId: "u_sundaram", authorName: "Sundaram Rao", authorCategory: "ELDERLY", theme: "Life Lesson", title: "The Bridge That Taught Me Humility", body: "On my first engineering site, a senior mason spotted a drainage flaw I missed in my drawings. Good ideas never care about titles.", status: "PUBLISHED", ts: now - 20 * hr },
      { id: "s3", authorId: "u_arjun", authorName: "Arjun Nair", authorCategory: "YOUNG", theme: "Gratitude", title: "First Harvest from Two Clay Pots", body: "My grandmother taught me how to save kitchen compost. Last week I picked fresh mint from my hostel balcony for the first time.", status: "PUBLISHED", ts: now - 5 * hr }
    ],
    blocks: [],
    reports: []
  };
}

if (typeof module !== "undefined") {
  module.exports = { detectScam, calcAge, isValidEmail, isValidPhone, scorePair, seedState };
} else {
  // ---------------- Browser App ----------------
  let data = loadData();
  const ui = {
    meId: sessionStorage.getItem("cc_me") || null,
    authMode: "welcome", // welcome | login | signup | otp
    pendingSignup: null,
    tab: "home",
    discoverMode: "matches", // matches | friends | mentors
    interestFilter: "",
    searchQuery: "",
    connTab: "active", // active | requests | saved | history
    storyTheme: "",
    adminTab: "reports", // reports | mentors | users | stories
    chatConnId: null,
    signupDraft: {
      name: "", email: "", phone: "", dob: "1998-05-15",
      category: "YOUNG", area: "", bio: "", expertise: "",
      interests: ["Music", "Gardening"], purposes: ["Companionship", "Conversation"],
      availability: ["Evenings"], languages: ["English"]
    }
  };

  function loadData() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    return seedState();
  }
  function saveData() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(data)); } catch (_) {}
  }

  const appEl = document.getElementById("app");
  const sidebarEl = document.getElementById("sidebar");
  const sidebarUserEl = document.getElementById("sidebar-user");
  const bottomNavEl = document.getElementById("bottom-nav");
  const modalRoot = document.getElementById("modal-root");
  const toastEl = document.getElementById("toast");
  let toastTimer = null;

  const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const initials = name => (name || "?").split(" ").filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join("");
  const userById = id => data.users.find(u => u.id === id);
  const me = () => userById(ui.meId);
  const isBlocked = (a, b) => data.blocks.some(x => (x.blockerId === a && x.blockedId === b) || (x.blockerId === b && x.blockedId === a));
  const starter = () => CATALOG.starters[Math.floor(Date.now() / 86400000) % CATALOG.starters.length];
  const uid = prefix => `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;

  function toast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.add("hidden"), 3000);
  }

  function openModal(html) {
    modalRoot.innerHTML = `<div class="modal">${html}</div>`;
    modalRoot.classList.remove("hidden");
  }
  function closeModal() {
    modalRoot.classList.add("hidden");
    modalRoot.innerHTML = "";
  }
  modalRoot.addEventListener("click", e => { if (e.target === modalRoot) closeModal(); });
  document.addEventListener("keydown", e => { if (e.key === "Escape" && !modalRoot.classList.contains("hidden")) closeModal(); });

  function renderNav() {
    const cur = me();
    const showNav = Boolean(cur);
    sidebarEl.classList.toggle("hidden", !showNav);
    bottomNavEl.classList.toggle("hidden", !showNav || Boolean(ui.chatConnId));
    document.querySelectorAll(".admin-only").forEach(el => el.classList.toggle("hidden", !cur || cur.category !== "ADMIN"));
    document.querySelectorAll(".nav-btn").forEach(btn => {
      btn.classList.toggle("active", btn.dataset.tab === ui.tab && !ui.chatConnId);
    });
    if (cur) {
      sidebarUserEl.innerHTML = `<strong>${esc(cur.name)}</strong>${esc(cur.category)} • Age ${cur.age}`;
    }
  }

  function render() {
    renderNav();
    const cur = me();
    if (!cur) {
      ui.meId = null;
      return renderAuth();
    }
    if (ui.chatConnId) return renderChat(ui.chatConnId);
    switch (ui.tab) {
      case "home": return renderHome();
      case "discover": return renderDiscover();
      case "connections": return renderConnections();
      case "messages": return renderMessages();
      case "stories": return renderStories();
      case "profile": return renderProfile();
      case "admin": return cur.category === "ADMIN" ? renderAdmin() : renderHome();
      default: return renderHome();
    }
  }

  // ---------------- Auth ----------------
  function renderAuth() {
    if (ui.authMode === "login") {
      appEl.innerHTML = `<div class="auth-wrap">
        <h1 class="sage-text">CareConnect</h1>
        <form class="card" onsubmit="handleLogin(event)">
          <h2>Sign In</h2>
          <label class="field">Email address<input id="login-email" type="email" required placeholder="meera@example.com" /></label>
          <p class="small muted">Demo emails: meera@example.com, arjun@example.com, ananya.rao@example.com, admin@careconnect.org</p>
          <button class="primary full" type="submit">Sign In</button>
          <button class="ghost full" type="button" onclick="setAuthMode('welcome')">Back</button>
        </form>
      </div>`;
      return;
    }

    if (ui.authMode === "otp" && ui.pendingSignup) {
      appEl.innerHTML = `<div class="auth-wrap">
        <h1 class="sage-text">Verify Your Account</h1>
        <form class="card" onsubmit="handleVerifyOtp(event)">
          <p>We sent a 6-digit verification code to <strong>${esc(ui.pendingSignup.phone)}</strong>.</p>
          <div class="card sage"><span class="small">Demo preview OTP: <strong>${DEMO_OTP}</strong></span></div>
          <label class="field">6-digit OTP<input id="otp-input" maxlength="6" inputmode="numeric" required placeholder="123456" /></label>
          <button class="primary full" type="submit">Verify &amp; Create Account</button>
          <button class="ghost full" type="button" onclick="setAuthMode('signup')">Back to Profile</button>
        </form>
      </div>`;
      return;
    }

    if (ui.authMode === "signup") {
      const d = ui.signupDraft;
      const chipGroup = (key, list) => list.map(item => `
        <button type="button" class="chip ${d[key].includes(item) ? "active" : ""}" onclick="toggleDraftChip('${key}','${esc(item)}')">${esc(item)}</button>
      `).join("");
      appEl.innerHTML = `<div class="auth-wrap">
        <h1 class="sage-text">Create Account (18+)</h1>
        <form class="card" onsubmit="handleSignup(event)">
          <div class="stack">
            <span style="font-weight:600">I am joining as:</span>
            <div class="seg">
              ${[["ELDERLY", "Elderly / Parent"], ["YOUNG", "Young Adult"], ["MENTOR", "Mentor"]].map(([v, lbl]) => `
                <button type="button" class="${d.category === v ? "active" : ""}" onclick="setDraftField('category','${v}')">${lbl}</button>
              `).join("")}
            </div>
          </div>
          <div class="grid-2">
            <label class="field">Full name<input id="su-name" value="${esc(d.name)}" required /></label>
            <label class="field">Date of birth<input id="su-dob" type="date" value="${esc(d.dob)}" required /></label>
          </div>
          <div class="grid-2">
            <label class="field">Email<input id="su-email" type="email" value="${esc(d.email)}" required /></label>
            <label class="field">Mobile number<input id="su-phone" value="${esc(d.phone)}" placeholder="9876543210" required /></label>
          </div>
          <label class="field">City / area (never exact address)<input id="su-area" value="${esc(d.area)}" placeholder="e.g. Chennai, Adyar" /></label>
          <label class="field">Short bio<textarea id="su-bio" placeholder="Share a bit about yourself">${esc(d.bio)}</textarea></label>
          ${d.category === "MENTOR" ? `<label class="field">Expertise (comma separated)<input id="su-exp" value="${esc(d.expertise)}" placeholder="Career Planning, Engineering" /></label>` : ""}
          <div><strong>Interests</strong><div class="row wrap" style="margin-top:6px">${chipGroup("interests", CATALOG.interests)}</div></div>
          <div><strong>Purpose</strong><div class="row wrap" style="margin-top:6px">${chipGroup("purposes", CATALOG.purposes)}</div></div>
          <div><strong>Availability</strong><div class="row wrap" style="margin-top:6px">${chipGroup("availability", CATALOG.availability)}</div></div>
          <div><strong>Languages</strong><div class="row wrap" style="margin-top:6px">${chipGroup("languages", CATALOG.languages)}</div></div>
          <button class="primary full" type="submit">Continue to OTP Verification</button>
          <button class="ghost full" type="button" onclick="setAuthMode('welcome')">Back</button>
        </form>
      </div>`;
      return;
    }

    appEl.innerHTML = `<div class="auth-wrap">
      <div>
        <h1 class="sage-text" style="font-size:34px">CareConnect</h1>
        <p class="muted" style="font-size:18px">Connecting Generations. Creating Belonging.</p>
      </div>
      <div class="card sage">
        <h2>Two people. Two generations. One meaningful connection.</h2>
        <p class="muted">Safe, verified companionship and mentorship built on mutual consent. Adults 18+ only. No swipe cards, like counts, or donations.</p>
      </div>
      <div class="grid-2">
        <button class="primary full" onclick="setAuthMode('signup')">Create Account (18+)</button>
        <button class="full" onclick="setAuthMode('login')">Sign In with Email</button>
      </div>
      <div class="card">
        <h3>Try a Demo Account</h3>
        <div class="grid-2">
          ${[
            ["u_meera", "Meera Iyer (64 • Elderly)", "Music, gardening, evening chats"],
            ["u_arjun", "Arjun Nair (21 • Young)", "Student seeking guidance & music"],
            ["u_mentor_rao", "Dr. Ananya Rao (Mentor)", "Verified career mentor"],
            ["u_admin", "Admin Moderator", "Reports, verification & safety"]
          ].map(([id, title, sub]) => `
            <button onclick="loginAs('${id}')" style="text-align:left">
              <div>${esc(title)}</div>
              <div class="muted small" style="font-weight:400">${esc(sub)}</div>
            </button>
          `).join("")}
        </div>
      </div>
    </div>`;
  }

  // ---------------- Home ----------------
  function renderHome() {
    const cur = me();
    const myConns = data.connections.filter(c => c.userA === cur.id || c.userB === cur.id);
    const active = myConns.filter(c => c.status === "ACCEPTED").length;
    const pending = myConns.filter(c => c.status === "PENDING" && c.requestedBy !== cur.id).length;
    const storiesCount = data.stories.filter(s => s.status === "PUBLISHED").length;
    const featured = data.stories.filter(s => s.status === "PUBLISHED").slice(0, 2);

    appEl.innerHTML = `
      <div class="row">
        <div class="avatar lg">${initials(cur.name)}</div>
        <div>
          <h1>Hello, ${esc(cur.name.split(" ")[0])}</h1>
          <div class="muted">${esc(cur.category)} • <span class="sage-text">Verified</span></div>
        </div>
      </div>
      <div class="card sage">
        <h2>Ready for a meaningful conversation?</h2>
        <p class="muted">We match you by shared interests, purpose, conversation style, and availability — never by appearance.</p>
        <div style="margin-top:6px"><button class="primary" onclick="goDiscover('matches')">FIND MY CONNECTION</button></div>
      </div>
      <div class="grid-3">
        <div class="card"><div class="stat-num sage-text">${active}</div><div class="muted">Active connections</div></div>
        <div class="card"><div class="stat-num peach-text">${pending}</div><div class="muted">Pending requests</div></div>
        <div class="card"><div class="stat-num">${storiesCount}</div><div class="muted">Shared stories</div></div>
      </div>
      <div class="card peach">
        <h3>Daily Conversation Starter</h3>
        <p style="font-size:17px">“${esc(starter())}”</p>
      </div>
      <div class="grid-2">
        <button onclick="goDiscover('mentors')">Browse Verified Mentors</button>
        <button onclick="goTab('stories')">Stories Across Generations</button>
      </div>
      ${cur.category === "ADMIN" ? `<button class="primary" onclick="goTab('admin')">Open Admin Moderation Console</button>` : ""}
      <h2>Featured Stories</h2>
      <div class="grid-2">
        ${featured.map(s => `
          <div class="card">
            <span class="pill">${esc(s.theme)}</span>
            <h3>${esc(s.title)}</h3>
            <p class="muted">${esc(s.body)}</p>
            <span class="small muted">By ${esc(s.authorName)}</span>
          </div>
        `).join("")}
      </div>
      <div class="card warn"><span class="small"><strong>Safety reminder:</strong> Never share OTPs, bank/UPI details, or send money to anyone on the platform.</span></div>
    `;
  }

  // ---------------- Discover / Friends / Mentors ----------------
  function renderDiscover() {
    const cur = me();
    const myP = data.prefs[cur.id] || { interests: [], purposes: [], traits: [], style: "Text & Voice", availability: [], languages: ["English"] };

    let content = "";
    if (ui.discoverMode === "mentors") {
      const mentors = data.mentors.filter(m => m.status === "APPROVED");
      content = `<div class="cards-grid">${mentors.map(m => {
        const u = userById(m.userId);
        if (!u || u.status !== "ACTIVE") return "";
        const req = data.mentorshipRequests.find(r => r.mentorId === u.id && r.menteeId === cur.id);
        return `<div class="card">
          <div class="row">
            <div class="avatar">${initials(u.name)}</div>
            <div><h3>${esc(u.name)}</h3><div class="sage-text small">✓ Verified Mentor</div></div>
          </div>
          <p>${esc(m.experience)}</p>
          <p class="muted small">Education: ${esc(m.education)}</p>
          <div class="row wrap">${m.expertise.map(e => `<span class="pill">${esc(e)}</span>`).join("")}</div>
          ${cur.category === "YOUNG"
            ? (req && req.status !== "DECLINED"
              ? `<button disabled>Mentorship ${esc(req.status)}</button>`
              : `<button class="primary" onclick="openMentorModal('${u.id}')">Request Mentorship</button>`)
            : `<p class="muted small">Mentorship requests are available for Young Adult accounts.</p>`}
        </div>`;
      }).join("") || `<div class="card">No verified mentors available yet.</div>`}</div>`;
    } else {
      const q = ui.searchQuery.trim().toLowerCase();
      const ranked = data.users
        .filter(u => u.id !== cur.id && u.category !== "ADMIN" && u.status === "ACTIVE" && u.verified && !isBlocked(cur.id, u.id))
        .filter(u => ui.discoverMode !== "friends" || u.allowFriends)
        .filter(u => !q || u.name.toLowerCase().includes(q) || u.bio.toLowerCase().includes(q))
        .map(u => scorePair(cur, myP, u, data.prefs[u.id] || myP, ui.discoverMode === "friends"))
        .filter(r => !ui.interestFilter || (data.prefs[r.user.id]?.interests || []).includes(ui.interestFilter))
        .sort((a, b) => b.score - a.score);

      content = `
        <div class="card">
          <label class="field">Search name or bio<input value="${esc(ui.searchQuery)}" placeholder="Search..." oninput="setSearch(this.value)" /></label>
          <div class="row wrap">
            ${["", ...CATALOG.interests.slice(0, 9)].map(tag => `
              <button class="chip ${ui.interestFilter === tag ? "active" : ""}" onclick="setInterestFilter('${esc(tag)}')">${tag || "All interests"}</button>
            `).join("")}
          </div>
        </div>
        <div class="cards-grid">
          ${ranked.map(r => {
            const c = data.connections.find(x => (x.userA === cur.id || x.userB === cur.id) && (x.userA === r.user.id || x.userB === r.user.id) && ["PENDING", "ACCEPTED"].includes(x.status));
            const actionBtn = c?.status === "ACCEPTED"
              ? `<button class="primary" onclick="openChat('${c.id}')">Open Chat</button>`
              : c?.status === "PENDING"
                ? `<button disabled>${c.requestedBy === cur.id ? "Request Pending" : "Respond in Connections"}</button>`
                : `<button class="primary" onclick="sendConnReq('${r.user.id}')">Send Connection Request</button>`;
            return `<div class="card">
              <div class="row between">
                <div class="row">
                  <div class="avatar ${r.user.category === "ELDERLY" ? "peach" : ""}">${initials(r.user.name)}</div>
                  <div>
                    <h3>${esc(r.user.name)}</h3>
                    <div class="muted small">${esc(r.user.category)}${r.user.showAge ? ` • ${r.user.age}` : ""}${r.user.showArea ? ` • ${esc(r.user.area)}` : ""}</div>
                  </div>
                </div>
                <span class="pill">${r.percent}% match</span>
              </div>
              <p>${esc(r.user.bio)}</p>
              <div class="stack" style="gap:4px">${r.reasons.slice(0, 2).map(x => `<span class="sage-text small">• ${esc(x)}</span>`).join("")}</div>
              ${r.sharedInterests.length ? `<div class="row wrap">${r.sharedInterests.map(t => `<span class="pill">${esc(t)}</span>`).join("")}</div>` : ""}
              ${actionBtn}
              <div class="row end">
                <button class="link" onclick="openReportModal('USER','${r.user.id}','${esc(r.user.name)}')">Report</button>
                <button class="link danger" onclick="blockUser('${r.user.id}')">Block</button>
              </div>
            </div>`;
          }).join("") || `<div class="card">No matches found for this filter.</div>`}
        </div>
      `;
    }

    appEl.innerHTML = `
      <h1>Discover</h1>
      <div class="seg">
        ${[["matches", "Find My Connection"], ["friends", "Create a New Friend"], ["mentors", "Verified Mentors"]].map(([id, lbl]) => `
          <button class="${ui.discoverMode === id ? "active" : ""}" onclick="setDiscoverMode('${id}')">${lbl}</button>
        `).join("")}
      </div>
      ${content}
    `;
  }

  // ---------------- Connections ----------------
  function renderConnections() {
    const cur = me();
    const mine = data.connections.filter(c => c.userA === cur.id || c.userB === cur.id);
    const list = mine.filter(c =>
      ui.connTab === "active" ? c.status === "ACCEPTED"
        : ui.connTab === "requests" ? c.status === "PENDING"
          : ui.connTab === "saved" ? (c.status === "ACCEPTED" && c.favs.includes(cur.id))
            : ["DECLINED", "REMOVED"].includes(c.status)
    );
    const mReqs = data.mentorshipRequests.filter(r => r.mentorId === cur.id || r.menteeId === cur.id);

    appEl.innerHTML = `
      <h1>Connections</h1>
      <div class="seg">
        ${[["active", "Active"], ["requests", "Requests"], ["saved", "Saved"], ["history", "History"]].map(([id, lbl]) => `
          <button class="${ui.connTab === id ? "active" : ""}" onclick="setConnTab('${id}')">${lbl}</button>
        `).join("")}
      </div>
      <div class="cards-grid">
        ${list.map(c => {
          const other = userById(c.userA === cur.id ? c.userB : c.userA);
          if (!other) return "";
          const fav = c.favs.includes(cur.id);
          return `<div class="card">
            <div class="row between">
              <div class="row"><div class="avatar">${initials(other.name)}</div><div><h3>${esc(other.name)}</h3><div class="muted small">${esc(other.category)} • ${esc(c.status)}</div></div></div>
              ${c.status === "ACCEPTED" ? `<button class="link" onclick="toggleFav('${c.id}')" aria-label="${fav ? "Remove from favourites" : "Save to favourites"}">${fav ? "★ Saved" : "☆ Save"}</button>` : ""}
            </div>
            ${c.status === "PENDING" && c.requestedBy !== cur.id ? `
              <div class="grid-2"><button class="primary" onclick="respondConn('${c.id}',true)">Accept</button><button onclick="respondConn('${c.id}',false)">Decline</button></div>
            ` : c.status === "ACCEPTED" ? `
              <div class="grid-2"><button class="primary" onclick="openChat('${c.id}')">Message</button><button class="danger" onclick="removeConn('${c.id}')">Remove</button></div>
            ` : `<p class="muted small">${c.status === "PENDING" ? "Waiting for recipient to accept." : "Messaging closed."}</p>`}
          </div>`;
        }).join("") || `<div class="card">No connections in this view yet.</div>`}
      </div>
      ${ui.connTab === "requests" && mReqs.length ? `
        <h2>Mentorship Requests</h2>
        <div class="cards-grid">
          ${mReqs.map(r => {
            const other = userById(r.mentorId === cur.id ? r.menteeId : r.mentorId);
            return `<div class="card sage">
              <h3>${esc(other?.name || "User")} • ${esc(r.status)}</h3>
              <p>Goal: ${esc(r.goal)}</p>
              ${r.mentorId === cur.id && r.status === "PENDING" ? `
                <div class="grid-2"><button class="primary" onclick="respondMentor('${r.id}',true)">Accept</button><button onclick="respondMentor('${r.id}',false)">Decline</button></div>
              ` : ""}
            </div>`;
          }).join("")}
        </div>
      ` : ""}
    `;
  }

  // ---------------- Messages ----------------
  function renderMessages() {
    const cur = me();
    const active = data.connections.filter(c => c.status === "ACCEPTED" && (c.userA === cur.id || c.userB === cur.id));
    appEl.innerHTML = `
      <h1>Messages</h1>
      ${active.map(c => {
        const other = userById(c.userA === cur.id ? c.userB : c.userA);
        const last = data.messages.filter(m => m.connectionId === c.id).slice(-1)[0];
        return `<div class="card"><div class="row between">
          <div class="row grow"><div class="avatar">${initials(other.name)}</div><div class="grow"><h3>${esc(other.name)}</h3><div class="muted small">${esc(last ? last.content : "Start with today's conversation starter!")}</div></div></div>
          <button class="primary" onclick="openChat('${c.id}')">Open Chat</button>
        </div></div>`;
      }).join("") || `<div class="card"><h3>Messaging unlocks only after mutual acceptance.</h3><p class="muted">Accept a request or discover a new connection first.</p></div>`}
    `;
  }

  function renderChat(connId) {
    const cur = me();
    const c = data.connections.find(x => x.id === connId);
    if (!c || c.status !== "ACCEPTED") { ui.chatConnId = null; return render(); }
    const other = userById(c.userA === cur.id ? c.userB : c.userA);
    const msgs = data.messages.filter(m => m.connectionId === connId).sort((a, b) => a.ts - b.ts);

    appEl.innerHTML = `
      <div class="card">
        <div class="row between">
          <button class="link" onclick="closeChat()">← Back</button>
          <div class="row"><div class="avatar">${initials(other.name)}</div><div><h3>${esc(other.name)}</h3><div class="muted small">${esc(other.category)}</div></div></div>
          <div class="row" style="gap:4px">
            <button class="link" onclick="openReportModal('USER','${other.id}','${esc(other.name)}')">Report</button>
            <button class="link danger" onclick="blockUser('${other.id}')">Block</button>
          </div>
        </div>
      </div>
      <div class="card peach"><div class="row between"><span class="small"><strong>Daily starter:</strong> ${esc(starter())}</span><button class="link" onclick="useStarter()">Use</button></div></div>
      <div id="chat-box" class="chat-box">
        ${msgs.map(m => `
          <div class="bubble ${m.senderId === cur.id ? "mine" : ""}">
            ${m.type === "VOICE" ? `<div class="sage-text small">Voice message (0:12)</div>` : ""}
            <div>${esc(m.content)}</div>
            ${m.warn ? `<div class="warn-inline">Safety warning: ${esc(m.warn)}</div>` : ""}
          </div>
        `).join("") || `<p class="muted">No messages yet. Say hello!</p>`}
      </div>
      <form class="row" onsubmit="handleSendMsg(event,'${connId}')">
        <button type="button" onclick="sendVoiceNote('${connId}')" aria-label="Send voice note">Voice</button>
        <input id="chat-input" placeholder="Write a kind message... (try 'send OTP' to test warning)" autocomplete="off" />
        <button type="submit" class="primary">Send</button>
      </form>
    `;
    const box = document.getElementById("chat-box");
    if (box) box.scrollTop = box.scrollHeight;
  }

  // ---------------- Stories ----------------
  function renderStories() {
    const list = data.stories.filter(s => s.status === "PUBLISHED" && (!ui.storyTheme || s.theme === ui.storyTheme));
    appEl.innerHTML = `
      <div class="row between">
        <h1>Stories Across Generations</h1>
        <button class="primary" onclick="openStoryModal()">+ Write Story</button>
      </div>
      <div class="row wrap">
        ${["", ...CATALOG.storyThemes].map(t => `<button class="chip ${ui.storyTheme === t ? "active" : ""}" onclick="setStoryTheme('${esc(t)}')">${t || "All themes"}</button>`).join("")}
      </div>
      <div class="cards-grid">
        ${list.map(s => `
          <div class="card">
            <div class="row between"><span class="pill">${esc(s.theme)}</span><span class="muted small">${esc(s.authorCategory)}</span></div>
            <h3>${esc(s.title)}</h3>
            <p>${esc(s.body)}</p>
            <div class="row between">
              <span class="muted small">By ${esc(s.authorName)}</span>
              <button class="link" onclick="openReportModal('STORY','${s.id}','story')">Report</button>
            </div>
          </div>
        `).join("") || `<div class="card">No stories in this theme yet.</div>`}
      </div>
    `;
  }

  // ---------------- Profile & Preferences ----------------
  function renderProfile() {
    const cur = me();
    const myP = data.prefs[cur.id] || { interests: [], purposes: [], availability: [], languages: ["English"], style: "Text & Voice" };
    const prefChips = (key, options) => options.map(opt => `
      <button type="button" class="chip ${myP[key].includes(opt) ? "active" : ""}" onclick="toggleMyPref('${key}','${esc(opt)}')">${esc(opt)}</button>
    `).join("");

    appEl.innerHTML = `
      <h1>Profile &amp; Safety</h1>
      <div class="card sage">
        <div class="row">
          <div class="avatar lg">${initials(cur.name)}</div>
          <div><h2>${esc(cur.name)}</h2><div class="muted">${esc(cur.category)} • Age ${cur.age} • <span class="sage-text">Verified</span></div></div>
        </div>
      </div>
      <form class="card" onsubmit="handleSaveProfile(event)">
        <h3>Edit Profile &amp; Privacy</h3>
        <label class="field">Bio<textarea id="pr-bio">${esc(cur.bio)}</textarea></label>
        <label class="field">City / general area<input id="pr-area" value="${esc(cur.area)}" /></label>
        <label class="toggle-row"><span>Show my age</span><input id="pr-age" type="checkbox" ${cur.showAge ? "checked" : ""} /></label>
        <label class="toggle-row"><span>Show general area</span><input id="pr-showarea" type="checkbox" ${cur.showArea ? "checked" : ""} /></label>
        <label class="toggle-row"><span>Allow friend suggestions</span><input id="pr-friends" type="checkbox" ${cur.allowFriends ? "checked" : ""} /></label>
        <button class="primary" type="submit">Save Profile</button>
      </form>
      <div class="card">
        <h3>Matching Preferences (updates Discover live)</h3>
        <div><strong>Interests</strong><div class="row wrap" style="margin-top:6px">${prefChips("interests", CATALOG.interests)}</div></div>
        <div><strong>Purposes</strong><div class="row wrap" style="margin-top:6px">${prefChips("purposes", CATALOG.purposes)}</div></div>
        <div><strong>Availability</strong><div class="row wrap" style="margin-top:6px">${prefChips("availability", CATALOG.availability)}</div></div>
        <div><strong>Languages</strong><div class="row wrap" style="margin-top:6px">${prefChips("languages", CATALOG.languages)}</div></div>
      </div>
      <div class="card">
        <h3>Safety Centre</h3>
        <p class="muted">• Never share OTPs, passwords, bank/UPI details, or send money.</p>
        <p class="muted">• Keep chats inside CareConnect until you feel completely safe.</p>
        <p class="muted">• Report or block any profile or message in one tap.</p>
      </div>
      <div class="grid-3">
        <button onclick="logout()">Log Out / Switch User</button>
        <button onclick="resetDemoData()">Reset Demo Data</button>
        <button class="danger" onclick="confirmDeleteAccount()">Delete Account</button>
      </div>
    `;
  }

  // ---------------- Admin Console ----------------
  function renderAdmin() {
    let body = "";
    if (ui.adminTab === "reports") {
      body = data.reports.map(r => `
        <div class="card">
          <div class="row between"><span class="pill ${r.status === "OPEN" ? "peach" : ""}">${esc(r.targetType)} • ${esc(r.status)}</span></div>
          <h3>${esc(r.reason)}</h3>
          <p class="muted small">Target: ${esc(r.targetId)}</p>
          ${r.status !== "RESOLVED" ? `<button class="primary" onclick="resolveReport('${r.id}')">Mark Resolved</button>` : `<span class="sage-text small">Action: ${esc(r.actionTaken)}</span>`}
        </div>
      `).join("") || `<div class="card">No reports in the queue.</div>`;
    } else if (ui.adminTab === "mentors") {
      body = data.mentors.map(m => {
        const u = userById(m.userId);
        return `<div class="card">
          <div class="row between"><h3>${esc(u?.name || m.userId)}</h3><span class="pill">${esc(m.status)}</span></div>
          <p class="muted small">${esc(m.expertise.join(", "))}</p>
          <div class="grid-2">
            <button class="primary" onclick="verifyMentor('${m.userId}','APPROVED')">Approve</button>
            <button class="danger" onclick="verifyMentor('${m.userId}','REJECTED')">Reject</button>
          </div>
        </div>`;
      }).join("");
    } else if (ui.adminTab === "users") {
      body = data.users.filter(u => u.category !== "ADMIN").map(u => `
        <div class="card">
          <div class="row between">
            <div><h3>${esc(u.name)}</h3><div class="muted small">${esc(u.category)} • ${esc(u.status)}</div></div>
            <button class="${u.status === "ACTIVE" ? "danger" : "primary"}" onclick="toggleSuspend('${u.id}')">${u.status === "ACTIVE" ? "Suspend" : "Reactivate"}</button>
          </div>
        </div>
      `).join("");
    } else {
      body = data.stories.map(s => `
        <div class="card">
          <h3>${esc(s.title)}</h3>
          <div class="muted small">By ${esc(s.authorName)} • ${esc(s.status)}</div>
          <div class="grid-3">
            <button class="primary" onclick="moderateStory('${s.id}','PUBLISHED')">Publish</button>
            <button onclick="moderateStory('${s.id}','HIDDEN')">Hide</button>
            <button class="danger" onclick="moderateStory('${s.id}','REMOVED')">Remove</button>
          </div>
        </div>
      `).join("");
    }
    appEl.innerHTML = `
      <h1>Admin Moderation Console</h1>
      <div class="seg">
        ${[["reports", "Reports"], ["mentors", "Mentors"], ["users", "Users"], ["stories", "Stories"]].map(([id, lbl]) => `
          <button class="${ui.adminTab === id ? "active" : ""}" onclick="setAdminTab('${id}')">${lbl}</button>
        `).join("")}
      </div>
      <div class="cards-grid">${body}</div>
    `;
  }

  // ---------------- Event Handlers ----------------
  window.setAuthMode = m => { ui.authMode = m; render(); };
  window.setDraftField = (k, v) => { captureSignupInputs(); ui.signupDraft[k] = v; render(); };
  window.toggleDraftChip = (k, v) => {
    captureSignupInputs();
    const arr = ui.signupDraft[k];
    ui.signupDraft[k] = arr.includes(v) ? arr.filter(x => x !== v) : [...arr, v];
    render();
  };
  function captureSignupInputs() {
    const val = id => document.getElementById(id)?.value;
    if (val("su-name") !== undefined) ui.signupDraft.name = val("su-name");
    if (val("su-dob") !== undefined) ui.signupDraft.dob = val("su-dob");
    if (val("su-email") !== undefined) ui.signupDraft.email = val("su-email");
    if (val("su-phone") !== undefined) ui.signupDraft.phone = val("su-phone");
    if (val("su-area") !== undefined) ui.signupDraft.area = val("su-area");
    if (val("su-bio") !== undefined) ui.signupDraft.bio = val("su-bio");
    if (val("su-exp") !== undefined) ui.signupDraft.expertise = val("su-exp");
  }
  window.handleSignup = e => {
    e.preventDefault();
    captureSignupInputs();
    const d = ui.signupDraft;
    if (!d.name.trim()) return toast("Enter your full name.");
    const age = calcAge(d.dob);
    if (age === null || age < 18) return toast("CareConnect direct connections require users to be 18+.");
    if (!isValidEmail(d.email)) return toast("Enter a valid email address.");
    if (!isValidPhone(d.phone)) return toast("Enter a valid 10-digit mobile number.");
    if (data.users.some(u => u.email.toLowerCase() === d.email.trim().toLowerCase())) return toast("That email is already registered.");
    ui.pendingSignup = { ...d, age };
    ui.authMode = "otp";
    render();
  };
  window.handleVerifyOtp = e => {
    e.preventDefault();
    const code = (document.getElementById("otp-input")?.value || "").trim();
    if (code !== DEMO_OTP) return toast("Invalid or expired OTP. Use demo code 123456.");
    const d = ui.pendingSignup;
    const id = uid("u");
    data.users.push({
      id, name: d.name.trim(), email: d.email.trim(), phone: d.phone.trim(),
      category: d.category, age: d.age, dob: d.dob,
      area: d.area.trim() || "India",
      bio: d.bio.trim() || "Looking forward to meaningful intergenerational conversations.",
      verified: true, status: "ACTIVE", showAge: true, showArea: true, allowFriends: true
    });
    data.prefs[id] = {
      interests: d.interests.length ? d.interests : ["Music", "Reading"],
      purposes: d.purposes.length ? d.purposes : ["Companionship", "Conversation"],
      traits: ["Warm", "Calm"],
      style: "Text & Voice",
      availability: d.availability.length ? d.availability : ["Evenings"],
      languages: d.languages.length ? d.languages : ["English"]
    };
    if (d.category === "MENTOR") {
      data.mentors.push({
        userId: id,
        expertise: (d.expertise || "Life Guidance").split(",").map(x => x.trim()).filter(Boolean),
        experience: d.bio.trim() || "Experienced mentor.",
        education: "Pending admin verification",
        status: "PENDING"
      });
    }
    ui.pendingSignup = null;
    ui.authMode = "welcome";
    saveData();
    loginAs(id);
    toast("Account created and verified!");
  };
  window.handleLogin = e => {
    e.preventDefault();
    const email = (document.getElementById("login-email")?.value || "").trim().toLowerCase();
    const u = data.users.find(x => x.email.toLowerCase() === email);
    if (!u) return toast("No account found for that email.");
    loginAs(u.id);
  };
  window.loginAs = id => {
    const u = userById(id);
    if (!u) return;
    if (u.status === "SUSPENDED") return toast("This account is suspended. Contact moderation.");
    ui.meId = id;
    sessionStorage.setItem("cc_me", id);
    ui.chatConnId = null;
    ui.tab = u.category === "ADMIN" ? "admin" : "home";
    render();
    toast(`Signed in as ${u.name}`);
  };
  window.logout = () => {
    ui.meId = null;
    ui.chatConnId = null;
    sessionStorage.removeItem("cc_me");
    ui.authMode = "welcome";
    render();
  };
  window.goTab = t => { ui.tab = t; ui.chatConnId = null; render(); };
  window.goDiscover = m => { ui.discoverMode = m; ui.tab = "discover"; ui.chatConnId = null; render(); };
  window.setDiscoverMode = m => { ui.discoverMode = m; render(); };
  window.setInterestFilter = t => { ui.interestFilter = t; render(); };
  window.setSearch = v => { ui.searchQuery = v; renderDiscover(); const el = appEl.querySelector('input[placeholder="Search..."]'); if (el) { el.focus(); el.setSelectionRange(v.length, v.length); } };
  window.setConnTab = t => { ui.connTab = t; render(); };
  window.setStoryTheme = t => { ui.storyTheme = t; render(); };
  window.setAdminTab = t => { ui.adminTab = t; render(); };
  window.openChat = id => { ui.chatConnId = id; render(); };
  window.closeChat = () => { ui.chatConnId = null; render(); };

  window.sendConnReq = toId => {
    if (isBlocked(ui.meId, toId)) return toast("Cannot connect with a blocked user.");
    data.connections.push({ id: uid("c"), userA: ui.meId, userB: toId, requestedBy: ui.meId, status: "PENDING", requestedAt: Date.now(), acceptedAt: null, favs: [] });
    saveData(); toast("Connection request sent."); render();
  };
  window.respondConn = (id, accept) => {
    const c = data.connections.find(x => x.id === id);
    if (!c || c.status !== "PENDING" || c.requestedBy === ui.meId) return;
    c.status = accept ? "ACCEPTED" : "DECLINED";
    if (accept) c.acceptedAt = Date.now();
    saveData(); toast(accept ? "Connected! Messaging unlocked." : "Request declined."); render();
  };
  window.removeConn = id => {
    const c = data.connections.find(x => x.id === id);
    if (!c) return;
    c.status = "REMOVED";
    if (ui.chatConnId === id) ui.chatConnId = null;
    saveData(); toast("Connection removed."); render();
  };
  window.toggleFav = id => {
    const c = data.connections.find(x => x.id === id);
    if (!c || c.status !== "ACCEPTED") return;
    c.favs = c.favs.includes(ui.meId) ? c.favs.filter(x => x !== ui.meId) : [...c.favs, ui.meId];
    saveData(); render();
  };

  window.useStarter = () => { const el = document.getElementById("chat-input"); if (el) { el.value = starter(); el.focus(); } };
  window.sendVoiceNote = connId => {
    const c = data.connections.find(x => x.id === connId);
    if (!c || c.status !== "ACCEPTED") return toast("Messaging locked until accepted.");
    data.messages.push({ id: uid("m"), connectionId: connId, senderId: ui.meId, type: "VOICE", content: "Voice note recorded", ts: Date.now(), warn: null });
    saveData(); render();
  };
  window.handleSendMsg = (e, connId) => {
    e.preventDefault();
    const c = data.connections.find(x => x.id === connId);
    if (!c || c.status !== "ACCEPTED") return toast("Messaging locked until accepted.");
    if (isBlocked(c.userA, c.userB)) return toast("Messaging unavailable for blocked users.");
    const el = document.getElementById("chat-input");
    const content = (el?.value || "").trim();
    if (!content) return;
    const warn = detectScam(content);
    data.messages.push({ id: uid("m"), connectionId: connId, senderId: ui.meId, type: "TEXT", content, ts: Date.now(), warn });
    saveData();
    if (warn) toast(`Safety warning: ${warn}`);
    render();
  };

  window.blockUser = targetId => {
    if (!isBlocked(ui.meId, targetId)) data.blocks.push({ blockerId: ui.meId, blockedId: targetId, ts: Date.now() });
    data.connections.forEach(c => {
      if ((c.userA === ui.meId && c.userB === targetId) || (c.userB === ui.meId && c.userA === targetId)) {
        if (["PENDING", "ACCEPTED"].includes(c.status)) c.status = "REMOVED";
      }
    });
    ui.chatConnId = null;
    saveData(); toast("User blocked. They can no longer find, request, or message you."); render();
  };

  window.openReportModal = (targetType, targetId, label) => {
    openModal(`
      <h2>Report ${esc(label)}</h2>
      <p class="muted">Select a reason for our moderation team to review:</p>
      <form class="stack" onsubmit="submitReport(event,'${targetType}','${targetId}')">
        ${CATALOG.reportReasons.map((r, i) => `
          <label class="toggle-row" style="justify-content:flex-start">
            <input type="radio" name="reason" value="${esc(r)}" ${i === 0 ? "checked" : ""} style="width:20px;min-height:20px" />
            <span>${esc(r)}</span>
          </label>
        `).join("")}
        <div class="grid-2"><button type="button" onclick="closeModal()">Cancel</button><button type="submit" class="primary">Submit Report</button></div>
      </form>
    `);
  };
  window.closeModal = closeModal;
  window.submitReport = (e, targetType, targetId) => {
    e.preventDefault();
    const reason = e.target.reason.value;
    data.reports.unshift({ id: uid("r"), reporterId: ui.meId, targetType, targetId, reason, status: "OPEN", actionTaken: null, ts: Date.now() });
    saveData(); closeModal(); toast("Report submitted to moderation team.");
  };

  window.openMentorModal = mentorId => {
    const m = userById(mentorId);
    openModal(`
      <h2>Request Mentorship</h2>
      <p class="muted">To: <strong>${esc(m?.name || "")}</strong></p>
      <form class="stack" onsubmit="submitMentorReq(event,'${mentorId}')">
        <label class="field">What guidance are you seeking?<textarea id="mr-goal" required placeholder="e.g. Career planning for final-year engineering"></textarea></label>
        <div class="grid-2"><button type="button" onclick="closeModal()">Cancel</button><button type="submit" class="primary">Send Request</button></div>
      </form>
    `);
  };
  window.submitMentorReq = (e, mentorId) => {
    e.preventDefault();
    const goal = (document.getElementById("mr-goal")?.value || "").trim();
    if (!goal) return;
    data.mentorshipRequests.push({ id: uid("mr"), mentorId, menteeId: ui.meId, goal, status: "PENDING", ts: Date.now() });
    saveData(); closeModal(); toast("Mentorship request sent."); render();
  };
  window.respondMentor = (reqId, accept) => {
    const r = data.mentorshipRequests.find(x => x.id === reqId);
    if (!r || r.mentorId !== ui.meId) return;
    r.status = accept ? "ACCEPTED" : "DECLINED";
    saveData(); toast(accept ? "Mentorship accepted." : "Mentorship declined."); render();
  };

  window.openStoryModal = () => {
    openModal(`
      <h2>Share a Story Across Generations</h2>
      <form class="stack" onsubmit="submitStory(event)">
        <label class="field">Title<input id="st-title" required placeholder="A memory worth sharing" /></label>
        <label class="field">Theme<select id="st-theme">${CATALOG.storyThemes.map(t => `<option value="${esc(t)}">${esc(t)}</option>`).join("")}</select></label>
        <label class="field">Your story<textarea id="st-body" required placeholder="Share your experience or lesson..."></textarea></label>
        <div class="grid-2"><button type="button" onclick="closeModal()">Cancel</button><button type="submit" class="primary">Publish Story</button></div>
      </form>
    `);
  };
  window.submitStory = e => {
    e.preventDefault();
    const cur = me();
    const title = document.getElementById("st-title").value.trim();
    const theme = document.getElementById("st-theme").value;
    const body = document.getElementById("st-body").value.trim();
    if (!title || !body) return;
    data.stories.unshift({ id: uid("s"), authorId: cur.id, authorName: cur.name, authorCategory: cur.category, theme, title, body, status: "PUBLISHED", ts: Date.now() });
    saveData(); closeModal(); toast("Story shared across generations!"); render();
  };

  window.handleSaveProfile = e => {
    e.preventDefault();
    const cur = me();
    cur.bio = document.getElementById("pr-bio").value.trim();
    cur.area = document.getElementById("pr-area").value.trim();
    cur.showAge = document.getElementById("pr-age").checked;
    cur.showArea = document.getElementById("pr-showarea").checked;
    cur.allowFriends = document.getElementById("pr-friends").checked;
    saveData(); toast("Profile updated."); render();
  };
  window.toggleMyPref = (key, val) => {
    const p = data.prefs[ui.meId] || { interests: [], purposes: [], availability: [], languages: ["English"], style: "Text & Voice" };
    p[key] = p[key].includes(val) ? p[key].filter(x => x !== val) : [...p[key], val];
    data.prefs[ui.meId] = p;
    saveData(); render();
  };
  window.resetDemoData = () => {
    localStorage.removeItem(STORAGE_KEY);
    data = seedState();
    ui.meId = null; ui.chatConnId = null;
    sessionStorage.removeItem("cc_me");
    toast("Demo data reset."); render();
  };
  window.confirmDeleteAccount = () => {
    openModal(`
      <h2>Delete Account?</h2>
      <p class="muted">This permanently removes your profile, connections, messages, and stories from this browser.</p>
      <div class="grid-2"><button onclick="closeModal()">Cancel</button><button class="danger" onclick="deleteAccount()">Delete</button></div>
    `);
  };
  window.deleteAccount = () => {
    const id = ui.meId;
    const removedConns = new Set(data.connections.filter(c => c.userA === id || c.userB === id).map(c => c.id));
    data.users = data.users.filter(u => u.id !== id);
    delete data.prefs[id];
    data.connections = data.connections.filter(c => !removedConns.has(c.id));
    data.messages = data.messages.filter(m => !removedConns.has(m.connectionId) && m.senderId !== id);
    data.stories = data.stories.filter(s => s.authorId !== id);
    data.blocks = data.blocks.filter(b => b.blockerId !== id && b.blockedId !== id);
    saveData(); closeModal(); logout(); toast("Account deleted.");
  };

  window.resolveReport = id => {
    const r = data.reports.find(x => x.id === id);
    if (!r) return;
    r.status = "RESOLVED"; r.actionTaken = "Reviewed and resolved by admin";
    saveData(); toast("Report resolved."); render();
  };
  window.verifyMentor = (userId, status) => {
    const m = data.mentors.find(x => x.userId === userId);
    if (!m) return;
    m.status = status; saveData(); toast(`Mentor ${status.toLowerCase()}.`); render();
  };
  window.toggleSuspend = userId => {
    const u = userById(userId);
    if (!u) return;
    u.status = u.status === "ACTIVE" ? "SUSPENDED" : "ACTIVE";
    saveData(); toast(`${u.name} is now ${u.status}.`); render();
  };
  window.moderateStory = (storyId, status) => {
    const s = data.stories.find(x => x.id === storyId);
    if (!s) return;
    s.status = status; saveData(); toast(`Story set to ${status}.`); render();
  };

  document.querySelectorAll(".nav-btn").forEach(btn => {
    btn.addEventListener("click", () => goTab(btn.dataset.tab));
  });
  document.getElementById("sidebar-logout").addEventListener("click", logout);

  render();
}
