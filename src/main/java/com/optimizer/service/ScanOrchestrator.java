package com.optimizer.service;

import com.optimizer.config.AppConfig;
import com.optimizer.model.Recommendation;
import com.optimizer.model.ScanResult;
import com.optimizer.model.enums.ScanStatus;
import com.optimizer.repository.CloudResourceRepository;
import com.optimizer.repository.ScanResultRepository;
import com.optimizer.service.analysis.WasteDetectionService;
import com.optimizer.service.analysis.WasteDetectionService.WasteFinding;
import com.optimizer.service.recommendation.RecommendationEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScanOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(ScanOrchestrator.class);

    private final AppConfig appConfig;
    private final CloudResourceRepository resourceRepository;
    private final WasteDetectionService wasteDetectionService;
    private final RecommendationEngine recommendationEngine;
    private final ScanResultRepository scanResultRepository;

    public ScanOrchestrator(AppConfig appConfig,
                           CloudResourceRepository resourceRepository,
                           WasteDetectionService wasteDetectionService,
                           RecommendationEngine recommendationEngine,
                           ScanResultRepository scanResultRepository) {
        this.appConfig = appConfig;
        this.resourceRepository = resourceRepository;
        this.wasteDetectionService = wasteDetectionService;
        this.recommendationEngine = recommendationEngine;
        this.scanResultRepository = scanResultRepository;
    }

    @Async
    public void runFullScanAsync() {
        runFullScan();
    }

    @Transactional
    public ScanResult runFullScan() {
        ScanResult scanResult = new ScanResult();
        scanResult.setStatus(ScanStatus.RUNNING);
        scanResult.setStartedAt(LocalDateTime.now());
        scanResult.setScanType(appConfig.isDemoMode() ? "demo" : "live");
        scanResult = scanResultRepository.save(scanResult);

        try {
            int resourceCount = (int) resourceRepository.count();
            log.info("Scanning {} resources...", resourceCount);

            List<WasteFinding> findings = wasteDetectionService.detectAllWaste();
            log.info("Detected {} waste findings", findings.size());

            List<Recommendation> recommendations = recommendationEngine.generateRecommendations(findings);
            log.info("Generated {} recommendations", recommendations.size());

            double totalSavings = recommendations.stream()
                .mapToDouble(r -> r.getEstimatedMonthlySavings() != null ? r.getEstimatedMonthlySavings() : 0)
                .sum();

            scanResult.setStatus(ScanStatus.COMPLETED);
            scanResult.setResourcesScanned(resourceCount);
            scanResult.setRecommendationsGenerated(recommendations.size());
            scanResult.setTotalPotentialSavings(Math.round(totalSavings * 100.0) / 100.0);
            scanResult.setCompletedAt(LocalDateTime.now());

        } catch (Exception e) {
            log.error("Scan failed", e);
            scanResult.setStatus(ScanStatus.FAILED);
            scanResult.setErrorMessage(e.getMessage());
            scanResult.setCompletedAt(LocalDateTime.now());
        }

        return scanResultRepository.save(scanResult);
    }
}
