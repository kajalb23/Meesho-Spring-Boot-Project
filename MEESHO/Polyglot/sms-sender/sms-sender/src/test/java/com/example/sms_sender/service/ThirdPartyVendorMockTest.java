package com.example.sms_sender.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThirdPartyVendorMockTest {

    private final ThirdPartyVendorMock vendorMock = new ThirdPartyVendorMock();

    @Test
    void testSendSms_ReturnsSuccessOrFail() {
        String phoneNumber = "+1234567890";
        String message = "Test message";

        String result = vendorMock.sendSms(phoneNumber, message);

        assertTrue(result.equals("SUCCESS") || result.equals("FAIL"),
            "Result should be SUCCESS or FAIL");
    }

    @Test
    void testSendSms_MultipleCalls() {
        String phoneNumber = "+1234567890";
        String message = "Test message";

        int successCount = 0;
        int totalCalls = 10;

        for (int i = 0; i < totalCalls; i++) {
            String result = vendorMock.sendSms(phoneNumber, message);
            if ("SUCCESS".equals(result)) {
                successCount++;
            }
        }

        assertTrue(successCount > 0, "At least one call should succeed");
        assertTrue(successCount < totalCalls, "Not all calls should succeed (80% success rate)");
    }
}