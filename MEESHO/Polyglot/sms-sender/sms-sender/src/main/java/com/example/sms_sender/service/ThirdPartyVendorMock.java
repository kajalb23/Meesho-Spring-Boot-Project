package com.example.sms_sender.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class ThirdPartyVendorMock {

    private static final Logger logger = LoggerFactory.getLogger(ThirdPartyVendorMock.class);
    private final Random random = new Random();

    public String sendSms(String phoneNumber, String message) {
        try {
            logger.info("Sending SMS to {}: {}", phoneNumber, message);

            Thread.sleep(100);

            boolean success = random.nextInt(100) < 80;
            String status = success ? "SUCCESS" : "FAIL";

            logger.info("Vendor response for {}: {}", phoneNumber, status);
            return status;

        } catch (InterruptedException e) {
            logger.error("Vendor call interrupted for {}: {}", phoneNumber, e.getMessage());
            Thread.currentThread().interrupt();
            return "FAIL";
        } catch (Exception e) {
            logger.error("Error calling vendor for {}: {}", phoneNumber, e.getMessage());
            return "FAIL";
        }
    }
}