package org.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ProfileService service;
    @Autowired JdbcTemplate db;

    @Test void signupRequiresCsrfAndStoresHash() throws Exception {
        mvc.perform(post("/signup").param("username","signup-test").param("password","test-password-123"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/signup").with(csrf()).param("username","signup-test").param("password","test-password-123"))
            .andExpect(status().isCreated());
        String hash = db.queryForObject("SELECT password_hash FROM accounts WHERE username='signup-test'", String.class);
        assertNotEquals("test-password-123", hash);
        assertTrue(hash.startsWith("$2"));
        mvc.perform(post("/signup").with(csrf()).param("username","signup-test").param("password","test-password-123"))
            .andExpect(status().isConflict());
        mvc.perform(post("/login").with(csrf()).param("username","signup-test").param("password","test-password-123"))
            .andExpect(redirectedUrl("/dashboard.html"));
    }

    @Test void profileIsPrivateAndScopedToSession() throws Exception {
        service.register("alice-test","test-password-123");
        service.register("bob-test","test-password-123");
        mvc.perform(get("/api/profile")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/api/profile").with(user("alice-test")).with(csrf())
            .param("username","bob-test").param("firstName","Alice"))
            .andExpect(status().isOk());
        assertEquals("", service.read("bob-test").firstName());
        mvc.perform(get("/api/profile").with(user("alice-test")))
            .andExpect(jsonPath("$.firstName").value("Alice"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test void invalidCredentialsAndProfileFieldsAreRejected() throws Exception {
        mvc.perform(post("/signup").with(csrf()).param("username","?").param("password","short"))
            .andExpect(status().isBadRequest());
        service.register("validation-test","test-password-123");
        mvc.perform(post("/api/profile").with(user("validation-test")).with(csrf()).param("email","invalid"))
            .andExpect(status().isBadRequest());
    }
}
