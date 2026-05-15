package models

import "time"

type SmsEvent struct {
	UserId      string    `bson:"user_id" json:"user_id"`
	PhoneNumber string    `bson:"phone_number" json:"phone_number"`
	Message     string    `bson:"message" json:"message"`
	Status      string    `bson:"status" json:"status"`
	Timestamp   time.Time `bson:"timestamp" json:"timestamp"`
}
