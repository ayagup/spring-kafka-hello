package org.example;

import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
public class KafkaMessageProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaMessageProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topicName;

    public KafkaMessageProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topic:sample-topic}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void send(String message) {
        kafkaTemplate.send(topicName, message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        LOGGER.error("Failed to send message to topic {}: {}", topicName, ex.getMessage(), ex);
                    } else if (result != null) {
                        logSuccess(result);
                    }
                });
    }

    public SendResult<String, String> sendAndWait(String message) throws ExecutionException, InterruptedException {
        SendResult<String, String> result = kafkaTemplate.send(topicName, message).get();
        if (result != null) {
            logSuccess(result);
        }
        return result;
    }

    private void logSuccess(SendResult<String, String> result) {
        LOGGER.info(
                "Message sent to topic {} partition {} offset {}",
                topicName,
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
    }
}

