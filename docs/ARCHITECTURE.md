# Architecture Document: Merchant File Processing Framework

## 1. Objective

Design a common Java/Spring framework to process multiple merchant file formats using configurable pre-processing, business processing, and post-processing pipelines.

The framework should support:

- Different processing chains per merchant
- Sequential processor execution
- Reusable processor classes
- Auditability of job and step status
- Easy onboarding of new merchants
- Future compatibility with Spring Batch

## 2. Problem Statement

There are many merchant files. Each merchant may require different technical file preparation steps before business validation. After business validation, each merchant may also require different output formatting or post-processing.

Examples of pre-processing:

- Remove first line
- Remove empty lines
- Add header
- Convert LF to CRLF
- Normalize delimiter
- Validate encoding

Examples of business processing:

- Validate transaction records against database
- Validate settlement records
- Validate inventory records
- Generate accepted/rejected records

Examples of post-processing:

- Add trailer
- Generate summary file
- Encrypt output file
- Upload to downstream system

## 3. Target Flow

```text
Input File
   |
   v
Pre-processing Pipeline
   |-- Processor 1
   |-- Processor 2
   |-- Processor N
   v
Business Processor
   v
Post-processing Pipeline
   |-- Processor 1
   |-- Processor 2
   |-- Processor N
   v
Output File
```

## 4. Design Principles

| Principle | Description |
|---|---|
| Configuration-driven | Merchant behavior should be controlled by config, not hardcoded jobs |
| Open/Closed Principle | Add new processors without changing executor logic |
| Single Responsibility | Each processor should do one specific task |
| Auditability | Every job and step should be traceable |
| Replaceability | YAML config can later be replaced by DB config |
| Extensibility | Business processors and technical processors should evolve independently |

## 5. Pattern Usage

| Pattern | Usage |
|---|---|
| Pipeline Pattern | Overall ordered execution flow |
| Chain of Responsibility | Pre/post processors execute sequentially |
| Strategy Pattern | Merchant-specific business logic is selected dynamically |
| Registry/Factory Pattern | Processor lookup by configured name |
| Template Method concept | Common job structure is fixed; processor implementation varies |

## 6. Component View

```text
API / Scheduler / Message Listener
        |
        v
FileProcessingJobService
        |
        v
MerchantPipelineConfigService
        |
        v
PipelineExecutor
        |
        +--> FileProcessorRegistry
        |       +--> Pre/Post FileProcessor beans
        |
        +--> BusinessProcessorRegistry
        |       +--> BusinessProcessor beans
        |
        +--> AuditService
                +--> job_execution
                +--> job_step_execution
```

## 7. Main Components

### 7.1 FileJobResource

REST entry point to start processing and view step audit.

### 7.2 FileProcessingJobService

Creates job ID, builds runtime context, starts audit, executes pipeline, and finalizes job status.

### 7.3 MerchantPipelineConfigService

Loads merchant pipeline configuration. Current implementation reads from YAML. Future implementation can read from DB.

### 7.4 PipelineExecutor

Executes configured pre-processors, business processor, and post-processors in order.

### 7.5 FileProcessorRegistry

Maps processor names to Spring beans implementing `FileProcessor`.

### 7.6 BusinessProcessorRegistry

Maps business processor names to Spring beans implementing `BusinessProcessor`.

### 7.7 AuditService

Persists job and step execution status.

## 8. Runtime Context

`FileProcessingContext` carries data across all processors.

Important fields:

| Field | Purpose |
|---|---|
| jobId | Unique job execution ID |
| merchantId | Merchant being processed |
| fileType | File type being processed |
| inputFilePath | Original file path |
| currentFilePath | File path after latest processor |
| outputFilePath | Final output path |
| attributes | Runtime metadata shared across processors |

## 9. Audit Model

### job_execution

Stores overall job status.

```text
job_id
merchant_id
file_type
input_file_path
output_file_path
status
start_time
end_time
error_message
```

### job_step_execution

Stores individual processor status.

```text
id
job_id
step_name
step_type
execution_order
status
start_time
end_time
input_file_path
output_file_path
error_message
```

## 10. Merchant Onboarding

To onboard a new merchant:

1. Identify file type.
2. Identify required pre-processing steps.
3. Identify business validation processor.
4. Identify required post-processing steps.
5. Add config in YAML or DB.
6. Add new processor classes only if required.

Example:

```yaml
merchant4:
  file-type: PAYMENT
  header: "paymentId,amount,status"
  pre-processors:
    - REMOVE_EMPTY_LINES
    - NORMALIZE_DELIMITER
  business-processor: PAYMENT_VALIDATION
  post-processors:
    - ADD_TRAILER
    - ENCRYPT_FILE
```

## 11. Spring Batch Integration Option

For very large files or restartable chunk processing, Spring Batch can be used as the outer orchestration engine.

Recommended hybrid model:

```text
Spring Batch Job
  Step 1: Execute pre-processing pipeline
  Step 2: Execute business chunk processing
  Step 3: Execute post-processing pipeline
```

This preserves dynamic processor configuration while gaining Spring Batch benefits:

- Job repository
- Restartability
- Skip/retry
- Chunk processing
- Partitioning
- Scheduling support

## 12. Failure Handling

Current skeleton fails the job if any processor fails.

Future configurable failure policies:

| Failure Case | Possible Action |
|---|---|
| Pre-processing failed | Fail job |
| Record validation failed | Generate reject file and continue |
| DB unavailable | Retry then fail |
| Post-processing failed | Retry or fail job |
| Output upload failed | Retry with backoff |

## 13. Recommended Production Enhancements

- DB-backed merchant pipeline configuration
- Processor-level retry policy
- Idempotency key for merchant/file/date
- File checksum to avoid duplicate processing
- Accepted/rejected file generation
- Observability metrics per processor
- Distributed locking for multi-instance deployment
- SFTP/cloud storage integration
- Spring Batch chunk step for large files
- Role-based access for job start/retry APIs
