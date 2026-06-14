package com.xeno.crm.controller;

import com.xeno.crm.model.Communication;
import com.xeno.crm.repository.CommunicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/communications")
public class CommunicationController {

    private static final Logger log = LoggerFactory.getLogger(CommunicationController.class);

    @Autowired
    private CommunicationRepository communicationRepository;

    /**
     * Callback endpoint for the channel service to report delivery status updates.
     * This implements the callback-driven loop per the Xeno assignment requirement.
     */
    @PostMapping("/callback")
    public ResponseEntity<Map<String, String>> handleCallback(@RequestBody Map<String, Object> payload) {
        Long communicationId = ((Number) payload.get("communicationId")).longValue();
        String status = (String) payload.get("status");

        log.info("Callback received: comm={} status={}", communicationId, status);

        return communicationRepository.findById(communicationId).map(comm -> {
            comm.setStatus(status);
            comm.setUpdatedAt(LocalDateTime.now());
            communicationRepository.save(comm);
            return ResponseEntity.ok(Map.of("message", "Status updated to " + status));
        }).orElse(ResponseEntity.notFound().build());
    }
}
