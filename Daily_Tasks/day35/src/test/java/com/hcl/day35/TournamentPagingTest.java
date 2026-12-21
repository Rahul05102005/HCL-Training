package com.hcl.day35;

import com.sportx.backend.util.PaginationSupport;
import com.sportx.backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TournamentPagingTest {
    @Test
    void allowedSortAndSize() {
        var page = PaginationSupport.request(1, 10, "name", "desc", "name", "startDate");
        assertEquals(10, page.getOffset());
        assertTrue(page.getSort().getOrderFor("name").isDescending());
        assertThrows(BadRequestException.class, () ->
                PaginationSupport.request(0, 0, "name", "asc", "name"));
    }
}
