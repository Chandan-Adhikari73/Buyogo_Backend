
# Factory Backend (Spring Boot)

## Architecture
Spring Boot REST API with layered architecture: Controller → Service → JPA Repository → H2 DB.

## Dedupe / Update Logic
- eventId is primary key.
- Payload hashed (SHA-256).
- Same eventId + same hash → deduped.
- Same eventId + different hash + newer receivedTime → update.
- Older receivedTime → ignored.

## Thread Safety
- Database primary key + transactional service ensures correctness under concurrency.

## Data Model
Single table `machine_events` with indexed (machineId, eventTime).

## Performance
- Batch processing in single transaction.
- Minimal object creation.
- Indexed queries.

## Setup
```bash
mvn spring-boot:run
```

## Improvements
- Add factoryId/lineId model.
- Add async ingestion.
- Add proper benchmarking via JMH.
