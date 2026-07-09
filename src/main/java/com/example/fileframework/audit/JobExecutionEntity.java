package com.example.fileframework.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "job_execution")
public class JobExecutionEntity {
    @Id
    private String jobId;

    private String merchantId;
    private String fileType;
    private String inputFilePath;
    private String outputFilePath;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Column(length = 4000)
    private String errorMessage;
}
