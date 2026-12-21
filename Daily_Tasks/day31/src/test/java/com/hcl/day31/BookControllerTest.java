package com.hcl.day31;

import com.hcl.day31.service.BookService;
import com.hcl.day31.controller.BookController;
import com.hcl.day31.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {
    @Autowired MockMvc mvc;
    private static final String URL = "/api/books";

    @Test
    void crud() throws Exception {
        mvc.perform(get(URL)).andExpect(jsonPath("$[0].title").value("Emma"));
        String body = "{\"title\":\"Emma\",\"author\":\"Jane Austen\",\"isbn\":\"9780141439587\",\"price\":299}";
        var created = mvc.perform(post(URL).contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.price").value(299.0)).andReturn();
        String path = created.getResponse().getHeader("Location");
        mvc.perform(get(path)).andExpect(jsonPath("$.isbn").value("9780141439587"));
        mvc.perform(put(path).contentType("application/json").content(body.replace("Emma", "Updated")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated"));
        mvc.perform(delete(path)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(path)).andExpect(status().isNotFound()).andExpect(jsonPath("$.path").value(path));
    }

    @Test
    void errors() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(get(URL+"/abc")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(patch(URL+"/1")).andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.status").value(405));
        mvc.perform(post(URL).contentType("text/plain").content("bad")).andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void serverFailureDoesNotLeakDetails() throws Exception {
        var service = mock(BookService.class);
        when(service.list()).thenThrow(new IllegalStateException("internal details"));
        MockMvcBuilders.standaloneSetup(new BookController(service)).setControllerAdvice(new GlobalExceptionHandler())
                .build().perform(get(URL)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Unexpected server error"));
    }

    @Test
    void swagger() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(jsonPath("$.components.schemas.ApiError.properties.message").exists())
                .andExpect(jsonPath("$.paths['/api/books'].post.responses['201']").exists());
    }
}
