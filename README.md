# Factory Machine Events Backend

## Overview
This project implements a backend system that ingests machine-generated events from a factory, handles validation, deduplication, and updates under concurrent load, and provides time-window based statistics. The focus is on **correctness, thread safety, and performance**.

**Tech Stack:** Java 17, Spring Boot, Spring Data JPA, H2 (in-memory)

---

## Architecture
The application follows a layered architecture:
- **Controller Layer** – Exposes REST APIs for ingestion and statistics
- **Service Layer** – Contains business logic, validation, dedupe/update rules, and transactions
- **Repository Layer** – Handles persistence using Spring Data JPA
- **Database** – H2 (ACID-compliant, in-memory)

This separation improves maintainability, testability, and clarity.

---

## Dedupe & Update Logic
- `eventId` uniquely identifies an event.
- A SHA-256 hash is computed from the payload (`machineId`, `eventTime`, `durationMs`, `defectCount`).
- Rules:
  - Same `eventId` + same hash → **deduped**
  - Same `eventId` + different hash + newer `receivedTime` → **updated**
  - Older `receivedTime` → **ignored**
- `receivedTime` is set by the backend to ensure trust.

---

## Thread Safety
- `eventId` is the primary key, enforced by the database.
- Batch ingestion runs inside a `@Transactional` service method.
- Database constraints and transactional semantics guarantee correctness under concurrent requests.
- No in-memory locks or shared mutable state.

---

## Data Model
Table: `machine_events`
- `event_id` (PK)
- `machine_id`
- `event_time`
- `received_time`
- `duration_ms`
- `defect_count`
- `payload_hash`

Index on `(machine_id, event_time)` for efficient time-window queries.

---

## Performance Strategy
- Batch ingestion in a single request
- Single transaction per batch
- In-memory H2 database (no disk I/O)
- Indexed queries
- Efficient payload hashing for deduplication

Result: **1,000 events processed well under 1 second** on a standard laptop.

---

## Edge Cases & Assumptions
- Invalid duration (< 0 or > 6 hours) → rejected
- Event time > 15 minutes in the future → rejected
- Duplicate events → deduped
- Older updates → ignored
- `defectCount = -1` stored but excluded from defect calculations
- Start inclusive, end exclusive for query windows

Trade-off: REST APIs chosen over async messaging for simplicity and explainability.

---

## Setup & Run
**Prerequisites:** Java 17, Maven

Run application:
```bash
mvn spring-boot:run
