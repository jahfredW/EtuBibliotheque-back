package com.openclassrooms.etudiant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.etudiant.entities.User;
import com.openclassrooms.etudiant.repository.StudentRepository;
import com.openclassrooms.etudiant.repository.UserRepository;
import com.openclassrooms.etudiant.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Base64;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Test d'intégration : de la requête HTTP jusqu'à MySQL, avec le vrai filtre JWT
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class StudentControllerTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:latest");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
        registry.add("jwt.secret",
                () -> Base64.getEncoder().encodeToString("cle-de-test-0123456789-0123456789".getBytes()));
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;

    private String token;

    @BeforeEach
    void logIn() throws Exception {
        User agent = new User();
        agent.setFirstName("John");
        agent.setLastName("Doe");
        agent.setLogin("agent");
        agent.setPassword("secret");
        userService.register(agent);

        String body = mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("login", "agent", "password", "secret"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = objectMapper.readTree(body).get("token").asText();
    }

    @AfterEach
    void clean() {
        studentRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private Map<String, String> student(String email) {
        return Map.of("firstName", "Ada", "lastName", "Lovelace", "email", email);
    }

    private long create(String email) throws Exception {
        String body = mockMvc.perform(authorized(post("/api/student")).content(json(student(email))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    // créer, lister, consulter, modifier, supprimer, puis vérifier le 404
    @Test
    void fullCrud() throws Exception {
        long id = create("ada@example.com");

        mockMvc.perform(authorized(get("/api/student")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].email").value("ada@example.com"));
        mockMvc.perform(authorized(get("/api/student/" + id)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Ada"));
        mockMvc.perform(authorized(put("/api/student/" + id)).content(json(student("new@example.com"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("new@example.com"));
        mockMvc.perform(authorized(delete("/api/student/" + id)))
                .andExpect(status().isNoContent());
        mockMvc.perform(authorized(get("/api/student/" + id)))
                .andExpect(status().isNotFound());
    }

    // e-mail en double ou mal formé : 400
    @Test
    void duplicateEmailAndInvalidDataAreRefused() throws Exception {
        create("ada@example.com");

        mockMvc.perform(authorized(post("/api/student")).content(json(student("ada@example.com"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(authorized(post("/api/student")).content(json(student("pas-un-mail"))))
                .andExpect(status().isBadRequest());
    }

    // sans token, avec un mauvais en-tête ou un faux token : 401
    @Test
    void requestsWithoutValidTokenAreRefused() throws Exception {
        mockMvc.perform(get("/api/student")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student").header("Authorization", "Basic abc"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student").header("Authorization", "Bearer faux.token.ici"))
                .andExpect(status().isUnauthorized());
    }

    // le token d’un agent supprimé ne fonctionne plus
    @Test
    void tokenOfDeletedUserIsRefused() throws Exception {
        userRepository.deleteAll();

        mockMvc.perform(authorized(get("/api/student"))).andExpect(status().isUnauthorized());
    }

    // mauvais mot de passe : 401
    @Test
    void wrongPasswordIsRefused() throws Exception {
        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("login", "agent", "password", "faux"))))
                .andExpect(status().isUnauthorized());
    }
}
