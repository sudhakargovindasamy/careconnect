import { useEffect, useRef, useState } from "react";
import { api } from "./api.js";

const STARTERS = [
  "What song instantly takes you back to your happiest memory?",
  "What small habit has made your mornings better lately?",
  "If you could teach one skill in 10 minutes, what would it be?",
  "What is a simple recipe or meal that reminds you of home?"
];

const INTEREST_OPTIONS = ["Music", "Gardening", "Cooking", "Reading", "Walking", "History", "Chess", "Technology", "Art", "Travel", "Sharing Experiences", "Learning Life Experiences"];
const PURPOSE_OPTIONS = ["Companionship", "Conversation", "Guidance", "Hobby Sharing", "Friendship", "Storytelling"];
const AVAILABILITY_OPTIONS = ["Mornings", "Afternoons", "Evenings", "Weekends"];
const LANGUAGE_OPTIONS = ["English", "Tamil", "Hindi", "Telugu", "Malayalam", "Kannada"];
const STYLE_OPTIONS = ["Text", "Voice notes", "Text & Voice", "Slow & thoughtful"];

const initials = (name = "") =>
  name.split(" ").filter(Boolean).slice(0, 2).map((w) => w[0].toUpperCase()).join("");

const avatarClass = (id = "") => {
  let h = 0;
  for (let i = 0; i < id.length; i++) h = (h * 31 + id.charCodeAt(i)) % 6;
  return `av-${h}`;
};

function MobileIcon({ name }) {
  const props = { width: 23, height: 23, viewBox: "0 0 24 24", fill: "none", stroke: "currentColor", strokeWidth: 2, strokeLinecap: "round", strokeLinejoin: "round", "aria-hidden": true };
  if (name === "home") return <svg {...props}><path d="M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-7h-6v7H4a1 1 0 0 1-1-1z" /></svg>;
  if (name === "discover") return <svg {...props}><circle cx="11" cy="11" r="7" /><path d="M21 21l-4.35-4.35" /></svg>;
  if (name === "stories") return <svg {...props}><rect x="3" y="3" width="18" height="18" rx="5" /><path d="M12 8v8M8 12h8" /></svg>;
  if (name === "messages") return <svg {...props}><path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" /></svg>;
  if (name === "bell") return <svg {...props}><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9" /><path d="M13.73 21a2 2 0 0 1-3.46 0" /></svg>;
  return null;
}

function EmblemSvg({ size = 32, style }) {
  return (
    <svg width={size} height={size} viewBox="0 0 32 32" fill="none" aria-hidden="true" style={style}>
      <rect width="32" height="32" rx="8" fill="#2F5241" />
      <path d="M9 17.5C9 13.6 11.9 10.5 15.6 10.5C17.4 10.5 19.1 11.2 20.3 12.5" stroke="#F7F4EE" strokeWidth="2.2" strokeLinecap="round" />
      <path d="M23 14.5C23 18.4 20.1 21.5 16.4 21.5C14.6 21.5 12.9 20.8 11.7 19.5" stroke="#E5B69C" strokeWidth="2.2" strokeLinecap="round" />
    </svg>
  );
}

function BrandMark({ logoRef, hideEmblem = false }) {
  return (
    <div className="brand-lockup">
      <div
        ref={logoRef}
        style={{ display: "flex", opacity: hideEmblem ? 0 : 1, transition: "opacity 0.2s ease" }}
      >
        <EmblemSvg size={32} />
      </div>
      <div>
        <div className="brand-word">CareConnect</div>
        <div className="brand-tag">Intergenerational Network</div>
      </div>
    </div>
  );
}

function IntroSplash({ targetRef, onDockStart, onDone }) {
  const [stage, setStage] = useState("hold"); // hold | dock
  const [flyRect, setFlyRect] = useState(null);
  const emblemRef = useRef(null);
  const dockingRef = useRef(false);

  const startDock = () => {
    if (dockingRef.current) return;
    dockingRef.current = true;
    const src = emblemRef.current?.getBoundingClientRect();
    const dst = targetRef.current?.getBoundingClientRect();
    if (!src || !dst || src.width === 0) {
      setStage("dock");
      onDockStart?.();
      setTimeout(onDone, 500);
      return;
    }

    // Pin flying emblem at exact starting pixel before transitioning to header slot
    setFlyRect({
      position: "fixed",
      left: src.left,
      top: src.top,
      width: src.width,
      height: src.height,
      margin: 0,
      zIndex: 110,
      transition: "none"
    });
    setStage("dock");
    onDockStart?.();

    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        setFlyRect({
          position: "fixed",
          left: dst.left,
          top: dst.top,
          width: dst.width,
          height: dst.height,
          margin: 0,
          zIndex: 110,
          transition: "left 0.8s cubic-bezier(0.22, 1, 0.36, 1), top 0.8s cubic-bezier(0.22, 1, 0.36, 1), width 0.8s cubic-bezier(0.22, 1, 0.36, 1), height 0.8s cubic-bezier(0.22, 1, 0.36, 1)"
        });
      });
    });

    setTimeout(onDone, 860);
  };

  useEffect(() => {
    const t = setTimeout(startDock, 1150);
    return () => clearTimeout(t);
  }, []);

  return (
    <div
      className={`splash-screen ${stage === "dock" ? "docking" : ""}`}
      onClick={startDock}
      role="button"
      tabIndex={0}
      onKeyDown={startDock}
      aria-label="Skip intro"
    >
      <div
        ref={emblemRef}
        className={`splash-emblem ${stage === "dock" ? "docking" : ""}`}
        style={flyRect || undefined}
      >
        <EmblemSvg size="100%" style={{ display: "block", width: "100%", height: "100%" }} />
      </div>
      <div className={`splash-copy ${stage === "dock" ? "fade" : ""}`}>
        <div className="splash-title">CareConnect</div>
        <div className="splash-sub">Connecting Generations. Creating Belonging.</div>
      </div>
    </div>
  );
}

export default function App() {
  const [showIntro, setShowIntro] = useState(true);
  const [introDocking, setIntroDocking] = useState(false);
  const headerLogoRef = useRef(null);
  const [authTab, setAuthTab] = useState("signin"); // signin | signup
  const [authError, setAuthError] = useState("");
  const [authBusy, setAuthBusy] = useState(false);
  const [showPw, setShowPw] = useState(false);
  const [loginEmail, setLoginEmail] = useState("");
  const [loginPassword, setLoginPassword] = useState("");
  const [signupForm, setSignupForm] = useState({
    name: "", email: "", password: "", dob: "1998-05-15",
    category: "YOUNG", area: "", bio: "", interests: ["Music", "Gardening"]
  });

  const [users, setUsers] = useState([]);
  const [me, setMe] = useState(null);
  const [tab, setTab] = useState("home");
  const [matches, setMatches] = useState([]);
  const [mentors, setMentors] = useState([]);
  const [connections, setConnections] = useState([]);
  const [stories, setStories] = useState([]);
  const [reports, setReports] = useState([]);
  const [activeChat, setActiveChat] = useState(null);
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState("");
  const [storyTitle, setStoryTitle] = useState("");
  const [storyBody, setStoryBody] = useState("");
  const [storyTheme, setStoryTheme] = useState("Life Lesson");
  const [profileForm, setProfileForm] = useState(null);
  const [profileBusy, setProfileBusy] = useState(false);
  const [pwForm, setPwForm] = useState({ currentPassword: "", newPassword: "" });
  const [pwMsg, setPwMsg] = useState({ error: "", ok: "" });
  const [toast, setToast] = useState("");

  const notify = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(""), 3200);
  };

  const userById = (id) => users.find((u) => u.id === id);
  const [starterIdx, setStarterIdx] = useState(() => Math.floor(Date.now() / 86400000) % STARTERS.length);
  const starter = STARTERS[starterIdx];
  const todayLabel = new Date().toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long" });

  useEffect(() => {
    api.users().then(setUsers).catch(() => notify("Unable to reach CareConnect right now."));
    api.mentors().then(setMentors).catch(() => {});
    api.stories().then(setStories).catch(() => {});
  }, []);

  const refreshUserData = async (u) => {
    if (!u) return;
    const [m, c, s, r, allU, pd] = await Promise.all([
      api.matches(u.id),
      api.connections(u.id),
      api.stories(),
      api.reports(),
      api.users(),
      api.profile(u.id).catch(() => null)
    ]);
    setMatches(m);
    setConnections(c);
    setStories(s);
    setReports(r);
    setUsers(allU);
    if (pd) {
      setMe(pd.user);
      setProfileForm({
        name: pd.user.name,
        age: pd.user.age,
        area: pd.user.area || "",
        bio: pd.user.bio || "",
        interests: pd.interests || [],
        purposes: pd.purposes || [],
        traits: pd.traits || [],
        style: pd.style || "Text & Voice",
        availability: pd.availability || [],
        languages: pd.languages || ["English"]
      });
    }
  };

  const login = async (u) => {
    if (u.status === "SUSPENDED") return notify("This account is suspended.");
    setMe(u);
    setActiveChat(null);
    setTab(u.category === "ADMIN" ? "admin" : "home");
    await refreshUserData(u);
    notify(`Signed in as ${u.name}`);
  };

  const openChat = async (connId) => {
    setActiveChat(connId);
    setMessages(await api.messages(connId));
  };

  const sendMsg = async (e) => {
    e.preventDefault();
    if (!draft.trim() || !activeChat) return;
    try {
      const msg = await api.sendMessage(activeChat, me.id, draft);
      setDraft("");
      setMessages(await api.messages(activeChat));
      if (msg.scamWarning) notify(`Safety warning: ${msg.scamWarning}`);
    } catch (err) {
      notify(err.message);
    }
  };

  const handleSignIn = async (e) => {
    e.preventDefault();
    setAuthError("");
    setAuthBusy(true);
    try {
      const user = await api.login(loginEmail, loginPassword);
      await login(user);
    } catch (err) {
      setAuthError(err.message);
    } finally {
      setAuthBusy(false);
    }
  };

  const handleSignUp = async (e) => {
    e.preventDefault();
    setAuthError("");
    setAuthBusy(true);
    try {
      const user = await api.signup(signupForm);
      await login(user);
      notify("Welcome to CareConnect! Your account is ready.");
    } catch (err) {
      setAuthError(err.message);
    } finally {
      setAuthBusy(false);
    }
  };

  const quickDemoLogin = async (email) => {
    setAuthError("");
    setLoginEmail(email);
    setLoginPassword("demo123");
    setAuthTab("signin");
    setAuthBusy(true);
    try {
      const user = await api.login(email, "demo123");
      await login(user);
    } catch (err) {
      setAuthError(err.message);
    } finally {
      setAuthBusy(false);
    }
  };

  // ---------------- Intro Splash + Entry / Auth Screen ----------------
  if (!me) {
    return (
      <>
        {showIntro && (
          <IntroSplash
            targetRef={headerLogoRef}
            onDockStart={() => setIntroDocking(true)}
            onDone={() => { setShowIntro(false); setIntroDocking(false); }}
          />
        )}
        <div className="entry-shell">
          <header className="entry-top">
            <BrandMark logoRef={headerLogoRef} hideEmblem={showIntro && !introDocking ? true : showIntro} />
          </header>

          <section className="entry-grid">
            <div>
              <h1 className="entry-headline">Two generations. One meaningful connection.</h1>
              <p className="entry-copy">
                A safety-first platform connecting older adults, young people, and verified mentors
                through shared interests, lived wisdom, and mutual consent.
              </p>
              <div className="entry-pillars">
                <div>
                  <strong>Compatibility First</strong>
                  <span>Matched on shared interests, purpose, language, and availability.</span>
                </div>
                <div>
                  <strong>Mutual Consent</strong>
                  <span>Private messaging unlocks only after both people accept.</span>
                </div>
                <div>
                  <strong>Active Safety</strong>
                  <span>Real-time anti-scam screening, one-tap block, and moderation.</span>
                </div>
              </div>
            </div>

            <div className="entry-panel">
              <div className="auth-tabs" role="tablist" aria-label="Authentication">
                <button
                  type="button" role="tab" aria-selected={authTab === "signin"}
                  className={`auth-tab ${authTab === "signin" ? "active" : ""}`}
                  onClick={() => { setAuthTab("signin"); setAuthError(""); }}
                >Sign In</button>
                <button
                  type="button" role="tab" aria-selected={authTab === "signup"}
                  className={`auth-tab ${authTab === "signup" ? "active" : ""}`}
                  onClick={() => { setAuthTab("signup"); setAuthError(""); }}
                >Create Account</button>
              </div>

              {authError && <div className="form-error" style={{ marginBottom: 14 }}>{authError}</div>}

              {authTab === "signin" ? (
                <form className="form-stack" onSubmit={handleSignIn}>
                  <label className="field">
                    Email address
                    <input
                      type="email" required placeholder="you@example.com"
                      value={loginEmail} onChange={(e) => setLoginEmail(e.target.value)}
                    />
                  </label>
                  <label className="field">
                    Password
                    <div className="pw-wrap">
                      <input
                        type={showPw ? "text" : "password"} required placeholder="Enter password"
                        value={loginPassword} onChange={(e) => setLoginPassword(e.target.value)}
                      />
                      <button type="button" className="pw-toggle" onClick={() => setShowPw(!showPw)}>
                        {showPw ? "Hide" : "Show"}
                      </button>
                    </div>
                  </label>
                  <button type="submit" className="primary" disabled={authBusy}>
                    {authBusy ? "Signing in…" : "Sign In"}
                  </button>

                  <div className="demo-divider">Quick demo sign-in (password: demo123)</div>
                  <div className="demo-pills">
                    <button type="button" className="demo-pill" onClick={() => quickDemoLogin("meera@example.com")}>Meera (Elderly)</button>
                    <button type="button" className="demo-pill" onClick={() => quickDemoLogin("arjun@example.com")}>Arjun (Young)</button>
                    <button type="button" className="demo-pill" onClick={() => quickDemoLogin("ananya.rao@example.com")}>Dr. Rao (Mentor)</button>
                    <button type="button" className="demo-pill" onClick={() => quickDemoLogin("admin@careconnect.org")}>Admin</button>
                  </div>
                </form>
              ) : (
                <form className="form-stack" onSubmit={handleSignUp}>
                  <div className="field">
                    I am joining as
                    <div className="role-grid">
                      {[["ELDERLY", "Elderly"], ["YOUNG", "Young Adult"], ["MENTOR", "Mentor"]].map(([val, lbl]) => (
                        <button
                          key={val} type="button"
                          className={`role-btn ${signupForm.category === val ? "active" : ""}`}
                          onClick={() => setSignupForm({ ...signupForm, category: val })}
                        >{lbl}</button>
                      ))}
                    </div>
                  </div>
                  <div className="grid-2">
                    <label className="field">
                      Full name
                      <input
                        required placeholder="Your name"
                        value={signupForm.name} onChange={(e) => setSignupForm({ ...signupForm, name: e.target.value })}
                      />
                    </label>
                    <label className="field">
                      Date of birth (18+)
                      <input
                        type="date" required
                        value={signupForm.dob} onChange={(e) => setSignupForm({ ...signupForm, dob: e.target.value })}
                      />
                    </label>
                  </div>
                  <label className="field">
                    Email address
                    <input
                      type="email" required placeholder="you@example.com"
                      value={signupForm.email} onChange={(e) => setSignupForm({ ...signupForm, email: e.target.value })}
                    />
                  </label>
                  <div className="grid-2">
                    <label className="field">
                      Password (6+ chars)
                      <input
                        type="password" required minLength={6} placeholder="Create password"
                        value={signupForm.password} onChange={(e) => setSignupForm({ ...signupForm, password: e.target.value })}
                      />
                    </label>
                    <label className="field">
                      City / general area
                      <input
                        placeholder="e.g. Chennai, Adyar"
                        value={signupForm.area} onChange={(e) => setSignupForm({ ...signupForm, area: e.target.value })}
                      />
                    </label>
                  </div>
                  <div className="field">
                    Shared interests
                    <div className="chip-row">
                      {INTEREST_OPTIONS.map((tag) => {
                        const active = signupForm.interests.includes(tag);
                        return (
                          <button
                            key={tag} type="button"
                            className={`interest-chip ${active ? "active" : ""}`}
                            onClick={() => setSignupForm({
                              ...signupForm,
                              interests: active
                                ? signupForm.interests.filter((x) => x !== tag)
                                : [...signupForm.interests, tag]
                            })}
                          >{tag}</button>
                        );
                      })}
                    </div>
                  </div>
                  <button type="submit" className="primary" disabled={authBusy}>
                    {authBusy ? "Creating account…" : "Create Account"}
                  </button>
                </form>
              )}
            </div>
          </section>

          <footer className="entry-foot">
            <span>CareConnect · Connecting Generations. Creating Belonging.</span>
            <span>Safety-first · Mutual consent · 18+</span>
          </footer>

          {toast && <div className="toast" role="status">{toast}</div>}
        </div>
      </>
    );
  }

  const activeConns = connections.filter((c) => c.status === "ACCEPTED");
  const pendingInbound = connections.filter((c) => c.status === "PENDING" && c.requestedBy !== me.id);
  const chatConn = connections.find((c) => c.id === activeChat);
  const chatOther = chatConn ? userById(chatConn.userA === me.id ? chatConn.userB : chatConn.userA) : null;

  const navItems = [
    { id: "home", label: "Overview" },
    { id: "discover", label: "Discover" },
    { id: "connections", label: "Connections", count: pendingInbound.length },
    { id: "messages", label: "Messages", count: activeConns.length },
    { id: "stories", label: "Stories" },
    { id: "profile", label: "Profile" },
    ...(me.category === "ADMIN" ? [{ id: "admin", label: "Moderation", count: reports.length }] : [])
  ];

  return (
    <div className="shell">
      <header className="mobile-topbar" aria-label="Mobile header">
        <button type="button" className="mobile-brand" onClick={() => { setTab("home"); setActiveChat(null); }}>
          <EmblemSvg size={28} />
          <span>CareConnect</span>
        </button>
        <div className="mobile-top-actions">
          <button
            type="button"
            className="mobile-icon-btn"
            aria-label="Connections and requests"
            onClick={() => { setTab("connections"); setActiveChat(null); }}
          >
            <MobileIcon name="bell" />
            {pendingInbound.length > 0 && <span className="mobile-badge">{pendingInbound.length}</span>}
          </button>
          <button
            type="button"
            className="mobile-icon-btn"
            aria-label="Messages"
            onClick={() => { setTab("messages"); setActiveChat(null); }}
          >
            <MobileIcon name="messages" />
            {activeConns.length > 0 && <span className="mobile-badge sage">{activeConns.length}</span>}
          </button>
        </div>
      </header>

      <aside className="sidebar" aria-label="Primary navigation">
        <BrandMark />
        <nav className="side-nav">
          {navItems.map((item) => (
            <button
              key={item.id}
              className={`nav-item ${tab === item.id && !activeChat ? "active" : ""}`}
              onClick={() => { setTab(item.id); setActiveChat(null); }}
            >
              <span>{item.label}</span>
              {item.count > 0 && <span className="nav-count">{item.count}</span>}
            </button>
          ))}
        </nav>

        <div className="sidebar-foot">
          <button
            type="button"
            className="user-chip"
            onClick={() => { setTab("profile"); setActiveChat(null); }}
            style={{ border: "none", background: "transparent", padding: 0, textAlign: "left", cursor: "pointer", width: "100%" }}
          >
            <div className={`avatar sm ${avatarClass(me.id)}`}>{initials(me.name)}</div>
            <div>
              <strong>{me.name}</strong>
              <span>{me.category} · {me.area}</span>
            </div>
          </button>
          <button className="ghost sm" style={{ textAlign: "left" }} onClick={() => { setMe(null); setActiveChat(null); }}>
            Switch account
          </button>
        </div>
      </aside>

      <div className="main-wrap">
        <main className="main">
          {activeChat && chatOther ? (
            <>
              <div className="page-head">
                <div>
                  <button className="ghost sm" style={{ paddingLeft: 0, marginBottom: 4 }} onClick={() => setActiveChat(null)}>
                    ← Back to conversations
                  </button>
                  <h1>{chatOther.name}</h1>
                  <p>{chatOther.category} · {chatOther.area} · Mutual connection active</p>
                </div>
                <div className="row">
                  <button className="sm" onClick={async () => {
                    await api.createReport(me.id, "USER", chatOther.id, "Reported from conversation");
                    await refreshUserData(me);
                    notify("Report sent to moderation queue.");
                  }}>Report</button>
                  <button className="danger sm" onClick={async () => {
                    await api.block(me.id, chatOther.id);
                    setActiveChat(null);
                    await refreshUserData(me);
                    notify("User blocked.");
                  }}>Block</button>
                </div>
              </div>

              <div className="chat-panel">
                <div className="chat-head">
                  <span className="subtle">Daily starter: “{starter}”</span>
                  <button className="sm" onClick={() => setDraft(starter)}>Insert</button>
                </div>
                <div className="chat-stream">
                  {messages.length === 0 ? (
                    <p className="subtle">No messages yet. Say hello using today’s starter.</p>
                  ) : (
                    messages.map((m) => (
                      <div key={m.id} className={`msg ${m.senderId === me.id ? "mine" : ""}`}>
                        <div>{m.content}</div>
                        {m.scamWarning && <div className="msg-warn">Safety notice: {m.scamWarning}</div>}
                      </div>
                    ))
                  )}
                </div>
                <form className="chat-compose" onSubmit={sendMsg}>
                  <input
                    className="grow"
                    value={draft}
                    onChange={(e) => setDraft(e.target.value)}
                    placeholder="Write a message…"
                  />
                  <button type="submit" className="primary">Send</button>
                </form>
              </div>
            </>
          ) : tab === "home" ? (
            <>
              <div className="story-tray" aria-label="Quick stories and matches">
                <button type="button" className="story-ring-btn" onClick={() => setTab("stories")}>
                  <span className={`story-ring-avatar self ${avatarClass(me.id)}`}>{initials(me.name)}</span>
                  <span className="story-ring-name">Your story</span>
                </button>
                {matches.slice(0, 5).map((m) => (
                  <button
                    key={m.user.id}
                    type="button"
                    className="story-ring-btn"
                    onClick={() => setTab("discover")}
                  >
                    <span className="story-ring-outer">
                      <span className={`story-ring-avatar ${avatarClass(m.user.id)}`}>{initials(m.user.name)}</span>
                    </span>
                    <span className="story-ring-name">{m.user.name.split(" ")[0]}</span>
                  </button>
                ))}
                {stories.slice(0, 2).map((s) => (
                  <button
                    key={s.id}
                    type="button"
                    className="story-ring-btn"
                    onClick={() => setTab("stories")}
                  >
                    <span className="story-ring-outer warm">
                      <span className={`story-ring-avatar ${avatarClass(s.authorId)}`}>{initials(s.authorName)}</span>
                    </span>
                    <span className="story-ring-name">{s.theme}</span>
                  </button>
                ))}
              </div>

              <div className="home-hero-grid">
                <div className="hero-panel">
                  <div>
                    <div className="hero-date">{todayLabel}</div>
                    <h1>Good day, {me.name.split(" ")[0]}</h1>
                    <p style={{ marginTop: 10 }}>
                      Your quiet space for meaningful conversations, shared wisdom, and trusted
                      intergenerational mentorship.
                    </p>
                  </div>
                  <div className="row">
                    <button className="primary" onClick={() => setTab("discover")}>Find My Connection</button>
                    <button onClick={() => setTab("stories")}>Share a Story</button>
                  </div>
                </div>

                {matches[0] ? (
                  <div className="spotlight-panel">
                    <div className="spotlight-top">
                      <span className="spotlight-label">Top recommended match</span>
                      <span className="tag sage">{matches[0].percent}% match</span>
                    </div>
                    <div className="row" style={{ flexWrap: "nowrap" }}>
                      <div className={`avatar ${avatarClass(matches[0].user.id)}`}>{initials(matches[0].user.name)}</div>
                      <div>
                        <h3>{matches[0].user.name}</h3>
                        <div className="subtle">{matches[0].user.category} · Age {matches[0].user.age} · {matches[0].user.area}</div>
                      </div>
                    </div>
                    <div className="compat-track">
                      <div className="compat-fill" style={{ width: `${matches[0].percent}%` }} />
                    </div>
                    <p className="muted" style={{ fontSize: 14 }}>{matches[0].reasons[0]}</p>
                    {matches[0].sharedInterests?.length > 0 && (
                      <div className="row">
                        {matches[0].sharedInterests.slice(0, 3).map((t) => <span key={t} className="tag">{t}</span>)}
                      </div>
                    )}
                    {(() => {
                      const ex = connections.find((c) => (c.userA === matches[0].user.id || c.userB === matches[0].user.id) && ["PENDING", "ACCEPTED"].includes(c.status));
                      return ex?.status === "ACCEPTED" ? (
                        <button className="primary sm" onClick={() => openChat(ex.id)}>Continue Conversation →</button>
                      ) : ex?.status === "PENDING" ? (
                        <button className="sm" disabled>Request Pending</button>
                      ) : (
                        <button className="primary sm" onClick={async () => {
                          await api.sendConnection(me.id, matches[0].user.id);
                          await refreshUserData(me);
                          notify("Connection request sent.");
                        }}>Send Connection Request</button>
                      );
                    })()}
                  </div>
                ) : (
                  <div className="spotlight-panel">
                    <span className="spotlight-label">Getting started</span>
                    <h3>Explore the community</h3>
                    <p className="muted">Browse verified profiles matched by shared interests and availability.</p>
                    <button className="primary sm" onClick={() => setTab("discover")}>Open Discover</button>
                  </div>
                )}
              </div>

              <div className="kpi-strip">
                <div className="kpi-cell">
                  <div className="kpi-label">Active connections</div>
                  <div className="kpi-val">{activeConns.length}</div>
                  <div className="kpi-note">Private chat unlocked</div>
                </div>
                <div className="kpi-cell">
                  <div className="kpi-label">Pending requests</div>
                  <div className="kpi-val">{pendingInbound.length}</div>
                  <div className="kpi-note">Awaiting your review</div>
                </div>
                <div className="kpi-cell">
                  <div className="kpi-label">Shared stories</div>
                  <div className="kpi-val">{stories.length}</div>
                  <div className="kpi-note">Across generations</div>
                </div>
              </div>

              <div className="home-split">
                <div className="list-panel">
                  <div className="list-row" style={{ background: "var(--canvas)" }}>
                    <strong style={{ fontSize: 12.5, color: "var(--ink-2)", letterSpacing: "0.04em" }}>YOUR ACTIVITY</strong>
                    <button className="ghost sm" onClick={() => setTab("connections")}>View all →</button>
                  </div>
                  {pendingInbound.length === 0 && activeConns.length === 0 ? (
                    <div className="list-row">
                      <p className="muted">No active connections yet. Send a request from Discover to start chatting.</p>
                    </div>
                  ) : (
                    <>
                      {pendingInbound.slice(0, 2).map((c) => {
                        const other = userById(c.userA === me.id ? c.userB : c.userA);
                        return (
                          <div className="list-row" key={c.id}>
                            <div className="row" style={{ flexWrap: "nowrap" }}>
                              <div className={`avatar sm ${avatarClass(other?.id)}`}>{initials(other?.name)}</div>
                              <div>
                                <strong>{other?.name}</strong>
                                <div className="subtle">Sent you a connection request</div>
                              </div>
                            </div>
                            <div className="row">
                              <button className="primary sm" onClick={async () => {
                                await api.respondConnection(c.id, me.id, true);
                                await refreshUserData(me);
                                notify("Connected! Messaging unlocked.");
                              }}>Accept</button>
                              <button className="sm" onClick={async () => {
                                await api.respondConnection(c.id, me.id, false);
                                await refreshUserData(me);
                              }}>Decline</button>
                            </div>
                          </div>
                        );
                      })}
                      {activeConns.slice(0, 2).map((c) => {
                        const other = userById(c.userA === me.id ? c.userB : c.userA);
                        return (
                          <div className="list-row" key={c.id}>
                            <div className="row" style={{ flexWrap: "nowrap" }}>
                              <div className={`avatar sm ${avatarClass(other?.id)}`}>{initials(other?.name)}</div>
                              <div>
                                <strong>{other?.name}</strong>
                                <div className="subtle">{other?.category} · Connected</div>
                              </div>
                            </div>
                            <button className="sm" onClick={() => openChat(c.id)}>Message</button>
                          </div>
                        );
                      })}
                    </>
                  )}
                </div>

                <div className="starter-panel">
                  <span className="tag terra" style={{ alignSelf: "flex-start" }}>Daily conversation starter</span>
                  <div className="starter-quote">“{starter}”</div>
                  <div className="row between">
                    <span className="subtle">Break the ice thoughtfully</span>
                    <button className="sm" onClick={() => setStarterIdx((starterIdx + 1) % STARTERS.length)}>Next prompt</button>
                  </div>
                </div>
              </div>

              {mentors.length > 0 && (
                <>
                  <div className="section-head">
                    <h2>Verified Mentors</h2>
                    <button className="ghost sm" onClick={() => setTab("discover")}>Explore all →</button>
                  </div>
                  <div className="list-panel">
                    {mentors.slice(0, 2).map((mp) => (
                      <div className="list-row" key={mp.userId}>
                        <div className="row" style={{ flexWrap: "nowrap" }}>
                          <div className={`avatar ${avatarClass(mp.userId)}`}>{initials(mp.name)}</div>
                          <div>
                            <h3>{mp.name}</h3>
                            <div className="subtle">{mp.education} · {mp.expertise.join(" · ")}</div>
                          </div>
                        </div>
                        <span className="tag sage">Verified</span>
                      </div>
                    ))}
                  </div>
                </>
              )}

              <div className="section-head">
                <h2>Stories Across Generations</h2>
                <button className="ghost sm" onClick={() => setTab("stories")}>Read all stories →</button>
              </div>
              <div className="grid-2">
                {stories.slice(0, 2).map((s) => (
                  <article className="panel" key={s.id}>
                    <div className="row between">
                      <span className="tag">{s.theme}</span>
                      <span className="subtle">{s.authorCategory}</span>
                    </div>
                    <h3>{s.title}</h3>
                    <p className="muted">{s.body}</p>
                    <div className="divider" />
                    <div className="subtle">By {s.authorName}</div>
                  </article>
                ))}
              </div>

              <div className="safety-note">
                <span><strong>Safety reminder:</strong> CareConnect never asks for OTPs, bank/UPI details, or money transfers.</span>
                <span className="subtle">Report or block anytime inside a chat</span>
              </div>
            </>
          ) : tab === "discover" ? (
            <>
              <div className="page-head">
                <div>
                  <h1>Discover</h1>
                  <p>Profiles ranked by shared interests, purpose, language, and availability.</p>
                </div>
              </div>

              <div className="cards-grid">
                {matches.map((m) => {
                  const existing = connections.find((c) => (c.userA === m.user.id || c.userB === m.user.id) && ["PENDING", "ACCEPTED"].includes(c.status));
                  return (
                    <div className="panel" key={m.user.id}>
                      <div className="row between" style={{ flexWrap: "nowrap" }}>
                        <div className="row" style={{ flexWrap: "nowrap" }}>
                          <div className={`avatar ${avatarClass(m.user.id)}`}>{initials(m.user.name)}</div>
                          <div>
                            <h3>{m.user.name}</h3>
                            <div className="subtle">{m.user.category} · {m.user.age} · {m.user.area}</div>
                          </div>
                        </div>
                      </div>

                      <div className="compat-block">
                        <div className="compat-head">
                          <span className="subtle">Compatibility score</span>
                          <strong>{m.percent}%</strong>
                        </div>
                        <div className="compat-track">
                          <div className="compat-fill" style={{ width: `${m.percent}%` }} />
                        </div>
                      </div>

                      <p className="muted">{m.user.bio}</p>

                      {m.reasons.slice(0, 2).map((r) => (
                        <div key={r} className="sage-text" style={{ fontSize: 13.5 }}>• {r}</div>
                      ))}

                      {m.sharedInterests.length > 0 && (
                        <div className="row">{m.sharedInterests.map((t) => <span key={t} className="tag sage">{t}</span>)}</div>
                      )}

                      <div className="divider" />
                      <div className="row between">
                        {existing?.status === "ACCEPTED" ? (
                          <button className="primary sm" onClick={() => openChat(existing.id)}>Open Chat</button>
                        ) : existing?.status === "PENDING" ? (
                          <button className="sm" disabled>Request Pending</button>
                        ) : (
                          <button className="primary sm" onClick={async () => {
                            await api.sendConnection(me.id, m.user.id);
                            await refreshUserData(me);
                            notify("Connection request sent.");
                          }}>Connect</button>
                        )}
                        <div className="row" style={{ gap: 4 }}>
                          <button className="ghost sm" onClick={async () => {
                            await api.createReport(me.id, "USER", m.user.id, "Reported from Discover");
                            await refreshUserData(me);
                            notify("Report submitted.");
                          }}>Report</button>
                          <button className="ghost sm" style={{ color: "var(--danger)" }} onClick={async () => {
                            await api.block(me.id, m.user.id);
                            await refreshUserData(me);
                            notify("User blocked.");
                          }}>Block</button>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>

              <h2 style={{ marginTop: 8 }}>Verified Mentors</h2>
              <div className="list-panel">
                {mentors.map((mp) => (
                  <div className="list-row" key={mp.userId}>
                    <div className="row" style={{ flexWrap: "nowrap" }}>
                      <div className={`avatar ${avatarClass(mp.userId)}`}>{initials(mp.name)}</div>
                      <div>
                        <h3>{mp.name}</h3>
                        <div className="subtle">{mp.education} · {mp.experience}</div>
                        <div className="row" style={{ marginTop: 6 }}>
                          {mp.expertise.map((e) => <span key={e} className="tag">{e}</span>)}
                        </div>
                      </div>
                    </div>
                    <span className="tag sage">Verified Mentor</span>
                  </div>
                ))}
              </div>
            </>
          ) : tab === "connections" ? (
            <>
              <div className="page-head">
                <div>
                  <h1>Connections</h1>
                  <p>Messaging unlocks only after mutual acceptance.</p>
                </div>
              </div>
              <div className="list-panel">
                {connections.length === 0 ? (
                  <div className="list-row"><p className="muted">No connections yet. Start from Discover.</p></div>
                ) : (
                  connections.map((c) => {
                    const other = userById(c.userA === me.id ? c.userB : c.userA);
                    if (!other) return null;
                    return (
                      <div className="list-row" key={c.id}>
                        <div className="row" style={{ flexWrap: "nowrap" }}>
                          <div className={`avatar ${avatarClass(other.id)}`}>{initials(other.name)}</div>
                          <div>
                            <h3>{other.name}</h3>
                            <div className="subtle">{other.category} · {other.area}</div>
                          </div>
                        </div>
                        <div className="row">
                          <span className={`tag ${c.status === "ACCEPTED" ? "sage" : c.status === "PENDING" ? "terra" : "danger"}`}>
                            {c.status}
                          </span>
                          {c.status === "ACCEPTED" && (
                            <button className="primary sm" onClick={() => openChat(c.id)}>Message</button>
                          )}
                          {c.status === "PENDING" && c.requestedBy !== me.id && (
                            <>
                              <button className="primary sm" onClick={async () => {
                                await api.respondConnection(c.id, me.id, true);
                                await refreshUserData(me);
                                notify("Connected! Messaging unlocked.");
                              }}>Accept</button>
                              <button className="sm" onClick={async () => {
                                await api.respondConnection(c.id, me.id, false);
                                await refreshUserData(me);
                              }}>Decline</button>
                            </>
                          )}
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
            </>
          ) : tab === "messages" ? (
            <>
              <div className="page-head">
                <div>
                  <h1>Messages</h1>
                  <p>Private conversations protected by built-in safety screening.</p>
                </div>
              </div>
              <div className="list-panel">
                {activeConns.length === 0 ? (
                  <div className="list-row"><p className="muted">No active conversations yet. Accept a connection request first.</p></div>
                ) : (
                  activeConns.map((c) => {
                    const other = userById(c.userA === me.id ? c.userB : c.userA);
                    return (
                      <div className="list-row" key={c.id}>
                        <div className="row" style={{ flexWrap: "nowrap" }}>
                          <div className={`avatar ${avatarClass(other?.id)}`}>{initials(other?.name)}</div>
                          <div>
                            <h3>{other?.name}</h3>
                            <div className="subtle">{other?.category} · Active connection</div>
                          </div>
                        </div>
                        <button className="primary sm" onClick={() => openChat(c.id)}>Open Conversation</button>
                      </div>
                    );
                  })
                )}
              </div>
            </>
          ) : tab === "stories" ? (
            <>
              <div className="page-head">
                <div>
                  <h1>Stories Across Generations</h1>
                  <p>Preserve childhood memories, life lessons, and moments worth passing forward.</p>
                </div>
              </div>

              <form className="panel" onSubmit={async (e) => {
                e.preventDefault();
                if (!storyTitle.trim() || !storyBody.trim()) return;
                await api.createStory(me.id, storyTheme, storyTitle, storyBody);
                setStoryTitle(""); setStoryBody("");
                await refreshUserData(me);
                notify("Story published.");
              }}>
                <h3>Share a Story</h3>
                <div className="row">
                  <input className="grow" value={storyTitle} onChange={(e) => setStoryTitle(e.target.value)} placeholder="Story title" />
                  <select
                    value={storyTheme}
                    onChange={(e) => setStoryTheme(e.target.value)}
                    style={{ width: 180, minHeight: 46, borderRadius: 8, border: "1px solid var(--line-strong)", padding: "0 10px", font: "inherit" }}
                  >
                    {["Life Lesson", "Childhood", "Achievement", "Tradition", "Gratitude"].map((t) => (
                      <option key={t} value={t}>{t}</option>
                    ))}
                  </select>
                </div>
                <textarea value={storyBody} onChange={(e) => setStoryBody(e.target.value)} placeholder="Share a memory, reflection, or lesson…" />
                <div className="row" style={{ justifyContent: "flex-end" }}>
                  <button type="submit" className="primary">Publish Story</button>
                </div>
              </form>

              <div className="cards-grid">
                {stories.map((s) => (
                  <article className="panel" key={s.id}>
                    <div className="row between">
                      <span className="tag">{s.theme}</span>
                      <span className="subtle">{s.authorCategory}</span>
                    </div>
                    <h3>{s.title}</h3>
                    <p className="muted">{s.body}</p>
                    <div className="divider" />
                    <div className="subtle">By {s.authorName}</div>
                  </article>
                ))}
              </div>
            </>
          ) : tab === "profile" ? (
            <>
              <div className="page-head">
                <div>
                  <h1>Profile &amp; Preferences</h1>
                  <p>Keep your details and matching preferences up to date. Changes save to the database immediately.</p>
                </div>
              </div>

              <div className="panel tint">
                <div className="row" style={{ flexWrap: "nowrap" }}>
                  <div className={`avatar ${avatarClass(me.id)}`} style={{ width: 60, height: 60, fontSize: 20 }}>
                    {initials(me.name)}
                  </div>
                  <div>
                    <h2>{me.name}</h2>
                    <div className="muted" style={{ fontSize: 14 }}>
                      {me.email} · {me.category} · Age {me.age} · <span className="sage-text">Verified</span>
                    </div>
                  </div>
                </div>
              </div>

              {profileForm && (
                <form
                  className="panel"
                  onSubmit={async (e) => {
                    e.preventDefault();
                    setProfileBusy(true);
                    try {
                      const updated = await api.updateProfile(me.id, {
                        ...profileForm,
                        age: Number(profileForm.age)
                      });
                      setMe(updated.user);
                      await refreshUserData(updated.user);
                      notify("Profile and preferences saved.");
                    } catch (err) {
                      notify(err.message);
                    } finally {
                      setProfileBusy(false);
                    }
                  }}
                >
                  <h2>Personal Details</h2>
                  <div className="grid-2">
                    <label className="field">
                      Full name
                      <input
                        required
                        value={profileForm.name}
                        onChange={(e) => setProfileForm({ ...profileForm, name: e.target.value })}
                      />
                    </label>
                    <label className="field">
                      Age (18+)
                      <input
                        type="number" min={18} max={120} required
                        value={profileForm.age}
                        onChange={(e) => setProfileForm({ ...profileForm, age: e.target.value })}
                      />
                    </label>
                  </div>
                  <label className="field">
                    City / general area (never exact street address)
                    <input
                      value={profileForm.area}
                      onChange={(e) => setProfileForm({ ...profileForm, area: e.target.value })}
                    />
                  </label>
                  <label className="field">
                    Short bio
                    <textarea
                      value={profileForm.bio}
                      onChange={(e) => setProfileForm({ ...profileForm, bio: e.target.value })}
                      placeholder="Tell others a little about yourself and what you enjoy talking about…"
                    />
                  </label>

                  <div className="divider" />
                  <h2>Matching Preferences</h2>
                  <p className="subtle">Used to calculate your compatibility scores in Discover.</p>

                  {[
                    ["interests", "Interests", INTEREST_OPTIONS],
                    ["purposes", "Connection purpose", PURPOSE_OPTIONS],
                    ["availability", "Availability", AVAILABILITY_OPTIONS],
                    ["languages", "Languages", LANGUAGE_OPTIONS]
                  ].map(([key, label, options]) => (
                    <div className="field" key={key}>
                      {label}
                      <div className="chip-row">
                        {options.map((opt) => {
                          const list = profileForm[key] || [];
                          const active = list.includes(opt);
                          return (
                            <button
                              key={opt} type="button"
                              className={`interest-chip ${active ? "active" : ""}`}
                              onClick={() => setProfileForm({
                                ...profileForm,
                                [key]: active ? list.filter((x) => x !== opt) : [...list, opt]
                              })}
                            >{opt}</button>
                          );
                        })}
                      </div>
                    </div>
                  ))}

                  <div className="field">
                    Preferred conversation style
                    <div className="chip-row">
                      {STYLE_OPTIONS.map((st) => (
                        <button
                          key={st} type="button"
                          className={`interest-chip ${profileForm.style === st ? "active" : ""}`}
                          onClick={() => setProfileForm({ ...profileForm, style: st })}
                        >{st}</button>
                      ))}
                    </div>
                  </div>

                  <div className="row" style={{ justifyContent: "flex-end", marginTop: 6 }}>
                    <button type="submit" className="primary" disabled={profileBusy}>
                      {profileBusy ? "Saving…" : "Save Changes"}
                    </button>
                  </div>
                </form>
              )}

              <form
                className="panel"
                onSubmit={async (e) => {
                  e.preventDefault();
                  setPwMsg({ error: "", ok: "" });
                  try {
                    await api.changePassword(me.id, pwForm.currentPassword, pwForm.newPassword);
                    setPwForm({ currentPassword: "", newPassword: "" });
                    setPwMsg({ error: "", ok: "Password updated successfully." });
                  } catch (err) {
                    setPwMsg({ error: err.message, ok: "" });
                  }
                }}
              >
                <h2>Change Password</h2>
                {pwMsg.error && <div className="form-error">{pwMsg.error}</div>}
                {pwMsg.ok && <div className="tag sage" style={{ alignSelf: "flex-start" }}>{pwMsg.ok}</div>}
                <div className="grid-2">
                  <label className="field">
                    Current password
                    <input
                      type="password" required
                      value={pwForm.currentPassword}
                      onChange={(e) => setPwForm({ ...pwForm, currentPassword: e.target.value })}
                    />
                  </label>
                  <label className="field">
                    New password (6+ chars)
                    <input
                      type="password" required minLength={6}
                      value={pwForm.newPassword}
                      onChange={(e) => setPwForm({ ...pwForm, newPassword: e.target.value })}
                    />
                  </label>
                </div>
                <div className="row" style={{ justifyContent: "flex-end" }}>
                  <button type="submit">Update Password</button>
                </div>
              </form>

              <div className="panel">
                <div className="row between">
                  <div>
                    <h3>Safety &amp; Session</h3>
                    <p className="subtle">Never share OTPs, bank/UPI details, or send money to anyone.</p>
                  </div>
                  <button className="danger sm" onClick={() => { setMe(null); setActiveChat(null); setProfileForm(null); }}>
                    Sign Out
                  </button>
                </div>
              </div>
            </>
          ) : (
            <>
              <div className="page-head">
                <div>
                  <h1>Moderation Console</h1>
                  <p>Review reported accounts, manage user access, and protect vulnerable members.</p>
                </div>
              </div>

              <div className="list-panel">
                <div className="list-row" style={{ background: "var(--canvas)" }}>
                  <strong style={{ fontSize: 13, color: "var(--ink-2)" }}>REPORTS QUEUE ({reports.length})</strong>
                </div>
                {reports.length === 0 ? (
                  <div className="list-row"><p className="muted">Queue is clear. No open reports.</p></div>
                ) : (
                  reports.map((r) => (
                    <div className="list-row" key={r.id}>
                      <div>
                        <strong>{r.reason}</strong>
                        <div className="subtle">{r.targetType} · Target {r.targetId}</div>
                      </div>
                      <span className="tag terra">{r.status}</span>
                    </div>
                  ))
                )}
              </div>

              <div className="list-panel">
                <div className="list-row" style={{ background: "var(--canvas)" }}>
                  <strong style={{ fontSize: 13, color: "var(--ink-2)" }}>MEMBER ACCOUNTS</strong>
                </div>
                {users.filter((u) => u.category !== "ADMIN").map((u) => (
                  <div className="list-row" key={u.id}>
                    <div className="row" style={{ flexWrap: "nowrap" }}>
                      <div className={`avatar sm ${avatarClass(u.id)}`}>{initials(u.name)}</div>
                      <div>
                        <strong>{u.name}</strong>
                        <div className="subtle">{u.category} · {u.email}</div>
                      </div>
                    </div>
                    <div className="row">
                      <span className={`tag ${u.status === "ACTIVE" ? "sage" : "danger"}`}>{u.status}</span>
                      <button className={u.status === "ACTIVE" ? "danger sm" : "primary sm"} onClick={async () => {
                        await api.toggleSuspend(u.id);
                        await refreshUserData(me);
                        notify(`Updated ${u.name}`);
                      }}>
                        {u.status === "ACTIVE" ? "Suspend" : "Reactivate"}
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </>
          )}
        </main>
      </div>

      <nav className="mobile-nav" aria-label="Mobile navigation">
        <button
          type="button"
          className={tab === "home" && !activeChat ? "active" : ""}
          aria-label="Home"
          onClick={() => { setTab("home"); setActiveChat(null); }}
        >
          <MobileIcon name="home" />
          <span>Home</span>
        </button>
        <button
          type="button"
          className={tab === "discover" && !activeChat ? "active" : ""}
          aria-label="Discover"
          onClick={() => { setTab("discover"); setActiveChat(null); }}
        >
          <MobileIcon name="discover" />
          <span>Discover</span>
        </button>
        <button
          type="button"
          className={tab === "stories" && !activeChat ? "active" : ""}
          aria-label="Stories"
          onClick={() => { setTab("stories"); setActiveChat(null); }}
        >
          <MobileIcon name="stories" />
          <span>Stories</span>
        </button>
        <button
          type="button"
          className={tab === "messages" || activeChat ? "active" : ""}
          aria-label="Messages"
          onClick={() => { setTab("messages"); setActiveChat(null); }}
        >
          <MobileIcon name="messages" />
          <span>Chat</span>
        </button>
        <button
          type="button"
          className={tab === "profile" && !activeChat ? "active" : ""}
          aria-label="Profile"
          onClick={() => { setTab("profile"); setActiveChat(null); }}
        >
          <span className={`mobile-nav-avatar ${avatarClass(me.id)} ${tab === "profile" && !activeChat ? "active" : ""}`}>
            {initials(me.name)}
          </span>
          <span>Profile</span>
        </button>
      </nav>

      {toast && <div className="toast" role="status">{toast}</div>}
    </div>
  );
}
