# Polyglot Distributed SMS Service -- By Meesho

## Architecture

- **SMS Sender (Java/Spring Boot)**: Gateway service that receives SMS requests, calls 3rd party vendor, and produces Kafka events.
- **SMS Store (Go)**: Consumer service that reads from Kafka and stores in MongoDB, provides history API.

## API Endpoints

### SMS Sender (Java) - Port 8081

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/v1/sms/send` | Send SMS (checks blocklist, calls vendor, produces to Kafka) |
| POST | `/v1/block/{userId}` | Block a user |
| DELETE | `/v1/block/{userId}` | Unblock a user |
| GET | `/{userId}` | Check if user is blocked |

**Request Body (POST /v1/sms/send):**
```json
{
  "userId": "user123",
  "phoneNumber": "+1234567890",
  "message": "Hello World"
}
```

**Success Response:**
```
SMS processed. Vendor status: SUCCESS
```

**Blocked User Response:**
```
User user123 is blocked
```

### SMS Store (Go) - Port 8082

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/v1/user/{user_id}/messages` | Get SMS history for a user |

**Response:**
```json
[
  {
    "user_id": "user123",
    "phone_number": "+1234567890",
    "message": "Hello World",
    "status": "SUCCESS",
    "timestamp": "2026-05-15T10:30:00Z"
  }
]
```

---

## How to Run

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Go 1.22+
- Maven

### Step 1: Start Infrastructure Services

```bash
cd C:\Users\Hello\OneDrive\Desktop\MEESHO\Polyglot
docker-compose up -d
```

This starts:
- Zookeeper (port 2181)
- Kafka (port 9092)
- Redis (port 6379)
- MongoDB (port 27017)

Wait 10-20 seconds for all services to start.

### Step 2: Build & Run SMS Store (Go)

Open a **new terminal**:

```bash
cd C:\Users\Hello\OneDrive\Desktop\MEESHO\Polyglot\sms-store
go run main.go
```

Expected output:
```
2026/05/15 10:00:00 Connected to MongoDB
2026/05/15 10:00:00 Go SMS Store listening on :8082
2026/05/15 10:00:00 Kafka consumer started for topic: sms-events
```

### Step 3: Build & Run SMS Sender (Java)

Open **another new terminal**:

```bash
cd C:\Users\Hello\OneDrive\Desktop\MEESHO\Polyglot\sms-sender\sms-sender
./mvnw spring-boot:run
```

Expected output:
```
Started SmsSenderApplication in X.XXX seconds
```

---

## Demonstration: End-to-End Flow

This section demonstrates the complete flow from sending an SMS to retrieving the stored record.

### Prerequisites
- All services are running (Docker, Go, Java)
- Kafka topic `sms-events` is created

### Step-by-Step Demonstration

#### Step 1: Send an SMS via Java Service

```bash
curl -X POST http://localhost:8081/v1/sms/send ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": \"user123\", \"phoneNumber\": \"+1234567890\", \"message\": \"Hello World\"}"
```

**Expected Response:**
```
SMS processed. Vendor status: SUCCESS
```

Or (if vendor fails randomly):
```
SMS processed. Vendor status: FAIL
```

#### Step 2: Check Go Service Logs for Internal Call

Look at the **Go terminal** where `sms-store` is running. You should see:

```
2026/05/15 10:30:15 Published to Kafka: SmsEvent{userId:user123, phoneNumber:+1234567890, message:Hello World, status:SUCCESS}
2026/05/15 10:30:16 Stored SMS for user user123
```

This confirms:
- Java service produced the event to Kafka
- Go service consumed the event from Kafka
- Go service stored the message in MongoDB

#### Step 3: Retrieve the Record using Go History API

```bash
curl http://localhost:8082/v1/user/user123/messages
```

**Expected Response:**
```json
[
  {
    "user_id": "user123",
    "phone_number": "+1234567890",
    "message": "Hello World",
    "status": "SUCCESS",
    "timestamp": "2026-05-15T10:30:15.123Z"
  }
]
```

---

### Additional Test Cases

#### Test: Blocked User Flow

**1. Block a user:**
```bash
curl -X POST http://localhost:8081/v1/block/user123
```

**2. Try sending SMS to blocked user:**
```bash
curl -X POST http://localhost:8081/v1/sms/send ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": \"user123\", \"phoneNumber\": \"+1234567890\", \"message\": \"Test\"}"
```

**Expected Response:**
```
User user123 is blocked
```

**3. Unblock the user:**
```bash
curl -X DELETE http://localhost:8081/v1/block/user123
```

#### Test: Multiple Messages

Send multiple SMS messages:
```bash
curl -X POST http://localhost:8081/v1/sms/send -H "Content-Type: application/json" -d "{\"userId\": \"user456\", \"phoneNumber\": \"+9876543210\", \"message\": \"First message\"}"
curl -X POST http://localhost:8081/v1/sms/send -H "Content-Type: application/json" -d "{\"userId\": \"user456\", \"phoneNumber\": \"+9876543210\", \"message\": \"Second message\"}"
curl -X POST http://localhost:8081/v1/sms/send -H "Content-Type: application/json" -d "{\"userId\": \"user456\", \"phoneNumber\": \"+9876543210\", \"message\": \"Third message\"}"
```

Retrieve all messages for user456:
```bash
curl http://localhost:8082/v1/user/user456/messages
```

---

## Flow Diagram

```
┌──────────┐     ┌──────────────────┐     ┌─────────────────┐
│  Client  │────▶│  SMS Sender      │────▶│ 3rd Party Vendor│
│          │     │  (Java :8081)    │     │     (Mock)      │
└──────────┘     └────────┬─────────┘     └─────────────────┘
                          │
                          │ Kafka
                          ▼
                 ┌──────────────────┐
                 │  SMS Store        │
                 │  (Go :8082)       │
                 │  + MongoDB        │
                 └──────────────────┘
```

---

## Project Structure

```
Polyglot/
├── docker-compose.yml          # Docker services (Kafka, Redis, MongoDB)
├── README.md                   # Detailed API Documentation 
│
├── sms-sender/                # Java Spring Boot Service
│   └── sms-sender/
│       ├── pom.xml
│       └── src/main/
│           ├── java/com/example/sms_sender/
│           │   ├── SmsSenderApplication.java
│           │   ├── controller/SmsController.java
│           │   ├── model/SmsRequest.java, SmsEvent.java
│           │   ├── service/
│           │   │   ├── BlocklistService.java
│           │   │   ├── KafkaProducerService.java
│           │   │   └── ThirdPartyVendorMock.java
│           │   └── config/RedisConfig.java
│           └── resources/application.yaml
│
└── sms-store/                 # Go Service
    ├── go.mod, go.sum
    ├── main.go
    ├── handlers/sms_handler.go
    ├── models/sms_event.go
    ├── database/mongodb.go
    └── consumers/kafka_consumer.go
```

---

## Troubleshooting

### Kafka not starting
- Check Docker is running
- Wait 20-30 seconds after `docker-compose up`

### MongoDB connection error
- Ensure MongoDB is running: `docker ps`
- Check port 27017 is not in use

### Redis connection error
- Ensure Redis is running: `docker ps`
- Check port 6379 is available

### Java service port conflict
- If port 8081 is in use, modify `application.yaml` to use a different port

---

## Recommended Practices

This project follows industry best practices for both Java (Spring Boot) and Go development.

### 1. Code Structure

**Java (Spring Boot):**
- `controller/` - REST API handlers
- `model/` - Data models (SmsRequest, SmsEvent)
- `service/` - Business logic (BlocklistService, KafkaProducerService, ThirdPartyVendorMock)
- `config/` - Configuration (RedisConfig)

**Go:**
- `handlers/` - HTTP handlers (GetUserMessages)
- `models/` - Data structs (SmsEvent)
- `database/` - MongoDB operations
- `consumers/` - Kafka consumer

### 2. Error Handling & Logging

**Java (SLF4J):**
- All services use SLF4J Logger with proper log levels
- Try-catch blocks for exception handling
- Meaningful error messages for debugging

**Go:**
- Standard `log` package with `log.Printf` and `log.Fatalf`
- Proper error propagation in function returns

### 3. Testing

**Java Unit Tests:** 
***Use Java 17***
| Test File | Coverage |
|-----------|----------|
| `BlocklistServiceTest.java` | blockUser, isUserBlocked, unblockUser |
| `ThirdPartyVendorMockTest.java` | sendSms returns SUCCESS/FAIL |
| `KafkaProducerServiceTest.java` | sendSmsEvent calls Kafka |

**Go Unit Tests:**
| Test File | Coverage |
|-----------|----------|
| `mongodb_test.go` | SmsEvent struct, JSON serialization |
| `sms_handler_test.go` | Missing userId handling, JSON serialization |

### Running Tests

**Java:**
```bash
cd sms-sender/sms-sender
./mvnw test
```

**Go:**
```bash
cd sms-store
go test -v ./...
```

### 4. Best Practices Applied

- **Java**: Dependency injection via constructor, Builder pattern for SmsEvent, Spring Boot conventions
- **Go**: Idiomatic error handling, proper package structure, context for timeouts
- **Both**: Proper separation of concerns, stateless services, RESTful API design
