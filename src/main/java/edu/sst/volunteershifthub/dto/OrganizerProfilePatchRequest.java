package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public class OrganizerProfilePatchRequest {
    private String organizationName;
    private String email;
    private String mission;
    private List<String> causes;

    public String organizationName() {
        return organizationName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String email() {
        return email;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = email;
    }

    public String mission() {
        return mission;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setMission(String mission) {
        this.mission = mission;
    }

    public List<String> causes() {
        return causes;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setCauses(List<String> causes) {
        this.causes = causes;
    }
}
