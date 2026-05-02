# Spring Kafka Producer

Minimal Spring Boot + Spring Kafka producer example.

## What is included

- `org.example.Main` Spring Boot entrypoint
- `org.example.KafkaProducerConfig` Kafka producer and `KafkaTemplate` beans
- `org.example.KafkaMessageProducer` reusable producer service
- `org.example.StartupMessageRunner` optional startup trigger
- Unit test for producer service without requiring a running Kafka broker

## Configuration

`src/main/resources/application.yml`:

- `spring.kafka.bootstrap-servers`: Kafka broker(s), default `localhost:9092`
- `app.kafka.topic`: target topic, default `sample-topic`
- `app.kafka.send-on-startup`: if `true`, send one message at app startup

## Quick start

1. Start Kafka locally (or point to your cluster).
2. Run tests:

```bash
mvn clean test
```

3. Run application:

```bash
mvn spring-boot:run
```

4. Optionally send on startup:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.kafka.send-on-startup=true"
```

