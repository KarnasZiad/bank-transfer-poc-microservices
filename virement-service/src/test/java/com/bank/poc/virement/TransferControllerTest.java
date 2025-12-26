package com.bank.poc.virement;

import com.bank.poc.virement.clients.BeneficiaryClient;
import com.bank.poc.virement.domain.TransferType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.config.enabled=false"
})
@AutoConfigureMockMvc
class TransferControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    BeneficiaryClient beneficiaryClient;

    @Test
    void create_then_get() throws Exception {
        when(beneficiaryClient.getById(anyLong())).thenReturn(Map.of("id", 1));

        String body = objectMapper.writeValueAsString(Map.of(
                "beneficiaryId", 1,
                "sourceRib", "SRC-RIB-999",
                "montant", 100.50,
                "description", "Test virement",
                "type", TransferType.NORMAL.name()
        ));

        String response = mockMvc.perform(post("/api/virements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.beneficiaryId").value(1))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/virements/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceRib").value("SRC-RIB-999"));
    }
}
