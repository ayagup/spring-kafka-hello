package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupMessageRunner implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(StartupMessageRunner.class);

    private final KafkaMessageProducer producer;
    private final boolean sendOnStartup;
    private final int maxAttempts;
    private final long retryDelayMs;

    public StartupMessageRunner(
            KafkaMessageProducer producer,
            @Value("${app.kafka.send-on-startup:false}") boolean sendOnStartup,
            @Value("${app.kafka.startup.max-attempts:15}") int maxAttempts,
            @Value("${app.kafka.startup.retry-delay-ms:2000}") long retryDelayMs) {
        this.producer = producer;
        this.sendOnStartup = sendOnStartup;
        this.maxAttempts = maxAttempts;
        this.retryDelayMs = retryDelayMs;
    }

    @Override
    public void run(String... args) throws Exception {
        int maxNumMessages = 5000;
        if (sendOnStartup) {
            for (int i=0; i< maxNumMessages; i++) {
                sendWithRetry("Hello from Spring Kafka producer " + (i+1));
            }
        }
    }

    private void sendWithRetry(String message) throws Exception {
        Exception lastError = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                producer.sendAndWait(message);
                return;
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw ie;
            } catch (Exception ex) {
                lastError = ex;
                LOGGER.warn("Startup send attempt {}/{} failed: {}", attempt, maxAttempts, ex.getMessage());
                if (attempt < maxAttempts) {
                    Thread.sleep(retryDelayMs);
                }
            }
        }

        throw new IllegalStateException(
                "Failed to send startup Kafka message after " + maxAttempts + " attempts",
                lastError);
    }
}

