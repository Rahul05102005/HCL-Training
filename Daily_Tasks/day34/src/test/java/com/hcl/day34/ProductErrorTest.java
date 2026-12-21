package com.hcl.day34;

import com.hcl.day34.controller.ProductController;
import com.hcl.day34.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductErrorTest {
    @MockBean ProductService service;

    @Test
    void unexpectedFailureHidesInternalDetails(@Autowired MockMvc mvc) throws Exception {
        when(service.get(7L)).thenThrow(new IllegalStateException("internal diagnostic"));
        mvc.perform(get("/api/products/7"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Product operation failed"));
    }
}
