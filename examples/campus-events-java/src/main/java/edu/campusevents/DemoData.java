package edu.campusevents;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoData {
    @Bean
    CommandLineRunner seedEvents(EventRepository events) {
        return args -> {
            if (events.count() != 0) return;
            Instant now = Instant.now();
            events.save(new Event(
                    "Design Systems Workshop",
                    "A practical introduction to reusable interface patterns. Bring a laptop and one interface question.",
                    "Room C214", now.plus(4, ChronoUnit.DAYS), "Workshop", "alice", now));
            events.save(new Event(
                    "Quiet Study Session",
                    "A two-hour focused study block with a short break in the middle. Bring your own coursework.",
                    "Library, second floor", now.plus(2, ChronoUnit.DAYS), "Study group", "bob", now));
            events.save(new Event(
                    "Campus Walk and Photo Meetup",
                    "Meet other students for a relaxed walk around campus. No experience or equipment is required.",
                    "Main entrance", now.plus(7, ChronoUnit.DAYS), "Social", "alice", now));
        };
    }
}
