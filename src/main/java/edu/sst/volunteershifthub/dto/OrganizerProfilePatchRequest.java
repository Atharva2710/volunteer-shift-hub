package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;

public record OrganizerProfilePatchRequest(@JsonSetter(nulls = Nulls.FAIL) String organizationName, @JsonSetter(nulls = Nulls.FAIL) String email, @JsonSetter(nulls = Nulls.FAIL) String mission, @JsonSetter(nulls = Nulls.FAIL) List<String> causes) {}
