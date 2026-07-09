package com.example.fileframework.resource;

import com.example.fileframework.audit.JobStepExecutionEntity;
import com.example.fileframework.dto.FileProcessingRequestDTO;
import com.example.fileframework.dto.FileProcessingResultDTO;
import com.example.fileframework.repository.JobStepExecutionRepository;
import com.example.fileframework.service.FileProcessingJobService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/file-jobs")
public class FileJobResource {
    private final FileProcessingJobService fileProcessingJobService;
    private final JobStepExecutionRepository stepExecutionRepository;

    public FileJobResource(FileProcessingJobService fileProcessingJobService,
                           JobStepExecutionRepository stepExecutionRepository) {
        this.fileProcessingJobService = fileProcessingJobService;
        this.stepExecutionRepository = stepExecutionRepository;
    }

    @PostMapping("/start")
    public ResponseEntity<FileProcessingResultDTO> startJob(@Valid @RequestBody FileProcessingRequestDTO request) {
        return ResponseEntity.ok(fileProcessingJobService.startJob(request));
    }

    @GetMapping("/{jobId}/steps")
    public ResponseEntity<List<JobStepExecutionEntity>> getSteps(@PathVariable String jobId) {
        return ResponseEntity.ok(stepExecutionRepository.findByJobIdOrderByExecutionOrderAsc(jobId));
    }
}
