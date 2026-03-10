package com.optimizer.service.azure;

import com.azure.core.credential.TokenCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.azure.resourcemanager.AzureResourceManager;
import com.azure.core.management.AzureEnvironment;
import com.azure.core.management.profile.AzureProfile;
import com.azure.resourcemanager.compute.models.VirtualMachine;
import com.azure.resourcemanager.compute.models.Disk;
import com.optimizer.model.CloudAccount;
import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import com.optimizer.repository.CloudAccountRepository;
import com.optimizer.repository.CloudResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AzureResourceDiscoveryService {

    private static final Logger log = LoggerFactory.getLogger(AzureResourceDiscoveryService.class);

    private final CloudAccountRepository accountRepository;
    private final CloudResourceRepository resourceRepository;

    public AzureResourceDiscoveryService(CloudAccountRepository accountRepository,
                                          CloudResourceRepository resourceRepository) {
        this.accountRepository = accountRepository;
        this.resourceRepository = resourceRepository;
    }

    public List<CloudResource> discoverAllResources() {
        List<CloudResource> allResources = new ArrayList<>();
        List<CloudAccount> azureAccounts = accountRepository.findByProviderAndActiveTrue(CloudProvider.AZURE);

        for (CloudAccount account : azureAccounts) {
            try {
                allResources.addAll(discoverForAccount(account));
            } catch (Exception e) {
                log.error("Failed to discover resources for Azure account: {}", account.getAccountName(), e);
            }
        }
        return resourceRepository.saveAll(allResources);
    }

    private List<CloudResource> discoverForAccount(CloudAccount account) {
        List<CloudResource> resources = new ArrayList<>();

        TokenCredential credential = new ClientSecretCredentialBuilder()
            .tenantId(account.getAzureTenantId())
            .clientId(account.getAzureClientId())
            .clientSecret(account.getAzureClientSecret())
            .build();

        AzureProfile profile = new AzureProfile(
            account.getAzureTenantId(),
            account.getAzureSubscriptionId(),
            AzureEnvironment.AZURE);

        AzureResourceManager azure = AzureResourceManager.authenticate(credential, profile)
            .withSubscription(account.getAzureSubscriptionId());

        // Discover Virtual Machines
        try {
            for (VirtualMachine vm : azure.virtualMachines().list()) {
                CloudResource r = new CloudResource();
                r.setResourceId(vm.id());
                r.setResourceName(vm.name());
                r.setProvider(CloudProvider.AZURE);
                r.setResourceType(ResourceType.VM);
                r.setRegion(vm.regionName());
                r.setAccountId(account.getAzureSubscriptionId());
                r.setInstanceType(vm.size().toString());
                r.setStatus(vm.powerState() != null ? vm.powerState().toString() : "unknown");
                r.setIsAttached(true);
                r.setTags(vm.tags() != null ? vm.tags().toString() : "");
                r.setEnvironment(vm.tags() != null ? vm.tags().getOrDefault("env", "unknown") : "unknown");
                r.setDiscoveredAt(LocalDateTime.now());
                r.setLastScannedAt(LocalDateTime.now());
                resources.add(r);
            }
            log.info("Discovered {} Azure VMs", resources.size());
        } catch (Exception e) {
            log.error("Failed to discover Azure VMs: {}", e.getMessage());
        }

        // Discover Managed Disks
        try {
            int diskCount = 0;
            for (Disk disk : azure.disks().list()) {
                CloudResource r = new CloudResource();
                r.setResourceId(disk.id());
                r.setResourceName(disk.name());
                r.setProvider(CloudProvider.AZURE);
                r.setResourceType(ResourceType.MANAGED_DISK);
                r.setRegion(disk.regionName());
                r.setAccountId(account.getAzureSubscriptionId());
                r.setInstanceType(disk.sku().accountType().toString() + " / " + disk.sizeInGB() + "GB");
                r.setIsAttached(disk.isAttachedToVirtualMachine());
                r.setStatus(disk.isAttachedToVirtualMachine() ? "Attached" : "Unattached");
                r.setDiscoveredAt(LocalDateTime.now());
                r.setLastScannedAt(LocalDateTime.now());
                resources.add(r);
                diskCount++;
            }
            log.info("Discovered {} Azure Managed Disks", diskCount);
        } catch (Exception e) {
            log.error("Failed to discover Azure Disks: {}", e.getMessage());
        }

        return resources;
    }
}
