package com.hcl.books;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    @EntityGraph(attributePaths="author")
    Page<Book> findByAuthorNameContainingIgnoreCase(String author, Pageable page);

    @Query("select b from Book b join fetch b.author where b.id = :id")
    Optional<Book> details(Long id);

    @Query(value="select count(*) from books where copies > 0", nativeQuery=true)
    long availableTitles();
}

interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByName(String name);
}

