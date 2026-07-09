package com.example.fileframework.service;

import com.example.fileframework.audit.*;
import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.repository.JobExecutionRepository;
import com.example.fileframework.repository.JobStepExecutionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditService {
    private final JobExecutionRepository jobExecutionRepository;
    private final JobStepExecutionRepository stepExecutionRepository;

    public AuditService(JobExecutionRepository jobExecutionRepository,
                        JobStepExecutionRepository stepExecutionRepository) {
        this.jobExecutionRepository = jobExecutionRepository;
        this.stepExecutionRepository = stepExecutionRepository;
    }

    public void startJob(FileProcessingContext context) {
        JobExecutionEntity entity = new JobExecutionEntity();
        entity.setJobId(context.getJobId());
        entity.setMerchantId(context.getMerchantId());
        entity.setFileType(context.getFileType());
        entity.setInputFilePath(context.getInputFilePath().toString());
        entity.setStatus(JobStatus.STARTED);
        entity.setStartTime(LocalDateTime.now());
        jobExecutionRepository.save(entity);
    }

    public void completeJob(FileProcessingContext context) {
        JobExecutionEntity entity = jobExecutionRepository.findById(context.getJobId()).orElseThrow();
        entity.setStatus(JobStatus.SUCCESS);
        entity.setOutputFilePath(context.getOutputFilePath() == null ? context.getCurrentFilePath().toString() : context.getOutputFilePath().toString());
        entity.setEndTime(LocalDateTime.now());
        jobExecutionRepository.save(entity);
    }

    public void failJob(FileProcessingContext context, Exception exception) {
        JobExecutionEntity entity = jobExecutionRepository.findById(context.getJobId()).orElseThrow();
        entity.setStatus(JobStatus.FAILED);
        entity.setErrorMessage(exception.getMessage());
        entity.setEndTime(LocalDateTime.now());
        jobExecutionRepository.save(entity);
    }

    public JobStepExecutionEntity startStep(String jobId, String stepName, StepType stepType, int order, String inputFilePath) {
        JobStepExecutionEntity entity = new JobStepExecutionEntity();
        entity.setJobId(jobId);
        entity.setStepName(stepName);
        entity.setStepType(stepType);
        entity.setExecutionOrder(order);
        entity.setStatus(StepStatus.STARTED);
        entity.setInputFilePath(inputFilePath);
        entity.setStartTime(LocalDateTime.now());
        return stepExecutionRepository.save(entity);
    }

    public void completeStep(JobStepExecutionEntity entity, String outputFilePath) {
        entity.setStatus(StepStatus.SUCCESS);
        entity.setOutputFilePath(outputFilePath);
        entity.setEndTime(LocalDateTime.now());
        stepExecutionRepository.save(entity);
    }

    public void failStep(JobStepExecutionEntity entity, Exception exception) {
        entity.setStatus(StepStatus.FAILED);
        entity.setErrorMessage(exception.getMessage());
        entity.setEndTime(LocalDateTime.now());
        stepExecutionRepository.save(entity);
    }
}
