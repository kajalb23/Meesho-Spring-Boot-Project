package main

import (
	"context"
	"log"
	"net/http"
	"os"
	"os/signal"
	"sms-store/consumers"
	"sms-store/database"
	"sms-store/handlers"
	"time"
)

func main() {
	if err := database.InitMongoDB("mongodb://localhost:27017", "smsdb", "messages"); err != nil {
		log.Fatalf("MongoDB connection failed: %v", err)
	}
	log.Println("Connected to MongoDB")

	go consumers.StartKafkaConsumer([]string{"localhost:9092"}, "sms-events")

	mux := http.NewServeMux()
	mux.HandleFunc("GET /v1/user/{user_id}/messages", handlers.GetUserMessages)

	server := &http.Server{Addr: ":8082", Handler: mux}

	log.Println("Go SMS Store listening on :8082")

	go func() {
		if err := server.ListenAndServe(); err != nil && err != http.ErrServerClosed {
			log.Fatalf("HTTP server error: %v", err)
		}
	}()

	quit := make(chan os.Signal, 1)
	signal.Notify(quit, os.Interrupt)
	<-quit
	log.Println("Shutting down...")

	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()
	if err := server.Shutdown(ctx); err != nil {
		log.Fatalf("Server forced shutdown: %v", err)
	}
	log.Println("Server exited")
}
