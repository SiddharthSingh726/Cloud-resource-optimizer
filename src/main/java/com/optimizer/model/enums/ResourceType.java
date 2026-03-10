package com.optimizer.model.enums;

public enum ResourceType {
    EC2("EC2 Instance", CloudProvider.AWS),
    VM("Virtual Machine", CloudProvider.AZURE),
    EBS_VOLUME("EBS Volume", CloudProvider.AWS),
    MANAGED_DISK("Managed Disk", CloudProvider.AZURE),
    RDS("RDS Database", CloudProvider.AWS),
    SQL_DATABASE("SQL Database", CloudProvider.AZURE),
    S3_BUCKET("S3 Bucket", CloudProvider.AWS),
    STORAGE_ACCOUNT("Storage Account", CloudProvider.AZURE),
    LOAD_BALANCER_AWS("Load Balancer", CloudProvider.AWS),
    LOAD_BALANCER_AZURE("Load Balancer", CloudProvider.AZURE),
    ELASTIC_IP("Elastic IP", CloudProvider.AWS),
    NAT_GATEWAY("NAT Gateway", CloudProvider.AWS);

    private final String displayName;
    private final CloudProvider provider;

    ResourceType(String displayName, CloudProvider provider) {
        this.displayName = displayName;
        this.provider = provider;
    }

    public String getDisplayName() { return displayName; }
    public CloudProvider getProvider() { return provider; }
}
