import { createClient } from "https://esm.sh/@supabase/supabase-js@2.120.0";

const config = window.CAMPUSPULSE_CONFIG || {};
const configured = Boolean(config.supabaseUrl && config.publishableKey && !config.publishableKey.includes("PASTE_"));
const supabase = configured ? createClient(config.supabaseUrl, config.publishableKey) : null;
const state = { user: null, rsvpIds: new Set(), editingId: null, channel: null, events: [] };
const byId = (id) => document.getElementById(id);
const notice = byId("notice");

function showNotice(message, isError = false) {
  notice.textContent = message;
  notice.classList.toggle("error", isError);
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[char]);
}

function formatDate(value) {
  return new Intl.DateTimeFormat(undefined, {
    weekday: "short", month: "short", day: "numeric", hour: "numeric", minute: "2-digit"
  }).format(new Date(value));
}

function updateAuthUi() {
  const signedIn = Boolean(state.user);
  byId("session-label").textContent = signedIn ? state.user.email : "Signed out";
  byId("auth-title").textContent = signedIn ? "You’re on the campus board" : "Join the campus board";
  byId("auth-hint").textContent = signedIn ? "Your event edits and RSVPs belong to your account." : "Sign in to RSVP or publish an event.";
  byId("auth-form").hidden = signedIn;
  byId("sign-out").hidden = !signedIn;
  byId("new-event").disabled = !signedIn;
}

function renderEvents() {
  const root = byId("events-list");
  if (!state.events.length) {
    root.innerHTML = '<div class="empty-state"><p>No events are listed yet. Sign in and host the first one.</p></div>';
    return;
  }
  root.innerHTML = state.events.map((event) => {
    const own = Boolean(state.user && event.created_by === state.user.id);
    const attending = state.rsvpIds.has(event.id);
    const buttons = own
      ? '<button class="small-button" data-action="edit" data-id="' + event.id + '">Edit</button><button class="small-button danger" data-action="delete" data-id="' + event.id + '">Remove</button>'
      : state.user
        ? '<button class="small-button ' + (attending ? "active" : "primary") + '" data-action="' + (attending ? "cancel-rsvp" : "rsvp") + '" data-id="' + event.id + '">' + (attending ? "Going ✓" : "RSVP") + "</button>"
        : '<span class="form-caption">Sign in to RSVP</span>';
    return '<article class="event-card">' +
      '<div class="event-topline"><span class="category-tag">' + escapeHtml(event.category) + '</span><span class="date-tag">' + escapeHtml(formatDate(event.starts_at)) + '</span></div>' +
      '<h3>' + escapeHtml(event.title) + '</h3><p class="event-desc">' + escapeHtml(event.description) + '</p>' +
      '<div class="event-meta"><div><div class="event-location">⌖ ' + escapeHtml(event.location) + '</div><div class="event-owner">' +
        (own ? "Hosted by you" : "Campus community") + '</div></div><div class="event-actions">' + buttons + '</div></div></article>';
  }).join("");
}

async function loadEvents() {
  if (!supabase) return;
  const { data, error } = await supabase.from("events")
    .select("id,title,description,location,starts_at,category,created_by")
    .gte("starts_at", new Date(Date.now() - 60 * 60 * 1000).toISOString())
    .order("starts_at", { ascending: true });
  if (error) {
    showNotice("Could not load events: " + error.message, true);
    return;
  }
  state.events = data || [];
  if (state.user) {
    const { data: rsvps, error: rsvpError } = await supabase.from("rsvps").select("event_id");
    if (rsvpError) showNotice("Events loaded, but RSVP status could not be read: " + rsvpError.message, true);
    state.rsvpIds = new Set((rsvps || []).map((item) => item.event_id));
  } else {
    state.rsvpIds = new Set();
  }
  renderEvents();
}

function setFormMode(event = null) {
  state.editingId = event?.id || null;
  byId("event-form-panel").hidden = false;
  byId("event-form-title").textContent = event ? "Edit your event" : "Add a campus event";
  byId("save-event").textContent = event ? "Save changes" : "Publish event";
  const form = byId("event-form");
  form.elements.title.value = event?.title || "";
  form.elements.description.value = event?.description || "";
  form.elements.location.value = event?.location || "";
  form.elements.category.value = event?.category || "Workshop";
  const date = event ? new Date(event.starts_at) : new Date(Date.now() + 24 * 60 * 60 * 1000);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  form.elements.starts_at.value = date.toISOString().slice(0, 16);
  byId("event-form-panel").scrollIntoView({ behavior: "smooth", block: "center" });
}

function closeForm() {
  state.editingId = null;
  byId("event-form-panel").hidden = true;
  byId("event-form").reset();
}

async function signIn() {
  const email = byId("email").value.trim();
  const password = byId("password").value;
  const { error } = await supabase.auth.signInWithPassword({ email, password });
  if (error) showNotice("Sign in failed: " + error.message, true);
  else showNotice("You are signed in. Your account controls event edits and RSVPs.");
}

async function signUp() {
  const email = byId("email").value.trim();
  const password = byId("password").value;
  const { data, error } = await supabase.auth.signUp({ email, password });
  if (error) {
    showNotice("Account creation failed: " + error.message, true);
    return;
  }
  if (!data.session) showNotice("Account created. Confirm the email, then sign in.");
  else showNotice("Account created and signed in.");
}

async function saveEvent(event) {
  event.preventDefault();
  if (!state.user) return showNotice("Sign in before publishing an event.", true);
  const form = new FormData(event.currentTarget);
  const payload = {
    title: String(form.get("title")).trim(),
    description: String(form.get("description")).trim(),
    location: String(form.get("location")).trim(),
    category: String(form.get("category")),
    starts_at: new Date(String(form.get("starts_at"))).toISOString()
  };
  const wasEditing = Boolean(state.editingId);
  const request = state.editingId
    ? supabase.from("events").update(payload).eq("id", state.editingId)
    : supabase.from("events").insert({ ...payload, created_by: state.user.id });
  const { error } = await request;
  if (error) return showNotice("Could not save this event: " + error.message, true);
  closeForm();
  showNotice(wasEditing ? "Event updated." : "Event published.");
  await loadEvents();
}

async function actOnEvent(action, id) {
  if (!supabase) return;
  if (action === "edit") {
    const event = state.events.find((item) => item.id === id);
    if (event) setFormMode(event);
    return;
  }
  if (action === "delete") {
    if (!window.confirm("Remove this event? Its RSVP records will also be deleted.")) return;
    const { error } = await supabase.from("events").delete().eq("id", id);
    if (error) return showNotice("The event could not be removed: " + error.message, true);
    showNotice("Event removed.");
    return loadEvents();
  }
  if (!state.user) return showNotice("Sign in before changing an RSVP.", true);
  const response = action === "rsvp"
    ? await supabase.from("rsvps").insert({ event_id: id, attendee_id: state.user.id })
    : await supabase.from("rsvps").delete().eq("event_id", id).eq("attendee_id", state.user.id);
  if (response.error) {
    const duplicate = response.error.code === "23505";
    return showNotice(duplicate ? "You already have an RSVP for this event." : "RSVP update failed: " + response.error.message, true);
  }
  showNotice(action === "rsvp" ? "You are on the list." : "Your RSVP was cancelled.");
  await loadEvents();
}

if (!configured) {
  showNotice("Local setup needed: copy config.js.example to config.js and paste the publishable key printed by supabase start.", true);
  byId("events-list").innerHTML = '<div class="empty-state"><p>Connect this page to the local Supabase project to load real event rows.</p></div>';
  byId("new-event").disabled = true;
} else {
  supabase.auth.getSession().then(({ data }) => {
    state.user = data.session?.user || null;
    updateAuthUi();
    return loadEvents();
  });
  supabase.auth.onAuthStateChange((_event, session) => {
    state.user = session?.user || null;
    updateAuthUi();
    loadEvents();
  });
  state.channel = supabase.channel("campuspulse-event-board")
    .on("postgres_changes", { event: "*", schema: "public", table: "events" }, loadEvents)
    .subscribe();
}

byId("auth-form").addEventListener("submit", (event) => { event.preventDefault(); if (supabase) signIn(); });
byId("sign-up").addEventListener("click", () => { if (supabase) signUp(); });
byId("sign-out").addEventListener("click", async () => {
  if (!supabase) return;
  const { error } = await supabase.auth.signOut();
  if (error) showNotice("Sign out failed: " + error.message, true);
  else showNotice("You have signed out.");
});
byId("new-event").addEventListener("click", () => {
  if (!state.user) return showNotice("Sign in before hosting an event.", true);
  setFormMode();
});
byId("cancel-edit").addEventListener("click", closeForm);
byId("event-form").addEventListener("submit", saveEvent);
byId("events-list").addEventListener("click", (event) => {
  const button = event.target.closest("button[data-action]");
  if (button) actOnEvent(button.dataset.action, button.dataset.id);
});
