package com.cdac.harness.module4_rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Module3And4RestIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullCrudLifecycleWorksOverRest() throws Exception {
        // 1. CREATE (POST /api/books -> 201 Created)
        String createJson = """
                {
                  "title": "Spring in Action",
                  "isbn": "978-1617294945",
                  "authorName": "Craig Walls"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Spring in Action"))
                .andExpect(jsonPath("$.authorName").value("Craig Walls"))
                .andExpect(jsonPath("$.available").value(true));

        // 2. LIST & SEARCH (GET /api/books?author=Craig Walls -> 200 OK)
        mockMvc.perform(get("/api/books").param("author", "craig walls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isbn").value("978-1617294945"));

        // 3. DUPLICATE ISBN VALIDATION (-> 400 Bad Request)
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));

        // 4. NOT FOUND (-> 404 Not Found)
        mockMvc.perform(get("/api/books/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void patchAvailabilityAndDeleteBook() throws Exception {
        String response = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Clean Code",
                                  "isbn": "978-0132350884",
                                  "authorName": "Robert Martin"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extract ID cleanly without extra ObjectMapper setup
        String id = response.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1");

        // Borrow book (available = false)
        mockMvc.perform(patch("/api/books/{id}/availability", id)
                        .param("available", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        // Delete book -> 204 No Content
        mockMvc.perform(delete("/api/books/{id}", id))
                .andExpect(status().isNoContent());

        // Verify deleted -> 404 Not Found
        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound());
    }
}
