package com.hcl.day31.service;

import com.hcl.day31.dto.BookRequest;
import com.hcl.day31.dto.BookResponse;
import com.hcl.day31.model.Book;
import com.hcl.day31.repository.BookRepository;
import com.hcl.day31.exception.ResourceNotFoundException;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class BookService {
    private final BookRepository repository;

    private Book find(long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book " + id + " not found"));
    }

    public List<BookResponse> list() {
        return repository.findAll(Sort.by("id")).stream().map(BookResponse::from).toList();
    }

    public BookResponse get(long id) {
        return BookResponse.from(find(id));
    }

    @Transactional
    public BookResponse save(Long id, BookRequest request) {
        var row = id == null ? new Book() : find(id);
        row.apply(request);
        return BookResponse.from(repository.save(row));
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }
}
