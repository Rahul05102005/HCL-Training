package com.hcl.day33.repository;

import com.hcl.day33.entity.BorrowRecord;
import org.springframework.data.jpa.repository.*;

public interface BorrowRepository extends JpaRepository<BorrowRecord, Long> {
    long countByBookId(Long bookId);
}
