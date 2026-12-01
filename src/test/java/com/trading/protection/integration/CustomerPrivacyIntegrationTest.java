package com.trading.protection.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * PRIV-001／002／003 整合：建立→遮罩查詢→Token 查找→OFFICER 解密＋Audit。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
class CustomerPrivacyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGetLookupReveal_andAudit() throws Exception {
        String body = """
                {
                  "name": "王小明",
                  "nationalId": "A123456789",
                  "phone": "0912-345-678",
                  "email": "Ming@Example.com",
                  "address": "台北市大安區仁愛路一段1號",
                  "birthDate": "1990-01-01"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.revealed").value(false))
                .andExpect(jsonPath("$.addressGeneralized").value("台北市"))
                .andExpect(jsonPath("$.name").value(org.hamcrest.Matchers.containsString("*")))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = createdJson.get("id").asLong();
        assertFalse(createdJson.get("name").asText().equals("王小明"));

        // VIEWER reveal → 403
        mockMvc.perform(get("/api/v1/customers/" + id)
                        .param("reveal", "true")
                        .header("X-Privacy-Role", "VIEWER"))
                .andExpect(status().isForbidden());

        // OPERATOR lookup by email
        mockMvc.perform(get("/api/v1/customers/lookup")
                        .param("email", "ming@example.com")
                        .header("X-Privacy-Role", "OPERATOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.revealed").value(false));

        // OFFICER reveal
        MvcResult revealed = mockMvc.perform(get("/api/v1/customers/" + id)
                        .param("reveal", "true")
                        .header("X-Privacy-Role", "OFFICER")
                        .header("X-Actor", "privacy-officer-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revealed").value(true))
                .andExpect(jsonPath("$.name").value("王小明"))
                .andExpect(jsonPath("$.email").value("ming@example.com"))
                .andReturn();

        assertTrue(objectMapper.readTree(revealed.getResponse().getContentAsString())
                .get("phone").asText().contains("886"));

        mockMvc.perform(get("/api/v1/audit/decrypts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerId").value(id))
                .andExpect(jsonPath("$[0].actor").value("privacy-officer-1"))
                .andExpect(jsonPath("$[0].privacyRole").value("OFFICER"));
    }

    @Test
    void lookup_asViewer_forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/customers/lookup")
                        .param("email", "x@y.com")
                        .header("X-Privacy-Role", "VIEWER"))
                .andExpect(status().isForbidden());
    }
}
