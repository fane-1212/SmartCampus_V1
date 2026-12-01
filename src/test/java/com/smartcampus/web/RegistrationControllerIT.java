package com.smartcampus.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RegistrationControllerIT {

  @Autowired MockMvc mockMvc;

  private void postJson(String url, String json, int expectedStatus) throws Exception {
    mockMvc
        .perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().is(expectedStatus));
  }

  @Test
  void register_thenLogin_works() throws Exception {
    postJson(
        "/api/auth/register", "{\"email\":\"it.nouveau@ensa.ma\",\"password\":\"motdepasse1\"}", 201);

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"it.nouveau@ensa.ma\",\"password\":\"motdepasse1\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.role").value("ETUDIANT"));
  }

  @Test
  void register_withNonInstitutionalEmail_returns400() throws Exception {
    postJson("/api/auth/register", "{\"email\":\"x@gmail.com\",\"password\":\"motdepasse1\"}", 400);
  }

  @Test
  void register_twice_returns409() throws Exception {
    String body = "{\"email\":\"it.doublon@ensa.ma\",\"password\":\"motdepasse1\"}";
    postJson("/api/auth/register", body, 201);
    postJson("/api/auth/register", body, 409);
  }
}
