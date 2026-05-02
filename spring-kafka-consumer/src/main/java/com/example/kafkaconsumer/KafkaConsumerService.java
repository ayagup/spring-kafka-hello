package com.example.kafkaconsumer;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final BlockingQueue<String> recentMessages = new ArrayBlockingQueue<>(100);

    @KafkaListener(topics = "${app.kafka.topic}")
    public void listen(String message) {
        logger.info("Received message: {}", message);

        // Keep a bounded in-memory queue to support lightweight integration tests.
        if (!recentMessages.offer(message)) {
            recentMessages.poll();
            recentMessages.offer(message);
        }
    }

    public Optional<String> pollMessage(Duration timeout) {
        try {
            return Optional.ofNullable(recentMessages.poll(timeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS));
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}

