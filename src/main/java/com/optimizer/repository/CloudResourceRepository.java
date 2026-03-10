package com.optimizer.repository;

import com.optimizer.model.CloudResource;
import com.optimizer.model.enums.CloudProvider;
import com.optimizer.model.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CloudResourceRepository extends JpaRepository<CloudResource, Long> {

    List<CloudResource> findByProvider(CloudProvider provider);

    List<CloudResource> findByResourceType(ResourceType resourceType);

    List<CloudResource> findByProviderAndResourceType(CloudProvider provider, ResourceType resourceType);

    Optional<CloudResource> findByResourceId(String resourceId);

    List<CloudResource> findByEnvironment(String environment);

    @Query("SELECT COUNT(r) FROM CloudResource r WHERE r.provider = :provider")
    long countByProvider(CloudProvider provider);

    @Query("SELECT COALESCE(SUM(r.monthlyCost), 0) FROM CloudResource r")
    Double getTotalMonthlyCost();

    @Query("SELECT COALESCE(SUM(r.monthlyCost), 0) FROM CloudResource r WHERE r.provider = :provider")
    Double getTotalMonthlyCostByProvider(CloudProvider provider);

    @Query("SELECT r.resourceType, COUNT(r) FROM CloudResource r GROUP BY r.resourceType")
    List<Object[]> countByResourceType();

    @Query("SELECT r.provider, COUNT(r) FROM CloudResource r GROUP BY r.provider")
    List<Object[]> countByProviderGroup();
}
