package com.example.sms_sender.controller;

import com.example.sms_sender.model.SmsEvent;
import com.example.sms_sender.model.SmsRequest;
import com.example.sms_sender.service.BlocklistService;
import com.example.sms_sender.service.KafkaProducerService;
import com.example.sms_sender.service.ThirdPartyVendorMock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/v1")
public class SmsController {

    private static final Logger logger = LoggerFactory.getLogger(SmsController.class);

    private final BlocklistService blocklistService;
    private final ThirdPartyVendorMock vendorMock;
    private final KafkaProducerService kafkaProducer;

    public SmsController(BlocklistService blocklistService,
                         ThirdPartyVendorMock vendorMock,
                         KafkaProducerService kafkaProducer) {
        this.blocklistService = blocklistService;
        this.vendorMock = vendorMock;
        this.kafkaProducer = kafkaProducer;
    }

    @PostMapping("/sms/send")
    public ResponseEntity<String> sendSms(@RequestBody SmsRequest request) {
        logger.info("Received SMS request for user: {}", request.getUserId());

        try {
            if (request.getUserId() == null || request.getPhoneNumber() == null || request.getMessage() == null) {
                logger.warn("Invalid request: missing required fields");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Missing required fields: userId, phoneNumber, message");
            }

            if (blocklistService.isUserBlocked(request.getUserId())) {
                logger.info("User {} is blocked, rejecting SMS", request.getUserId());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("User " + request.getUserId() + " is blocked");
            }

            String status = vendorMock.sendSms(request.getPhoneNumber(), request.getMessage());
            logger.info("Vendor returned status: {} for user {}", status, request.getUserId());

            SmsEvent event = SmsEvent.builder()
                    .userId(request.getUserId())
                    .phoneNumber(request.getPhoneNumber())
                    .message(request.getMessage())
                    .status(status)
                    .timestamp(Instant.now())
                    .build();

            kafkaProducer.sendSmsEvent(event);
            logger.info("SMS event sent to Kafka for user: {}", request.getUserId());

            return ResponseEntity.ok("SMS processed. Vendor status: " + status);

        } catch (Exception e) {
            logger.error("Error processing SMS for user {}: {}", request.getUserId(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing SMS: " + e.getMessage());
        }
    }

    @PostMapping("/block/{userId}")
    public ResponseEntity<String> blockUser(@PathVariable String userId) {
        try {
            blocklistService.blockUser(userId);
            logger.info("User {} blocked successfully", userId);
            return ResponseEntity.ok("User " + userId + " is now blocked");
        } catch (Exception e) {
            logger.error("Error blocking user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error blocking user: " + e.getMessage());
        }
    }

    @DeleteMapping("/block/{userId}")
    public ResponseEntity<String> unblockUser(@PathVariable String userId) {
        try {
            blocklistService.unblockUser(userId);
            logger.info("User {} unblocked successfully", userId);
            return ResponseEntity.ok("User " + userId + " is now unblocked");
        } catch (Exception e) {
            logger.error("Error unblocking user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error unblocking user: " + e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> isUserBlocked(@PathVariable String userId) {
        try {
            boolean blocked = blocklistService.isUserBlocked(userId);
            return ResponseEntity.ok(blocked);
        } catch (Exception e) {
            logger.error("Error checking block status for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error checking block status: " + e.getMessage());
        }
    }
}