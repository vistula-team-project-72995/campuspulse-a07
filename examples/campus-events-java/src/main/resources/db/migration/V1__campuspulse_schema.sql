create table events (
    id uuid primary key,
    title varchar(80) not null,
    description varchar(600) not null,
    location varchar(100) not null,
    starts_at timestamp with time zone not null,
    category varchar(20) not null,
    owner_username varchar(80) not null,
    created_at timestamp with time zone not null,
    constraint events_title_length check (char_length(trim(title)) between 4 and 80),
    constraint events_description_length check (char_length(trim(description)) between 10 and 600),
    constraint events_location_length check (char_length(trim(location)) between 2 and 100),
    constraint events_category_allowed check (category in ('Workshop', 'Social', 'Study group', 'Sports', 'Talk'))
);

create index events_starts_at_idx on events (starts_at);
create index events_owner_idx on events (owner_username);

create table rsvps (
    id uuid primary key,
    event_id uuid not null,
    attendee_username varchar(80) not null,
    created_at timestamp with time zone not null,
    constraint rsvp_event_fk foreign key (event_id) references events(id) on delete cascade,
    constraint one_rsvp_per_person_per_event unique (event_id, attendee_username)
);

create index rsvps_attendee_idx on rsvps (attendee_username);

