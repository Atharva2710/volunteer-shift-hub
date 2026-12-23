package edu.sst.volunteershifthub.service;

import java.util.List;
import java.util.function.Function;
import java.util.function.LongSupplier;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

final class Input {
    private Input() {}

    static <T> Page<T> page(Pageable paging, LongSupplier count, Function<Pageable, Page<T>> query) {
        // JPA's setFirstResult takes an int, so check huge out-of-range offsets before querying.
        if (paging.getOffset() > Integer.MAX_VALUE) {
            long total = count.getAsLong();
            if (paging.getOffset() >= total) {
                return new PageImpl<>(List.of(), paging, total);
            }
        }
        return query.apply(paging);
    }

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
