package com.optimizer.service.analysis;

import com.optimizer.config.AppConfig;
import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import com.optimizer.repository.CloudResourceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class WasteDetectionService {

    private final CloudResourceRepository resourceRepository;
    private final AppConfig appConfig;

    public WasteDetectionService(CloudResourceRepository resourceRepository, AppConfig appConfig) {
        this.resourceRepository = resourceRepository;
        this.appConfig = appConfig;
    }

    public List<WasteFinding> detectAllWaste() {
        List<CloudResource> allResources = resourceRepository.findAll();
        List<WasteFinding> findings = new ArrayList<>();

        for (CloudResource resource : allResources) {
            detectIdleCompute(resource).ifPresent(findings::add);
            detectOrphanedStorage(resource).ifPresent(findings::add);
            detectIdleDatabase(resource).ifPresent(findings::add);
            detectUnusedNetworking(resource).ifPresent(findings::add);
            detectOversizedResource(resource).ifPresent(findings::add);
        }

        return findings;
    }

    private Optional<WasteFinding> detectIdleCompute(CloudResource resource) {
        if (resource.getResourceType() != ResourceType.EC2 &&
            resource.getResourceType() != ResourceType.VM) {
            return Optional.empty();
        }

        AppConfig.Thresholds t = appConfig.getThresholds();
        Double cpu = resource.getCpuUtilization();
        Double network = resource.getNetworkMbPerDay();

        if (cpu != null && network != null &&
            cpu < t.getIdleCpuPercent() && network < t.getIdleNetworkMbPerDay()) {
            String reason = String.format(
                "CPU utilization: %.1f%% (threshold: %.1f%%), Network: %.1f MB/day (threshold: %.1f MB/day). " +
                "Resource has been idle over the lookback period.",
                cpu, t.getIdleCpuPercent(), network, t.getIdleNetworkMbPerDay());
            return Optional.of(new WasteFinding(resource, WasteType.IDLE_COMPUTE, reason, 0.85));
        }
        return Optional.empty();
    }

    private Optional<WasteFinding> detectOrphanedStorage(CloudResource resource) {
        if (resource.getResourceType() != ResourceType.EBS_VOLUME &&
            resource.getResourceType() != ResourceType.MANAGED_DISK) {
            return Optional.empty();
        }

        AppConfig.Thresholds t = appConfig.getThresholds();

        if (resource.getIsAttached() != null && !resource.getIsAttached()) {
            long daysSinceAccess = 0;
            if (resource.getLastAccessedAt() != null) {
                daysSinceAccess = java.time.Duration.between(resource.getLastAccessedAt(), LocalDateTime.now()).toDays();
            }

            Double iops = resource.getDiskIopsPerDay();
            boolean lowIops = iops != null && iops < 1.0;
            boolean longDetached = daysSinceAccess > t.getOrphanedVolumeDays();

            if (lowIops || longDetached) {
                double confidence = longDetached ? 0.95 : 0.80;
                String reason = String.format(
                    "Volume is unattached. IOPS/day: %.2f, Days since last access: %d. " +
                    "Recommend snapshot and delete.",
                    iops != null ? iops : 0, daysSinceAccess);
                return Optional.of(new WasteFinding(resource, WasteType.ORPHANED_STORAGE, reason, confidence));
            }
        }
        return Optional.empty();
    }

    private Optional<WasteFinding> detectIdleDatabase(CloudResource resource) {
        if (resource.getResourceType() != ResourceType.RDS &&
            resource.getResourceType() != ResourceType.SQL_DATABASE) {
            return Optional.empty();
        }

        AppConfig.Thresholds t = appConfig.getThresholds();
        Integer connections = resource.getDbConnections();
        Double cpu = resource.getCpuUtilization();

        if (connections != null && connections <= t.getIdleDbConnections() &&
            cpu != null && cpu < t.getIdleCpuPercent()) {
            String reason = String.format(
                "Database connections: %d (threshold: %d), CPU: %.1f%%. " +
                "No active connections detected over the lookback period.",
                connections, t.getIdleDbConnections(), cpu);
            return Optional.of(new WasteFinding(resource, WasteType.IDLE_DATABASE, reason, 0.75));
        }
        return Optional.empty();
    }

    private Optional<WasteFinding> detectUnusedNetworking(CloudResource resource) {
        AppConfig.Thresholds t = appConfig.getThresholds();

        if (resource.getResourceType() == ResourceType.ELASTIC_IP) {
            if (resource.getIsAttached() != null && !resource.getIsAttached()) {
                return Optional.of(new WasteFinding(resource, WasteType.UNUSED_NETWORKING,
                    "Elastic IP is not associated with any instance. Unattached EIPs incur charges.", 0.95));
            }
        }

        if (resource.getResourceType() == ResourceType.LOAD_BALANCER_AWS ||
            resource.getResourceType() == ResourceType.LOAD_BALANCER_AZURE) {
            Long requests = resource.getRequestsPerWeek();
            if (requests != null && requests < t.getIdleLbRequestsPerWeek()) {
                String reason = String.format(
                    "Load balancer received only %d requests in the past week (threshold: %d). " +
                    "Consider decommissioning.",
                    requests, t.getIdleLbRequestsPerWeek());
                return Optional.of(new WasteFinding(resource, WasteType.UNUSED_NETWORKING, reason, 0.80));
            }
        }

        if (resource.getResourceType() == ResourceType.NAT_GATEWAY) {
            Double network = resource.getNetworkMbPerDay();
            if (network != null && network < t.getIdleNetworkMbPerDay()) {
                String reason = String.format(
                    "NAT Gateway processing only %.1f MB/day (threshold: %.1f MB/day). Almost no traffic.",
                    network, t.getIdleNetworkMbPerDay());
                return Optional.of(new WasteFinding(resource, WasteType.UNUSED_NETWORKING, reason, 0.80));
            }
        }

        return Optional.empty();
    }

    private Optional<WasteFinding> detectOversizedResource(CloudResource resource) {
        if (resource.getResourceType() != ResourceType.EC2 &&
            resource.getResourceType() != ResourceType.VM) {
            return Optional.empty();
        }

        AppConfig.Thresholds t = appConfig.getThresholds();
        Double cpu = resource.getCpuUtilization();

        if (cpu != null && cpu >= t.getIdleCpuPercent() && cpu < t.getOversizedUtilizationPercent()) {
            String reason = String.format(
                "CPU utilization: %.1f%% is consistently below %.0f%%. " +
                "Resource is oversized and can be rightsized to a smaller instance type.",
                cpu, t.getOversizedUtilizationPercent());
            return Optional.of(new WasteFinding(resource, WasteType.OVERSIZED, reason, 0.70));
        }
        return Optional.empty();
    }

    public enum WasteType {
        IDLE_COMPUTE, ORPHANED_STORAGE, IDLE_DATABASE, UNUSED_NETWORKING, OVERSIZED
    }

    public record WasteFinding(CloudResource resource, WasteType wasteType, String reason, double confidence) {}
}
