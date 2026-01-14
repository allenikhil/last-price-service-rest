
# Last Price Service (Spring Boot REST)

In-memory **Last Value Price Service** with batch upload (start → chunks → complete/cancel) and atomic publish-on-complete semantics.

## Requirements
- Java 17+
- Maven 3.9+

## Build & Run
```bash
mvn -v
mvn clean package
mvn spring-boot:run
# or
java -jar target/last-price-service-rest-1.0.0.jar
```

Service runs on `http://localhost:8080`.

## API

### 1) Start batch
```http
POST /api/batches/start
```
**201** → `{ "batchId": "<uuid>", "status": "IN_PROGRESS" }`

### 2) Upload chunk (≤ 1000 records)
```http
POST /api/batches/{batchId}/chunks
Content-Type: application/json

{
  "records": [
    { "id": "AAPL", "asOf": "2023-01-01T10:00:00Z", "payload": {"p": 150} },
    { "id": "AAPL", "asOf": "2023-01-01T11:00:00Z", "payload": {"p": 155} }
  ]
}
```
**202** (accepted)

### 3) Complete batch (atomic publish)
```http
POST /api/batches/{batchId}/complete
```
**204**

### 4) Cancel batch
```http
POST /api/batches/{batchId}/cancel
```
**204**

### 5) Get last price
```http
GET /api/prices/{instrumentId}
```
**200** → `{ "id": "AAPL", "asOf": "2023-01-01T11:00:00Z", "payload": {"p": 155} }`

## Notes
- Reads see only committed data; `complete` swaps snapshots atomically.
- Invalid order returns HTTP 409; invalid payloads return HTTP 400.
- In-memory only (no DB) as per assignment.
```
