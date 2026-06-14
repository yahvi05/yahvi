package com.xeno.crm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Service that communicates with the Python AI microservice (FastAPI + Nemotron via OpenRouter)
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    @Autowired
    private ObjectMapper objectMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    public String suggestSegments(String customerDataSummary) {
        return callAiEndpoint("/ai/suggest-segments",
                Map.of("customerDataSummary", customerDataSummary));
    }

    public String draftMessage(String segmentDescription, String productContext) {
        Map<String, String> payload = new HashMap<>();
        payload.put("segmentDescription", segmentDescription);
        payload.put("productContext", productContext);
        return callAiEndpoint("/ai/draft-message", payload);
    }

    public String recommendProducts(String segmentDescription, String productCatalog) {
        Map<String, String> payload = new HashMap<>();
        payload.put("segmentDescription", segmentDescription);
        payload.put("productCatalog", productCatalog);
        return callAiEndpoint("/ai/recommend-products", payload);
    }

    private String callAiEndpoint(String endpoint, Map<String, String> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String body = objectMapper.writeValueAsString(payload);
            HttpEntity<String> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    aiServiceUrl + endpoint, request, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                if (json.has("result")) {
                    return json.get("result").asText();
                }
                return response.getBody();
            }
            return "AI service returned empty response.";
        } catch (Exception e) {
            log.error("AI service call failed for {}: {}", endpoint, e.getMessage());
            return "AI service is currently unavailable. Please try again later.";
        }
    }
}
