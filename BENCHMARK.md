## System Specifications

- **Machine**: Laptop
- **CPU**: Intel Core i3 (8 cores)
- **RAM**: 8 GB
- **Operating System**: Windows 11 (64-bit)
- **Java Version**: OpenJDK 17
- **Build Tool**: Maven 3.9.x

---

## Benchmark Setup

- **Application**: Spring Boot (Java)
- **Database**: H2 (in-memory)
- **Ingestion Mode**: Batch
- **Transaction Strategy**: Single transaction per batch
- **Dataset**:
  - 1,000 synthetic machine events
  - Generated programmatically using a Node.js script
  - Each event contains:
    - `eventId`
    - `eventTime`
    - `machineId`
    - `durationMs`
    - `defectCount`
<img width="1920" height="1080" alt="Screenshot (98)" src="https://github.com/user-attachments/assets/8e064f7f-ea56-43cb-b256-751c3a2f61ea" />

---

## Command Used to Run Benchmark


```powershell
Measure-Command {
  curl http://localhost:8080/events/batch `
    -Method POST `
    -ContentType "application/json" `
    -InFile events-1000.json
}

