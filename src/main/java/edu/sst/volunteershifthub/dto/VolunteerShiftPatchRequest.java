package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Size;
import java.util.Set;

public record VolunteerShiftPatchRequest(
        @Size(max = 255) String title,
        @Size(max = 2000) String description,
        Set<String> tags,
        Long ownerId
) {}
