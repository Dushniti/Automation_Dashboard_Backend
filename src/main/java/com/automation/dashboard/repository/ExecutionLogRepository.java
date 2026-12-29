package com.automation.dashboard.repository;

import com.automation.dashboard.entity.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link ExecutionLog}.
 */
@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {

    List<ExecutionLog> findByExecutionIdOrderByCreatedAtAsc(String executionId);

    void deleteByExecutionId(String executionId);
}
