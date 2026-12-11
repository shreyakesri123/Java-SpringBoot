package com.cts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.cts.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SpringDataJpaApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository repository;

    @BeforeEach
    void clean() { repository.deleteAll(); }

    @Test
    void crudFlow() throws Exception {
        String body = "{\"username\":\"demo\",\"email\":\"demo@example.com\"}";
        String created = mvc.perform(post("/users/save").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("demo"))
                .andExpect(jsonPath("$.email").value("demo@example.com"))
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(created).get("id").asLong();
        mvc.perform(get("/users/all")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("demo"));
        mvc.perform(get("/users/{id}", id)).andExpect(status().isOk());
        mvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"updated\",\"email\":\"updated@example.com\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("updated"))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
        mvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"email\":\"invalid\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/users/{id}", id)).andExpect(status().isOk());
        mvc.perform(get("/users/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/users/save").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"email\":\"invalid\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
