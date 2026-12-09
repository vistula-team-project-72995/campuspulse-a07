begin;

select plan(15);

select has_table('public', 'events', 'events table exists');
select has_table('public', 'rsvps', 'rsvps table exists');
select ok(
    (select relrowsecurity from pg_class where oid = 'public.events'::regclass),
    'events has row level security enabled'
);
select ok(
    (select relrowsecurity from pg_class where oid = 'public.rsvps'::regclass),
    'rsvps has row level security enabled'
);
select is(
    (select count(*)::integer from public.events),
    3,
    'seed data contains three public events'
);

insert into auth.users (
    id, aud, role, email, encrypted_password, email_confirmed_at,
    raw_app_meta_data, raw_user_meta_data, created_at, updated_at
) values
    ('11111111-1111-4111-8111-111111111111', 'authenticated', 'authenticated', 'alice@campuspulse.local', '', now(), '{"provider":"email","providers":["email"]}', '{}', now(), now()),
    ('22222222-2222-4222-8222-222222222222', 'authenticated', 'authenticated', 'bob@campuspulse.local', '', now(), '{"provider":"email","providers":["email"]}', '{}', now(), now())
on conflict (id) do nothing;

set local role authenticated;
select set_config(
    'request.jwt.claims',
    '{"sub":"11111111-1111-4111-8111-111111111111","role":"authenticated"}',
    true
);
select is(
    auth.uid()::text,
    '11111111-1111-4111-8111-111111111111',
    'the test request carries the expected authenticated user'
);

select lives_ok(
    $$
        insert into public.events (title, description, location, starts_at, category, created_by)
        values (
            'RLS Policy Test',
            'A test event written as the authenticated owner.',
            'Test room',
            now() + interval '1 day',
            'Workshop',
            auth.uid()
        )
    $$,
    'a member can create an event with their own user id'
);
select lives_ok(
    $$
        insert into public.rsvps (event_id, attendee_id)
        select id, auth.uid() from public.events where title = 'RLS Policy Test'
    $$,
    'a member can RSVP as their authenticated user'
);
select is(
    (select count(*)::integer from public.rsvps),
    1,
    'the attendee can read their own RSVP'
);

select set_config(
    'request.jwt.claims',
    '{"sub":"22222222-2222-4222-8222-222222222222","role":"authenticated"}',
    true
);
select is(
    (select count(*)::integer from public.rsvps),
    0,
    'another attendee cannot read the first member RSVP'
);
select throws_ok(
    $$
        insert into public.rsvps (event_id, attendee_id)
        select id, '11111111-1111-4111-8111-111111111111'
        from public.events where title = 'RLS Policy Test'
    $$,
    '42501',
    null,
    'another member cannot create an RSVP for the first member'
);

select set_config(
    'request.jwt.claims',
    '{"sub":"11111111-1111-4111-8111-111111111111","role":"authenticated"}',
    true
);
select throws_ok(
    $$
        insert into public.rsvps (event_id, attendee_id)
        select id, auth.uid() from public.events where title = 'RLS Policy Test'
    $$,
    '23505',
    null,
    'the unique constraint blocks a duplicate RSVP'
);
select lives_ok(
    $$ delete from public.rsvps where attendee_id = auth.uid() $$,
    'a member can cancel their own RSVP'
);
select is(
    (select count(*)::integer from public.rsvps),
    0,
    'cancellation removes the attendee relationship'
);
select throws_ok(
    $$
        insert into public.events (title, description, location, starts_at, category, created_by)
        values (
            'Forged Owner Test',
            'This write tries to claim a different identity.',
            'Test room',
            now() + interval '1 day',
            'Workshop',
            '22222222-2222-4222-8222-222222222222'
        )
    $$,
    '42501',
    null,
    'a member cannot create an event for another user'
);

select * from finish();
rollback;
