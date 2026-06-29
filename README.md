# Storyloom Community Service

A microservice powering **real-time chat rooms** for the [Storyloom](https://github.com/zahiqibrahim/storyloom) platform. Users can create, join, and leave chat rooms, and exchange messages in real time via **WebSocket (STOMP)**, backed by **Apache Kafka** for reliable message persistence and **PostgreSQL** for durable storage.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Infrastructure Dependencies](#infrastructure-dependencies)
- [Configuration](#configuration)
- [Building & Running](#building--running)
- [API Reference](#api-reference)
  - [REST Endpoints](#rest-endpoints)
  - [WebSocket Messaging](#websocket-messaging)
- [Data Model](#data-model)
- [Kafka Message Flow](#kafka-message-flow)
- [WebSocket Authentication](#websocket-authentication)
- [Project Structure](#project-structure)

---

## Architecture Overview

```
┌──────────────┐       ┌──────────────────────────┐       ┌───────────────┐
│              │  HTTP  │                          │       │               │
│   Client /   │──────►│   Storyloom Community    │──────►│   PostgreSQL  │
│   Gateway    │        │   Service  (:8090)       │       │   (-community │
│              │◄──────│                          │◄──────│   -db)        │
│              │  WS    │                          │       │               │
└──────────────┘◄──────►└────────────┬─────────────┘       └───────────────┘
     STOMP                        │  │
                                  ▼  ▼
                          ┌──────────────────┐
                          │  Apache Kafka    │
                          │  (topic:         │
                          │   chat-messages) │
                          └──────────────────┘
                                  │
                   ┌──────────────┘
                   ▼
            Kafka Consumer (same service)
            persists message to DB
```

The service is part of the **Storyloom microservice ecosystem** and registers itself with **Eureka** for service discovery. An API Gateway sits in front, authenticating requests and forwarding them with an `X-Authenticated-User` header.

### Message Flow

1. A connected client sends a message via STOMP to `/app/chat/{roomId}`.
2. The `ChatController` validates the user is a room member, then **publishes a `ChatMessageEvent` to Kafka** and **broadcasts it to the WebSocket topic** `/topic/room/{roomId}`.
3. The `KafkaConsumerService` consumes the event from the `chat-messages` topic and **persists the message to PostgreSQL**.
4. Other clients subscribed to the room's topic receive the message in real time.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Java 21** | Runtime |
| **Spring Boot 4.1.0** | Application framework |
| **Spring Cloud 2025.1.2** | Microservice tooling |
| **Spring Data JPA / Hibernate** | ORM & database access |
| **Spring WebSocket (STOMP)** | Real-time bidirectional messaging |
| **Spring Kafka** | Event-driven message persistence |
| **Netflix Eureka Client** | Service discovery |
| **OpenFeign** | Inter-service HTTP communication |
| **PostgreSQL** | Relational database |
| **Lombok** | Boilerplate reduction |
| **Maven** | Build tool |

---

## Prerequisites

- **Java 21+** (JDK)
- **Maven 3.9+** (or use the included `mvnw` wrapper)
- **PostgreSQL 15+** running on `localhost:5432`
- **Apache Kafka** running on `localhost:9092`
- **Eureka Server** (for service registration — can be disabled if running standalone)

---

## Infrastructure Dependencies

| Service | Default Host | Default Port |
|---|---|---|
| PostgreSQL | `localhost` | `5432` |
| Apache Kafka | `localhost` | `9092` |
| Eureka Server | `localhost` | `8761` |

> **Note:** You can run Kafka and PostgreSQL using Docker Compose. See the [quick-start snippet](#running-with-docker-compose) below.

### Running with Docker Compose

```yaml
version: "3.8"
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: storyloom-community-db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: your_password
    ports:
      - "5432:5432"

  kafka:
    image: confluentinc/cp-kafka:7.6.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"

  zookeeper:
    image: confluentinc/cp-zookeeper:7.6.0
    ports:
      - "2181:2181"
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
```

Save as `docker-compose.yml` and run:

```bash
docker-compose up -d
```

---

## Configuration

All configuration lives in `src/main/resources/application.properties`.

### Key Properties

| Property | Default | Description |
|---|---|---|
| `server.port` | `8090` | HTTP server port |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/storyloom-community-db` | Database connection URL |
| `spring.datasource.username` | `postgres` | Database username |
| `spring.datasource.password` | *(set yours)* | Database password |
| `spring.jpa.hibernate.ddl-auto` | `update` | Auto-create/update tables |
| `eureka.instance.hostname` | `localhost` | Eureka hostname |
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Kafka broker address |
| `spring.kafka.consumer.group-id` | `community-service-group` | Kafka consumer group |
| `spring.kafka.producer.key-serializer` | `StringSerializer` | Kafka key serializer |
| `spring.kafka.producer.value-serializer` | `JsonSerializer` | Kafka value serializer |

### Environment Variables

You can override any property using Spring's standard environment variable binding. For example:

```bash
export SPRING_DATASOURCE_PASSWORD=your_secure_password
export SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
java -jar target/storyloom-community-service-0.0.1-SNAPSHOT.jar
```

---

## Building & Running

### Build

```bash
# Using Maven wrapper (recommended)
./mvnw clean package

# Or with installed Maven
mvn clean package
```

### Run

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or from the built JAR
java -jar target/storyloom-community-service-0.0.1-SNAPSHOT.jar
```

The service starts on **port 8090** and registers with Eureka at `http://localhost:8761/eureka`.

---

## API Reference

All REST endpoints require the `X-Authenticated-User` header (populated by the API Gateway after authentication).

### REST Endpoints

Base path: `/room`

| Method | Endpoint | Description | Auth Header |
|---|---|---|---|
| `POST` | `/room/create` | Create a new chat room | Required |
| `DELETE` | `/room/delete/{roomId}` | Delete a room (owner only) | Required |
| `POST` | `/room/join/{roomId}` | Join a room | Required |
| `POST` | `/room/leave/{roomId}` | Leave a room | Required |
| `GET` | `/room/getMyRooms` | Get all rooms the user has joined | Required |
| `GET` | `/room/getMessages/{roomId}` | Get all messages in a room | Required |
| `GET` | `/room/getRoomDetails/{roomId}` | Get full room details | Required |

#### Create Room

```http
POST /room/create
X-Authenticated-User: johndoe
Content-Type: application/json

{
  "roomId": "fantasy-writers",
  "roomDescription": "A room for fantasy story enthusiasts"
}
```

**Response (200):**

```json
{
  "id": 1,
  "roomId": "fantasy-writers",
  "roomDescription": "A room for fantasy story enthusiasts",
  "owner": "johndoe",
  "members": ["johndoe"],
  "roomCreatedAt": "2026-06-29T10:30:00",
  "messages": []
}
```

#### Join Room

```http
POST /room/join/fantasy-writers
X-Authenticated-User: janedoe
```

#### Leave Room

```http
POST /room/leave/fantasy-writers
X-Authenticated-User: janedoe
```

#### Delete Room

```http
DELETE /room/delete/fantasy-writers
X-Authenticated-User: johndoe
```

> Only the room **owner** can delete a room.

#### Get My Rooms

```http
GET /room/getMyRooms
X-Authenticated-User: johndoe
```

#### Get Messages

```http
GET /room/getMessages/fantasy-writers
X-Authenticated-User: johndoe
```

**Response (200):**

```json
[
  {
    "id": 1,
    "sender": "johndoe",
    "content": "Welcome everyone!",
    "timeStamp": "2026-06-29T10:35:00"
  }
]
```

#### Get Room Details

```http
GET /room/getRoomDetails/fantasy-writers
X-Authenticated-User: johndoe
```

### WebSocket Messaging

The service exposes a **STOMP over WebSocket** endpoint for real-time chat.

#### Connecting

**STOMP endpoint:** `ws://localhost:8090/ws/chat` (with SockJS fallback at the same URL)

Include the `X-Authenticated-User` header in the HTTP handshake request:

```javascript
const socket = new SockJS("http://localhost:8090/ws/chat");
const stompClient = Stomp.over(socket);

stompClient.connect(
  {},
  function (frame) {
    console.log("Connected: " + frame);
  },
  undefined,
  { "X-Authenticated-User": "johndoe" }
);
```

#### Subscribing to a Room

Subscribe to the room's topic to receive real-time messages:

```javascript
stompClient.subscribe("/topic/room/fantasy-writers", function (message) {
  const event = JSON.parse(message.body);
  console.log(event.sender + ": " + event.content);
});
```

#### Sending a Message

Send a message to a specific room:

```javascript
stompClient.send(
  "/app/chat/fantasy-writers",
  {},
  JSON.stringify({ content: "Hello everyone!" })
);
```

#### Broadcast Event Payload

Messages broadcast to subscribers have the following structure:

```json
{
  "roomId": "fantasy-writers",
  "sender": "johndoe",
  "content": "Hello everyone!"
}
```

---

## Data Model

### Room

| Field | Type | Description |
|---|---|---|
| `id` | `Long` (auto-generated) | Primary key |
| `roomId` | `String` (unique) | Custom room identifier |
| `roomDescription` | `String` (TEXT) | Room description |
| `owner` | `String` | Username of the room creator |
| `members` | `List<String>` (element collection) | List of member usernames |
| `roomCreatedAt` | `LocalDateTime` | Timestamp of room creation |
| `messages` | `List<Message>` (one-to-many) | All messages in the room |

### Message

| Field | Type | Description |
|---|---|---|
| `id` | `Long` (auto-generated) | Primary key |
| `sender` | `String` | Username of the message sender |
| `content` | `String` (TEXT) | Message content |
| `timeStamp` | `LocalDateTime` | Timestamp of message creation |
| `room` | `Room` (many-to-one) | Parent room |

### DTOs

| Class | Fields | Purpose |
|---|---|---|
| `ChatMessageEvent` | `roomId`, `sender`, `content` | Kafka event & WebSocket broadcast payload |
| `createRoomReq` | `roomId`, `roomDescription` | Room creation request body |
| `MessageRequest` | `content` | WebSocket message payload from clients |

---

## Kafka Message Flow

```
Client (STOMP)
    │
    ▼
ChatController.handleMessage()
    │
    ├──► KafkaProducerService.send()  ──►  Kafka Topic: "chat-messages"
    │                                              │
    │                                              ▼
    │                                     KafkaConsumerService.consume()
    │                                              │
    │                                              ▼
    │                                     MessageRepo.save()  ──►  PostgreSQL
    │
    └──► SimpMessagingTemplate.convertAndSend()  ──►  /topic/room/{roomId}
                                                        │
                                                        ▼
                                                  All subscribed clients
```

- **Topic:** `chat-messages`
- **Producer serializer:** `StringSerializer` (key) / `JsonSerializer` (value)
- **Consumer group:** `community-service-group`
- **Consumer deserializer:** `ErrorHandlingDeserializer` wrapping `JsonDeserializer`
- **Default type:** `com.example.storyloom_community_service.dto.ChatMessageEvent`

---

## WebSocket Authentication

The service uses a **two-phase authentication** approach for WebSocket connections:

1. **HTTP Handshake Phase** — The `WebSocketConfig` registers a `HandshakeInterceptor` that reads the `X-Authenticated-User` header from the upgrade request and stores the username in the WebSocket session attributes.

2. **STOMP CONNECT Phase** — The `WebSocketAuthConfig` registers a `ChannelInterceptor` on the inbound channel. When a `STOMP CONNECT` command is received, it reads the username from session attributes and sets it as the `Principal` on the STOMP connection. This principal is then available in `@MessageMapping` handlers via the `Principal` parameter.

---

## Project Structure

```
storyloom-community-service/
├── pom.xml                          # Maven project descriptor
├── mvnw / mvnw.cmd                  # Maven wrapper scripts
├── .mvn/                            # Maven wrapper config
├── src/
│   ├── main/
│   │   ├── java/com/example/storyloom_community_service/
│   │   │   ├── StoryloomCommunityServiceApplication.java   # Main entry point
│   │   │   ├── TestController.java                         # Health-check endpoint (/hello)
│   │   │   ├── config/
│   │   │   │   ├── WebSocketConfig.java                    # STOMP endpoint + broker config
│   │   │   │   └── WebSocketAuthConfig.java                # STOMP principal authentication
│   │   │   ├── controller/
│   │   │   │   ├── RoomController.java                     # REST API for room operations
│   │   │   │   └── ChatController.java                     # WebSocket STOMP message handler
│   │   │   ├── dto/
│   │   │   │   ├── ChatMessageEvent.java                   # Kafka event / WS broadcast DTO
│   │   │   │   ├── createRoomReq.java                      # Room creation request DTO
│   │   │   │   └── MessageRequest.java                     # WS incoming message DTO
│   │   │   ├── kafka/
│   │   │   │   ├── KafkaProducerService.java               # Publishes ChatMessageEvents
│   │   │   │   └── KafkaConsumerService.java               # Consumes & persists messages
│   │   │   ├── model/
│   │   │   │   ├── Room.java                               # JPA entity - chat room
│   │   │   │   └── Message.java                            # JPA entity - chat message
│   │   │   ├── repo/
│   │   │   │   ├── RoomRepo.java                           # Room JPA repository
│   │   │   │   └── MessageRepo.java                        # Message JPA repository
│   │   │   └── service/
│   │   │       └── RoomService.java                        # Room business logic
│   │   └── resources/
│   │       └── application.properties                      # App configuration
│   └── test/
│       └── java/.../StoryloomCommunityServiceApplicationTests.java
└── README.md
```

---

## License

This project is part of the Storyloom platform. Contact the maintainer for licensing details.

---

*Maintained by [Zahiq Ibrahim](https://github.com/zahiqibrahim)*
