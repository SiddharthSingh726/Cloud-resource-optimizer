package com.optimizer.service.analysis;

import com.optimizer.model.CloudResource;
import org.springframework.stereotype.Service;

@Service
public class RightsizingService {

    private final CostCalculationService costService;

    public RightsizingService(CostCalculationService costService) {
        this.costService = costService;
    }

    public String suggestSmallerSize(CloudResource resource) {
        if (resource.getInstanceType() == null) return null;
        return costService.getSmallerInstanceType(resource.getInstanceType());
    }

    public double calculateSavings(CloudResource resource) {
        if (resource.getInstanceType() == null) return 0;
        return costService.getRightsizingSavings(resource.getInstanceType());
    }
}
