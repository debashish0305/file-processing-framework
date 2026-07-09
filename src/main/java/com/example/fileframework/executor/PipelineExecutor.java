package com.example.fileframework.executor;

import com.example.fileframework.audit.JobStepExecutionEntity;
import com.example.fileframework.audit.StepType;
import com.example.fileframework.config.FileProcessingProperties.MerchantPipelineConfig;
import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.processor.BusinessProcessor;
import com.example.fileframework.processor.FileProcessor;
import com.example.fileframework.registry.BusinessProcessorRegistry;
import com.example.fileframework.registry.FileProcessorRegistry;
import com.example.fileframework.service.AuditService;
import org.springframework.stereotype.Service;

@Service
public class PipelineExecutor {
    private final FileProcessorRegistry fileProcessorRegistry;
    private final BusinessProcessorRegistry businessProcessorRegistry;
    private final AuditService auditService;

    public PipelineExecutor(FileProcessorRegistry fileProcessorRegistry,
                            BusinessProcessorRegistry businessProcessorRegistry,
                            AuditService auditService) {
        this.fileProcessorRegistry = fileProcessorRegistry;
        this.businessProcessorRegistry = businessProcessorRegistry;
        this.auditService = auditService;
    }

    public FileProcessingContext execute(FileProcessingContext context, MerchantPipelineConfig config) {
        int order = 1;

        for (String processorName : config.getPreProcessors()) {
            context = executeFileProcessor(context, processorName, StepType.PRE, order++);
        }

        context = executeBusinessProcessor(context, config.getBusinessProcessor(), order++);

        for (String processorName : config.getPostProcessors()) {
            context = executeFileProcessor(context, processorName, StepType.POST, order++);
        }

        if (context.getOutputFilePath() == null) {
            context.setOutputFilePath(context.getCurrentFilePath());
        }
        return context;
    }

    private FileProcessingContext executeFileProcessor(FileProcessingContext context,
                                                       String processorName,
                                                       StepType stepType,
                                                       int order) {
        JobStepExecutionEntity step = auditService.startStep(
                context.getJobId(), processorName, stepType, order, context.getCurrentFilePath().toString());
        try {
            FileProcessor processor = fileProcessorRegistry.getProcessor(processorName);
            FileProcessingContext result = processor.process(context);
            auditService.completeStep(step, result.getCurrentFilePath().toString());
            return result;
        } catch (RuntimeException ex) {
            auditService.failStep(step, ex);
            throw ex;
        }
    }

    private FileProcessingContext executeBusinessProcessor(FileProcessingContext context,
                                                           String processorName,
                                                           int order) {
        JobStepExecutionEntity step = auditService.startStep(
                context.getJobId(), processorName, StepType.BUSINESS, order, context.getCurrentFilePath().toString());
        try {
            BusinessProcessor processor = businessProcessorRegistry.getProcessor(processorName);
            FileProcessingContext result = processor.processBusiness(context);
            auditService.completeStep(step, result.getCurrentFilePath().toString());
            return result;
        } catch (RuntimeException ex) {
            auditService.failStep(step, ex);
            throw ex;
        }
    }
}
