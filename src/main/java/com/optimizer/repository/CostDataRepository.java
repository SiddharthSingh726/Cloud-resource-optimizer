package com.optimizer.repository;

import com.optimizer.model.CostData;
import com.optimizer.model.enums.CloudProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CostDataRepository extends JpaRepository<CostData, Long> {

    List<CostData> findByDateBetween(LocalDate start, LocalDate end);

    List<CostData> findByProviderAndDateBetween(CloudProvider provider, LocalDate start, LocalDate end);

    @Query("SELECT c.date, SUM(c.dailyCost) FROM CostData c WHERE c.date BETWEEN :start AND :end GROUP BY c.date ORDER BY c.date")
    List<Object[]> getDailyCostTrend(LocalDate start, LocalDate end);

    @Query("SELECT c.date, c.provider, SUM(c.dailyCost) FROM CostData c WHERE c.date BETWEEN :start AND :end GROUP BY c.date, c.provider ORDER BY c.date")
    List<Object[]> getDailyCostTrendByProvider(LocalDate start, LocalDate end);

    @Query("SELECT c.serviceName, SUM(c.dailyCost) FROM CostData c WHERE c.date BETWEEN :start AND :end GROUP BY c.serviceName ORDER BY SUM(c.dailyCost) DESC")
    List<Object[]> getCostByService(LocalDate start, LocalDate end);
}
