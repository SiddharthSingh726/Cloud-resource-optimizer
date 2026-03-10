package com.optimizer.service.analysis;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CostCalculationService {

    private static final Map<String, Double> AWS_INSTANCE_PRICING = Map.ofEntries(
        Map.entry("t2.micro", 8.47),
        Map.entry("t2.small", 16.94),
        Map.entry("t2.medium", 33.87),
        Map.entry("t2.large", 67.74),
        Map.entry("t3.micro", 7.59),
        Map.entry("t3.small", 15.18),
        Map.entry("t3.medium", 30.37),
        Map.entry("t3.large", 60.74),
        Map.entry("m5.large", 70.08),
        Map.entry("m5.xlarge", 140.16),
        Map.entry("m5.2xlarge", 280.32),
        Map.entry("m5.4xlarge", 560.64),
        Map.entry("c5.large", 62.05),
        Map.entry("c5.xlarge", 124.10),
        Map.entry("c5.2xlarge", 248.20),
        Map.entry("r5.large", 91.98),
        Map.entry("r5.xlarge", 183.96),
        Map.entry("r5.2xlarge", 367.92),
        Map.entry("db.t3.micro", 12.41),
        Map.entry("db.t3.small", 24.82),
        Map.entry("db.t3.medium", 49.64),
        Map.entry("db.m5.large", 125.00),
        Map.entry("db.m5.xlarge", 250.00),
        Map.entry("db.r5.large", 175.00),
        Map.entry("db.r5.xlarge", 350.00)
    );

    private static final Map<String, Double> AZURE_VM_PRICING = Map.ofEntries(
        Map.entry("Standard_B1s", 7.59),
        Map.entry("Standard_B1ms", 15.18),
        Map.entry("Standard_B2s", 30.37),
        Map.entry("Standard_B2ms", 60.74),
        Map.entry("Standard_D2s_v3", 70.08),
        Map.entry("Standard_D4s_v3", 140.16),
        Map.entry("Standard_D8s_v3", 280.32),
        Map.entry("Standard_D16s_v3", 560.64),
        Map.entry("Standard_E2s_v3", 91.98),
        Map.entry("Standard_E4s_v3", 183.96),
        Map.entry("Standard_E8s_v3", 367.92),
        Map.entry("Standard_F2s_v2", 62.05),
        Map.entry("Standard_F4s_v2", 124.10),
        Map.entry("Standard_F8s_v2", 248.20)
    );

    private static final Map<String, String> AWS_DOWNSIZE_MAP = Map.ofEntries(
        Map.entry("m5.4xlarge", "m5.2xlarge"),
        Map.entry("m5.2xlarge", "m5.xlarge"),
        Map.entry("m5.xlarge", "m5.large"),
        Map.entry("c5.2xlarge", "c5.xlarge"),
        Map.entry("c5.xlarge", "c5.large"),
        Map.entry("r5.2xlarge", "r5.xlarge"),
        Map.entry("r5.xlarge", "r5.large"),
        Map.entry("t3.large", "t3.medium"),
        Map.entry("t3.medium", "t3.small"),
        Map.entry("t3.small", "t3.micro"),
        Map.entry("t2.large", "t2.medium"),
        Map.entry("t2.medium", "t2.small"),
        Map.entry("t2.small", "t2.micro"),
        Map.entry("db.r5.xlarge", "db.r5.large"),
        Map.entry("db.m5.xlarge", "db.m5.large"),
        Map.entry("db.t3.medium", "db.t3.small"),
        Map.entry("db.t3.small", "db.t3.micro")
    );

    private static final Map<String, String> AZURE_DOWNSIZE_MAP = Map.ofEntries(
        Map.entry("Standard_D16s_v3", "Standard_D8s_v3"),
        Map.entry("Standard_D8s_v3", "Standard_D4s_v3"),
        Map.entry("Standard_D4s_v3", "Standard_D2s_v3"),
        Map.entry("Standard_E8s_v3", "Standard_E4s_v3"),
        Map.entry("Standard_E4s_v3", "Standard_E2s_v3"),
        Map.entry("Standard_F8s_v2", "Standard_F4s_v2"),
        Map.entry("Standard_F4s_v2", "Standard_F2s_v2"),
        Map.entry("Standard_B2ms", "Standard_B2s"),
        Map.entry("Standard_B2s", "Standard_B1ms"),
        Map.entry("Standard_B1ms", "Standard_B1s")
    );

    public double getMonthlyCost(String instanceType) {
        Double cost = AWS_INSTANCE_PRICING.get(instanceType);
        if (cost != null) return cost;
        cost = AZURE_VM_PRICING.get(instanceType);
        return cost != null ? cost : 50.0;
    }

    public String getSmallerInstanceType(String instanceType) {
        String smaller = AWS_DOWNSIZE_MAP.get(instanceType);
        if (smaller != null) return smaller;
        smaller = AZURE_DOWNSIZE_MAP.get(instanceType);
        return smaller;
    }

    public double getRightsizingSavings(String currentType) {
        String smallerType = getSmallerInstanceType(currentType);
        if (smallerType == null) return 0;
        return getMonthlyCost(currentType) - getMonthlyCost(smallerType);
    }

    public double getEbsVolumeMonthlyCost(int sizeGb, String volumeType) {
        return switch (volumeType) {
            case "gp3" -> sizeGb * 0.08;
            case "gp2" -> sizeGb * 0.10;
            case "io1", "io2" -> sizeGb * 0.125;
            case "st1" -> sizeGb * 0.045;
            case "sc1" -> sizeGb * 0.015;
            default -> sizeGb * 0.10;
        };
    }

    public double getManagedDiskMonthlyCost(int sizeGb, String tier) {
        return switch (tier) {
            case "Premium_LRS" -> sizeGb * 0.132;
            case "StandardSSD_LRS" -> sizeGb * 0.075;
            case "Standard_LRS" -> sizeGb * 0.04;
            default -> sizeGb * 0.075;
        };
    }

    public double getElasticIpMonthlyCost() {
        return 3.60;
    }

    public double getNatGatewayMonthlyCost() {
        return 32.40;
    }

    public double getLoadBalancerMonthlyCost(boolean isAws) {
        return isAws ? 16.43 : 18.25;
    }
}
