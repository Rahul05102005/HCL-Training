package com.hcl.day33.repository;

import com.hcl.day33.entity.Book;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    @EntityGraph(attributePaths="author")
    List<Book> findAllBy(Sort sort);

    @EntityGraph(attributePaths="author")
    Page<Book> findAllBy(Pageable pageable);
}
