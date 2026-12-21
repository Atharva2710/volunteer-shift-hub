package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public class VolunteerShiftPatchRequest {
    private String title;
    private String description;
    private List<String> causeTags;
    private Long ownerId;

    public String title() {
        return title;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTitle(String title) {
        this.title = title;
    }

    public String description() {
        return description;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> causeTags() {
        return causeTags;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setCauseTags(List<String> causeTags) {
        this.causeTags = causeTags;
    }

    public Long ownerId() {
        return ownerId;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
