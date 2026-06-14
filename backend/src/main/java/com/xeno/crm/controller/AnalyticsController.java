package com.xeno.crm.controller;

import com.xeno.crm.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired private CampaignRepository campaignRepository;
    @Autowired private CommunicationRepository communicationRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private SegmentRepository segmentRepository;
    @Autowired private ProductRepository productRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new LinkedHashMap<>();

        // Counts
        dashboard.put("totalCustomers", customerRepository.count());
        dashboard.put("totalProducts", productRepository.count());
        dashboard.put("totalSegments", segmentRepository.count());
        dashboard.put("totalCampaigns", campaignRepository.count());

        // Communication stats
        List<Object[]> statRows = communicationRepository.countAllGroupByStatus();
        Map<String, Long> commStats = new LinkedHashMap<>();
        commStats.put("PENDING", 0L);
        commStats.put("SENT", 0L);
        commStats.put("DELIVERED", 0L);
        commStats.put("FAILED", 0L);
        commStats.put("OPENED", 0L);
        commStats.put("READ", 0L);
        commStats.put("CLICKED", 0L);
        long totalComms = 0;
        for (Object[] row : statRows) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            commStats.put(status, count);
            totalComms += count;
        }
        dashboard.put("communicationStats", commStats);
        dashboard.put("totalCommunications", totalComms);

        // Recent campaigns
        var campaigns = campaignRepository.findAllByOrderByCreatedAtDesc();
        dashboard.put("recentCampaigns", campaigns.size() > 5 ? campaigns.subList(0, 5) : campaigns);

        return ResponseEntity.ok(dashboard);
    }
}
