package com.optimizer.service.aws;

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
public class AwsActionService {

    private static final Logger log = LoggerFactory.getLogger(AwsActionService.class);

    private final RecommendationRepository recommendationRepository;
    private final SafetyCheckService safetyCheckService;

    public AwsActionService(RecommendationRepository recommendationRepository,
                           SafetyCheckService safetyCheckService) {
        this.recommendationRepository = recommendationRepository;
        this.safetyCheckService = safetyCheckService;
    }

    public void executeRecommendation(Recommendation recommendation) {
        CloudResource resource = recommendation.getResource();

        if (!safetyCheckService.isSafeToExecute(resource)) {
            log.warn("Safety check prevented execution for: {}", resource.getResourceName());
            recommendation.setStatus(RecommendationStatus.FAILED);
            recommendation.setReasoning(recommendation.getReasoning() + " | Blocked by safety check.");
            recommendationRepository.save(recommendation);
            return;
        }

        recommendation.setStatus(RecommendationStatus.EXECUTING);
        recommendationRepository.save(recommendation);

        try {
            switch (recommendation.getType()) {
                case TERMINATE -> {
                    log.info("[DRY-RUN] Would terminate AWS resource: {} ({})",
                        resource.getResourceName(), resource.getResourceId());
                }
                case RIGHTSIZE -> {
                    log.info("[DRY-RUN] Would rightsize {} from {} to {}",
                        resource.getResourceName(), resource.getInstanceType(),
                        recommendation.getSuggestedInstanceType());
                }
                case SNAPSHOT_DELETE -> {
                    if (safetyCheckService.requiresSnapshot(resource)) {
                        log.info("[DRY-RUN] Would snapshot then delete: {}",
                            resource.getResourceName());
                    }
                }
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
