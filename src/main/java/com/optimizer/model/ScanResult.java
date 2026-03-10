package com.optimizer.model;

import com.optimizer.model.enums.ScanStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scan_results")
public class ScanResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScanStatus status;

    private Integer resourcesScanned;
    private Integer recommendationsGenerated;
    private Double totalPotentialSavings;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @Column(length = 2000)
    private String errorMessage;

    private String scanType;

    public ScanResult() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ScanStatus getStatus() { return status; }
    public void setStatus(ScanStatus status) { this.status = status; }
    public Integer getResourcesScanned() { return resourcesScanned; }
    public void setResourcesScanned(Integer resourcesScanned) { this.resourcesScanned = resourcesScanned; }
    public Integer getRecommendationsGenerated() { return recommendationsGenerated; }
    public void setRecommendationsGenerated(Integer recommendationsGenerated) { this.recommendationsGenerated = recommendationsGenerated; }
    public Double getTotalPotentialSavings() { return totalPotentialSavings; }
    public void setTotalPotentialSavings(Double totalPotentialSavings) { this.totalPotentialSavings = totalPotentialSavings; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public String getScanType() { return scanType; }
    public void setScanType(String scanType) { this.scanType = scanType; }
}
