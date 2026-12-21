package com.hcl.day33.service;

import com.hcl.day33.dto.BorrowResponse;
import com.hcl.day33.entity.BorrowRecord;
import com.hcl.day33.exception.BorrowException;
import com.hcl.day33.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
public class BorrowService {
    private final BookService catalog;
    private final BookRepository books;
    private final BorrowRepository records;
    private final BorrowAudit audit;

    @Transactional(propagation=Propagation.REQUIRED)
    public BorrowResponse borrow(long id, String borrower, boolean failAfterFlush) {
        var book = catalog.find(id);
        audit.record(id);
        book.takeCopy();
        books.flush();
        if (failAfterFlush) throw new BorrowException("Demo failure after inventory flush");
        var record = records.saveAndFlush(new BorrowRecord(book, borrower.strip()));
        return new BorrowResponse(record.getId(), id, record.getBorrower(), book.getAvailableCopies(), book.getVersion());
    }
}
