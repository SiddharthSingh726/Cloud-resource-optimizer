package com.optimizer.service.recommendation;

import com.optimizer.config.AppConfig;
import com.optimizer.model.CloudResource;
import org.springframework.stereotype.Service;

@Service
public class SafetyCheckService {

    private final AppConfig appConfig;

    public SafetyCheckService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public boolean isSafeToRecommend(CloudResource resource) {
        if (appConfig.getSafety().isSkipProduction() && resource.isProduction()) {
            return false;
        }
        return true;
    }

    public boolean isSafeToExecute(CloudResource resource) {
        if (appConfig.getSafety().isDryRun()) {
            return false;
        }
        if (appConfig.getSafety().isSkipProduction() && resource.isProduction()) {
            return false;
        }
        return true;
    }

    public boolean requiresSnapshot(CloudResource resource) {
        return appConfig.getSafety().isSnapshotBeforeDelete();
    }
}
