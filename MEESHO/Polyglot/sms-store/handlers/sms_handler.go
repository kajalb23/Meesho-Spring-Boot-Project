package handlers

import (
	"encoding/json"
	"net/http"
	"sms-store/database"
)

func GetUserMessages(w http.ResponseWriter, r *http.Request) {
	userId := r.PathValue("user_id")
	if userId == "" {
		http.Error(w, "user_id required", http.StatusBadRequest)
		return
	}
	events, err := database.GetUserMessages(userId)
	if err != nil {
		http.Error(w, "Database error: "+err.Error(), http.StatusInternalServerError)
		return
	}
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(events)
}
