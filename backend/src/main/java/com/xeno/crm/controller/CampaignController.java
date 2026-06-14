package com.xeno.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xeno.crm.model.*;
import com.xeno.crm.repository.ProductRepository;
import com.xeno.crm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    @Autowired private CampaignService campaignService;
    @Autowired private SegmentService segmentService;
    @Autowired private AiService aiService;
    @Autowired private ProductRepository productRepository;
    @Autowired private ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<List<Campaign>> getAllCampaigns() {
        return ResponseEntity.ok(campaignService.getAllCampaigns());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCampaign(@PathVariable Long id) {
        return campaignService.getCampaignById(id).map(campaign -> {
            Map<String, Object> result = new HashMap<>();
            result.put("campaign", campaign);
            result.put("stats", campaignService.getCampaignStats(id));
            result.put("communications", campaignService.getCampaignCommunications(id));

            // Include segment info
            segmentService.getSegmentById(campaign.getSegmentId())
                    .ifPresent(seg -> result.put("segment", seg));
            return ResponseEntity.ok(result);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Campaign> createCampaign(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Long segmentId = ((Number) body.get("segmentId")).longValue();
        String message = (String) body.getOrDefault("messageTemplate", "");
        Campaign campaign = campaignService.createCampaign(name, segmentId, message);
        return ResponseEntity.ok(campaign);
    }

    @PutMapping("/{id}/message")
    public ResponseEntity<Campaign> updateMessage(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(campaignService.updateMessage(id, body.get("message")));
    }

    @PostMapping("/{id}/send")
    public ResponseEntity<Map<String, String>> sendCampaign(@PathVariable Long id) {
        campaignService.sendCampaign(id);
        return ResponseEntity.ok(Map.of("message", "Campaign sending initiated"));
    }

    @PostMapping("/{id}/ai-message")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, String>> aiDraftMessage(@PathVariable Long id) {
        Campaign campaign = campaignService.getCampaignById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
        Optional<Segment> segmentOpt = segmentService.getSegmentById(campaign.getSegmentId());
        if (segmentOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "Unable to generate message: Target segment was deleted."));
        }
        Segment segment = segmentOpt.get();

        // Get matching products context
        String segDesc = segment.getName() + " - " + segment.getDescription();
        try {
            Map<String, Object> criteria = objectMapper.readValue(segment.getCriteria(), Map.class);
            String gender = (String) criteria.get("gender");
            String color = (String) criteria.get("colorPreference");
            String style = (String) criteria.get("stylePreference");

            // Map style preference to usage for product matching
            String usage = style != null ? style : null;

            List<Product> products = productRepository.findRandomMatching(gender, color, usage, 10);
            String productContext = products.stream()
                    .map(p -> p.getProductDisplayName() + " (" + p.getArticleType() + ", " + p.getBaseColour() + ")")
                    .collect(Collectors.joining("; "));

            segDesc += "\nCriteria: " + segment.getCriteria();
            String message = aiService.draftMessage(segDesc, productContext);

            // Save AI suggestion
            campaignService.updateAiSuggestions(id, message);
            return ResponseEntity.ok(Map.of("message", message));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("message",
                    "Hi [Customer Name], check out our latest collection curated just for you!"));
        }
    }

    @PostMapping("/{id}/ai-recommend")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> aiRecommendProducts(@PathVariable Long id) {
        Campaign campaign = campaignService.getCampaignById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
        Optional<Segment> segmentOpt = segmentService.getSegmentById(campaign.getSegmentId());
        if (segmentOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of("recommendation", "Unable to generate recommendations: Target segment was deleted."));
        }
        Segment segment = segmentOpt.get();

        try {
            Map<String, Object> criteria = objectMapper.readValue(segment.getCriteria(), Map.class);
            String gender = (String) criteria.get("gender");
            String color = (String) criteria.get("colorPreference");
            String style = (String) criteria.get("stylePreference");
            String usage = style != null ? style : null;

            List<Product> products = productRepository.findRandomMatching(gender, color, usage, 20);

            String productCatalog = products.stream()
                    .map(p -> String.format("ID:%d | %s | %s | %s | %s | %s",
                            p.getProductId(), p.getProductDisplayName(), p.getArticleType(),
                            p.getBaseColour(), p.getGender(), p.getUsage()))
                    .collect(Collectors.joining("\n"));

            String segDesc = segment.getName() + " - " + segment.getDescription() +
                    "\nCriteria: " + segment.getCriteria();

            String recommendation = aiService.recommendProducts(segDesc, productCatalog);

            // Save to campaign
            campaignService.updateRecommendedProducts(id, recommendation);

            Map<String, Object> result = new HashMap<>();
            result.put("recommendation", recommendation);
            result.put("products", products);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("recommendation",
                    "Unable to generate recommendations. Please try again."));
        }
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Long>> getCampaignStats(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getCampaignStats(id));
    }
}
