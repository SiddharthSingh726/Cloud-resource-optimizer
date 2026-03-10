package com.optimizer.scheduler;

import com.optimizer.config.AppConfig;
import com.optimizer.service.ScanOrchestrator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScanScheduler {

    private static final Logger log = LoggerFactory.getLogger(ScanScheduler.class);

    private final AppConfig appConfig;
    private final ScanOrchestrator scanOrchestrator;

    public ScanScheduler(AppConfig appConfig, ScanOrchestrator scanOrchestrator) {
        this.appConfig = appConfig;
        this.scanOrchestrator = scanOrchestrator;
    }

    @Scheduled(cron = "${app.scan.schedule-cron:0 0 6 * * *}")
    public void scheduledScan() {
        if (!appConfig.getScan().isEnabled()) {
            log.debug("Scheduled scan is disabled");
            return;
        }

        log.info("Starting scheduled scan...");
        try {
            scanOrchestrator.runFullScan();
            log.info("Scheduled scan completed successfully");
        } catch (Exception e) {
            log.error("Scheduled scan failed", e);
        }
    }
}
