# Technical Architecture
## Real-Time AI Incident Intelligence & Response Platform

**Version:** 0.1  
**Status:** Initial Architecture Draft  
**Architecture style:** Event-driven, service-oriented architecture

---

## 1. Architecture Overview

The platform uses an event-driven architecture to ingest operational telemetry, detect anomalies, correlate incidents, and coordinate AI-powered investigations.

The system is divided into five logical layers:

1. **Telemetry Layer:** Simulated microservices generate operational events.
2. **Event Processing Layer:** Java services validate, publish, consume, and process telemetry.
3. **AI Intelligence Layer:** Python services perform anomaly detection, retrieval, LLM integration, and investigation orchestration.
4. **Application Layer:** Backend APIs manage incidents, investigation results, and approval workflows.
5. **Presentation Layer:** A Next.js dashboard provides incident visibility and interaction.

The architecture is designed to allow individual services to scale independently.

## 2. High-Level Architecture

```mermaid
flowchart TD
    A[Simulated Microservices] --> B[Telemetry Ingestion API]
    B --> C[Kafka / Redpanda]
    C --> D[Event Processing Service - Java]
    D --> E[Anomaly Detection - Python]
    E --> F[Incident Management - Java]
    F --> G[(PostgreSQL)]
    F --> H[Investigation Queue]
    H --> I[AI Orchestrator - Python / LangGraph]
    I --> J[RAG Retrieval]
    J --> K[(PostgreSQL + pgvector)]
    I --> L[LLM Provider]
    I --> G
    M[Next.js Dashboard] --> N[Application API]
    N --> F
    N --> G
    F --> O[Real-Time Updates]
    O --> M
```

This is a logical architecture. Some components may initially be deployed together and separated as the system evolves.

## 3. Technology Stack and Responsibilities

| Technology | Responsibility |
|---|---|
| Java + Spring Boot | Telemetry ingestion, event processing, incident lifecycle, application APIs |
| Python + FastAPI | Anomaly detection, AI services, retrieval, investigation orchestration |
| LangChain | LLM integration, prompt management, retrieval integrations |
| LangGraph | Stateful, multi-step investigation workflows |
| Apache Kafka / Redpanda | Asynchronous event streaming |
| PostgreSQL | Operational data and incident persistence |
| pgvector | Embedding storage and semantic retrieval |
| Next.js + TypeScript | Incident dashboard and frontend |
| Docker Compose | Local multi-service development |
| GitHub Actions | Continuous integration |
| OpenTelemetry | Instrumentation and distributed tracing |
| Prometheus + Grafana | Metrics collection and visualization |

## 4. Service Responsibilities

### 4.1 Telemetry Producers

Simulated microservices generate events representing application behavior.

Examples:
- HTTP request latency
- Error rates
- Database connection failures
- CPU and memory utilization
- Deployment events
- Service health checks

These producers will allow us to reproduce controlled failure scenarios without relying on external production systems.

### 4.2 Telemetry Ingestion Service — Java

Responsibilities:
- Expose ingestion REST endpoints.
- Validate incoming telemetry payloads.
- Enforce event schema requirements.
- Publish validated events to Kafka.
- Handle malformed requests and publishing failures.
- Support event identifiers and idempotent processing.

### 4.3 Event Processing Service — Java

Responsibilities:
- Consume telemetry events asynchronously.
- Normalize event formats.
- Apply processing and routing rules.
- Track processing failures.
- Forward relevant events to anomaly detection.
- Preserve event ordering where required.

### 4.4 Anomaly Detection Service — Python

Responsibilities:
- Analyze incoming operational metrics.
- Identify abnormal behavior.
- Apply statistical and machine-learning detection approaches.
- Generate anomaly events with supporting measurements.
- Track detection confidence and relevant thresholds.

We will begin with rule-based and statistical detection before introducing more advanced ML models.

### 4.5 Incident Management Service — Java

Responsibilities:
- Create and update incidents.
- Correlate anomaly events into incidents.
- Manage incident lifecycle and ownership.
- Maintain incident history.
- Record investigation and approval states.
- Expose incident management APIs.

### 4.6 AI Investigation Service — Python

Responsibilities:
- Coordinate investigation workflows using LangGraph.
- Retrieve relevant logs, traces, runbooks, and historical incidents.
- Execute structured investigation steps.
- Integrate with external or local LLMs.
- Generate evidence-backed investigation reports.
- Produce remediation recommendations.

The AI service must distinguish verified evidence from hypotheses and explicitly communicate uncertainty.

### 4.7 Knowledge Retrieval Service — Python

Responsibilities:
- Ingest runbooks and historical incident documentation.
- Extract and preprocess document content.
- Split documents into meaningful chunks.
- Generate embeddings.
- Store embeddings and metadata in PostgreSQL with pgvector.
- Retrieve relevant documents using semantic and metadata filtering.

### 4.8 Frontend — Next.js

Responsibilities:
- Display active incidents.
- Show service health and anomaly information.
- Display investigation reports and evidence references.
- Allow engineers to acknowledge incidents.
- Present remediation recommendations.
- Support approval and rejection workflows.
- Display incident history and audit information.

## 5. Event-Driven Communication

Kafka or Redpanda will serve as the asynchronous communication backbone.

Initial logical event categories:

| Event category | Purpose |
|---|---|
| telemetry | Incoming application and infrastructure events |
| anomalies | Detected abnormal behavior |
| incidents | Incident creation and lifecycle changes |
| investigations | Requests and updates for AI investigation |
| remediation | Proposed actions and approval outcomes |

The final topic structure, partition strategy, retention policy, and consumer-group configuration will be defined during implementation.

Services should avoid depending on synchronous communication when an asynchronous workflow is more appropriate.

## 6. Data Architecture

### PostgreSQL

PostgreSQL will be the primary persistence layer.

Initial logical data domains:

- Services and service metadata.
- Telemetry event references and selected processed events.
- Anomalies.
- Incidents.
- Incident relationships.
- Investigation reports.
- Knowledge documents and chunks.
- Remediation recommendations.
- Approval records.
- Audit history.

We will use relational modeling, indexes, transactions, and appropriate retention strategies.

### pgvector

The pgvector extension will support semantic search over document embeddings and historical incident knowledge.

We will initially avoid a separate vector database because PostgreSQL can support both operational persistence and the retrieval workload at this project's scale.

### Future data stores

Redis/Valkey may be introduced for caching or short-lived coordination if profiling demonstrates a need.

Neo4j may be evaluated if service dependency relationships or incident correlation require graph traversal beyond what relational modeling can reasonably support.

Neither is an initial MVP dependency.

## 7. AI Investigation Workflow

The investigation workflow will be implemented using LangGraph.

Conceptual workflow:

1. Receive an incident investigation request.
2. Load incident metadata and associated anomalies.
3. Retrieve relevant telemetry and deployment context.
4. Search runbooks and historical incidents.
5. Analyze the evidence using an LLM.
6. Identify probable root causes and supporting evidence.
7. Generate remediation recommendations.
8. Apply validation and safety checks.
9. Persist the investigation report.
10. Present the report for human review.

The workflow should support retries, timeouts, checkpointing, and explicit failure states.

LLM output must not be treated as verified operational truth.

## 8. API Architecture

The platform will expose REST APIs for:

- Telemetry ingestion.
- Service registration and metadata.
- Incident retrieval and lifecycle management.
- Investigation requests and reports.
- Remediation recommendations.
- Human approval decisions.
- Audit history.

Java will own the core incident-management API. Python will expose AI-specific APIs and internal processing endpoints.

The frontend will communicate with the application API rather than accessing internal processing services directly.

API contracts, authentication, pagination, error formats, and versioning will be specified in separate API documentation before implementation.

## 9. Real-Time Communication

The dashboard must receive updates when incidents are created or their states change.

We will evaluate Server-Sent Events (SSE) first because the initial requirement is primarily server-to-client updates.

WebSockets can be considered later if bidirectional real-time communication becomes necessary.

## 10. Reliability and Failure Handling

The architecture must account for:

- Duplicate telemetry events.
- Invalid event payloads.
- Kafka publishing failures.
- Consumer failures and message redelivery.
- Database transaction failures.
- External LLM provider outages.
- Investigation timeouts.
- Invalid or incomplete AI responses.
- Partial workflow failures.

Initial reliability mechanisms:

- Idempotent event processing.
- Retry policies with exponential backoff.
- Dead-letter handling for repeatedly failing messages.
- Request timeouts.
- Circuit breakers for external dependencies.
- Database transactions.
- Health and readiness checks.
- Graceful degradation when AI functionality is unavailable.

AI investigation failures must not prevent the core incident management system from functioning.

## 11. Security Architecture

Security will be incorporated throughout development.

Initial requirements:

- Authentication and role-based access control.
- Service-to-service authentication where appropriate.
- Environment-based configuration.
- Secrets stored outside source control.
- Input validation and schema enforcement.
- Protection of sensitive telemetry.
- Audit logging for approvals and remediation.
- Prompt injection defenses for retrieved documents.
- Restricted tools and permissions for AI agents.
- Human approval for sensitive operational actions.

The AI investigation service will initially operate with read-only access to operational evidence.

## 12. Observability Architecture

OpenTelemetry will provide instrumentation across services.

Prometheus and Grafana will be used to monitor:

- Request latency.
- Event throughput.
- Consumer lag.
- Queue depth.
- Error rates.
- Anomaly detection performance.
- Investigation duration.
- LLM latency and token consumption.
- Retry and failure rates.

Distributed traces will help identify bottlenecks across service boundaries.

## 13. Local Deployment Architecture

The initial development environment will use Docker Compose.

Services will run locally with supporting infrastructure such as:

- PostgreSQL with pgvector.
- Kafka-compatible event streaming.
- Java backend services.
- Python AI services.
- Next.js frontend.
- Prometheus and Grafana when observability is introduced.

Kubernetes will be introduced only after the system works reliably as a multi-container application.

## 14. Architecture Evolution

The project will evolve incrementally:

**Stage 1 — Core platform**
- Telemetry ingestion.
- Event processing.
- PostgreSQL persistence.
- Incident lifecycle APIs.

**Stage 2 — Intelligence**
- Anomaly detection.
- Incident correlation.
- Knowledge ingestion.
- RAG-based investigation.

**Stage 3 — Agentic workflows**
- LangGraph orchestration.
- Evidence-backed reports.
- Remediation recommendations.
- Human approval.

**Stage 4 — Production engineering**
- Authentication and authorization.
- Observability.
- Performance benchmarking.
- Reliability improvements.
- CI/CD and Kubernetes.

---

**Architecture principle:** Introduce each component when a demonstrated requirement justifies it. Keep service boundaries explicit, data ownership clear, and AI functionality isolated from the core incident lifecycle.