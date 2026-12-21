package com.hcl.day33;

import com.hcl.day33.dto.*;
import com.hcl.day33.exception.BorrowException;
import com.hcl.day33.repository.*;
import com.hcl.day33.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.concurrent.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LibraryTest {
    @Autowired AuthorService authors;
    @Autowired BookService books;
    @Autowired BookRepository repository;
    @Autowired BorrowRepository records;
    @Autowired BorrowService loans;
    @Autowired StudentRepository students;
    @Autowired CourseRepository courses;
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory factory;
    @Autowired TransactionTemplate tx;
    @Autowired JdbcTemplate sql;

    private BookRequest input(long author) {
        return new BookRequest("Review", "9780000000003", BigDecimal.TEN, 2, author, 0L);
    }

    @Test
    @Transactional
    void owningAndInverseSides() {
        var book = books.save(null, input(1));
        assertTrue(authors.find(1).getBooks().contains(books.find(book.id())));
        books.save(book.id(), input(2));
        assertFalse(authors.find(1).getBooks().contains(books.find(book.id())));
        em.flush();
        em.clear();
        assertTrue(authors.get(2).books().stream().anyMatch(b -> b.id().equals(book.id())));
    }

    @Test
    @Transactional
    void enrollmentPersists() {
        var student = students.findById(2L).orElseThrow();
        student.enroll(courses.findById(2L).orElseThrow());
        em.flush();
        em.clear();
        assertEquals(2, students.findById(2L).orElseThrow().getCourses().size());
        assertEquals(2, courses.findById(2L).orElseThrow().getStudents().size());
    }

    @Test
    void sortedPages() {
        var first = books.page(0,5,"title","asc");
        assertEquals("Bleak House",first.content().getFirst().title());
        assertTrue(first.first());
        assertFalse(first.last());
        assertTrue(books.page(1,5,"title","asc").last());
        assertEquals("Persuasion",books.list("title","desc").getFirst().title());
        assertThrows(IllegalArgumentException.class, () -> books.list("unknown","asc"));
    }

    @Test
    void measureLazyAndFetchJoin() {
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        System.out.println("BEGIN LAZY");
        var lazy = authors.list(true);
        long before = stats.getPrepareStatementCount();
        stats.clear();
        System.out.println("BEGIN FETCH JOIN");
        var joined = authors.list(false);
        long after = stats.getPrepareStatementCount();
        System.out.printf("QUERY COUNTS authors=%d lazy=%d join=%d%n", lazy.size(), before, after);
        assertEquals(lazy.size()+1, before);
        assertEquals(1, after);
        assertEquals(new java.util.HashSet<>(lazy), new java.util.HashSet<>(joined));
        assertEquals(lazy.size(),joined.size());
    }

    @Test
    void failedBorrowRollsBackButAuditCommits() {
        var original = books.get(1);
        long count = records.countByBookId(1L);
        int attempts = attempts();
        assertThrows(BorrowException.class, () -> loans.borrow(1,"demo",true));
        var after = books.get(1);
        assertEquals(original,after);
        assertEquals(count,records.countByBookId(1L));
        assertEquals(attempts+1,attempts());
        System.out.printf("ROLLBACK copies=%d -> %d version=%d -> %d loans=%d attempts=%d -> %d%n",
                original.availableCopies(),after.availableCopies(),original.version(),after.version(),count,attempts,attempts());
    }

    private int attempts() {
        return sql.queryForObject("select count(*) from borrow_attempts where book_id=1",Integer.class);
    }

    @Test
    void successfulBorrow() {
        var before = books.get(2);
        var response = loans.borrow(2,"demo",false);
        assertEquals(before.availableCopies()-1, response.availableCopies());
        assertEquals(before.version()+1, response.version());
        assertTrue(records.existsById(response.recordId()));
    }

    @Test
    void outOfStock() {
        assertThrows(BorrowException.class, () -> loans.borrow(3,"demo",false));
        assertEquals(0,records.countByBookId(3L));
    }

    @Test
    void twoTransactionsReadSameVersion() throws Exception {
        var bothRead = new CyclicBarrier(2);
        var committed = new CountDownLatch(1);
        var before = books.get(5);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var winner = pool.submit(() -> {
                try {
                    tx.executeWithoutResult(status -> updateAfterRead(5, bothRead, null, before.version()));
                } finally {
                    committed.countDown();
                }
            });
            var loser = pool.submit(() -> tx.executeWithoutResult(status ->
                    updateAfterRead(5, bothRead, committed, before.version())));
            winner.get(45,TimeUnit.SECONDS);
            var failure = assertThrows(ExecutionException.class, () -> loser.get(45,TimeUnit.SECONDS));
            assertInstanceOf(OptimisticLockingFailureException.class, failure.getCause());
            var after = books.get(5);
            assertEquals(before.availableCopies()-1, after.availableCopies());
            assertEquals(before.version()+1,after.version());
            System.out.printf("CONCURRENT book=5 bothRead=%d winnerVersion=%d copies=%d -> %d loser=%s%n",
                    before.version(),after.version(),before.availableCopies(),after.availableCopies(),
                    failure.getCause().getClass().getSimpleName());
        }
    }

    private void updateAfterRead(long id, CyclicBarrier barrier, CountDownLatch wait, long version) {
        var book = repository.findById(id).orElseThrow();
        assertEquals(version,book.getVersion());
        try {
            barrier.await(30,TimeUnit.SECONDS);
            if (wait != null) assertTrue(wait.await(30,TimeUnit.SECONDS));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
        book.takeCopy();
        repository.flush();
    }
}
