# DocGrid public requirements

DocGrid is a self-hosted PDF processing and search project. Its goal is to let people store documents they control, find useful content, and recover work interrupted by a restart.

The foundation has a locally verified Spring Boot scaffold and PostgreSQL migration. The product capabilities below are planned. The acceptance checks describe expected behavior and use synthetic documents.

## Document intake and retrieval

| ID | Requirement | Acceptance check |
|---|---|---|
| FR-001 | Accept PDF uploads from authenticated users and validate the file and its size. | A valid PDF is accepted. Invalid, oversized, and unsupported files leave no visible document. |
| FR-002 | Store the original and record its checksum and metadata. | The downloaded bytes match the original checksum. A controlled upload test checks memory use. |
| FR-003 | Let users list, inspect, and download documents they are authorized to access. | Listing is deterministic and paginated. An unauthorized user cannot retrieve another user's document. |
| FR-004 | Indicate an exact duplicate at upload time within the permitted scope. | Repeating an upload produces distinct document IDs, the same checksum, and a duplicate indicator on the later upload. |
| FR-005 | Extract native text from supported PDFs and identify scans that need OCR. | A text PDF returns expected text, a scan reports that OCR is required, and malformed input fails safely. |

## Processing and search

| ID | Requirement | Acceptance check |
|---|---|---|
| FR-006 | Accept background processing jobs that survive a service restart. | The job remains queryable after restart. Repeating an identical request returns the original job. Reusing its request identifier with different input is rejected. |
| FR-007 | Show authorized users the status, progress, and failure of a job. | Status follows committed results, and unauthorized requests cannot read job status. |
| FR-008 | Allow cancellation of queued and running work. | A cancelled queued job stays stopped. A running job reaches a consistent final state if cancellation and completion coincide. |
| FR-009 | Limit concurrent processing and recover abandoned work. | Recoverable interruptions can be retried, and concurrent workers produce at most one accepted result. |
| FR-010 | Support independent workers for text extraction and OCR. | A worker interruption leaves the API available and eligible work can recover. |
| FR-011 | Deliver processing events reliably through interruptions and replays. | Replaying an event does not duplicate its recorded effect. |
| FR-012 | Search authorized content and show indexing status. | A known term finds the correct document, pending indexing is visible, and inaccessible snippets stay hidden. |
| FR-013 | Suggest potentially similar documents for review. | Evaluate suggestions on labelled examples and leave final decisions to the user. |
| FR-014 | Run processing steps in dependency order. | Reject cycles, start steps after prerequisites succeed, and prevent dependent work after a prerequisite fails. |
| FR-015 | Enforce identity and access boundaries and audit sensitive actions. | Authorization tests exercise allowed and denied paths, and audit records capture the outcome of sensitive actions. |
| FR-016 | Expose service health and help operators investigate failures. | An operator can trace a failed job without exposing document content in diagnostic output. |
| FR-017 | Support repeatable deployment and controlled rollouts. | A local rollout verifies health checks and worker shutdown. |
| FR-018 | Consider versioning, quotas, watched folders, and retention controls as future extensions. | Define acceptance checks when an extension is selected for design. |

## Quality and operating requirements

| ID | Requirement and proposed check |
|---|---|
| NFR-01 | Bound file and extraction resource usage. Test rejection of input that exceeds the configured policy. |
| NFR-02 | Preserve accepted jobs and consistent results in defined interruption and retry scenarios. |
| NFR-03 | Measure metadata latency, throughput, and errors using a documented workload and environment. |
| NFR-04 | Compare processing throughput, resource use, and queue delay at several worker counts. |
| NFR-05 | Build and test from a clean checkout with pinned tools and reproducible database migrations. |
| NFR-06 | Protect data through authorized access, limited privileges, secure transport, and careful handling of secrets and logs. |
| NFR-07 | Back up and restore metadata and stored documents together. Verify restored bytes and metadata in a fresh environment. |
| NFR-08 | Provide structured, correlated diagnostics and distinguish readiness from liveness. |
| NFR-09 | Test module boundaries and use explicit API models. |
| NFR-10 | Use a documented synthetic corpus for repeatable load testing. |

## Feedback

- Which behavior would you expect from a PDF upload or background job that is missing from these requirements?
- Which recovery scenario would you test first to build confidence that documents and results survive an interruption?

[Share feedback in DocGrid Issues](https://github.com/SalilHarit/DocGrid/issues)
