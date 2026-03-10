package com.optimizer.service.recommendation;

import com.optimizer.config.AppConfig;
import com.optimizer.model.CloudResource;
import com.optimizer.model.Recommendation;
import com.optimizer.model.enums.*;
import com.optimizer.repository.RecommendationRepository;
import com.optimizer.service.analysis.CostCalculationService;
import com.optimizer.service.analysis.WasteDetectionService;
import com.optimizer.service.analysis.WasteDetectionService.WasteFinding;
import com.optimizer.service.analysis.WasteDetectionService.WasteType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationEngine {

    private static final Logger log = LoggerFactory.getLogger(RecommendationEngine.class);

    private final RecommendationRepository recommendationRepository;
    private final CostCalculationService costService;
    private final SafetyCheckService safetyCheckService;

    public RecommendationEngine(RecommendationRepository recommendationRepository,
                                CostCalculationService costService,
                                SafetyCheckService safetyCheckService) {
        this.recommendationRepository = recommendationRepository;
        this.costService = costService;
        this.safetyCheckService = safetyCheckService;
    }

    public List<Recommendation> generateRecommendations(List<WasteFinding> findings) {
        List<Recommendation> recommendations = new ArrayList<>();

        for (WasteFinding finding : findings) {
            if (!safetyCheckService.isSafeToRecommend(finding.resource())) {
                log.info("Skipping recommendation for {} - safety check failed", finding.resource().getResourceName());
                continue;
            }

            Recommendation rec = buildRecommendation(finding);
            if (rec != null) {
                recommendations.add(rec);
            }
        }

        recommendations.sort(Comparator.comparingDouble(Recommendation::getPriorityScore).reversed());
        return recommendationRepository.saveAll(recommendations);
    }

    private Recommendation buildRecommendation(WasteFinding finding) {
        CloudResource resource = finding.resource();
        Recommendation rec = new Recommendation();
        rec.setResource(resource);
        rec.setCreatedAt(LocalDateTime.now());
        rec.setConfidenceScore(finding.confidence());
        rec.setReasoning(finding.reason());

        switch (finding.wasteType()) {
            case IDLE_COMPUTE -> {
                rec.setType(RecommendationType.TERMINATE);
                rec.setDescription(String.format("Terminate idle %s '%s' - CPU and network below thresholds",
                    resource.getResourceType().getDisplayName(), resource.getResourceName()));
                rec.setSuggestedAction("Stop or terminate the instance after confirming it is not needed.");
                double savings = resource.getMonthlyCost() != null ? resource.getMonthlyCost() : 0;
                rec.setEstimatedMonthlySavings(savings);
                rec.setRiskLevel(resource.isProduction() ? RiskLevel.HIGH : RiskLevel.LOW);
            }
            case ORPHANED_STORAGE -> {
                rec.setType(RecommendationType.SNAPSHOT_DELETE);
                rec.setDescription(String.format("Snapshot and delete unattached %s '%s'",
                    resource.getResourceType().getDisplayName(), resource.getResourceName()));
                rec.setSuggestedAction("Take a snapshot for backup, then delete the unattached volume.");
                double savings = resource.getMonthlyCost() != null ? resource.getMonthlyCost() : 0;
                rec.setEstimatedMonthlySavings(savings);
                rec.setRiskLevel(RiskLevel.LOW);
            }
            case IDLE_DATABASE -> {
                rec.setType(RecommendationType.TERMINATE);
                rec.setDescription(String.format("Stop or delete idle %s '%s' - zero connections detected",
                    resource.getResourceType().getDisplayName(), resource.getResourceName()));
                rec.setSuggestedAction("Take a final snapshot, then stop or delete the database instance.");
                double savings = resource.getMonthlyCost() != null ? resource.getMonthlyCost() : 0;
                rec.setEstimatedMonthlySavings(savings);
                rec.setRiskLevel(resource.isProduction() ? RiskLevel.CRITICAL : RiskLevel.MEDIUM);
            }
            case UNUSED_NETWORKING -> {
                rec.setType(RecommendationType.TERMINATE);
                rec.setDescription(String.format("Remove unused %s '%s'",
                    resource.getResourceType().getDisplayName(), resource.getResourceName()));
                rec.setSuggestedAction("Verify no dependencies, then release or delete the resource.");
                double savings = resource.getMonthlyCost() != null ? resource.getMonthlyCost() : 0;
                rec.setEstimatedMonthlySavings(savings);
                rec.setRiskLevel(RiskLevel.LOW);
            }
            case OVERSIZED -> {
                rec.setType(RecommendationType.RIGHTSIZE);
                String smallerType = costService.getSmallerInstanceType(resource.getInstanceType());
                if (smallerType == null) {
                    return null;
                }
                rec.setDescription(String.format("Rightsize %s '%s' from %s to %s",
                    resource.getResourceType().getDisplayName(), resource.getResourceName(),
                    resource.getInstanceType(), smallerType));
                rec.setSuggestedAction("Resize the instance to " + smallerType + " during a maintenance window.");
                rec.setSuggestedInstanceType(smallerType);
                double savings = costService.getRightsizingSavings(resource.getInstanceType());
                rec.setEstimatedMonthlySavings(savings);
                rec.setRiskLevel(resource.isProduction() ? RiskLevel.MEDIUM : RiskLevel.LOW);
            }
        }

        double priority = (rec.getEstimatedMonthlySavings() != null ? rec.getEstimatedMonthlySavings() : 0)
                         * rec.getConfidenceScore();
        rec.setPriorityScore(Math.round(priority * 100.0) / 100.0);

        return rec;
    }
}
