package com.previred.people.it;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
public class PersonControllerIT {

  
  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
      .withDatabaseName("people")
      .withUsername("people")
      .withPassword("people");

  @DynamicPropertySource
  static void registerProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  MockMvc mvc;
  @Autowired
  ObjectMapper om;

  @Test
  void createAndListPerson_ok() throws Exception {
    var body = Map.of(
      "rut", "12345678-5",
      "nombre", "Ana",
      "apellido", "Perez",
      "fechaNacimiento", "1990-06-01",
      "calle", "Av. Siempre Viva 123",
      "comuna", "Viña del Mar",
      "region", "Valparaíso"
    );

    mvc.perform(post("/api/v1/persons")
        .contentType(MediaType.APPLICATION_JSON)
        .content(om.writeValueAsString(body)))
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.rut").value("12345678-5"));

    mvc.perform(get("/api/v1/persons"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[0].nombre").value("Ana"));
  }
}
