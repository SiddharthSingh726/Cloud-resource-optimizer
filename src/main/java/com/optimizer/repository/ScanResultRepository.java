package com.optimizer.repository;

import com.optimizer.model.ScanResult;
import com.optimizer.model.enums.ScanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScanResultRepository extends JpaRepository<ScanResult, Long> {

    List<ScanResult> findAllByOrderByStartedAtDesc();

    List<ScanResult> findByStatus(ScanStatus status);

    List<ScanResult> findTop10ByOrderByStartedAtDesc();
}
