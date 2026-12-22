package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record VolunteerShiftReplaceRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 2000) String description,
        Set<String> tags,
        @NotNull Long ownerId
) {}
