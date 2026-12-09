package edu.campusevents;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
    private final EventRepository events;
    private final RsvpRepository rsvps;

    public EventService(EventRepository events, RsvpRepository rsvps) {
        this.events = events;
        this.rsvps = rsvps;
    }

    @Transactional(readOnly = true)
    public List<EventView> listEvents() {
        return events.findByStartsAtAfterOrderByStartsAtAsc(Instant.now())
                .stream().map(EventView::from).toList();
    }

    @Transactional
    public EventView create(EventRequest request, String owner) {
        Event event = new Event(request.title().trim(), request.description().trim(),
                request.location().trim(), request.startsAt(), request.category(),
                owner, Instant.now());
        return EventView.from(events.save(event));
    }

    @Transactional
    public EventView update(UUID id, EventRequest request, String owner) {
        Event event = requireOwnerEvent(id, owner);
        event.updateFrom(request);
        return EventView.from(events.save(event));
    }

    @Transactional
    public void delete(UUID id, String owner) {
        Event event = requireOwnerEvent(id, owner);
        rsvps.deleteByEventId(id);
        events.delete(event);
    }

    @Transactional(readOnly = true)
    public List<UUID> myRsvps(String attendee) {
        return rsvps.findByAttendeeUsername(attendee).stream()
                .map(item -> item.getEvent().getId()).toList();
    }

    @Transactional
    public void addRsvp(UUID eventId, String attendee) {
        Event event = events.findById(eventId).orElseThrow(() -> new NoSuchElementException("Event not found."));
        if (rsvps.existsByEventIdAndAttendeeUsername(eventId, attendee)) {
            throw new DuplicateRsvpException("This account already has an RSVP for the event.");
        }
        rsvps.save(new Rsvp(event, attendee, Instant.now()));
    }

    @Transactional
    public void cancelRsvp(UUID eventId, String attendee) {
        if (!events.existsById(eventId)) throw new NoSuchElementException("Event not found.");
        rsvps.deleteByEventIdAndAttendeeUsername(eventId, attendee);
    }

    private Event requireOwnerEvent(UUID id, String owner) {
        Event event = events.findById(id).orElseThrow(() -> new NoSuchElementException("Event not found."));
        if (!event.getOwnerUsername().equals(owner)) {
            throw new AccessDeniedException("Only the event owner may change or remove this event.");
        }
        return event;
    }
}
