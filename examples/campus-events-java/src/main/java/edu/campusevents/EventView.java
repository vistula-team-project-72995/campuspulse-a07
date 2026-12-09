package edu.campusevents;

import java.time.Instant;
import java.util.UUID;

public record EventView(UUID id, String title, String description, String location,
                        Instant starts_at, String category, String owner, Instant created_at) {
    static EventView from(Event event) {
        return new EventView(event.getId(), event.getTitle(), event.getDescription(),
                event.getLocation(), event.getStartsAt(), event.getCategory(),
                event.getOwnerUsername(), event.getCreatedAt());
    }
}
