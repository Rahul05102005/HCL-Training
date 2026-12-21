package com.hcl.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes=com.hcl.day32.Application.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
class LibraryTest {

    @Autowired BookRepository books;

    @Test
    void queryExamples() {
        var page = books.findByAuthorNameContainingIgnoreCase("SHELL", org.springframework.data.domain.PageRequest.of(0, 5));
        assertEquals("Frankenstein", books.details(page.getContent().getFirst().id).orElseThrow().title);
        assertTrue(books.availableTitles() >= 1);
    }

    @Autowired org.springframework.test.web.servlet.MockMvc mvc;

    @Test
    void catalogLifecycle() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var input = new BookInput("Sea", "Bell", 3);
        var created = mvc.perform(post("/books").contentType("application/json")
                .content(mapper.writeValueAsBytes(input))).andExpect(status().isCreated()).andReturn();
        var path = "/books/" + mapper.readTree(created.getResponse().getContentAsByteArray()).get("id").asLong();
        mvc.perform(get("/books?author=ELL&size=1&sort=title,desc")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Sea"));
        mvc.perform(put(path).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(put(path).contentType("application/json")
                .content(mapper.writeValueAsBytes(new BookInput("Ocean", "Bell", 2))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Ocean"));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }
}
