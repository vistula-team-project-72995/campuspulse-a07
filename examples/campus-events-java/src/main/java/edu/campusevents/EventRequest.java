package edu.campusevents;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record EventRequest(
        @NotBlank @Size(min = 4, max = 80) String title,
        @NotBlank @Size(min = 10, max = 600) String description,
        @NotBlank @Size(min = 2, max = 100) String location,
        @NotNull @Future Instant startsAt,
        @NotBlank String category
) {}
