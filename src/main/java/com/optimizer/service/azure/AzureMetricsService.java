package com.optimizer.service.azure;

import com.azure.identity.ClientSecretCredentialBuilder;
import com.azure.monitor.query.MetricsQueryClient;
import com.azure.monitor.query.MetricsQueryClientBuilder;
import com.azure.monitor.query.models.*;
import com.optimizer.model.CloudAccount;
import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import com.optimizer.repository.CloudAccountRepository;
import com.optimizer.repository.CloudResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class AzureMetricsService {

    private static final Logger log = LoggerFactory.getLogger(AzureMetricsService.class);

    private final CloudResourceRepository resourceRepository;
    private final CloudAccountRepository accountRepository;

    public AzureMetricsService(CloudResourceRepository resourceRepository,
                                CloudAccountRepository accountRepository) {
        this.resourceRepository = resourceRepository;
        this.accountRepository = accountRepository;
    }

    public void collectMetricsForAllResources() {
        List<CloudAccount> accounts = accountRepository.findByProviderAndActiveTrue(CloudProvider.AZURE);
        for (CloudAccount account : accounts) {
            try {
                collectMetrics(account);
            } catch (Exception e) {
                log.error("Failed to collect Azure metrics for account: {}", account.getAccountName(), e);
            }
        }
    }

    private void collectMetrics(CloudAccount account) {
        var credential = new ClientSecretCredentialBuilder()
            .tenantId(account.getAzureTenantId())
            .clientId(account.getAzureClientId())
            .clientSecret(account.getAzureClientSecret())
            .build();

        MetricsQueryClient metricsClient = new MetricsQueryClientBuilder()
            .credential(credential)
            .buildClient();

        List<CloudResource> vms = resourceRepository.findByProviderAndResourceType(CloudProvider.AZURE, ResourceType.VM);

        for (CloudResource vm : vms) {
            try {
                MetricsQueryResult result = metricsClient.queryResource(
                    vm.getResourceId(),
                    List.of("Percentage CPU", "Network In Total", "Network Out Total"));

                for (MetricResult metric : result.getMetrics()) {
                    for (TimeSeriesElement ts : metric.getTimeSeries()) {
                        double avg = ts.getValues().stream()
                            .filter(v -> v.getAverage() != null)
                            .mapToDouble(MetricValue::getAverage)
                            .average()
                            .orElse(0.0);

                        if (metric.getResourceType().contains("CPU")) {
                            vm.setCpuUtilization(avg);
                        } else if (metric.getResourceType().contains("Network")) {
                            double existingNetwork = vm.getNetworkMbPerDay() != null ? vm.getNetworkMbPerDay() : 0;
                            vm.setNetworkMbPerDay(existingNetwork + avg / (1024.0 * 1024.0));
                        }
                    }
                }
                resourceRepository.save(vm);
            } catch (Exception e) {
                log.warn("Failed to collect metrics for Azure VM {}: {}", vm.getResourceName(), e.getMessage());
            }
        }
    }
}
