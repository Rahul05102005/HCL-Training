package com.hcl.day33.dto;

import com.hcl.day33.entity.Author;
import java.util.List;

public record AuthorResponse(Long id, String name, String email, List<BookResponse> books) {
    public static AuthorResponse from(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getEmail(),
                author.getBooks().stream().map(BookResponse::from).toList());
    }
}
