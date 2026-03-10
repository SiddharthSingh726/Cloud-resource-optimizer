package com.optimizer.model;

import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cloud_resources", indexes = {
    @Index(name = "idx_provider", columnList = "provider"),
    @Index(name = "idx_resource_type", columnList = "resourceType"),
    @Index(name = "idx_account_id", columnList = "accountId")
})
public class CloudResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String resourceId;

    @Column(nullable = false)
    private String resourceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CloudProvider provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType resourceType;

    private String region;
    private String accountId;
    private String instanceType;
    private String status;

    private Double cpuUtilization;
    private Double networkMbPerDay;
    private Double diskIopsPerDay;
    private Integer dbConnections;
    private Long requestsPerWeek;
    private Double memoryUtilization;

    private Double monthlyCost;
    private String currency = "USD";

    @Column(length = 2000)
    private String tags;

    private String environment;
    private Boolean isAttached;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime createdAt;
    private LocalDateTime discoveredAt;
    private LocalDateTime lastScannedAt;

    public CloudResource() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }
    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }
    public CloudProvider getProvider() { return provider; }
    public void setProvider(CloudProvider provider) { this.provider = provider; }
    public ResourceType getResourceType() { return resourceType; }
    public void setResourceType(ResourceType resourceType) { this.resourceType = resourceType; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }
    public String getInstanceType() { return instanceType; }
    public void setInstanceType(String instanceType) { this.instanceType = instanceType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getCpuUtilization() { return cpuUtilization; }
    public void setCpuUtilization(Double cpuUtilization) { this.cpuUtilization = cpuUtilization; }
    public Double getNetworkMbPerDay() { return networkMbPerDay; }
    public void setNetworkMbPerDay(Double networkMbPerDay) { this.networkMbPerDay = networkMbPerDay; }
    public Double getDiskIopsPerDay() { return diskIopsPerDay; }
    public void setDiskIopsPerDay(Double diskIopsPerDay) { this.diskIopsPerDay = diskIopsPerDay; }
    public Integer getDbConnections() { return dbConnections; }
    public void setDbConnections(Integer dbConnections) { this.dbConnections = dbConnections; }
    public Long getRequestsPerWeek() { return requestsPerWeek; }
    public void setRequestsPerWeek(Long requestsPerWeek) { this.requestsPerWeek = requestsPerWeek; }
    public Double getMemoryUtilization() { return memoryUtilization; }
    public void setMemoryUtilization(Double memoryUtilization) { this.memoryUtilization = memoryUtilization; }
    public Double getMonthlyCost() { return monthlyCost; }
    public void setMonthlyCost(Double monthlyCost) { this.monthlyCost = monthlyCost; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
    public Boolean getIsAttached() { return isAttached; }
    public void setIsAttached(Boolean isAttached) { this.isAttached = isAttached; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
    public void setLastAccessedAt(LocalDateTime lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getDiscoveredAt() { return discoveredAt; }
    public void setDiscoveredAt(LocalDateTime discoveredAt) { this.discoveredAt = discoveredAt; }
    public LocalDateTime getLastScannedAt() { return lastScannedAt; }
    public void setLastScannedAt(LocalDateTime lastScannedAt) { this.lastScannedAt = lastScannedAt; }

    public boolean isProduction() {
        return "production".equalsIgnoreCase(environment) || "prod".equalsIgnoreCase(environment);
    }
}
