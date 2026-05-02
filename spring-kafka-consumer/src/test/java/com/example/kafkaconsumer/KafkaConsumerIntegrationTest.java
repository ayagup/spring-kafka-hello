package com.example.kafkaconsumer;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = "test-topic")
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.kafka.topic=test-topic"
})
class KafkaConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private KafkaConsumerService kafkaConsumerService;

    @Value("${app.kafka.topic}")
    private String topic;

    @Test
    void consumesMessageFromTopic() throws Exception {
        String payload = "hello-" + UUID.randomUUID();

        kafkaTemplate.send(topic, payload).get(10, TimeUnit.SECONDS);

        Optional<String> message = kafkaConsumerService.pollMessage(Duration.ofSeconds(10));
        assertThat(message).contains(payload);
    }
}

