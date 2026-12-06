package com.epam.ecommerce;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Runs end-to-end against PostgreSQL when RUN_PG_IT=true is set in the environment. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "RUN_PG_IT", matches = "true")
class EcommerceApplicationIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void fullPostgresUserJourneyWorksEndToEnd() throws Exception {
        String userRes = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Harsha\",\"email\":\"harsha.pg@example.com\",\"password\":\"password123\",\"phone\":\"9999999999\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long userId = objectMapper.readTree(userRes).get("id").asLong();

        String prodRes = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Headphones\",\"category\":\"Audio\",\"description\":\"Wireless ANC\",\"price\":200.00,\"stock\":10}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long productId = objectMapper.readTree(prodRes).get("id").asLong();

        mockMvc.perform(post("/api/users/" + userId + "/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(2));

        mockMvc.perform(post("/api/users/" + userId + "/orders").param("discountPercent", "10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(360.0))
                .andExpect(jsonPath("$.items[0].productName").value("Headphones"));

        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(8));

        mockMvc.perform(get("/api/users/" + userId + "/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].total").value(360.0));
    }
}
