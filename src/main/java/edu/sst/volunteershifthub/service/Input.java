package edu.sst.volunteershifthub.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Input {
    private Input() {}

    static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value.strip();
    }

    static List<String> tags(List<String> values, String field) {
        if (values == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return values.stream().map(value -> required(value, field + " entry")).distinct().toList();
    }
}
