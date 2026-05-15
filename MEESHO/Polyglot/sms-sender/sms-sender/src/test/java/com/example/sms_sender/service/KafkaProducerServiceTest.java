package com.example.sms_sender.service;

import com.example.sms_sender.model.SmsEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    private KafkaProducerService kafkaProducerService;

    @BeforeEach
    void setUp() {
        kafkaProducerService = new KafkaProducerService(kafkaTemplate);
    }

    @Test
    void testSendSmsEvent_CallsKafkaTemplate() {
        SmsEvent event = SmsEvent.builder()
                .userId("user123")
                .phoneNumber("+1234567890")
                .message("Test message")
                .status("SUCCESS")
                .timestamp(Instant.now())
                .build();

        kafkaProducerService.sendSmsEvent(event);

        verify(kafkaTemplate).send(eq("sms-events"), any(SmsEvent.class));
    }

    @Test
    void testSendSmsEvent_MultipleEvents() {
        SmsEvent event1 = SmsEvent.builder()
                .userId("user1")
                .phoneNumber("+1111111111")
                .message("Message 1")
                .status("SUCCESS")
                .timestamp(Instant.now())
                .build();

        SmsEvent event2 = SmsEvent.builder()
                .userId("user2")
                .phoneNumber("+2222222222")
                .message("Message 2")
                .status("FAIL")
                .timestamp(Instant.now())
                .build();

        kafkaProducerService.sendSmsEvent(event1);
        kafkaProducerService.sendSmsEvent(event2);

        verify(kafkaTemplate, times(2)).send(eq("sms-events"), any(SmsEvent.class));
    }

    @Test
    void testSendSmsEvent_WithNullStatus() {
        SmsEvent event = SmsEvent.builder()
                .userId("user123")
                .phoneNumber("+1234567890")
                .message("Test")
                .status(null)
                .timestamp(Instant.now())
                .build();

        kafkaProducerService.sendSmsEvent(event);

        verify(kafkaTemplate).send(eq("sms-events"), any(SmsEvent.class));
    }
}