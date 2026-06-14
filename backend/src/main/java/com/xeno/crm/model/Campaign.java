package com.xeno.crm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "segment_id")
    private Long segmentId;

    @Column(name = "message_template", columnDefinition = "TEXT")
    private String messageTemplate;

    /** JSON string with AI suggestions */
    @Column(name = "ai_suggestions", columnDefinition = "TEXT")
    private String aiSuggestions;

    /** JSON string with recommended product IDs */
    @Column(name = "recommended_products", columnDefinition = "TEXT")
    private String recommendedProducts;

    /** DRAFT, SENDING, SENT, COMPLETED */
    private String status;

    @Column(name = "total_recipients")
    private Integer totalRecipients;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    public Campaign() {
        this.status = "DRAFT";
        this.createdAt = LocalDateTime.now();
        this.totalRecipients = 0;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = "DRAFT";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getSegmentId() { return segmentId; }
    public void setSegmentId(Long segmentId) { this.segmentId = segmentId; }

    public String getMessageTemplate() { return messageTemplate; }
    public void setMessageTemplate(String messageTemplate) { this.messageTemplate = messageTemplate; }

    public String getAiSuggestions() { return aiSuggestions; }
    public void setAiSuggestions(String aiSuggestions) { this.aiSuggestions = aiSuggestions; }

    public String getRecommendedProducts() { return recommendedProducts; }
    public void setRecommendedProducts(String recommendedProducts) { this.recommendedProducts = recommendedProducts; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getTotalRecipients() { return totalRecipients; }
    public void setTotalRecipients(Integer totalRecipients) { this.totalRecipients = totalRecipients; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
