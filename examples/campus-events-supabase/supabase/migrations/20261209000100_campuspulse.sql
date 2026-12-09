create table public.events (
    id uuid primary key default gen_random_uuid(),
    title text not null check (char_length(btrim(title)) between 4 and 80),
    description text not null check (char_length(btrim(description)) between 10 and 600),
    location text not null check (char_length(btrim(location)) between 2 and 100),
    starts_at timestamptz not null,
    category text not null check (category in ('Workshop', 'Social', 'Study group', 'Sports', 'Talk')),
    created_by uuid references auth.users(id) on delete set null,
    created_at timestamptz not null default now()
);

create index events_starts_at_idx on public.events (starts_at);
create index events_created_by_idx on public.events (created_by);

create table public.rsvps (
    id uuid primary key default gen_random_uuid(),
    event_id uuid not null references public.events(id) on delete cascade,
    attendee_id uuid not null references auth.users(id) on delete cascade,
    created_at timestamptz not null default now(),
    constraint one_rsvp_per_person_per_event unique (event_id, attendee_id)
);

create index rsvps_attendee_id_idx on public.rsvps (attendee_id);

alter table public.events enable row level security;
alter table public.rsvps enable row level security;

grant select on public.events to anon, authenticated;
grant insert, update, delete on public.events to authenticated;
grant select, insert, delete on public.rsvps to authenticated;

create policy "Anyone can read the public event board"
    on public.events for select
    to anon, authenticated
    using (true);

create policy "Members can create events for themselves"
    on public.events for insert
    to authenticated
    with check (created_by = (select auth.uid()));

create policy "Owners can edit their own events"
    on public.events for update
    to authenticated
    using (created_by = (select auth.uid()))
    with check (created_by = (select auth.uid()));

create policy "Owners can remove their own events"
    on public.events for delete
    to authenticated
    using (created_by = (select auth.uid()));

create policy "Members can read only their own RSVPs"
    on public.rsvps for select
    to authenticated
    using (attendee_id = (select auth.uid()));

create policy "Members can RSVP as themselves"
    on public.rsvps for insert
    to authenticated
    with check (attendee_id = (select auth.uid()));

create policy "Members can cancel only their own RSVPs"
    on public.rsvps for delete
    to authenticated
    using (attendee_id = (select auth.uid()));

alter publication supabase_realtime add table public.events;
