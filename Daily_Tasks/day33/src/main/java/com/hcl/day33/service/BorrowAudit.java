package com.hcl.day33.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
public class BorrowAudit {
    private final JdbcTemplate jdbc;

    // Track attempts independently. This table never changes inventory.
    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void record(long bookId) {
        jdbc.update("insert into borrow_attempts (book_id) values (?)", bookId);
    }
}
