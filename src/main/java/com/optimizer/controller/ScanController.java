package com.optimizer.controller;

import com.optimizer.repository.ScanResultRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/scans")
public class ScanController {

    private final ScanResultRepository scanResultRepository;

    public ScanController(ScanResultRepository scanResultRepository) {
        this.scanResultRepository = scanResultRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("scans", scanResultRepository.findAllByOrderByStartedAtDesc());
        return "scans";
    }
}
