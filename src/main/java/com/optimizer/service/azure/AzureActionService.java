package com.optimizer.service.azure;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.optimizer.model.CloudResource;
import com.optimizer.model.Recommendation;
import com.optimizer.model.enums.RecommendationStatus;
import com.optimizer.repository.RecommendationRepository;
import com.optimizer.service.recommendation.SafetyCheckService;

@Service
public class AzureActionService {

    private static final Logger log = LoggerFactory.getLogger(AzureActionService.class);

    private final RecommendationRepository recommendationRepository;
    private final SafetyCheckService safetyCheckService;

    public AzureActionService(RecommendationRepository recommendationRepository,
                              SafetyCheckService safetyCheckService) {
        this.recommendationRepository = recommendationRepository;
        this.safetyCheckService = safetyCheckService;
    }

    public void executeRecommendation(Recommendation recommendation) {
        CloudResource resource = recommendation.getResource();

        if (!safetyCheckService.isSafeToExecute(resource)) {
            log.warn("Safety check prevented execution for: {}", resource.getResourceName());
            recommendation.setStatus(RecommendationStatus.FAILED);
            recommendationRepository.save(recommendation);
            return;
        }

        recommendation.setStatus(RecommendationStatus.EXECUTING);
        recommendationRepository.save(recommendation);

        try {
            switch (recommendation.getType()) {
                case TERMINATE -> log.info("[DRY-RUN] Would deallocate Azure VM: {} ({})",
                    resource.getResourceName(), resource.getResourceId());
                case RIGHTSIZE -> log.info("[DRY-RUN] Would resize {} to {}",
                    resource.getResourceName(), recommendation.getSuggestedInstanceType());
                case SNAPSHOT_DELETE -> log.info("[DRY-RUN] Would snapshot and delete disk: {}",
                    resource.getResourceName());
                default -> log.info("[DRY-RUN] Would execute {} on {}",
                    recommendation.getType(), resource.getResourceName());
            }

            recommendation.setStatus(RecommendationStatus.COMPLETED);
            recommendation.setExecutedAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to execute recommendation for {}: {}",
                resource.getResourceName(), e.getMessage());
            recommendation.setStatus(RecommendationStatus.FAILED);
        }

        recommendationRepository.save(recommendation);
    }
}
