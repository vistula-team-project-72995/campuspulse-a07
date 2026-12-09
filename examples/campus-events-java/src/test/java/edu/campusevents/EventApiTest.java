package edu.campusevents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired EventRepository events;
    @Autowired RsvpRepository rsvps;

    @BeforeEach
    void clearRows() {
        rsvps.deleteAll();
        events.deleteAll();
    }

    @Test
    void createListAndOwnerRulesWork() throws Exception {
        String payload = """
                {"title":"Student Music Night","description":"An open music night for campus students.","location":"Student Hall","startsAt":"%s","category":"Social"}
                """.formatted(Instant.now().plusSeconds(86_400));
        MvcResult created = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/events")
                        .with(httpBasic("alice", "alice-local-demo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/events/")))
                .andReturn();
        JsonNode response = mapper.readTree(created.getResponse().getContentAsString());
        String id = response.get("id").asText();

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Student Music Night"));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/events/" + id)
                        .with(httpBasic("bob", "bob-local-demo")))
                .andExpect(status().isForbidden());

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/events/" + id)
                        .with(httpBasic("alice", "alice-local-demo")))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidEventReturnsBadRequest() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/events")
                        .with(httpBasic("alice", "alice-local-demo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"description\":\"short\",\"location\":\"R\",\"startsAt\":\"2030-01-01T10:00:00Z\",\"category\":\"Social\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void rsvpIsUniqueAndScopedToTheAuthenticatedUser() throws Exception {
        String payload = """
                {"title":"Campus RSVP Test","description":"A workshop used to check RSVP ownership.","location":"Student Hall","startsAt":"%s","category":"Workshop"}
                """.formatted(Instant.now().plusSeconds(86_400));
        MvcResult created = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/events")
                        .with(httpBasic("alice", "alice-local-demo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        String id = mapper.readTree(created.getResponse().getContentAsString()).get("id").asText();
        String rsvpPath = "/api/events/" + id + "/rsvp";

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(rsvpPath)
                        .with(httpBasic("bob", "bob-local-demo")))
                .andExpect(status().isNoContent());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(rsvpPath)
                        .with(httpBasic("bob", "bob-local-demo")))
                .andExpect(status().isConflict());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/rsvps/mine")
                        .with(httpBasic("bob", "bob-local-demo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventIds[0]").value(id));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/rsvps/mine")
                        .with(httpBasic("alice", "alice-local-demo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventIds").isEmpty());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(rsvpPath)
                        .with(httpBasic("bob", "bob-local-demo")))
                .andExpect(status().isNoContent());
    }
}
