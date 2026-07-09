package com.example.fileframework.repository;

import com.example.fileframework.audit.JobExecutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobExecutionRepository extends JpaRepository<JobExecutionEntity, String> {
}
