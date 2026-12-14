package com.coutureos.web;

import com.coutureos.common.ApiException;
import com.coutureos.domain.Collection;
import com.coutureos.domain.FashionTrend;
import com.coutureos.repository.CollectionRepository;
import com.coutureos.repository.FashionTrendRepository;
import com.coutureos.security.TenantContext;
import com.coutureos.service.AiGateway;
import com.coutureos.service.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

import static com.coutureos.web.CollectionController.parse;

@RestController
@RequestMapping("/api")
public class IntelligenceController {

    private final FashionTrendRepository trendRepository;
    private final CollectionRepository collectionRepository;
    private final AiGateway aiGateway;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public IntelligenceController(FashionTrendRepository trendRepository, CollectionRepository collectionRepository,
                                  AiGateway aiGateway, AuditService auditService, ObjectMapper objectMapper) {
        this.trendRepository = trendRepository;
        this.collectionRepository = collectionRepository;
        this.aiGateway = aiGateway;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    public record TrendRequest(
            @NotBlank String season,
            @NotBlank String category,
            @NotBlank String title,
            @NotBlank String direction,
            @DecimalMin("0") @DecimalMax("1") Double confidence,
            String source,
            String summary,
            List<String> colorHexes,
            LocalDate observedAt) {
    }

    public record ImageRequest(@NotBlank String imageBase64, String filename) {
    }

    public record SimilarityRequest(@NotBlank String imageBase64, Integer topK) {
    }

    @GetMapping("/trends")
    public List<FashionTrend> trends(@RequestParam(required = false) String season) {
        Long tenantId = TenantContext.require();
        return season == null
                ? trendRepository.findAllByTenantIdOrderByObservedAtDesc(tenantId)
                : trendRepository.findAllByTenantIdAndSeasonOrderByConfidenceDesc(tenantId, season);
    }

    @PostMapping("/trends")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','ANALYST')")
    public FashionTrend createTrend(@Valid @RequestBody TrendRequest request) {
        FashionTrend trend = new FashionTrend();
        apply(trend, request);
        trendRepository.save(trend);
        auditService.record("TREND_CREATED", "FashionTrend", trend.getId(), trend.getTitle());
        return trend;
    }

    @PutMapping("/trends/{id}")
    @PreAuthorize("hasAnyRole('BRAND_MANAGER','ANALYST')")
    public FashionTrend updateTrend(@PathVariable Long id, @Valid @RequestBody TrendRequest request) {
        FashionTrend trend = trendRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> ApiException.notFound("Trend not found"));
        apply(trend, request);
        auditService.record("TREND_UPDATED", "FashionTrend", id, trend.getTitle());
        return trendRepository.save(trend);
    }

    private void apply(FashionTrend trend, TrendRequest request) {
        trend.setSeason(request.season().trim());
        trend.setCategory(request.category().trim());
        trend.setTitle(request.title().trim());
        trend.setDirection(parse(FashionTrend.Direction.class, request.direction()));
        trend.setConfidence(request.confidence() == null ? 0.5 : request.confidence());
        trend.setSource(request.source());
        trend.setSummary(request.summary());
        trend.setColorHexes(request.colorHexes() == null ? null : String.join(",", request.colorHexes()));
        trend.setObservedAt(request.observedAt() == null ? LocalDate.now() : request.observedAt());
    }

    @PostMapping("/intelligence/design-recommend")
    public Map<String, Object> designRecommend(@RequestBody Map<String, Object> request) {
        return aiGateway.recommendDesign(request);
    }

    @PostMapping("/intelligence/palette")
    public Map<String, Object> palette(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = aiGateway.recommendPalette(request);
        Object collectionId = request.get("collectionId");
        if (collectionId instanceof Number number) {
            collectionRepository.findByIdAndTenantId(number.longValue(), TenantContext.require()).ifPresent(collection -> {
                try {
                    collection.setPaletteJson(objectMapper.writeValueAsString(response.get("palettes")));
                    collectionRepository.save(collection);
                } catch (Exception ignored) {
                    // palette persistence is best-effort
                }
            });
            auditService.record("AI_PALETTE_SAVED", "Collection", number.longValue(), "palette saved to collection");
        }
        return response;
    }

    @PostMapping("/intelligence/classify")
    public Map<String, Object> classify(@Valid @RequestBody ImageRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("imageBase64", request.imageBase64());
        body.put("filename", request.filename());
        return aiGateway.classifyImage(body);
    }

    @PostMapping("/intelligence/similarity")
    public Map<String, Object> similarity(@Valid @RequestBody SimilarityRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("imageBase64", request.imageBase64());
        body.put("topK", request.topK() == null ? 5 : request.topK());
        return aiGateway.searchSimilar(body);
    }

    @PostMapping("/intelligence/forecast")
    public Map<String, Object> forecast(@RequestBody Map<String, Object> request) {
        return aiGateway.forecastDemand(request);
    }

    @PostMapping("/intelligence/material-recommend")
    public Map<String, Object> materialRecommend(@RequestBody Map<String, Object> request) {
        return aiGateway.recommendMaterials(request);
    }

    @PostMapping("/intelligence/trend-analysis")
    @SuppressWarnings("unchecked")
    public Map<String, Object> trendAnalysis(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = aiGateway.analyzeTrends(request);
        List<FashionTrend> persisted = new ArrayList<>();
        if (Boolean.TRUE.equals(request.get("persist"))) {
            Long tenantId = TenantContext.require();
            String season = String.valueOf(request.getOrDefault("season", "AI"));
            Object rawTrends = response.get("trends");
            if (rawTrends instanceof List<?> list) {
                for (Object item : list) {
                    if (!(item instanceof Map<?, ?> raw)) {
                        continue;
                    }
                    Map<String, Object> trendMap = (Map<String, Object>) raw;
                    FashionTrend trend = new FashionTrend();
                    trend.setTenantId(tenantId);
                    trend.setSeason(season);
                    trend.setCategory(String.valueOf(trendMap.getOrDefault("category", "General")));
                    trend.setTitle(String.valueOf(trendMap.getOrDefault("title", "AI trend")));
                    try {
                        trend.setDirection(FashionTrend.Direction.valueOf(
                                String.valueOf(trendMap.getOrDefault("direction", "STABLE")).toUpperCase()));
                    } catch (Exception ex) {
                        trend.setDirection(FashionTrend.Direction.STABLE);
                    }
                    Object confidence = trendMap.get("confidence");
                    trend.setConfidence(confidence instanceof Number n ? n.doubleValue() : 0.5);
                    trend.setSource("AI:" + response.getOrDefault("modelVersion", "unknown"));
                    trend.setSummary(String.valueOf(trendMap.getOrDefault("summary", "")));
                    Object colors = trendMap.get("colorHexes");
                    if (colors instanceof List<?> colorList) {
                        trend.setColorHexes(colorList.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(null));
                    }
                    trend.setObservedAt(LocalDate.now());
                    persisted.add(trendRepository.save(trend));
                }
            }
            auditService.record("AI_TRENDS_IMPORTED", "FashionTrend", null, "count=" + persisted.size());
        }
        Map<String, Object> view = new LinkedHashMap<>(response);
        view.put("persistedTrends", persisted);
        return view;
    }

    @GetMapping("/intelligence/models")
    public Map<String, Object> models() {
        return aiGateway.modelInfo();
    }
}
