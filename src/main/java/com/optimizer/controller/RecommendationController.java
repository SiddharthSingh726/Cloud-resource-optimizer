package com.optimizer.controller;

import com.optimizer.model.Recommendation;
import com.optimizer.model.enums.RecommendationStatus;
import com.optimizer.repository.RecommendationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/recommendations")
public class RecommendationController {

    private final RecommendationRepository recommendationRepository;

    public RecommendationController(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false) String risk,
                       @RequestParam(required = false) String provider,
                       Model model) {
        List<Recommendation> recommendations = recommendationRepository.findByOrderByPriorityScoreDesc();

        if (status != null && !status.isEmpty()) {
            RecommendationStatus s = RecommendationStatus.valueOf(status);
            recommendations = recommendations.stream()
                .filter(r -> r.getStatus() == s).toList();
        }
        if (type != null && !type.isEmpty()) {
            recommendations = recommendations.stream()
                .filter(r -> r.getType().name().equals(type)).toList();
        }
        if (risk != null && !risk.isEmpty()) {
            recommendations = recommendations.stream()
                .filter(r -> r.getRiskLevel().name().equals(risk)).toList();
        }
        if (provider != null && !provider.isEmpty()) {
            recommendations = recommendations.stream()
                .filter(r -> r.getResource().getProvider().name().equals(provider)).toList();
        }

        double totalSavings = recommendations.stream()
            .mapToDouble(r -> r.getEstimatedMonthlySavings() != null ? r.getEstimatedMonthlySavings() : 0)
            .sum();

        model.addAttribute("recommendations", recommendations);
        model.addAttribute("totalSavings", totalSavings);
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterType", type);
        model.addAttribute("filterRisk", risk);
        model.addAttribute("filterProvider", provider);
        return "recommendations";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes attrs) {
        recommendationRepository.findById(id).ifPresent(rec -> {
            rec.setStatus(RecommendationStatus.APPROVED);
            rec.setApprovedAt(LocalDateTime.now());
            recommendationRepository.save(rec);
        });
        attrs.addFlashAttribute("message", "Recommendation approved successfully.");
        return "redirect:/recommendations";
    }

    @PostMapping("/{id}/execute")
    public String execute(@PathVariable Long id, RedirectAttributes attrs) {
        recommendationRepository.findById(id).ifPresent(rec -> {
            rec.setStatus(RecommendationStatus.COMPLETED);
            rec.setExecutedAt(LocalDateTime.now());
            recommendationRepository.save(rec);
        });
        attrs.addFlashAttribute("message", "Recommendation executed (dry-run mode).");
        return "redirect:/recommendations";
    }

    @PostMapping("/{id}/dismiss")
    public String dismiss(@PathVariable Long id, RedirectAttributes attrs) {
        recommendationRepository.findById(id).ifPresent(rec -> {
            rec.setStatus(RecommendationStatus.DISMISSED);
            recommendationRepository.save(rec);
        });
        attrs.addFlashAttribute("message", "Recommendation dismissed.");
        return "redirect:/recommendations";
    }
}
