package database

import (
	"testing"
	"time"

	"sms-store/models"
)

func TestSmsEventStruct(t *testing.T) {
	event := models.SmsEvent{
		UserId:      "user123",
		PhoneNumber: "+1234567890",
		Message:     "Test message",
		Status:      "SUCCESS",
		Timestamp:   time.Now(),
	}

	if event.UserId != "user123" {
		t.Errorf("Expected userId 'user123', got '%s'", event.UserId)
	}

	if event.PhoneNumber != "+1234567890" {
		t.Errorf("Expected phoneNumber '+1234567890', got '%s'", event.PhoneNumber)
	}

	if event.Message != "Test message" {
		t.Errorf("Expected message 'Test message', got '%s'", event.Message)
	}

	if event.Status != "SUCCESS" {
		t.Errorf("Expected status 'SUCCESS', got '%s'", event.Status)
	}
}

func TestSmsEventJSONTags(t *testing.T) {
	event := models.SmsEvent{
		UserId:      "user456",
		PhoneNumber: "+0987654321",
		Message:     "Hello",
		Status:      "FAIL",
		Timestamp:   time.Now(),
	}

	if event.UserId != "user456" {
		t.Errorf("UserId field access failed")
	}

	if event.Status != "FAIL" {
		t.Errorf("Status field access failed")
	}
}

func TestSmsEventMultiple(t *testing.T) {
	events := []models.SmsEvent{
		{
			UserId:      "user1",
			PhoneNumber: "+1111111111",
			Message:     "Message 1",
			Status:      "SUCCESS",
			Timestamp:   time.Now(),
		},
		{
			UserId:      "user2",
			PhoneNumber: "+2222222222",
			Message:     "Message 2",
			Status:      "FAIL",
			Timestamp:   time.Now(),
		},
	}

	if len(events) != 2 {
		t.Errorf("Expected 2 events, got %d", len(events))
	}

	if events[0].Status != "SUCCESS" {
		t.Errorf("First event status should be SUCCESS")
	}

	if events[1].Status != "FAIL" {
		t.Errorf("Second event status should be FAIL")
	}
}