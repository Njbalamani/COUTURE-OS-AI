package com.coutureos;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class CoutureApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    private String token() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tenantSlug\":\"maison-aurelia\",\"email\":\"admin@coutureos.ai\",\"password\":\"Couture#2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenant.slug").value("maison-aurelia"))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("token").asText();
    }

    private JsonNode garments(String token) throws Exception {
        String body = mvc.perform(get("/api/garments").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body);
    }

    @Test
    void requiresAuthenticationAndScopesDashboard() throws Exception {
        mvc.perform(get("/api/analytics/dashboard")).andExpect(status().isUnauthorized());
        String token = token();
        mvc.perform(get("/api/analytics/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.garments").value(6))
                .andExpect(jsonPath("$.summary.aiConcepts").value(2));
    }

    @Test
    void aiConceptApprovalRequiresReviewerNote() throws Exception {
        String token = token();
        JsonNode list = garments(token);
        JsonNode aiConcept = null;
        for (JsonNode garment : list) {
            if (garment.get("aiGenerated").asBoolean() && "AI_CONCEPT".equals(garment.get("status").asText())) {
                aiConcept = garment;
                break;
            }
        }
        if (aiConcept == null) throw new IllegalStateException("seeded AI concept missing");
        long id = aiConcept.get("id").asLong();
        String auth = "Bearer " + token;

        mvc.perform(patch("/api/garments/" + id + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_REVIEW\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/garments/" + id + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SAMPLE\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/garments/" + id + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/garments/" + id + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"note\":\"Reviewed by atelier lead\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void productionOrderRunsThroughStageGraph() throws Exception {
        String token = token();
        String auth = "Bearer " + token;
        JsonNode approved = null;
        for (JsonNode garment : garments(token)) {
            if ("APPROVED".equals(garment.get("status").asText())) {
                approved = garment;
                break;
            }
        }
        if (approved == null) throw new IllegalStateException("seeded approved garment missing");
        long garmentId = approved.get("id").asLong();

        String created = mvc.perform(post("/api/production/orders").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"garmentId\":" + garmentId + ",\"orderNumber\":\"TEST-" + System.nanoTime()
                                + "\",\"quantity\":25,\"lineName\":\"Test Line\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.order.status").value("PLANNED"))
                .andReturn().getResponse().getContentAsString();
        JsonNode order = mapper.readTree(created);
        long orderId = order.get("order").get("id").asLong();
        long stageId = order.get("stages").get(0).get("id").asLong();

        mvc.perform(patch("/api/production/orders/" + orderId + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"RELEASED\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/production/stages/" + stageId + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(patch("/api/production/stages/" + stageId + "/status").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"COMPLETE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETE"));
        mvc.perform(get("/api/production/orders/" + orderId).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.status").value("IN_PROGRESS"));
    }
}
