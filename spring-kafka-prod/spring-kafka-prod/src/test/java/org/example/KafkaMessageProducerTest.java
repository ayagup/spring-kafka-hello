package org.example;

import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class KafkaMessageProducerTest {

    private KafkaTemplate<String, String> kafkaTemplate;
    private KafkaMessageProducer producer;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        kafkaTemplate = (KafkaTemplate<String, String>) org.mockito.Mockito.mock(KafkaTemplate.class);
        producer = new KafkaMessageProducer(kafkaTemplate, "test-topic");
    }

    @Test
    void shouldSendMessageToConfiguredTopic() {
        when(kafkaTemplate.send(eq("test-topic"), eq("test-message")))
                .thenReturn(CompletableFuture.completedFuture((SendResult<String, String>) null));

        producer.send("test-message");

        verify(kafkaTemplate).send("test-topic", "test-message");
    }

    @Test
    void shouldWaitForMessageDelivery() throws Exception {
        when(kafkaTemplate.send(eq("test-topic"), eq("test-message")))
                .thenReturn(CompletableFuture.completedFuture((SendResult<String, String>) null));

        producer.sendAndWait("test-message");

        verify(kafkaTemplate).send("test-topic", "test-message");
    }

    @Test
    void shouldPropagateSendFailuresWhenWaiting() {
        CompletableFuture<SendResult<String, String>> failedFuture = new CompletableFuture<>();
        failedFuture.completeExceptionally(new IllegalStateException("broker unavailable"));
        when(kafkaTemplate.send(eq("test-topic"), eq("test-message"))).thenReturn(failedFuture);

        assertThrows(ExecutionException.class, () -> producer.sendAndWait("test-message"));
    }
}

