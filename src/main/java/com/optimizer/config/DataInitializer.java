package com.optimizer.config;

import com.optimizer.service.mock.MockDataService;
import com.optimizer.service.analysis.WasteDetectionService;
import com.optimizer.service.recommendation.RecommendationEngine;
import com.optimizer.repository.CloudResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initData(AppConfig appConfig,
                               MockDataService mockDataService,
                               CloudResourceRepository resourceRepository,
                               WasteDetectionService wasteDetectionService,
                               RecommendationEngine recommendationEngine) {
        return args -> {
            if (appConfig.isDemoMode() && resourceRepository.count() == 0) {
                log.info("Demo mode detected - generating mock data...");
                mockDataService.generateAllMockData();
                log.info("Mock resources generated. Running waste detection...");
                var wasteFindings = wasteDetectionService.detectAllWaste();
                log.info("Found {} waste findings. Generating recommendations...", wasteFindings.size());
                recommendationEngine.generateRecommendations(wasteFindings);
                log.info("Demo data initialization complete!");
            }
        };
    }
}
