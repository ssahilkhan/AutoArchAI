# Validation Runs

## Overview
A Validation Run represents a single execution of the architecture validation pipeline. It tracks the full lifecycle of a validation execution from start to completion, including timing, status, and linkage to the resulting report.

## ValidationRun Entity Fields

| Field | Type | Description |
|-------|------|-------------|
| `id` | UUID | Unique run identifier |
| `projectId` | UUID | Project being validated |
| `modelId` | UUID | Architecture model being validated |
| `architectureVersion` | String | Version of the architecture model (optional) |
| `recommendationVersion` | String | Version of technology recommendations (optional) |
| `validationEngineVersion` | String | Engine version (default: 8.0.0) |
| `executionTimeMs` | Long | Total execution time in milliseconds |
| `metrics` | String (JSONB) | Serialized evaluation metrics |
| `findingCount` | Integer | Total number of findings produced |
| `status` | ValidationRunStatus | Current run status |
| `reportId` | UUID | Link to the generated ValidationReport |
| `errorMessage` | String | Error details if run failed |
| `createdAt` | LocalDateTime | Run start timestamp |

## ValidationRunStatus Values

| Status | Description |
|--------|-------------|
| `RUNNING` | Validation is in progress |
| `COMPLETED` | Validation finished successfully |
| `FAILED` | Validation encountered an error |

## Run Lifecycle

1. **Initialization**: `ValidationRun` is created with status `RUNNING` when `validate()` is called
2. **Execution**: Validation engine processes the architecture model
3. **Completion**: On success, status updated to `COMPLETED`, `reportId` and `findingCount` populated
4. **Failure**: On error, status updated to `FAILED`, `errorMessage` populated

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/projects/{projectId}/validation/runs` | Get all runs for a project (newest first) |
| GET | `/api/projects/{projectId}/validation/runs/latest` | Get the most recent run for a project |

## Traceability
Each run is linked to exactly one report via `reportId`. Reports reference back to their run via `validationRunId`, enabling bidirectional navigation between runs and their results.

## Relationship to Reports
- One `ValidationRun` produces one `ValidationReport`
- The run captures execution metadata (timing, status, errors)
- The report captures analytical results (findings, scores, risks, coverage)
