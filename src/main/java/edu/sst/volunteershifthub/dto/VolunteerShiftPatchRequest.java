package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class VolunteerShiftPatchRequest {
    @Size(min = 2, max = 100)
    private String title;
    @Size(min = 5, max = 1000)
    private String description;
    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> causeTags;
    @Positive
    private Long ownerId;

    public String title() {
        return title;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTitle(String title) {
        this.title = RequestValues.trim(title);
    }

    public String description() {
        return description;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = RequestValues.trim(description);
    }

    public List<String> causeTags() {
        return causeTags;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setCauseTags(List<String> causeTags) {
        this.causeTags = RequestValues.trimTags(causeTags);
    }

    public Long ownerId() {
        return ownerId;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
