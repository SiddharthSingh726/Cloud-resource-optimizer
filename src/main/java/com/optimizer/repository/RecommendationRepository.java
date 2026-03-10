package com.optimizer.repository;

import com.optimizer.model.Recommendation;
import com.optimizer.model.enums.RecommendationStatus;
import com.optimizer.model.enums.RecommendationType;
import com.optimizer.model.enums.RiskLevel;
import com.optimizer.model.enums.CloudProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    List<Recommendation> findByStatus(RecommendationStatus status);

    List<Recommendation> findByType(RecommendationType type);

    List<Recommendation> findByRiskLevel(RiskLevel riskLevel);

    List<Recommendation> findByOrderByPriorityScoreDesc();

    List<Recommendation> findTop5ByOrderByPriorityScoreDesc();

    List<Recommendation> findByScanResultId(Long scanResultId);

    @Query("SELECT COALESCE(SUM(r.estimatedMonthlySavings), 0) FROM Recommendation r WHERE r.status = 'PENDING' OR r.status = 'APPROVED'")
    Double getTotalPotentialMonthlySavings();

    @Query("SELECT COALESCE(SUM(r.estimatedMonthlySavings), 0) FROM Recommendation r WHERE r.status = 'COMPLETED'")
    Double getTotalRealizedMonthlySavings();

    @Query("SELECT r.type, COUNT(r) FROM Recommendation r GROUP BY r.type")
    List<Object[]> countByType();

    @Query("SELECT r.riskLevel, COUNT(r) FROM Recommendation r GROUP BY r.riskLevel")
    List<Object[]> countByRiskLevel();

    @Query("SELECT r.resource.provider, COALESCE(SUM(r.estimatedMonthlySavings), 0) FROM Recommendation r WHERE r.status <> 'DISMISSED' AND r.status <> 'COMPLETED' GROUP BY r.resource.provider")
    List<Object[]> getSavingsByProvider();

    long countByStatus(RecommendationStatus status);

    @Query("SELECT r FROM Recommendation r WHERE r.resource.provider = :provider ORDER BY r.priorityScore DESC")
    List<Recommendation> findByProviderOrderByPriorityDesc(CloudProvider provider);
}
