package com.coutureos.service;

import com.coutureos.common.ApiException;
import com.coutureos.config.AppProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.Map;

@Service
public class AiGateway {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };

    private final RestClient client;
    private final AuditService auditService;

    public AiGateway(AppProperties properties, AuditService auditService) {
        this.auditService = auditService;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(properties.getAi().getTimeoutSeconds()));
        this.client = RestClient.builder()
                .baseUrl(properties.getAi().getBaseUrl())
                .requestFactory(factory)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public Map<String, Object> recommendDesign(Map<String, Object> request) {
        return post("/v1/design/recommend", request, "AI_DESIGN_RECOMMEND");
    }

    public Map<String, Object> recommendPalette(Map<String, Object> request) {
        return post("/v1/color/palette", request, "AI_PALETTE");
    }

    public Map<String, Object> analyzeTrends(Map<String, Object> request) {
        return post("/v1/trends/analyze", request, "AI_TREND_ANALYSIS");
    }

    public Map<String, Object> classifyImage(Map<String, Object> request) {
        return post("/v1/classify/image", request, "AI_IMAGE_CLASSIFY");
    }

    public Map<String, Object> searchSimilar(Map<String, Object> request) {
        return post("/v1/similarity/search", request, "AI_SIMILARITY");
    }

    public Map<String, Object> forecastDemand(Map<String, Object> request) {
        return post("/v1/forecast/demand", request, "AI_DEMAND_FORECAST");
    }

    public Map<String, Object> recommendMaterials(Map<String, Object> request) {
        return post("/v1/materials/recommend", request, "AI_MATERIAL_RECOMMEND");
    }

    public Map<String, Object> modelInfo() {
        try {
            return client.get().uri("/v1/models").retrieve().body(MAP_TYPE);
        } catch (ResourceAccessException ex) {
            throw ApiException.upstream("AI service is unreachable");
        } catch (RestClientResponseException ex) {
            throw ApiException.upstream("AI service responded with status " + ex.getStatusCode().value());
        }
    }

    private Map<String, Object> post(String path, Map<String, Object> request, String auditAction) {
        try {
            Map<String, Object> response = client.post().uri(path)
                    .body(request == null ? Map.of() : request)
                    .retrieve()
                    .body(MAP_TYPE);
            auditService.record(auditAction, "AiService", null, "path=" + path);
            return response == null ? Map.of() : response;
        } catch (ResourceAccessException ex) {
            throw ApiException.upstream("AI service is unreachable at " + path);
        } catch (RestClientResponseException ex) {
            String detail = ex.getResponseBodyAsString();
            if (detail != null && detail.length() > 300) {
                detail = detail.substring(0, 300);
            }
            throw ApiException.upstream("AI service rejected the request (" + ex.getStatusCode().value() + "): " + detail);
        }
    }
}
