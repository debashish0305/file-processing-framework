# Low-Level Design Document

## 1. Interfaces

### FileProcessor

Used for pre-processing and post-processing.

```java
public interface FileProcessor {
    String getName();
    FileProcessingContext process(FileProcessingContext context);
}
```

### BusinessProcessor

Used for merchant/file specific business logic.

```java
public interface BusinessProcessor {
    String getName();
    FileProcessingContext processBusiness(FileProcessingContext context);
}
```

## 2. Execution Algorithm

```text
1. Receive request
2. Validate merchantId, fileType, inputFilePath
3. Load MerchantPipelineConfig
4. Create FileProcessingContext
5. Insert job_execution STARTED
6. For each pre-processor:
   a. Insert job_step_execution STARTED
   b. Execute processor
   c. Update job_step_execution SUCCESS/FAILED
7. Execute business processor
8. For each post-processor:
   a. Insert job_step_execution STARTED
   b. Execute processor
   c. Update job_step_execution SUCCESS/FAILED
9. Update job_execution SUCCESS/FAILED
10. Return result
```

## 3. Extension Points

### Add New Pre/Post Processor

Implement `FileProcessor` and annotate with `@Component`.

### Add New Business Processor

Implement `BusinessProcessor` and annotate with `@Component`.

### Add New Merchant

Add new merchant configuration under `file-processing.merchants`.

## 4. Error Handling

- Processor throws `FileProcessingException` for framework-specific failures.
- Executor marks failed step.
- Job service marks failed job.
- API returns job status as `FAILED` with error message.

## 5. Threading Model

Current execution is synchronous.

Future options:

- Async job start using `@Async`
- Message-based start using Kafka/RabbitMQ
- Scheduler-based start using Spring Scheduler
- Spring Batch launcher for batch jobs

## 6. Important Notes

- Each processor should write to a new output/intermediate file.
- Each processor should update `context.currentFilePath`.
- Final output should be taken from `context.outputFilePath` or latest `currentFilePath`.
- Processors should be small and single-purpose.
