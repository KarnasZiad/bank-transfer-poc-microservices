package com.bank.poc.beneficiary;

import com.bank.poc.beneficiary.domain.BeneficiaryType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.config.enabled=false"
})
@AutoConfigureMockMvc
class BeneficiaryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void create_then_get() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "nom", "Doe",
                "prenom", "John",
                "rib", "RIB-123",
                "type", BeneficiaryType.PHYSIQUE.name()
        ));

        String response = mockMvc.perform(post("/api/beneficiaires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/beneficiaires/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rib").value("RIB-123"));
    }
}
