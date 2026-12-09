package edu.campusevents;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RsvpRepository extends JpaRepository<Rsvp, UUID> {
    boolean existsByEventIdAndAttendeeUsername(UUID eventId, String attendeeUsername);
    List<Rsvp> findByAttendeeUsername(String attendeeUsername);
    long deleteByEventId(UUID eventId);
    long deleteByEventIdAndAttendeeUsername(UUID eventId, String attendeeUsername);
}
