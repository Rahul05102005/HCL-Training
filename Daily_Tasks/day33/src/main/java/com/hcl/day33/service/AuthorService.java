package com.hcl.day33.service;

import com.hcl.day33.dto.*;
import com.hcl.day33.entity.Author;
import com.hcl.day33.repository.AuthorRepository;
import com.hcl.day33.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class AuthorService {
    private final AuthorRepository authors;

    public Author find(long id) {
        return authors.findById(id).orElseThrow(() -> new ResourceNotFoundException("Author not found"));
    }

    public AuthorResponse get(long id) { return AuthorResponse.from(find(id)); }

    public List<AuthorResponse> list(boolean lazyDemo) {
        var rows = lazyDemo ? authors.findAll() : authors.withBooks();
        return rows.stream().map(AuthorResponse::from).toList();
    }

    @Transactional
    public AuthorResponse create(AuthorRequest input) {
        return AuthorResponse.from(authors.save(new Author(input.name().strip(), input.email())));
    }
}
