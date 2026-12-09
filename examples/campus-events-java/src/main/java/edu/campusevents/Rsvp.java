package edu.campusevents;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rsvps",
        uniqueConstraints = @UniqueConstraint(name = "one_rsvp_per_person_per_event",
                columnNames = {"event_id", "attendee_username"}),
        indexes = @Index(name = "rsvps_attendee_idx", columnList = "attendee_username"))
public class Rsvp {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, foreignKey = @ForeignKey(name = "rsvp_event_fk"))
    private Event event;
    @Column(name = "attendee_username", nullable = false, length = 80)
    private String attendeeUsername;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Rsvp() {}

    public Rsvp(Event event, String attendeeUsername, Instant createdAt) {
        this.event = event;
        this.attendeeUsername = attendeeUsername;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public Event getEvent() { return event; }
    public String getAttendeeUsername() { return attendeeUsername; }
    public Instant getCreatedAt() { return createdAt; }
}
