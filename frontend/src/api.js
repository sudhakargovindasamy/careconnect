async function req(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || `Request failed (${res.status})`);
  return data;
}

export const api = {
  health: () => req("/api/health"),
  login: (email, password) => req("/api/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }),
  signup: (payload) => req("/api/auth/signup", { method: "POST", body: JSON.stringify(payload) }),
  users: () => req("/api/users"),
  profile: (id) => req(`/api/users/${id}/profile`),
  updateProfile: (id, payload) => req(`/api/users/${id}/profile`, { method: "PUT", body: JSON.stringify(payload) }),
  changePassword: (id, currentPassword, newPassword) =>
    req(`/api/users/${id}/password`, { method: "POST", body: JSON.stringify({ currentPassword, newPassword }) }),
  matches: (userId, friendMode = false) => req(`/api/matches?userId=${userId}&friendMode=${friendMode}`),
  mentors: () => req("/api/mentors"),
  connections: (userId) => req(`/api/connections?userId=${userId}`),
  sendConnection: (fromId, toId) => req("/api/connections", { method: "POST", body: JSON.stringify({ fromId, toId }) }),
  respondConnection: (id, actorId, accept) => req(`/api/connections/${id}/respond`, { method: "POST", body: JSON.stringify({ actorId, accept }) }),
  messages: (connId) => req(`/api/connections/${connId}/messages`),
  sendMessage: (connId, senderId, content, type = "TEXT") =>
    req(`/api/connections/${connId}/messages`, { method: "POST", body: JSON.stringify({ senderId, content, type }) }),
  stories: () => req("/api/stories"),
  createStory: (authorId, theme, title, body) =>
    req("/api/stories", { method: "POST", body: JSON.stringify({ authorId, theme, title, body }) }),
  block: (blockerId, blockedId) => req("/api/blocks", { method: "POST", body: JSON.stringify({ blockerId, blockedId }) }),
  reports: () => req("/api/reports"),
  createReport: (reporterId, targetType, targetId, reason) =>
    req("/api/reports", { method: "POST", body: JSON.stringify({ reporterId, targetType, targetId, reason }) }),
  toggleSuspend: (id) => req(`/api/admin/users/${id}/toggle-suspend`, { method: "POST" })
};
