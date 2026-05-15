package com.example.sms_sender.service;

import com.example.sms_sender.model.SmsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "sms-events";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendSmsEvent(SmsEvent event) {
        try {
            CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(TOPIC, event);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    logger.error("Failed to send message to Kafka for user {}: {}",
                        event.getUserId(), ex.getMessage(), ex);
                } else {
                    logger.info("Message sent successfully to partition {} offset {}",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                }
            });

            logger.info("Published to Kafka: {}", event);

        } catch (Exception e) {
            logger.error("Error publishing to Kafka for user {}: {}",
                event.getUserId(), e.getMessage(), e);
            throw e;
        }
    }
}