package com.optimizer.service.mock;

import com.optimizer.model.*;
import com.optimizer.model.enums.*;
import com.optimizer.repository.*;
import com.optimizer.service.analysis.CostCalculationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MockDataService {

    private final CloudResourceRepository resourceRepository;
    private final CostDataRepository costDataRepository;
    private final ScanResultRepository scanResultRepository;
    private final CostCalculationService costService;
    private final Random random = new Random(42);

    private static final String[] AWS_REGIONS = {"us-east-1", "us-west-2", "eu-west-1", "ap-southeast-1"};
    private static final String[] AZURE_REGIONS = {"eastus", "westus2", "westeurope", "southeastasia"};
    private static final String[] ENVIRONMENTS = {"production", "staging", "development", "testing"};
    private static final String[] TEAMS = {"platform", "backend", "frontend", "data", "ml", "devops"};

    private static final String[] AWS_EC2_TYPES = {"t3.micro", "t3.small", "t3.medium", "t3.large", "m5.large", "m5.xlarge", "m5.2xlarge", "c5.large", "c5.xlarge", "r5.large", "r5.xlarge"};
    private static final String[] AZURE_VM_TYPES = {"Standard_B1s", "Standard_B1ms", "Standard_B2s", "Standard_B2ms", "Standard_D2s_v3", "Standard_D4s_v3", "Standard_D8s_v3", "Standard_E2s_v3", "Standard_F2s_v2", "Standard_F4s_v2"};
    private static final String[] AWS_RDS_TYPES = {"db.t3.micro", "db.t3.small", "db.t3.medium", "db.m5.large", "db.m5.xlarge", "db.r5.large"};

    private static final String[] EC2_NAMES = {
        "prod-web-server", "prod-api-gateway", "prod-auth-service", "prod-payment-svc",
        "staging-web-server", "staging-api", "staging-worker",
        "dev-api-server", "dev-frontend", "dev-ml-training", "dev-data-pipeline",
        "test-load-runner", "test-integration", "ci-cd-runner"
    };
    private static final String[] VM_NAMES = {
        "prod-app-vm", "prod-db-proxy", "prod-cache-server",
        "staging-app-vm", "staging-worker-vm",
        "dev-sandbox-vm", "dev-jupyter-notebook", "dev-build-agent",
        "test-perf-vm", "test-qa-environment"
    };
    private static final String[] RDS_NAMES = {
        "prod-main-db", "prod-analytics-db", "prod-user-db",
        "staging-main-db", "dev-test-db", "dev-feature-db"
    };

    public MockDataService(CloudResourceRepository resourceRepository,
                           CostDataRepository costDataRepository,
                           ScanResultRepository scanResultRepository,
                           CostCalculationService costService) {
        this.resourceRepository = resourceRepository;
        this.costDataRepository = costDataRepository;
        this.scanResultRepository = scanResultRepository;
        this.costService = costService;
    }

    public void generateAllMockData() {
        List<CloudResource> resources = new ArrayList<>();
        resources.addAll(generateAwsEc2Instances());
        resources.addAll(generateAzureVMs());
        resources.addAll(generateAwsEbsVolumes());
        resources.addAll(generateAzureManagedDisks());
        resources.addAll(generateAwsRdsInstances());
        resources.addAll(generateAzureSqlDatabases());
        resources.addAll(generateAwsElasticIps());
        resources.addAll(generateAwsLoadBalancers());
        resources.addAll(generateAzureLoadBalancers());
        resources.addAll(generateAwsNatGateways());

        resourceRepository.saveAll(resources);
        generateCostHistory(resources);
        generateScanHistory();
    }

    private List<CloudResource> generateAwsEc2Instances() {
        List<CloudResource> instances = new ArrayList<>();
        for (int i = 0; i < EC2_NAMES.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("i-" + generateHex(17));
            r.setResourceName(EC2_NAMES[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.EC2);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            String instanceType = randomFrom(AWS_EC2_TYPES);
            r.setInstanceType(instanceType);
            r.setStatus("running");
            r.setMonthlyCost(costService.getMonthlyCost(instanceType));
            r.setEnvironment(inferEnvironment(EC2_NAMES[i]));
            r.setTags(generateTags(EC2_NAMES[i]));
            r.setIsAttached(true);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(LocalDateTime.now().minusDays(random.nextInt(30)));
            assignMetrics(r, EC2_NAMES[i]);
            instances.add(r);
        }
        return instances;
    }

    private List<CloudResource> generateAzureVMs() {
        List<CloudResource> vms = new ArrayList<>();
        for (int i = 0; i < VM_NAMES.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("/subscriptions/sub-001/resourceGroups/rg-main/providers/Microsoft.Compute/virtualMachines/" + VM_NAMES[i]);
            r.setResourceName(VM_NAMES[i]);
            r.setProvider(CloudProvider.AZURE);
            r.setResourceType(ResourceType.VM);
            r.setRegion(randomFrom(AZURE_REGIONS));
            r.setAccountId("sub-001");
            String vmType = randomFrom(AZURE_VM_TYPES);
            r.setInstanceType(vmType);
            r.setStatus("running");
            r.setMonthlyCost(costService.getMonthlyCost(vmType));
            r.setEnvironment(inferEnvironment(VM_NAMES[i]));
            r.setTags(generateTags(VM_NAMES[i]));
            r.setIsAttached(true);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(LocalDateTime.now().minusDays(random.nextInt(30)));
            assignMetrics(r, VM_NAMES[i]);
            vms.add(r);
        }
        return vms;
    }

    private List<CloudResource> generateAwsEbsVolumes() {
        List<CloudResource> volumes = new ArrayList<>();
        String[] volNames = {"prod-data-vol", "staging-data-vol", "dev-scratch-vol", "dev-backup-vol", "orphan-old-vol", "detached-test-vol", "unused-archive-vol"};
        String[] volTypes = {"gp3", "gp2", "io1", "st1"};
        int[] sizes = {100, 200, 500, 50, 100, 200, 1000};

        for (int i = 0; i < volNames.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("vol-" + generateHex(17));
            r.setResourceName(volNames[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.EBS_VOLUME);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            String volType = volTypes[i % volTypes.length];
            r.setInstanceType(volType + " / " + sizes[i] + "GB");
            r.setStatus(i >= 4 ? "available" : "in-use");
            r.setMonthlyCost(costService.getEbsVolumeMonthlyCost(sizes[i], volType));
            r.setEnvironment(inferEnvironment(volNames[i]));
            r.setTags(generateTags(volNames[i]));
            r.setIsAttached(i < 4);
            r.setDiskIopsPerDay(i >= 4 ? random.nextDouble() * 0.5 : random.nextDouble() * 500 + 10);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(i >= 4 ? LocalDateTime.now().minusDays(35 + random.nextInt(60)) : LocalDateTime.now().minusDays(random.nextInt(5)));
            volumes.add(r);
        }
        return volumes;
    }

    private List<CloudResource> generateAzureManagedDisks() {
        List<CloudResource> disks = new ArrayList<>();
        String[] diskNames = {"prod-os-disk", "staging-data-disk", "dev-temp-disk", "orphan-disk-old", "detached-disk-archive"};
        String[] tiers = {"Premium_LRS", "StandardSSD_LRS", "Standard_LRS"};
        int[] sizes = {128, 256, 64, 512, 256};

        for (int i = 0; i < diskNames.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("/subscriptions/sub-001/resourceGroups/rg-main/providers/Microsoft.Compute/disks/" + diskNames[i]);
            r.setResourceName(diskNames[i]);
            r.setProvider(CloudProvider.AZURE);
            r.setResourceType(ResourceType.MANAGED_DISK);
            r.setRegion(randomFrom(AZURE_REGIONS));
            r.setAccountId("sub-001");
            String tier = tiers[i % tiers.length];
            r.setInstanceType(tier + " / " + sizes[i] + "GB");
            r.setStatus(i >= 3 ? "Unattached" : "Attached");
            r.setMonthlyCost(costService.getManagedDiskMonthlyCost(sizes[i], tier));
            r.setEnvironment(inferEnvironment(diskNames[i]));
            r.setTags(generateTags(diskNames[i]));
            r.setIsAttached(i < 3);
            r.setDiskIopsPerDay(i >= 3 ? 0.0 : random.nextDouble() * 200 + 5);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(i >= 3 ? LocalDateTime.now().minusDays(40 + random.nextInt(50)) : LocalDateTime.now().minusDays(random.nextInt(3)));
            disks.add(r);
        }
        return disks;
    }

    private List<CloudResource> generateAwsRdsInstances() {
        List<CloudResource> dbs = new ArrayList<>();
        for (int i = 0; i < RDS_NAMES.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("db-" + generateHex(20));
            r.setResourceName(RDS_NAMES[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.RDS);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            String dbType = randomFrom(AWS_RDS_TYPES);
            r.setInstanceType(dbType);
            r.setStatus("available");
            r.setMonthlyCost(costService.getMonthlyCost(dbType));
            r.setEnvironment(inferEnvironment(RDS_NAMES[i]));
            r.setTags(generateTags(RDS_NAMES[i]));
            r.setIsAttached(true);
            boolean isIdle = RDS_NAMES[i].contains("dev-feature") || RDS_NAMES[i].contains("dev-test");
            r.setDbConnections(isIdle ? 0 : random.nextInt(50) + 5);
            r.setCpuUtilization(isIdle ? random.nextDouble() * 2 : random.nextDouble() * 60 + 10);
            r.setDiskIopsPerDay(isIdle ? random.nextDouble() * 0.3 : random.nextDouble() * 1000 + 50);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(365) + 60));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(isIdle ? LocalDateTime.now().minusDays(20 + random.nextInt(30)) : LocalDateTime.now().minusHours(random.nextInt(24)));
            dbs.add(r);
        }
        return dbs;
    }

    private List<CloudResource> generateAzureSqlDatabases() {
        List<CloudResource> dbs = new ArrayList<>();
        String[] names = {"prod-sql-main", "staging-sql-db", "dev-sql-sandbox", "dev-sql-old-project"};
        double[] costs = {150.0, 75.0, 30.0, 30.0};
        for (int i = 0; i < names.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("/subscriptions/sub-001/resourceGroups/rg-main/providers/Microsoft.Sql/servers/sql-server/databases/" + names[i]);
            r.setResourceName(names[i]);
            r.setProvider(CloudProvider.AZURE);
            r.setResourceType(ResourceType.SQL_DATABASE);
            r.setRegion(randomFrom(AZURE_REGIONS));
            r.setAccountId("sub-001");
            r.setInstanceType("S" + (i + 1));
            r.setStatus("Online");
            r.setMonthlyCost(costs[i]);
            r.setEnvironment(inferEnvironment(names[i]));
            r.setTags(generateTags(names[i]));
            r.setIsAttached(true);
            boolean isIdle = names[i].contains("old-project");
            r.setDbConnections(isIdle ? 0 : random.nextInt(30) + 2);
            r.setCpuUtilization(isIdle ? random.nextDouble() * 1.5 : random.nextDouble() * 45 + 15);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(300) + 60));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            r.setLastAccessedAt(isIdle ? LocalDateTime.now().minusDays(25) : LocalDateTime.now().minusHours(random.nextInt(12)));
            dbs.add(r);
        }
        return dbs;
    }

    private List<CloudResource> generateAwsElasticIps() {
        List<CloudResource> eips = new ArrayList<>();
        String[] names = {"prod-nat-eip", "orphan-eip-old", "unused-eip-test"};
        for (int i = 0; i < names.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("eipalloc-" + generateHex(17));
            r.setResourceName(names[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.ELASTIC_IP);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            r.setStatus(i == 0 ? "associated" : "disassociated");
            r.setMonthlyCost(i == 0 ? 0.0 : costService.getElasticIpMonthlyCost());
            r.setEnvironment(inferEnvironment(names[i]));
            r.setTags(generateTags(names[i]));
            r.setIsAttached(i == 0);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(200) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            eips.add(r);
        }
        return eips;
    }

    private List<CloudResource> generateAwsLoadBalancers() {
        List<CloudResource> lbs = new ArrayList<>();
        String[] names = {"prod-alb-main", "staging-alb", "idle-alb-old"};
        for (int i = 0; i < names.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("arn:aws:elasticloadbalancing:us-east-1:123456789012:loadbalancer/app/" + names[i] + "/" + generateHex(16));
            r.setResourceName(names[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.LOAD_BALANCER_AWS);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            r.setInstanceType("ALB");
            r.setStatus("active");
            r.setMonthlyCost(costService.getLoadBalancerMonthlyCost(true));
            r.setEnvironment(inferEnvironment(names[i]));
            r.setTags(generateTags(names[i]));
            r.setIsAttached(true);
            boolean isIdle = names[i].contains("idle");
            r.setRequestsPerWeek(isIdle ? (long)(random.nextInt(50)) : (long)(random.nextInt(100000) + 5000));
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(300) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            lbs.add(r);
        }
        return lbs;
    }

    private List<CloudResource> generateAzureLoadBalancers() {
        List<CloudResource> lbs = new ArrayList<>();
        String[] names = {"prod-lb-azure", "idle-lb-azure-old"};
        for (int i = 0; i < names.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("/subscriptions/sub-001/resourceGroups/rg-main/providers/Microsoft.Network/loadBalancers/" + names[i]);
            r.setResourceName(names[i]);
            r.setProvider(CloudProvider.AZURE);
            r.setResourceType(ResourceType.LOAD_BALANCER_AZURE);
            r.setRegion(randomFrom(AZURE_REGIONS));
            r.setAccountId("sub-001");
            r.setInstanceType("Standard");
            r.setStatus("active");
            r.setMonthlyCost(costService.getLoadBalancerMonthlyCost(false));
            r.setEnvironment(inferEnvironment(names[i]));
            r.setTags(generateTags(names[i]));
            r.setIsAttached(true);
            boolean isIdle = names[i].contains("idle");
            r.setRequestsPerWeek(isIdle ? (long)(random.nextInt(30)) : (long)(random.nextInt(80000) + 3000));
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(300) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            lbs.add(r);
        }
        return lbs;
    }

    private List<CloudResource> generateAwsNatGateways() {
        List<CloudResource> nats = new ArrayList<>();
        String[] names = {"prod-nat-gw", "idle-nat-gw-old"};
        for (int i = 0; i < names.length; i++) {
            CloudResource r = new CloudResource();
            r.setResourceId("nat-" + generateHex(17));
            r.setResourceName(names[i]);
            r.setProvider(CloudProvider.AWS);
            r.setResourceType(ResourceType.NAT_GATEWAY);
            r.setRegion(randomFrom(AWS_REGIONS));
            r.setAccountId("123456789012");
            r.setStatus("available");
            r.setMonthlyCost(costService.getNatGatewayMonthlyCost());
            r.setEnvironment(inferEnvironment(names[i]));
            r.setTags(generateTags(names[i]));
            r.setIsAttached(true);
            boolean isIdle = names[i].contains("idle");
            r.setNetworkMbPerDay(isIdle ? random.nextDouble() * 0.5 : random.nextDouble() * 500 + 50);
            r.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(300) + 30));
            r.setDiscoveredAt(LocalDateTime.now());
            r.setLastScannedAt(LocalDateTime.now());
            nats.add(r);
        }
        return nats;
    }

    private void assignMetrics(CloudResource r, String name) {
        boolean isIdle = name.contains("dev-ml") || name.contains("test-load") || name.contains("dev-sandbox") || name.contains("dev-jupyter") || name.contains("test-perf");
        boolean isOversized = name.contains("staging") || name.contains("ci-cd");

        if (isIdle) {
            r.setCpuUtilization(random.nextDouble() * 3);
            r.setNetworkMbPerDay(random.nextDouble() * 2);
            r.setMemoryUtilization(random.nextDouble() * 8);
        } else if (isOversized) {
            r.setCpuUtilization(random.nextDouble() * 12 + 5);
            r.setNetworkMbPerDay(random.nextDouble() * 30 + 5);
            r.setMemoryUtilization(random.nextDouble() * 15 + 5);
        } else {
            r.setCpuUtilization(random.nextDouble() * 50 + 25);
            r.setNetworkMbPerDay(random.nextDouble() * 500 + 50);
            r.setMemoryUtilization(random.nextDouble() * 40 + 30);
        }
    }

    private void generateCostHistory(List<CloudResource> resources) {
        LocalDate today = LocalDate.now();
        double baseDailyAwsCost = resources.stream()
                .filter(r -> r.getProvider() == CloudProvider.AWS)
                .mapToDouble(r -> r.getMonthlyCost() != null ? r.getMonthlyCost() / 30.0 : 0)
                .sum();
        double baseDailyAzureCost = resources.stream()
                .filter(r -> r.getProvider() == CloudProvider.AZURE)
                .mapToDouble(r -> r.getMonthlyCost() != null ? r.getMonthlyCost() / 30.0 : 0)
                .sum();

        String[] awsServices = {"EC2", "EBS", "RDS", "S3", "ELB", "Other"};
        double[] awsServicePcts = {0.40, 0.10, 0.25, 0.05, 0.08, 0.12};
        String[] azureServices = {"Virtual Machines", "Managed Disks", "SQL Database", "Storage", "Load Balancer", "Other"};
        double[] azureServicePcts = {0.42, 0.08, 0.22, 0.06, 0.07, 0.15};

        List<CostData> costEntries = new ArrayList<>();
        for (int day = 90; day >= 0; day--) {
            LocalDate date = today.minusDays(day);
            double trendFactor = 1.0 + (90 - day) * 0.002;
            double jitter = 0.9 + random.nextDouble() * 0.2;

            for (int s = 0; s < awsServices.length; s++) {
                double cost = baseDailyAwsCost * awsServicePcts[s] * trendFactor * jitter;
                costEntries.add(new CostData(date, CloudProvider.AWS, awsServices[s], Math.round(cost * 100.0) / 100.0));
            }
            for (int s = 0; s < azureServices.length; s++) {
                double cost = baseDailyAzureCost * azureServicePcts[s] * trendFactor * jitter;
                costEntries.add(new CostData(date, CloudProvider.AZURE, azureServices[s], Math.round(cost * 100.0) / 100.0));
            }
        }
        costDataRepository.saveAll(costEntries);
    }

    private void generateScanHistory() {
        List<ScanResult> scans = new ArrayList<>();
        for (int i = 5; i >= 1; i--) {
            ScanResult scan = new ScanResult();
            scan.setStatus(ScanStatus.COMPLETED);
            scan.setResourcesScanned(random.nextInt(20) + 40);
            scan.setRecommendationsGenerated(random.nextInt(10) + 5);
            scan.setTotalPotentialSavings(random.nextDouble() * 2000 + 500);
            scan.setStartedAt(LocalDateTime.now().minusDays(i * 7));
            scan.setCompletedAt(LocalDateTime.now().minusDays(i * 7).plusMinutes(2));
            scan.setScanType("demo");
            scans.add(scan);
        }
        scanResultRepository.saveAll(scans);
    }

    private String inferEnvironment(String name) {
        if (name.startsWith("prod")) return "production";
        if (name.startsWith("staging")) return "staging";
        if (name.startsWith("dev")) return "development";
        if (name.startsWith("test") || name.startsWith("ci")) return "testing";
        if (name.contains("orphan") || name.contains("unused") || name.contains("idle") || name.contains("detach")) return "unknown";
        return "development";
    }

    private String generateTags(String name) {
        String env = inferEnvironment(name);
        String team = TEAMS[random.nextInt(TEAMS.length)];
        return "env=" + env + ",team=" + team + ",managed-by=terraform";
    }

    private String generateHex(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(Integer.toHexString(random.nextInt(16)));
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private <T> T randomFrom(T[] array) {
        return array[random.nextInt(array.length)];
    }
}
