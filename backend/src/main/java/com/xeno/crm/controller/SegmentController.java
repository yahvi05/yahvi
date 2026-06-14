package com.xeno.crm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xeno.crm.model.Customer;
import com.xeno.crm.model.Product;
import com.xeno.crm.model.Segment;
import com.xeno.crm.repository.CustomerRepository;
import com.xeno.crm.repository.ProductRepository;
import com.xeno.crm.service.AiService;
import com.xeno.crm.service.SegmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/segments")
public class SegmentController {

    @Autowired private SegmentService segmentService;
    @Autowired private AiService aiService;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<List<Segment>> getAllSegments() {
        return ResponseEntity.ok(segmentService.getAllSegments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Segment> getSegment(@PathVariable Long id) {
        return segmentService.getSegmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/customers")
    public ResponseEntity<List<Customer>> getSegmentCustomers(@PathVariable Long id) {
        return ResponseEntity.ok(segmentService.getSegmentCustomers(id));
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ResponseEntity<Segment> createSegment(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        String description = (String) body.get("description");
        Map<String, Object> criteria = (Map<String, Object>) body.get("criteria");
        Segment segment = segmentService.createSegment(name, description, criteria);
        return ResponseEntity.ok(segment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSegment(@PathVariable Long id) {
        segmentService.deleteSegment(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/ai-suggest")
    public ResponseEntity<Map<String, String>> aiSuggestSegments() {
        // Build a summary of customer data for AI
        List<Customer> customers = customerRepository.findAll();
        if (customers.isEmpty()) {
            return ResponseEntity.ok(Map.of("suggestion",
                    "No customer data available. Please upload customer dataset first."));
        }

        // Aggregate customer data for AI context
        Map<String, Long> genderDist = customers.stream()
                .collect(Collectors.groupingBy(c -> c.getGender() != null ? c.getGender() : "Unknown",
                        Collectors.counting()));
        Map<String, Long> styleDist = customers.stream()
                .collect(Collectors.groupingBy(c -> c.getStylePreference() != null ? c.getStylePreference() : "Unknown",
                        Collectors.counting()));
        Map<String, Long> colorDist = customers.stream()
                .collect(Collectors.groupingBy(c -> c.getColorPreference() != null ? c.getColorPreference() : "Unknown",
                        Collectors.counting()));
        Map<String, Long> sizeDist = customers.stream()
                .collect(Collectors.groupingBy(c -> c.getRecommendedSize() != null ? c.getRecommendedSize() : "Unknown",
                        Collectors.counting()));

        String summary = String.format(
                "Total customers: %d\nGender distribution: %s\nStyle preferences: %s\n" +
                "Color preferences: %s\nSize distribution: %s\nAge range: %d to %d",
                customers.size(), genderDist, styleDist, colorDist, sizeDist,
                customers.stream().mapToInt(c -> c.getAge() != null ? c.getAge() : 0).min().orElse(0),
                customers.stream().mapToInt(c -> c.getAge() != null ? c.getAge() : 0).max().orElse(0)
        );

        String suggestion = aiService.suggestSegments(summary);
        return ResponseEntity.ok(Map.of("suggestion", suggestion));
    }
}
