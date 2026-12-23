package edu.sst.volunteershifthub.dto;

import java.util.List;

final class RequestValues {
    private RequestValues() {}

    static String trim(String value) {
        return value == null ? null : value.strip();
    }

    static List<String> trimTags(List<String> values) {
        return values == null ? null : values.stream().map(RequestValues::trim).toList();
    }
}
