package com.hcl.day33.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record BookPage(List<BookResponse> content, int currentPage, int pageSize,
                       long totalElements, int totalPages, boolean first, boolean last) {
    public static BookPage from(Page<BookResponse> page) {
        return new BookPage(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
    }
}
