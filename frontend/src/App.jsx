import { useEffect, useState } from "react";
import { api } from "./api.js";

export default function App() {
  const [health, setHealth] = useState(null);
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
  const [toast, setToast] = useState("");

  const notify = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(""), 3000);
  };

  const userById = (id) => users.find((u) => u.id === id);

  useEffect(() => {
    api.health().then(setHealth).catch(() => setHealth({ status: "down" }));
    api.users().then(setUsers).catch(() => notify("Start Spring Boot backend on :8080"));
    api.mentors().then(setMentors).catch(() => {});
    api.stories().then(setStories).catch(() => {});
  }, []);

  const refreshUserData = async (u) => {
    if (!u) return;
    const [m, c, s, r, allU] = await Promise.all([
      api.matches(u.id),
      api.connections(u.id),
      api.stories(),
      api.reports(),
      api.users()
    ]);
    setMatches(m);
    setConnections(c);
    setStories(s);
    setReports(r);
    setUsers(allU);
  };

  const login = async (u) => {
    if (u.status === "SUSPENDED") return notify("Account is suspended.");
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

  if (!me) {
    return (
      <div className="auth">
        <div className="row between">
          <div>
            <div className="brand" style={{ fontSize: 32 }}>CareConnect</div>
            <div className="muted">Connecting Generations. Creating Belonging.</div>
          </div>
          <span className={`pill ${health?.pythonConnected ? "ok" : "warn"}`}>
            {health?.status === "ok"
              ? `API OK • Python ${health.pythonConnected ? "ON" : "OFF"}`
              : "Backend offline"}
          </span>
        </div>
        <div className="card sage">
          <h2>React + Spring Boot + Python Sample</h2>
          <p className="muted">Frontend calls Spring Boot (:8080), which calls Python FastAPI (:8001) for compatibility scoring and scam detection.</p>
        </div>
        <div className="card">
          <h3>Choose a Demo Account</h3>
          <div className="grid-2">
            {users.filter((u) => ["u_meera", "u_arjun", "u_mentor_rao", "u_admin"].includes(u.id)).map((u) => (
              <button key={u.id} onClick={() => login(u)} style={{ textAlign: "left" }}>
                <div>{u.name}</div>
                <div className="muted" style={{ fontWeight: 400 }}>{u.category} • Age {u.age}</div>
              </button>
            ))}
          </div>
        </div>
        {toast && <div className="toast">{toast}</div>}
      </div>
    );
  }

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">CareConnect</div>
        <span className={`pill ${health?.pythonConnected ? "ok" : "warn"}`}>
          Python {health?.pythonConnected ? "Connected" : "Offline"}
        </span>
        {["home", "discover", "connections", "messages", "stories", ...(me.category === "ADMIN" ? ["admin"] : [])].map((t) => (
          <button key={t} className={`nav-btn ${tab === t && !activeChat ? "active" : ""}`} onClick={() => { setTab(t); setActiveChat(null); }}>
            {t[0].toUpperCase() + t.slice(1)}
          </button>
        ))}
        <div className="grow" />
        <div className="muted"><strong>{me.name}</strong><br />{me.category}</div>
        <button onClick={() => { setMe(null); setActiveChat(null); }}>Switch User</button>
      </aside>

      <main className="main">
        {activeChat ? (
          <>
            <div className="row between">
              <button onClick={() => setActiveChat(null)}>← Back</button>
              <h2>Chat</h2>
              <span />
            </div>
            <div className="chat-box">
              {messages.map((m) => (
                <div key={m.id} className={`bubble ${m.senderId === me.id ? "mine" : ""}`}>
                  <div>{m.content}</div>
                  {m.scamWarning && <div className="warn-box">Warning: {m.scamWarning}</div>}
                </div>
              ))}
            </div>
            <form className="row" onSubmit={sendMsg}>
              <input className="grow" value={draft} onChange={(e) => setDraft(e.target.value)} placeholder="Write a message... (try 'send OTP' to test Python scam check)" />
              <button type="submit" className="primary">Send</button>
            </form>
          </>
        ) : tab === "home" ? (
          <>
            <h1>Hello, {me.name.split(" ")[0]}</h1>
            <div className="card sage">
              <h2>Find My Connection</h2>
              <p className="muted">Weighted compatibility scoring powered by the Python FastAPI service.</p>
              <div><button className="primary" onClick={() => setTab("discover")}>FIND MY CONNECTION</button></div>
            </div>
            <div className="grid-2">
              <div className="card"><h3>{connections.filter((c) => c.status === "ACCEPTED").length}</h3><span className="muted">Active connections</span></div>
              <div className="card"><h3>{connections.filter((c) => c.status === "PENDING" && c.requestedBy !== me.id).length}</h3><span className="muted">Pending requests</span></div>
            </div>
          </>
        ) : tab === "discover" ? (
          <>
            <h1>Discover Matches</h1>
            <div className="grid-2">
              {matches.map((m) => {
                const existing = connections.find((c) => (c.userA === m.user.id || c.userB === m.user.id) && ["PENDING", "ACCEPTED"].includes(c.status));
                return (
                  <div className="card" key={m.user.id}>
                    <div className="row between">
                      <h3>{m.user.name}</h3>
                      <span className="pill ok">{m.percent}% • {m.scoredBy}</span>
                    </div>
                    <div className="muted">{m.user.category} • {m.user.age} • {m.user.area}</div>
                    <p>{m.user.bio}</p>
                    {m.reasons.slice(0, 2).map((r) => <div key={r} className="sage-text">• {r}</div>)}
                    {existing?.status === "ACCEPTED" ? (
                      <button className="primary" onClick={() => openChat(existing.id)}>Open Chat</button>
                    ) : existing?.status === "PENDING" ? (
                      <button disabled>Request Pending</button>
                    ) : (
                      <button className="primary" onClick={async () => {
                        await api.sendConnection(me.id, m.user.id);
                        await refreshUserData(me);
                        notify("Connection request sent.");
                      }}>Send Connection Request</button>
                    )}
                    <div className="row">
                      <button onClick={async () => {
                        await api.createReport(me.id, "USER", m.user.id, "Reported from Discover");
                        await refreshUserData(me);
                        notify("Report submitted.");
                      }}>Report</button>
                      <button className="danger" onClick={async () => {
                        await api.block(me.id, m.user.id);
                        await refreshUserData(me);
                        notify("User blocked.");
                      }}>Block</button>
                    </div>
                  </div>
                );
              })}
            </div>
            <h2>Verified Mentors</h2>
            {mentors.map((mp) => (
              <div className="card" key={mp.userId}>
                <h3>{mp.name}</h3>
                <div className="muted">{mp.education} • {mp.expertise.join(", ")}</div>
                <p>{mp.experience}</p>
              </div>
            ))}
          </>
        ) : tab === "connections" ? (
          <>
            <h1>Connections</h1>
            {connections.map((c) => {
              const other = userById(c.userA === me.id ? c.userB : c.userA);
              return (
                <div className="card" key={c.id}>
                  <div className="row between">
                    <h3>{other?.name} • {c.status}</h3>
                    {c.status === "ACCEPTED" && <button className="primary" onClick={() => openChat(c.id)}>Message</button>}
                    {c.status === "PENDING" && c.requestedBy !== me.id && (
                      <div className="row">
                        <button className="primary" onClick={async () => {
                          await api.respondConnection(c.id, me.id, true);
                          await refreshUserData(me);
                          notify("Accepted! Chat unlocked.");
                        }}>Accept</button>
                        <button onClick={async () => {
                          await api.respondConnection(c.id, me.id, false);
                          await refreshUserData(me);
                        }}>Decline</button>
                      </div>
                    )}
                  </div>
                </div>
              );
            })}
          </>
        ) : tab === "messages" ? (
          <>
            <h1>Messages</h1>
            {connections.filter((c) => c.status === "ACCEPTED").map((c) => {
              const other = userById(c.userA === me.id ? c.userB : c.userA);
              return (
                <div className="card" key={c.id}>
                  <div className="row between">
                    <h3>{other?.name}</h3>
                    <button className="primary" onClick={() => openChat(c.id)}>Open Chat</button>
                  </div>
                </div>
              );
            })}
          </>
        ) : tab === "stories" ? (
          <>
            <h1>Stories Across Generations</h1>
            <form className="card" onSubmit={async (e) => {
              e.preventDefault();
              if (!storyTitle.trim() || !storyBody.trim()) return;
              await api.createStory(me.id, "Life Lesson", storyTitle, storyBody);
              setStoryTitle(""); setStoryBody("");
              await refreshUserData(me);
              notify("Story published.");
            }}>
              <input value={storyTitle} onChange={(e) => setStoryTitle(e.target.value)} placeholder="Story title" />
              <textarea value={storyBody} onChange={(e) => setStoryBody(e.target.value)} placeholder="Share a memory or life lesson..." />
              <button type="submit" className="primary">Publish Story</button>
            </form>
            {stories.map((s) => (
              <div className="card" key={s.id}>
                <span className="pill">{s.theme}</span>
                <h3>{s.title}</h3>
                <p>{s.body}</p>
                <div className="muted">By {s.authorName}</div>
              </div>
            ))}
          </>
        ) : (
          <>
            <h1>Admin Moderation Console</h1>
            <div className="card">
              <h3>Reports ({reports.length})</h3>
              {reports.length === 0 ? <p className="muted">No open reports.</p> : reports.map((r) => (
                <div key={r.id}>{r.targetType}: {r.targetId} — {r.reason} ({r.status})</div>
              ))}
            </div>
            <div className="card">
              <h3>Users</h3>
              {users.filter((u) => u.category !== "ADMIN").map((u) => (
                <div className="row between" key={u.id}>
                  <span>{u.name} ({u.status})</span>
                  <button className={u.status === "ACTIVE" ? "danger" : "primary"} onClick={async () => {
                    await api.toggleSuspend(u.id);
                    await refreshUserData(me);
                    notify(`Updated ${u.name}`);
                  }}>{u.status === "ACTIVE" ? "Suspend" : "Reactivate"}</button>
                </div>
              ))}
            </div>
          </>
        )}
      </main>
      {toast && <div className="toast">{toast}</div>}
    </div>
  );
}
