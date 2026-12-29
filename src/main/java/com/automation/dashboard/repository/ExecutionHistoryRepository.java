package com.automation.dashboard.repository;

import com.automation.dashboard.entity.ExecutionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link ExecutionHistory}.
 */
@Repository
public interface ExecutionHistoryRepository extends JpaRepository<ExecutionHistory, Long> {

    Optional<ExecutionHistory> findByExecutionId(String executionId);

    Page<ExecutionHistory> findAllByOrderByStartTimeDesc(Pageable pageable);

    boolean existsByExecutionId(String executionId);
}
