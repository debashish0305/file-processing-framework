package com.example.fileframework.service;

import com.example.fileframework.config.FileProcessingProperties.MerchantPipelineConfig;
import com.example.fileframework.context.FileProcessingContext;
import com.example.fileframework.dto.FileProcessingRequestDTO;
import com.example.fileframework.dto.FileProcessingResultDTO;
import com.example.fileframework.executor.PipelineExecutor;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.UUID;

@Service
public class FileProcessingJobService {
    private final MerchantPipelineConfigService configService;
    private final PipelineExecutor pipelineExecutor;
    private final AuditService auditService;

    public FileProcessingJobService(MerchantPipelineConfigService configService,
                                    PipelineExecutor pipelineExecutor,
                                    AuditService auditService) {
        this.configService = configService;
        this.pipelineExecutor = pipelineExecutor;
        this.auditService = auditService;
    }

    public FileProcessingResultDTO startJob(FileProcessingRequestDTO request) {
        MerchantPipelineConfig config = configService.getConfig(request.getMerchantId(), request.getFileType());

        FileProcessingContext context = FileProcessingContext.builder()
                .jobId(UUID.randomUUID().toString())
                .merchantId(request.getMerchantId())
                .fileType(request.getFileType())
                .inputFilePath(Path.of(request.getInputFilePath()))
                .currentFilePath(Path.of(request.getInputFilePath()))
                .build();
        context.setAttribute("header", config.getHeader());

        auditService.startJob(context);
        try {
            FileProcessingContext finalContext = pipelineExecutor.execute(context, config);
            auditService.completeJob(finalContext);
            return FileProcessingResultDTO.builder()
                    .jobId(finalContext.getJobId())
                    .merchantId(finalContext.getMerchantId())
                    .fileType(finalContext.getFileType())
                    .status("SUCCESS")
                    .outputFilePath(finalContext.getOutputFilePath().toString())
                    .build();
        } catch (RuntimeException ex) {
            auditService.failJob(context, ex);
            return FileProcessingResultDTO.builder()
                    .jobId(context.getJobId())
                    .merchantId(context.getMerchantId())
                    .fileType(context.getFileType())
                    .status("FAILED")
                    .errorMessage(ex.getMessage())
                    .build();
        }
    }
}
