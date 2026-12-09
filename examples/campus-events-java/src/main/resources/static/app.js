const s = { token: "", user: "", events: [], rsvps: new Set(), editing: null };
const $ = (id) => document.getElementById(id);
function msg(text, error) { $("notice").textContent = text; $("notice").classList.toggle("error", Boolean(error)); }
function esc(x) { return String(x || "").replace(/[&<>"']/g, c => ({ "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;" }[c])); }
function dateText(x) { return new Intl.DateTimeFormat(undefined, { weekday:"short", month:"short", day:"numeric", hour:"numeric", minute:"2-digit" }).format(new Date(x)); }
async function api(path, options) {
  const o = options || {}, headers = new Headers(o.headers || {});
  if (s.token) headers.set("Authorization", "Basic " + s.token);
  if (o.body) headers.set("Content-Type", "application/json");
  const response = await fetch(path, { ...o, headers });
  let data = null; if (response.status !== 204) { try { data = await response.json(); } catch (_) {} }
  if (!response.ok) throw new Error(data && data.error ? data.error : (response.status === 401 ? "Check the demo username and password." : "HTTP " + response.status));
  return data;
}
function authUi() {
  const on = Boolean(s.token);
  $("session-label").textContent = on ? s.user : "Signed out";
  $("auth-title").textContent = on ? "You’re on the campus board" : "Sign in to the Java API";
  $("auth-hint").textContent = on ? "The API checks your identity on each write." : "Local demo users: alice or bob.";
  $("auth-form").hidden = on; $("sign-out").hidden = !on;
}
function render() {
  const list = $("events-list");
  if (!s.events.length) { list.innerHTML = '<div class="empty-state"><p>No events are listed yet. Sign in and host the first one.</p></div>'; return; }
  list.innerHTML = s.events.map(e => {
    const own = s.user && e.owner === s.user, going = s.rsvps.has(e.id);
    let actions = own ? '<button class="small-button" data-a="edit" data-id="' + e.id + '">Edit</button><button class="small-button danger" data-a="delete" data-id="' + e.id + '">Remove</button>' :
      s.token ? '<button class="small-button ' + (going ? "active" : "primary") + '" data-a="' + (going ? "cancel" : "rsvp") + '" data-id="' + e.id + '">' + (going ? "Going ✓" : "RSVP") + '</button>' : '<span class="form-caption">Sign in to RSVP</span>';
    return '<article class="event-card"><div class="event-topline"><span class="category-tag">' + esc(e.category) + '</span><span class="date-tag">' + esc(dateText(e.starts_at)) + '</span></div><h3>' + esc(e.title) + '</h3><p class="event-desc">' + esc(e.description) + '</p><div class="event-meta"><div><div class="event-location">⌖ ' + esc(e.location) + '</div><div class="event-owner">' + (own ? "Hosted by you" : "Campus community") + '</div></div><div class="event-actions">' + actions + '</div></div></article>';
  }).join("");
}
async function load() {
  try {
    s.events = await api("/api/events");
    s.rsvps = s.token ? new Set((await api("/api/rsvps/mine")).eventIds || []) : new Set();
    render();
  } catch (e) { msg(e.message, true); $("events-list").innerHTML = '<div class="empty-state"><p>Could not load event rows.</p></div>'; }
}
function formMode(e) {
  s.editing = e ? e.id : null; $("event-form-panel").hidden = false;
  $("event-form-title").textContent = e ? "Edit your event" : "Add a campus event";
  $("save-event").textContent = e ? "Save changes" : "Publish event";
  const f = $("event-form"); f.elements.title.value = e ? e.title : ""; f.elements.description.value = e ? e.description : ""; f.elements.location.value = e ? e.location : ""; f.elements.category.value = e ? e.category : "Workshop";
  const d = e ? new Date(e.starts_at) : new Date(Date.now() + 86400000); d.setMinutes(d.getMinutes() - d.getTimezoneOffset()); f.elements.starts_at.value = d.toISOString().slice(0,16);
  $("event-form-panel").scrollIntoView({ behavior:"smooth", block:"center" });
}
function closeForm() { s.editing = null; $("event-form-panel").hidden = true; $("event-form").reset(); }
$("auth-form").addEventListener("submit", async e => {
  e.preventDefault(); const name = $("username").value.trim(), pass = $("password").value, candidate = btoa(name + ":" + pass);
  try {
    const r = await fetch("/api/me", { headers:{ Authorization:"Basic " + candidate } });
    if (!r.ok) throw new Error(r.status === 401 ? "Check the demo username and password." : "Sign in failed.");
    s.user = (await r.json()).username; s.token = candidate; authUi(); msg("Signed in as " + s.user + ". The API checks event ownership on each write."); await load();
  } catch (err) { msg(err.message, true); }
});
$("sign-out").addEventListener("click", () => { s.token=""; s.user=""; s.rsvps=new Set(); authUi(); msg("You have signed out."); load(); });
$("new-event").addEventListener("click", () => s.token ? formMode(null) : msg("Sign in before hosting an event.", true));
$("cancel-edit").addEventListener("click", closeForm);
$("event-form").addEventListener("submit", async e => {
  e.preventDefault(); const f = new FormData(e.currentTarget), editing = Boolean(s.editing);
  const payload = { title:String(f.get("title")).trim(), description:String(f.get("description")).trim(), location:String(f.get("location")).trim(), category:String(f.get("category")), startsAt:new Date(String(f.get("starts_at"))).toISOString() };
  try { await api(editing ? "/api/events/" + s.editing : "/api/events", { method:editing ? "PUT" : "POST", body:JSON.stringify(payload) }); closeForm(); msg(editing ? "Event updated." : "Event published."); await load(); }
  catch (err) { msg("Could not save this event: " + err.message, true); }
});
$("events-list").addEventListener("click", async e => {
  const b = e.target.closest("button[data-a]"); if (!b) return; const a=b.dataset.a,id=b.dataset.id,row=s.events.find(x=>x.id===id);
  try {
    if (a==="edit" && row) return formMode(row);
    if (a==="delete") { if (!confirm("Remove this event? Its RSVP rows will also be deleted.")) return; await api("/api/events/"+id,{method:"DELETE"}); msg("Event removed."); }
    if (a==="rsvp") { await api("/api/events/"+id+"/rsvp",{method:"POST"}); msg("You are on the list."); }
    if (a==="cancel") { await api("/api/events/"+id+"/rsvp",{method:"DELETE"}); msg("Your RSVP was cancelled."); }
    await load();
  } catch (err) { msg(err.message,true); }
});
load();
