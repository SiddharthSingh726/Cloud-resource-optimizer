package com.optimizer.service.aws;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.optimizer.model.CloudAccount;
import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import com.optimizer.repository.CloudAccountRepository;
import com.optimizer.repository.CloudResourceRepository;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.Datapoint;
import software.amazon.awssdk.services.cloudwatch.model.Dimension;
import software.amazon.awssdk.services.cloudwatch.model.GetMetricStatisticsRequest;
import software.amazon.awssdk.services.cloudwatch.model.GetMetricStatisticsResponse;
import software.amazon.awssdk.services.cloudwatch.model.Statistic;

@Service
public class AwsMetricsService {

    private static final Logger log = LoggerFactory.getLogger(AwsMetricsService.class);

    private final CloudResourceRepository resourceRepository;
    private final CloudAccountRepository accountRepository;

    public AwsMetricsService(CloudResourceRepository resourceRepository,
                             CloudAccountRepository accountRepository) {
        this.resourceRepository = resourceRepository;
        this.accountRepository = accountRepository;
    }

    public void collectMetricsForAllResources() {
        List<CloudAccount> accounts = accountRepository.findByProviderAndActiveTrue(CloudProvider.AWS);
        for (CloudAccount account : accounts) {
            try {
                collectMetrics(account);
            } catch (Exception e) {
                log.error("Failed to collect metrics for account: {}", account.getAccountName(), e);
            }
        }
    }

    private void collectMetrics(CloudAccount account) {
        Region region = Region.of(account.getAwsRegion() != null ? account.getAwsRegion() : "us-east-1");
        StaticCredentialsProvider credProvider = StaticCredentialsProvider.create(
            AwsBasicCredentials.create(account.getAwsAccessKeyId(), account.getAwsSecretAccessKey()));

        try (CloudWatchClient cw = CloudWatchClient.builder().region(region).credentialsProvider(credProvider).build()) {
            List<CloudResource> ec2Resources = resourceRepository.findByProviderAndResourceType(CloudProvider.AWS, ResourceType.EC2);

            for (CloudResource resource : ec2Resources) {
                try {
                    double avgCpu = getAverageMetric(cw, "AWS/EC2", "CPUUtilization", "InstanceId", resource.getResourceId(), 14);
                    resource.setCpuUtilization(avgCpu);

                    double networkIn = getAverageMetric(cw, "AWS/EC2", "NetworkIn", "InstanceId", resource.getResourceId(), 14);
                    double networkOut = getAverageMetric(cw, "AWS/EC2", "NetworkOut", "InstanceId", resource.getResourceId(), 14);
                    resource.setNetworkMbPerDay((networkIn + networkOut) / (1024.0 * 1024.0));

                    resourceRepository.save(resource);
                } catch (Exception e) {
                    log.warn("Failed to get metrics for {}: {}", resource.getResourceId(), e.getMessage());
                }
            }

            List<CloudResource> rdsResources = resourceRepository.findByProviderAndResourceType(CloudProvider.AWS, ResourceType.RDS);
            for (CloudResource resource : rdsResources) {
                try {
                    double avgCpu = getAverageMetric(cw, "AWS/RDS", "CPUUtilization", "DBInstanceIdentifier", resource.getResourceName(), 14);
                    resource.setCpuUtilization(avgCpu);

                    double connections = getAverageMetric(cw, "AWS/RDS", "DatabaseConnections", "DBInstanceIdentifier", resource.getResourceName(), 14);
                    resource.setDbConnections((int) connections);

                    resourceRepository.save(resource);
                } catch (Exception e) {
                    log.warn("Failed to get metrics for RDS {}: {}", resource.getResourceName(), e.getMessage());
                }
            }
        }
    }

    private double getAverageMetric(CloudWatchClient cw, String namespace, String metricName,
                                     String dimensionName, String dimensionValue, int lookbackDays) {
        Instant endTime = Instant.now();
        Instant startTime = endTime.minus(lookbackDays, ChronoUnit.DAYS);

        GetMetricStatisticsResponse response = cw.getMetricStatistics(GetMetricStatisticsRequest.builder()
            .namespace(namespace)
            .metricName(metricName)
            .dimensions(Dimension.builder().name(dimensionName).value(dimensionValue).build())
            .startTime(startTime)
            .endTime(endTime)
            .period(86400)
            .statistics(Statistic.AVERAGE)
            .build());

        return response.datapoints().stream()
            .mapToDouble(Datapoint::average)
            .average()
            .orElse(0.0);
    }
}
