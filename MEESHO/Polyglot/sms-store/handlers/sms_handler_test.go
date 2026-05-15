package handlers

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"testing"

	"sms-store/models"
)

func TestGetUserMessages_MissingUserId(t *testing.T) {
	req := httptest.NewRequest("GET", "/v1/user//messages", nil)
	rec := httptest.NewRecorder()

	handler := http.HandlerFunc(GetUserMessages)
	handler.ServeHTTP(rec, req)

	if rec.Code != http.StatusBadRequest {
		t.Errorf("Expected status 400, got %d", rec.Code)
	}
}

func TestSmsEventJSONSerialization(t *testing.T) {
	event := models.SmsEvent{
		UserId:      "user123",
		PhoneNumber: "+1234567890",
		Message:     "Test message",
		Status:      "SUCCESS",
	}

	data, err := json.Marshal(event)
	if err != nil {
		t.Fatalf("Failed to marshal event: %v", err)
	}

	var decoded models.SmsEvent
	err = json.Unmarshal(data, &decoded)
	if err != nil {
		t.Fatalf("Failed to unmarshal event: %v", err)
	}

	if decoded.UserId != event.UserId {
		t.Errorf("Expected userId '%s', got '%s'", event.UserId, decoded.UserId)
	}

	if decoded.PhoneNumber != event.PhoneNumber {
		t.Errorf("Expected phoneNumber '%s', got '%s'", event.PhoneNumber, decoded.PhoneNumber)
	}

	if decoded.Message != event.Message {
		t.Errorf("Expected message '%s', got '%s'", event.Message, decoded.Message)
	}

	if decoded.Status != event.Status {
		t.Errorf("Expected status '%s', got '%s'", event.Status, decoded.Status)
	}
}

func TestSmsEventJSONSerializationMultiple(t *testing.T) {
	events := []models.SmsEvent{
		{UserId: "user1", PhoneNumber: "+1111111111", Message: "Msg1", Status: "SUCCESS"},
		{UserId: "user2", PhoneNumber: "+2222222222", Message: "Msg2", Status: "FAIL"},
	}

	data, err := json.Marshal(events)
	if err != nil {
		t.Fatalf("Failed to marshal events: %v", err)
	}

	var decoded []models.SmsEvent
	err = json.Unmarshal(data, &decoded)
	if err != nil {
		t.Fatalf("Failed to unmarshal events: %v", err)
	}

	if len(decoded) != 2 {
		t.Errorf("Expected 2 events, got %d", len(decoded))
	}

	if decoded[0].UserId != "user1" || decoded[1].UserId != "user2" {
		t.Error("User IDs don't match")
	}
}