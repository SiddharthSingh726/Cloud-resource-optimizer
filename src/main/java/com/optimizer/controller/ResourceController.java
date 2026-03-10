package com.optimizer.controller;

import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.repository.CloudResourceRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/resources")
public class ResourceController {

    private final CloudResourceRepository resourceRepository;

    public ResourceController(CloudResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String provider,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false) String env,
                       Model model) {
        List<CloudResource> resources;

        if (provider != null && !provider.isEmpty()) {
            CloudProvider cp = CloudProvider.valueOf(provider);
            if (type != null && !type.isEmpty()) {
                resources = resourceRepository.findByProviderAndResourceType(cp,
                    com.optimizer.model.enums.ResourceType.valueOf(type));
            } else {
                resources = resourceRepository.findByProvider(cp);
            }
        } else if (type != null && !type.isEmpty()) {
            resources = resourceRepository.findByResourceType(
                com.optimizer.model.enums.ResourceType.valueOf(type));
        } else {
            resources = resourceRepository.findAll();
        }

        if (env != null && !env.isEmpty()) {
            resources = resources.stream()
                .filter(r -> env.equalsIgnoreCase(r.getEnvironment()))
                .toList();
        }

        double totalCost = resources.stream()
            .mapToDouble(r -> r.getMonthlyCost() != null ? r.getMonthlyCost() : 0)
            .sum();

        model.addAttribute("resources", resources);
        model.addAttribute("totalCost", totalCost);
        model.addAttribute("resourceCount", resources.size());
        model.addAttribute("filterProvider", provider);
        model.addAttribute("filterType", type);
        model.addAttribute("filterEnv", env);
        return "resources";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        resourceRepository.findById(id).ifPresent(r -> model.addAttribute("resource", r));
        return "resource-detail";
    }
}
