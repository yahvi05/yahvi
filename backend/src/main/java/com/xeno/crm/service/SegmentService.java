package com.xeno.crm.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xeno.crm.model.Customer;
import com.xeno.crm.model.Segment;
import com.xeno.crm.repository.CustomerRepository;
import com.xeno.crm.repository.SegmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SegmentService {

    private static final Logger log = LoggerFactory.getLogger(SegmentService.class);

    @Autowired
    private SegmentRepository segmentRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Segment> getAllSegments() {
        return segmentRepository.findAll();
    }

    public Optional<Segment> getSegmentById(Long id) {
        return segmentRepository.findById(id);
    }

    @SuppressWarnings("unchecked")
    public Segment createSegment(String name, String description, Map<String, Object> criteria) {
        try {
            String gender = (String) criteria.get("gender");
            String style = (String) criteria.get("stylePreference");
            String color = (String) criteria.get("colorPreference");
            String size = (String) criteria.get("recommendedSize");
            String activity = (String) criteria.get("activityLevel");
            Integer minAge = criteria.get("minAge") != null ? ((Number) criteria.get("minAge")).intValue() : null;
            Integer maxAge = criteria.get("maxAge") != null ? ((Number) criteria.get("maxAge")).intValue() : null;

            List<Customer> matching = customerRepository.findByFilters(
                gender, style, color, size, activity, minAge, maxAge
            );

            Segment segment = new Segment();
            segment.setName(name);
            segment.setDescription(description);
            segment.setCriteria(objectMapper.writeValueAsString(criteria));
            segment.setCustomerCount(matching.size());

            return segmentRepository.save(segment);
        } catch (Exception e) {
            log.error("Error creating segment", e);
            throw new RuntimeException("Failed to create segment: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<Customer> getSegmentCustomers(Long segmentId) {
        Optional<Segment> segOpt = segmentRepository.findById(segmentId);
        if (segOpt.isEmpty()) return Collections.emptyList();

        try {
            Map<String, Object> criteria = objectMapper.readValue(segOpt.get().getCriteria(), Map.class);
            String gender = (String) criteria.get("gender");
            String style = (String) criteria.get("stylePreference");
            String color = (String) criteria.get("colorPreference");
            String size = (String) criteria.get("recommendedSize");
            String activity = (String) criteria.get("activityLevel");
            Integer minAge = criteria.get("minAge") != null ? ((Number) criteria.get("minAge")).intValue() : null;
            Integer maxAge = criteria.get("maxAge") != null ? ((Number) criteria.get("maxAge")).intValue() : null;

            return customerRepository.findByFilters(gender, style, color, size, activity, minAge, maxAge);
        } catch (Exception e) {
            log.error("Error getting segment customers", e);
            return Collections.emptyList();
        }
    }

    public void deleteSegment(Long id) {
        segmentRepository.deleteById(id);
    }
}
