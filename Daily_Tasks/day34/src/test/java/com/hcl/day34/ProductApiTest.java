package com.hcl.day34;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductApiTest {
    static final String URL = "/api/products";
    static final String BODY = """
            {"name":" Practice Net ","description":"Mesh","category":"Sports","price":15.50,"quantity":3}
            """;
    @Autowired MockMvc mvc;

    @Test
    void lifecycle() throws Exception {
        String path = mvc.perform(post(URL).contentType("application/json").content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Practice Net"))
                .andExpect(jsonPath("$.createdAt").exists()).andReturn().getResponse().getHeader("Location");
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(3));
        mvc.perform(put(path).contentType("application/json").content(BODY.replace("Mesh", "Nylon")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Nylon"));
        mvc.perform(patch(path).contentType("application/json").content("""
                {"quantity":0}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(0))
                .andExpect(jsonPath("$.description").value("Nylon"));
        mvc.perform(delete(path)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(path)).andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").exists());
        mvc.perform(delete(path)).andExpect(status().isNotFound());
    }

    @Test
    void validation() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.length()").value(5));
        mvc.perform(put(URL + "/1").contentType("application/json").content(BODY.replace("15.50", "0")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidPatchLeavesProductIntact() throws Exception {
        for (String field : new String[]{"quantity:-1", "name:null", "id:9", "quantity:1.2"}) {
            String[] pair = field.split(":");
            mvc.perform(patch(URL + "/1").contentType("application/json")
                    .content("{\"" + pair[0] + "\":" + pair[1] + "}")).andExpect(status().isBadRequest());
        }
        mvc.perform(get(URL + "/1")).andExpect(jsonPath("$.quantity").value(12));
    }

    @Test
    void duplicate() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(BODY.replace("Practice Net","court ball")))
                .andExpect(status().isConflict());
    }

    @Test
    void search() throws Exception {
        for (String term : new String[]{"COURT", "sports"}) {
            mvc.perform(get(URL + "/search").param("q", term)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].name").value("Court Ball"));
        }
    }

    @Test
    void pages() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(header().string("X-Total-Count", "2"));
        mvc.perform(get(URL + "/page?page=1&size=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Water Bottle"))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        mvc.perform(get(URL + "/page?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get(URL + "/page?page=abc")).andExpect(status().isBadRequest());
    }
}
