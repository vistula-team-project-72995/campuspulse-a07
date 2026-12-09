insert into public.events (title, description, location, starts_at, category, created_by)
values
    (
        'Design Systems Workshop',
        'A practical introduction to reusable interface patterns. Bring a laptop and one interface question.',
        'Room C214',
        now() + interval '4 days',
        'Workshop',
        null
    ),
    (
        'Quiet Study Session',
        'A two-hour focused study block with a short break in the middle. Students can bring their own coursework.',
        'Library, second floor',
        now() + interval '2 days',
        'Study group',
        null
    ),
    (
        'Campus Walk and Photo Meetup',
        'Meet other students for a relaxed walk around campus. No experience or equipment is required.',
        'Main entrance',
        now() + interval '7 days',
        'Social',
        null
    );
