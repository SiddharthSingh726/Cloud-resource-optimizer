package com.optimizer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.optimizer.config.AppConfig;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final CloudResourceRepository resourceRepository;
    private final RecommendationRepository recommendationRepository;
    private final CostDataRepository costDataRepository;
    private final ScanResultRepository scanResultRepository;
    private final AppConfig appConfig;
    private final ObjectMapper objectMapper;

    public DashboardController(CloudResourceRepository resourceRepository,
                               RecommendationRepository recommendationRepository,
                               CostDataRepository costDataRepository,
                               ScanResultRepository scanResultRepository,
                               AppConfig appConfig,
                               ObjectMapper objectMapper) {
        this.resourceRepository = resourceRepository;
        this.recommendationRepository = recommendationRepository;
        this.costDataRepository = costDataRepository;
        this.scanResultRepository = scanResultRepository;
        this.appConfig = appConfig;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        try {
            double totalMonthlyCost = resourceRepository.getTotalMonthlyCost();
            double potentialSavings = recommendationRepository.getTotalPotentialMonthlySavings();
            double realizedSavings = recommendationRepository.getTotalRealizedMonthlySavings();
            long totalResources = resourceRepository.count();
            long awsResources = resourceRepository.countByProvider(CloudProvider.AWS);
            long azureResources = resourceRepository.countByProvider(CloudProvider.AZURE);
            long pendingRecommendations = recommendationRepository.countByStatus(
                com.optimizer.model.enums.RecommendationStatus.PENDING);
            double wastePercent = totalMonthlyCost > 0 ? (potentialSavings / totalMonthlyCost) * 100 : 0;

            model.addAttribute("totalMonthlyCost", totalMonthlyCost);
            model.addAttribute("potentialSavings", potentialSavings);
            model.addAttribute("realizedSavings", realizedSavings);
            model.addAttribute("totalResources", totalResources);
            model.addAttribute("awsResources", awsResources);
            model.addAttribute("azureResources", azureResources);
            model.addAttribute("pendingRecommendations", pendingRecommendations);
            model.addAttribute("wastePercent", Math.round(wastePercent * 10.0) / 10.0);

            model.addAttribute("topRecommendations", recommendationRepository.findTop5ByOrderByPriorityScoreDesc());

            // Cost trend data
            LocalDate end = LocalDate.now();
            LocalDate start = end.minusDays(30);
            List<Object[]> costTrend = costDataRepository.getDailyCostTrendByProvider(start, end);
            model.addAttribute("costTrendJson", objectMapper.writeValueAsString(buildCostTrendData(costTrend)));

            // Resource distribution
            List<Object[]> resDist = resourceRepository.countByResourceType();
            model.addAttribute("resourceDistJson", objectMapper.writeValueAsString(buildResourceDistData(resDist)));

            // Recommendation type distribution
            List<Object[]> recTypes = recommendationRepository.countByType();
            model.addAttribute("recTypeJson", objectMapper.writeValueAsString(buildRecTypeData(recTypes)));

            // Savings by provider
            List<Object[]> savingsByProvider = recommendationRepository.getSavingsByProvider();
            model.addAttribute("savingsByProviderJson", objectMapper.writeValueAsString(buildSavingsByProviderData(savingsByProvider)));

            model.addAttribute("appMode", appConfig.getMode());
            model.addAttribute("recentScans", scanResultRepository.findTop10ByOrderByStartedAtDesc());

        } catch (Exception e) {
            model.addAttribute("error", "Error loading dashboard: " + e.getMessage());
        }

        return "dashboard";
    }

    private Map<String, Object> buildCostTrendData(List<Object[]> data) {
        Map<String, List<Object>> awsData = new LinkedHashMap<>();
        Map<String, List<Object>> azureData = new LinkedHashMap<>();

        for (Object[] row : data) {
            String date = row[0].toString();
            String provider = row[1].toString();
            double cost = ((Number) row[2]).doubleValue();

            if ("AWS".equals(provider)) {
                awsData.computeIfAbsent("labels", k -> new ArrayList<>()).add(date);
                awsData.computeIfAbsent("values", k -> new ArrayList<>()).add(Math.round(cost * 100.0) / 100.0);
            } else {
                azureData.computeIfAbsent("labels", k -> new ArrayList<>()).add(date);
                azureData.computeIfAbsent("values", k -> new ArrayList<>()).add(Math.round(cost * 100.0) / 100.0);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("aws", awsData);
        result.put("azure", azureData);
        return result;
    }

    private Map<String, Object> buildResourceDistData(List<Object[]> data) {
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (Object[] row : data) {
            labels.add(row[0].toString());
            values.add(((Number) row[1]).longValue());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }

    private Map<String, Object> buildRecTypeData(List<Object[]> data) {
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (Object[] row : data) {
            labels.add(row[0].toString());
            values.add(((Number) row[1]).longValue());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }

    private Map<String, Object> buildSavingsByProviderData(List<Object[]> data) {
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        for (Object[] row : data) {
            labels.add(row[0].toString());
            values.add(((Number) row[1]).doubleValue());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        return result;
    }
}
