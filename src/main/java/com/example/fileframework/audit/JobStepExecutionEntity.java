package com.example.fileframework.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "job_step_execution")
public class JobStepExecutionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobId;
    private String stepName;
    private Integer executionOrder;

    @Enumerated(EnumType.STRING)
    private StepType stepType;

    @Enumerated(EnumType.STRING)
    private StepStatus status;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String inputFilePath;
    private String outputFilePath;

    @Column(length = 4000)
    private String errorMessage;
}
