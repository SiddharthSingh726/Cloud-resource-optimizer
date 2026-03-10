package com.optimizer.service.aws;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.Address;
import software.amazon.awssdk.services.ec2.model.DescribeAddressesResponse;
import software.amazon.awssdk.services.ec2.model.DescribeInstancesResponse;
import software.amazon.awssdk.services.ec2.model.DescribeVolumesResponse;
import software.amazon.awssdk.services.ec2.model.Instance;
import software.amazon.awssdk.services.ec2.model.Reservation;
import software.amazon.awssdk.services.ec2.model.Tag;
import software.amazon.awssdk.services.ec2.model.Volume;
import software.amazon.awssdk.services.rds.RdsClient;
import software.amazon.awssdk.services.rds.model.DBInstance;

@Service
public class AwsResourceDiscoveryService {

    private static final Logger log = LoggerFactory.getLogger(AwsResourceDiscoveryService.class);

    private final CloudAccountRepository accountRepository;
    private final CloudResourceRepository resourceRepository;

    public AwsResourceDiscoveryService(CloudAccountRepository accountRepository,
                                       CloudResourceRepository resourceRepository) {
        this.accountRepository = accountRepository;
        this.resourceRepository = resourceRepository;
    }

    public List<CloudResource> discoverAllResources() {
        List<CloudResource> allResources = new ArrayList<>();
        List<CloudAccount> awsAccounts = accountRepository.findByProviderAndActiveTrue(CloudProvider.AWS);

        for (CloudAccount account : awsAccounts) {
            try {
                allResources.addAll(discoverForAccount(account));
            } catch (Exception e) {
                log.error("Failed to discover resources for AWS account: {}", account.getAccountName(), e);
            }
        }
        return resourceRepository.saveAll(allResources);
    }

    private List<CloudResource> discoverForAccount(CloudAccount account) {
        List<CloudResource> resources = new ArrayList<>();
        Region region = Region.of(account.getAwsRegion() != null ? account.getAwsRegion() : "us-east-1");

        StaticCredentialsProvider credProvider = StaticCredentialsProvider.create(
            AwsBasicCredentials.create(account.getAwsAccessKeyId(), account.getAwsSecretAccessKey()));

        // Discover EC2 instances
        try (Ec2Client ec2 = Ec2Client.builder().region(region).credentialsProvider(credProvider).build()) {
            DescribeInstancesResponse response = ec2.describeInstances();
            for (Reservation reservation : response.reservations()) {
                for (Instance instance : reservation.instances()) {
                    CloudResource r = new CloudResource();
                    r.setResourceId(instance.instanceId());
                    r.setResourceName(getTagValue(instance.tags(), "Name", instance.instanceId()));
                    r.setProvider(CloudProvider.AWS);
                    r.setResourceType(ResourceType.EC2);
                    r.setRegion(region.id());
                    r.setAccountId(account.getAccountIdentifier());
                    r.setInstanceType(instance.instanceTypeAsString());
                    r.setStatus(instance.state().nameAsString());
                    r.setEnvironment(getTagValue(instance.tags(), "env", "unknown"));
                    r.setTags(tagsToString(instance.tags()));
                    r.setIsAttached(true);
                    r.setCreatedAt(instance.launchTime() != null
                        ? LocalDateTime.ofInstant(instance.launchTime(), java.time.ZoneOffset.UTC) : null);
                    r.setDiscoveredAt(LocalDateTime.now());
                    r.setLastScannedAt(LocalDateTime.now());
                    resources.add(r);
                }
            }
            log.info("Discovered {} EC2 instances in {}", resources.size(), region);

            // Discover EBS Volumes
            DescribeVolumesResponse volResponse = ec2.describeVolumes();
            for (Volume vol : volResponse.volumes()) {
                CloudResource r = new CloudResource();
                r.setResourceId(vol.volumeId());
                r.setResourceName(getTagValue(vol.tags(), "Name", vol.volumeId()));
                r.setProvider(CloudProvider.AWS);
                r.setResourceType(ResourceType.EBS_VOLUME);
                r.setRegion(region.id());
                r.setAccountId(account.getAccountIdentifier());
                r.setInstanceType(vol.volumeTypeAsString() + " / " + vol.size() + "GB");
                r.setStatus(vol.stateAsString());
                r.setIsAttached(!vol.attachments().isEmpty());
                r.setTags(tagsToString(vol.tags()));
                r.setDiscoveredAt(LocalDateTime.now());
                r.setLastScannedAt(LocalDateTime.now());
                resources.add(r);
            }

            // Discover Elastic IPs
            DescribeAddressesResponse eipResponse = ec2.describeAddresses();
            for (Address addr : eipResponse.addresses()) {
                CloudResource r = new CloudResource();
                r.setResourceId(addr.allocationId());
                r.setResourceName(getTagValue(addr.tags(), "Name", addr.publicIp()));
                r.setProvider(CloudProvider.AWS);
                r.setResourceType(ResourceType.ELASTIC_IP);
                r.setRegion(region.id());
                r.setAccountId(account.getAccountIdentifier());
                r.setStatus(addr.associationId() != null ? "associated" : "disassociated");
                r.setIsAttached(addr.associationId() != null);
                r.setMonthlyCost(addr.associationId() != null ? 0.0 : 3.60);
                r.setDiscoveredAt(LocalDateTime.now());
                r.setLastScannedAt(LocalDateTime.now());
                resources.add(r);
            }
        } catch (Exception e) {
            log.error("Failed to discover EC2/EBS/EIP resources: {}", e.getMessage());
        }

        // Discover RDS instances
        try (RdsClient rds = RdsClient.builder().region(region).credentialsProvider(credProvider).build()) {
            var rdsResponse = rds.describeDBInstances();
            for (DBInstance db : rdsResponse.dbInstances()) {
                CloudResource r = new CloudResource();
                r.setResourceId(db.dbiResourceId());
                r.setResourceName(db.dbInstanceIdentifier());
                r.setProvider(CloudProvider.AWS);
                r.setResourceType(ResourceType.RDS);
                r.setRegion(region.id());
                r.setAccountId(account.getAccountIdentifier());
                r.setInstanceType(db.dbInstanceClass());
                r.setStatus(db.dbInstanceStatus());
                r.setIsAttached(true);
                r.setDiscoveredAt(LocalDateTime.now());
                r.setLastScannedAt(LocalDateTime.now());
                resources.add(r);
            }
        } catch (Exception e) {
            log.error("Failed to discover RDS resources: {}", e.getMessage());
        }

        return resources;
    }

    private String getTagValue(List<Tag> tags, String key, String defaultValue) {
        if (tags == null) return defaultValue;
        return tags.stream()
            .filter(t -> key.equalsIgnoreCase(t.key()))
            .map(Tag::value)
            .findFirst()
            .orElse(defaultValue);
    }

    private String tagsToString(List<Tag> tags) {
        if (tags == null || tags.isEmpty()) return "";
        return tags.stream()
            .map(t -> t.key() + "=" + t.value())
            .reduce((a, b) -> a + "," + b)
            .orElse("");
    }
}
