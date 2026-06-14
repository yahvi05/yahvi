package com.xeno.crm.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xeno.crm.model.*;
import com.xeno.crm.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    @Autowired private CampaignRepository campaignRepository;
    @Autowired private CommunicationRepository communicationRepository;
    @Autowired private SegmentService segmentService;
    @Autowired private ObjectMapper objectMapper;

    @Value("${channel.service.url}")
    private String channelServiceUrl;

    @Value("${backend.public.url}")
    private String backendPublicUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Campaign createCampaign(String name, Long segmentId, String messageTemplate) {
        Campaign campaign = new Campaign();
        campaign.setName(name);
        campaign.setSegmentId(segmentId);
        campaign.setMessageTemplate(messageTemplate);

        List<Customer> customers = segmentService.getSegmentCustomers(segmentId);
        campaign.setTotalRecipients(customers.size());

        return campaignRepository.save(campaign);
    }

    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Campaign> getCampaignById(Long id) {
        return campaignRepository.findById(id);
    }

    public Campaign updateMessage(Long id, String message) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
        campaign.setMessageTemplate(message);
        return campaignRepository.save(campaign);
    }

    public Campaign updateAiSuggestions(Long id, String suggestions) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
        campaign.setAiSuggestions(suggestions);
        return campaignRepository.save(campaign);
    }

    public Campaign updateRecommendedProducts(Long id, String products) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));
        campaign.setRecommendedProducts(products);
        return campaignRepository.save(campaign);
    }

    @Async
    public void sendCampaign(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        if (!"DRAFT".equals(campaign.getStatus())) {
            log.warn("Campaign {} already in status {}", campaignId, campaign.getStatus());
            return;
        }

        campaign.setStatus("SENDING");
        campaign.setSentAt(LocalDateTime.now());
        campaignRepository.save(campaign);

        List<Customer> customers = segmentService.getSegmentCustomers(campaign.getSegmentId());
        log.info("Sending campaign {} to {} customers", campaignId, customers.size());

        int sent = 0;
        for (Customer customer : customers) {
            try {
                // Personalize message
                String personalizedMessage = campaign.getMessageTemplate()
                        .replace("[Customer Name]", customer.getName() != null ? customer.getName() : "Customer")
                        .replace("{name}", customer.getName() != null ? customer.getName() : "Customer");

                // Create communication record
                Communication comm = new Communication();
                comm.setCampaignId(campaignId);
                comm.setCustomerId(customer.getUserId());
                comm.setCustomerName(customer.getName());
                comm.setMessage(personalizedMessage);
                comm.setChannel("SMS");
                comm.setStatus("PENDING");
                comm.setSentAt(LocalDateTime.now());
                communicationRepository.save(comm);

                // Send to channel service
                Map<String, Object> payload = new HashMap<>();
                payload.put("communicationId", comm.getId());
                payload.put("recipient", customer.getPhone());
                payload.put("recipientName", customer.getName());
                payload.put("message", personalizedMessage);
                payload.put("channel", "SMS");
                payload.put("callbackUrl", backendPublicUrl + "/api/communications/callback");

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(payload), headers);

                restTemplate.postForEntity(channelServiceUrl + "/channel/send", request, String.class);
                sent++;
            } catch (Exception e) {
                log.error("Failed to send to customer {}: {}", customer.getUserId(), e.getMessage());
            }
        }

        campaign.setStatus("SENT");
        campaign.setTotalRecipients(sent);
        campaignRepository.save(campaign);
        log.info("Campaign {} sent to {} recipients", campaignId, sent);
    }

    public Map<String, Long> getCampaignStats(Long campaignId) {
        List<Object[]> stats = communicationRepository.countByCampaignIdGroupByStatus(campaignId);
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("PENDING", 0L);
        result.put("SENT", 0L);
        result.put("DELIVERED", 0L);
        result.put("FAILED", 0L);
        result.put("OPENED", 0L);
        result.put("READ", 0L);
        result.put("CLICKED", 0L);

        for (Object[] row : stats) {
            result.put((String) row[0], (Long) row[1]);
        }
        return result;
    }

    public List<Communication> getCampaignCommunications(Long campaignId) {
        return communicationRepository.findByCampaignId(campaignId);
    }
}
