package com.sportx.backend.util;

import com.sportx.backend.exception.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;

import java.util.Arrays;

public final class PaginationSupport {

    private PaginationSupport() {
    }

    public static PageRequest request(int page, int size, String sort, String direction, String... allowedSorts) {
        if (page < 0) {
            throw new BadRequestException("Page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Page size must be between 1 and 100");
        }
        if (sort == null || Arrays.stream(allowedSorts).noneMatch(sort::equals)) {
            throw new BadRequestException("Unsupported sort field");
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Sort direction must be 'asc' or 'desc'");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new BadRequestException("Page offset exceeds the JPA limit");
        }
        Sort order = Sort.by(sortDirection, sort);
        if (!"id".equals(sort) && Arrays.asList(allowedSorts).contains("id")) {
            order = order.and(Sort.by("id"));
        }
        return PageRequest.of(page, size, order);
    }

    public static HttpHeaders headers(Page<?> page) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", Long.toString(page.getTotalElements()));
        headers.add("X-Total-Elements", Long.toString(page.getTotalElements()));
        headers.add("X-Page", Integer.toString(page.getNumber()));
        headers.add("X-Page-Size", Integer.toString(page.getSize()));
        headers.add("X-Total-Pages", Integer.toString(page.getTotalPages()));
        headers.add("X-Has-Next", Boolean.toString(page.hasNext()));
        headers.add("X-Has-Previous", Boolean.toString(page.hasPrevious()));
        return headers;
    }
}
