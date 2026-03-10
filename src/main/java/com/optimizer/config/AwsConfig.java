package com.optimizer.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class AwsConfig {
    // AWS SDK clients are created dynamically per-account in AwsResourceDiscoveryService
    // This config class can hold default region and retry settings
}
