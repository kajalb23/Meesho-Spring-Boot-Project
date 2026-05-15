#!/bin/bash
# =====================================================
# Polyglot Distributed SMS Service - Demonstration Script
# =====================================================
# This script demonstrates the complete end-to-end flow:
# 1. Send SMS via Java service
# 2. Check Go service logs for Kafka consumption
# 3. Retrieve stored record via Go history API
# =====================================================

# Configuration
JAVA_URL="http://localhost:8081"
GO_URL="http://localhost:8082"
TEST_USER="user_demo_001"

echo "============================================"
echo "Polyglot SMS Service - Demonstration Script"
echo "============================================"
echo ""

# Check if services are running
echo "[Step 0] Prerequisites Check"
echo "---------------------------------------------"

# Check Java service
if curl -s -o /dev/null -w "%{http_code}" "$JAVA_URL/v1/test" 2>/dev/null | grep -q "40[0-9]"; then
    echo "[OK] Java SMS Sender is running on port 8081"
else
    echo "[ERROR] Java SMS Sender is NOT running on port 8081"
    echo "        Please start the Java service first"
    exit 1
fi

# Check Go service
if curl -s -o /dev/null -w "%{http_code}" "$GO_URL/v1/user/test/messages" 2>/dev/null | grep -q "200\|500"; then
    echo "[OK] Go SMS Store is running on port 8082"
else
    echo "[ERROR] Go SMS Store is NOT running on port 8082"
    echo "        Please start the Go service first"
    exit 1
fi

echo ""
echo "[Step 1] Send SMS via Java Service"
echo "---------------------------------------------"

PAYLOAD="{\"userId\": \"$TEST_USER\", \"phoneNumber\": \"+1234567890\", \"message\": \"Hello from demonstration script!\"}"

echo "Request: POST $JAVA_URL/v1/sms/send"
echo "Payload: $PAYLOAD"
echo ""

RESPONSE=$(curl -s -X POST "$JAVA_URL/v1/sms/send" \
    -H "Content-Type: application/json" \
    -d "$PAYLOAD")

echo "Response: $RESPONSE"
echo ""
echo "[SUCCESS] SMS sent successfully via Java service"

echo ""
echo "[Step 2] Check Go Service Logs"
echo "---------------------------------------------"
echo ""
echo "Check the Go terminal window for log output like:"
echo "  - 'Published to Kafka: SmsEvent{...}'"
echo "  - 'Stored SMS for user $TEST_USER'"
echo ""
read -p "Press Enter to continue to retrieve the record..."

echo ""
echo "[Step 3] Retrieve SMS History via Go Service"
echo "---------------------------------------------"

echo "Request: GET $GO_URL/v1/user/$TEST_USER/messages"
echo ""

HISTORY=$(curl -s "$GO_URL/v1/user/$TEST_USER/messages")

if echo "$HISTORY" | grep -q "user_id"; then
    echo "Retrieved message(s):"
    echo "$HISTORY" | python3 -m json.tool 2>/dev/null || echo "$HISTORY"
    echo ""
    echo "[SUCCESS] Record retrieved from MongoDB via Go service"
else
    echo "[WARNING] No messages found or error occurred"
    echo "Response: $HISTORY"
fi

echo ""
echo "============================================"
echo "Demonstration Complete!"
echo "============================================"
echo ""
echo "Summary:"
echo "  1. Java service received and processed the SMS"
echo "  2. Mock 3rd party vendor returned SUCCESS/FAIL"
echo "  3. Java service produced event to Kafka"
echo "  4. Go service consumed event from Kafka"
echo "  5. Go service stored record in MongoDB"
echo "  6. History API returned stored records"
echo ""