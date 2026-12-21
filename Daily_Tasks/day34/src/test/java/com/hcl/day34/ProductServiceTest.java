package com.hcl.day34;

import com.hcl.day34.dto.ProductRequest;
import com.hcl.day34.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductServiceTest {
    @Autowired ProductService service;

    @Test
    void preventsDuplicateRename() {
        var input = new ProductRequest(" COURT ball ", "Mesh", "Sports", BigDecimal.TEN, 5);
        assertThrows(DuplicateKeyException.class, () -> service.replace(2, input));
        assertEquals("Water Bottle", service.get(2).name());
    }

    @Test
    void rejectsOverflowingOffsets() {
        assertThrows(IllegalArgumentException.class, () -> service.list(null, Integer.MAX_VALUE, 100));
    }
}
