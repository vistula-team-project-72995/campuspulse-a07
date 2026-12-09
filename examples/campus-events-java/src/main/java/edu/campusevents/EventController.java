package edu.campusevents;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping("/events")
    public List<EventView> listEvents() {
        return service.listEvents();
    }

    @GetMapping("/me")
    public Map<String, String> me(Authentication auth) {
        return Map.of("username", auth.getName());
    }

    @PostMapping("/events")
    public ResponseEntity<EventView> create(@Valid @RequestBody EventRequest request, Authentication auth) {
        EventView created = service.create(request, auth.getName());
        return ResponseEntity.created(URI.create("/api/events/" + created.id())).body(created);
    }

    @PutMapping("/events/{id}")
    public EventView update(@PathVariable UUID id, @Valid @RequestBody EventRequest request, Authentication auth) {
        return service.update(id, request, auth.getName());
    }

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication auth) {
        service.delete(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rsvps/mine")
    public Map<String, List<UUID>> myRsvps(Authentication auth) {
        return Map.of("eventIds", service.myRsvps(auth.getName()));
    }

    @PostMapping("/events/{id}/rsvp")
    public ResponseEntity<Void> addRsvp(@PathVariable UUID id, Authentication auth) {
        service.addRsvp(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/events/{id}/rsvp")
    public ResponseEntity<Void> cancelRsvp(@PathVariable UUID id, Authentication auth) {
        service.cancelRsvp(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
