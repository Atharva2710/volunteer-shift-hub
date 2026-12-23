package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record OrganizerProfileCreateRequest(
        @NotBlank @Size(min = 2, max = 100) String organizationName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String mission,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> causes) {
    public OrganizerProfileCreateRequest {
        organizationName = RequestValues.trim(organizationName);
        email = RequestValues.trim(email);
        mission = RequestValues.trim(mission);
        causes = RequestValues.trimTags(causes);
    }
}
