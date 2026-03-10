package com.optimizer.model;

import com.optimizer.model.enums.CloudProvider;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "cost_data", indexes = {
    @Index(name = "idx_cost_date", columnList = "date"),
    @Index(name = "idx_cost_provider", columnList = "provider")
})
public class CostData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CloudProvider provider;

    private String serviceName;
    private Double dailyCost;
    private String currency = "USD";

    public CostData() {}

    public CostData(LocalDate date, CloudProvider provider, String serviceName, Double dailyCost) {
        this.date = date;
        this.provider = provider;
        this.serviceName = serviceName;
        this.dailyCost = dailyCost;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public CloudProvider getProvider() { return provider; }
    public void setProvider(CloudProvider provider) { this.provider = provider; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public Double getDailyCost() { return dailyCost; }
    public void setDailyCost(Double dailyCost) { this.dailyCost = dailyCost; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
