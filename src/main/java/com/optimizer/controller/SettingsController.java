package com.optimizer.controller;

import com.optimizer.config.AppConfig;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final AppConfig appConfig;

    public SettingsController(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @GetMapping
    public String settings(Model model) {
        model.addAttribute("config", appConfig);
        return "settings";
    }

    @PostMapping("/update-mode")
    public String updateMode(@RequestParam String mode, RedirectAttributes attrs) {
        appConfig.setMode(mode);
        attrs.addFlashAttribute("message", "Application mode changed to: " + mode);
        return "redirect:/settings";
    }

    @PostMapping("/update-thresholds")
    public String updateThresholds(
            @RequestParam double idleCpuPercent,
            @RequestParam double idleNetworkMbPerDay,
            @RequestParam int awsLookbackDays,
            @RequestParam int azureLookbackDays,
            @RequestParam int orphanedVolumeDays,
            @RequestParam int idleDbConnections,
            @RequestParam int idleLbRequestsPerWeek,
            @RequestParam double oversizedUtilizationPercent,
            RedirectAttributes attrs) {
        AppConfig.Thresholds t = appConfig.getThresholds();
        t.setIdleCpuPercent(idleCpuPercent);
        t.setIdleNetworkMbPerDay(idleNetworkMbPerDay);
        t.setAwsLookbackDays(awsLookbackDays);
        t.setAzureLookbackDays(azureLookbackDays);
        t.setOrphanedVolumeDays(orphanedVolumeDays);
        t.setIdleDbConnections(idleDbConnections);
        t.setIdleLbRequestsPerWeek(idleLbRequestsPerWeek);
        t.setOversizedUtilizationPercent(oversizedUtilizationPercent);
        attrs.addFlashAttribute("message", "Thresholds updated successfully.");
        return "redirect:/settings";
    }

    @PostMapping("/update-safety")
    public String updateSafety(
            @RequestParam(required = false) boolean dryRun,
            @RequestParam(required = false) boolean skipProduction,
            @RequestParam(required = false) boolean snapshotBeforeDelete,
            RedirectAttributes attrs) {
        AppConfig.Safety s = appConfig.getSafety();
        s.setDryRun(dryRun);
        s.setSkipProduction(skipProduction);
        s.setSnapshotBeforeDelete(snapshotBeforeDelete);
        attrs.addFlashAttribute("message", "Safety settings updated.");
        return "redirect:/settings";
    }
}
