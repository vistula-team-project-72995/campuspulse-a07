package edu.campusevents;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "events", indexes = {
        @Index(name = "events_starts_at_idx", columnList = "starts_at"),
        @Index(name = "events_owner_idx", columnList = "owner_username")
})
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 80)
    private String title;
    @Column(nullable = false, length = 600)
    private String description;
    @Column(nullable = false, length = 100)
    private String location;
    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;
    @Column(nullable = false, length = 20)
    private String category;
    @Column(name = "owner_username", nullable = false, length = 80)
    private String ownerUsername;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Event() {}

    public Event(String title, String description, String location, Instant startsAt,
                 String category, String ownerUsername, Instant createdAt) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.startsAt = startsAt;
        this.category = category;
        this.ownerUsername = ownerUsername;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Instant getStartsAt() { return startsAt; }
    public String getCategory() { return category; }
    public String getOwnerUsername() { return ownerUsername; }
    public Instant getCreatedAt() { return createdAt; }

    public void updateFrom(EventRequest request) {
        title = request.title().trim();
        description = request.description().trim();
        location = request.location().trim();
        startsAt = request.startsAt();
        category = request.category();
    }
}
