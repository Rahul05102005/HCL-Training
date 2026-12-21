package com.hcl.day32.repository;

import com.hcl.day32.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByTitleContainingIgnoreCase(String title);
    Optional<Book> findByIsbn(String isbn);

    @Query("select b from Book b where b.price > :amount order by b.price, b.id")
    List<Book> pricedAbove(@Param("amount") BigDecimal amount);

    @Query(value = "SELECT * FROM books WHERE LOWER(author) = LOWER(:author) ORDER BY id", nativeQuery = true)
    List<Book> byExactAuthor(@Param("author") String author);
}
