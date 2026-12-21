package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public record VolunteerShiftPatchRequest(@JsonSetter(nulls = Nulls.FAIL) String title, @JsonSetter(nulls = Nulls.FAIL) String description, @JsonSetter(nulls = Nulls.FAIL) List<String> causeTags, @JsonSetter(nulls = Nulls.FAIL) Long ownerId) {}
