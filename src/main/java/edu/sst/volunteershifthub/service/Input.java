package edu.sst.volunteershifthub.service;

import java.util.List;
import edu.sst.volunteershifthub.exception.InvalidRequestException;

final class Input {
    private Input() {}

    static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.strip();
    }

    static List<String> tags(List<String> values, String field) {
        if (values == null) {
            throw new InvalidRequestException(field + " is required");
        }
        return values.stream().map(value -> required(value, field + " entry")).distinct().toList();
    }
}
