package com.sportx.backend;

import com.sportx.backend.util.PaginationSupport;
import com.sportx.backend.exception.BadRequestException;
import com.sportx.backend.repository.TeamRepository;
import com.sportx.backend.repository.TournamentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
class TeamReviewTest {
    @Test
    void namesHaveStableOrdering() {
        var page = PaginationSupport.request(0, 10, "name", "asc", "name", "id");
        assertEquals("id", page.getSort().toList().getLast().getProperty());
    }

    @Test
    void oversizedOffsetIsBadInput() {
        assertThrows(BadRequestException.class, () ->
                PaginationSupport.request(Integer.MAX_VALUE, 2, "id", "asc", "id"));
    }

    @Test
    @Transactional
    void capacityChecksCanLockBothParents(@Autowired TournamentRepository tournaments,
                                          @Autowired TeamRepository teams) {
        assertTrue(tournaments.lockById(1L).isPresent());
        assertTrue(teams.lockById(1L).isPresent());
        assertTrue(teams.lockById(-1L).isEmpty());
    }
}
