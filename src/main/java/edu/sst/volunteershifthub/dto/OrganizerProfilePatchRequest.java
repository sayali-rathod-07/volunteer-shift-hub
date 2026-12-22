package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record OrganizerProfilePatchRequest(
        @Size(max = 255) String organizationName,
        @Email @Size(max = 255) String contactEmail,
        @Size(max = 1000) String mission,
        Set<String> tags
) {}
