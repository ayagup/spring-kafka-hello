# spring-kafka-consumer

A minimal Spring Boot Kafka consumer project.

## What this includes

- Spring Boot app with `@KafkaListener` consumer
- Configurable Kafka broker/topic/group via environment variables
- Docker Compose setup for local Kafka
- Integration test using embedded Kafka

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker Desktop (for local Kafka)

## Run Kafka locally

```yaml
# from project root
```

```powershell
docker compose up -d
```

## Run the consumer

```powershell
mvn spring-boot:run
```

The app listens on topic `demo-topic` by default.

## Publish a test message

```powershell
docker exec kafka kafka-console-producer.sh --bootstrap-server localhost:9092 --topic demo-topic
```

Type a message and press Enter. You should see `Received message: ...` in the app logs.

## Run tests

```powershell
mvn test
```

## Optional environment overrides

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
$env:KAFKA_TOPIC="demo-topic"
$env:KAFKA_CONSUMER_GROUP="my-group"
mvn spring-boot:run
```

