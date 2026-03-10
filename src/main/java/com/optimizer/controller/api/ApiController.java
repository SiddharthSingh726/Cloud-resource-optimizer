package com.optimizer.controller.api;

import com.optimizer.repository.ScanResultRepository;
import com.optimizer.service.ScanOrchestrator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ScanOrchestrator scanOrchestrator;
    private final ScanResultRepository scanResultRepository;

    public ApiController(ScanOrchestrator scanOrchestrator, ScanResultRepository scanResultRepository) {
        this.scanOrchestrator = scanOrchestrator;
        this.scanResultRepository = scanResultRepository;
    }

    @PostMapping("/scan/trigger")
    public ResponseEntity<Map<String, String>> triggerScan() {
        scanOrchestrator.runFullScanAsync();
        return ResponseEntity.ok(Map.of("status", "started", "message", "Scan triggered successfully"));
    }

    @GetMapping("/scan/history")
    public ResponseEntity<?> scanHistory() {
        return ResponseEntity.ok(scanResultRepository.findTop10ByOrderByStartedAtDesc());
    }
}
