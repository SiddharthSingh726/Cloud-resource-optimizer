package com.optimizer.model;

import com.optimizer.model.enums.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations", indexes = {
    @Index(name = "idx_rec_status", columnList = "status"),
    @Index(name = "idx_rec_type", columnList = "type"),
    @Index(name = "idx_rec_risk", columnList = "riskLevel")
})
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "resource_id", nullable = false)
    private CloudResource resource;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationStatus status = RecommendationStatus.PENDING;

    @Column(length = 1000)
    private String description;

    @Column(length = 2000)
    private String reasoning;

    private Double estimatedMonthlySavings;
    private Double estimatedYearlySavings;
    private Double confidenceScore;
    private Double priorityScore;

    private String suggestedAction;
    private String suggestedInstanceType;

    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private LocalDateTime executedAt;
    private Long scanResultId;

    public Recommendation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CloudResource getResource() { return resource; }
    public void setResource(CloudResource resource) { this.resource = resource; }
    public RecommendationType getType() { return type; }
    public void setType(RecommendationType type) { this.type = type; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public RecommendationStatus getStatus() { return status; }
    public void setStatus(RecommendationStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public Double getEstimatedMonthlySavings() { return estimatedMonthlySavings; }
    public void setEstimatedMonthlySavings(Double estimatedMonthlySavings) {
        this.estimatedMonthlySavings = estimatedMonthlySavings;
        this.estimatedYearlySavings = estimatedMonthlySavings != null ? estimatedMonthlySavings * 12 : null;
    }

    public Double getEstimatedYearlySavings() { return estimatedYearlySavings; }
    public void setEstimatedYearlySavings(Double estimatedYearlySavings) { this.estimatedYearlySavings = estimatedYearlySavings; }
    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }
    public Double getPriorityScore() { return priorityScore; }
    public void setPriorityScore(Double priorityScore) { this.priorityScore = priorityScore; }
    public String getSuggestedAction() { return suggestedAction; }
    public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }
    public String getSuggestedInstanceType() { return suggestedInstanceType; }
    public void setSuggestedInstanceType(String suggestedInstanceType) { this.suggestedInstanceType = suggestedInstanceType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
    public Long getScanResultId() { return scanResultId; }
    public void setScanResultId(Long scanResultId) { this.scanResultId = scanResultId; }
}
