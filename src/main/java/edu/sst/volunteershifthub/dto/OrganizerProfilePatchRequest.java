package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class OrganizerProfilePatchRequest {
    @Size(min = 2, max = 100)
    private String organizationName;
    @Pattern(regexp = "(?s).+") @Email @Size(max = 254)
    private String email;
    @Size(min = 5, max = 1000)
    private String mission;
    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> causes;

    public String organizationName() {
        return organizationName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOrganizationName(String organizationName) {
        this.organizationName = RequestValues.trim(organizationName);
    }

    public String email() {
        return email;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = RequestValues.trim(email);
    }

    public String mission() {
        return mission;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setMission(String mission) {
        this.mission = RequestValues.trim(mission);
    }

    public List<String> causes() {
        return causes;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setCauses(List<String> causes) {
        this.causes = RequestValues.trimTags(causes);
    }
}
