package com.hcl.day33.repository;

import com.hcl.day33.entity.Author;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    @Query("select distinct a from Author a left join fetch a.books order by a.id")
    List<Author> withBooks();
}
