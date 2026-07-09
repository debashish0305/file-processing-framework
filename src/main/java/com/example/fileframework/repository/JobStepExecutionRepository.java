package com.example.fileframework.repository;

import com.example.fileframework.audit.JobStepExecutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobStepExecutionRepository extends JpaRepository<JobStepExecutionEntity, Long> {
    List<JobStepExecutionEntity> findByJobIdOrderByExecutionOrderAsc(String jobId);
}
