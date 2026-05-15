# =====================================================
# Polyglot Distributed SMS Service - Demonstration Script
# =====================================================
# This script demonstrates the complete end-to-end flow:
# 1. Send SMS via Java service
# 2. Check Go service logs for Kafka consumption
# 3. Retrieve stored record via Go history API
# =====================================================

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "Polyglot SMS Service - Demonstration Script" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$JavaUrl = "http://localhost:8081"
$GoUrl = "http://localhost:8082"
$TestUser = "user_demo_001"

Write-Host "[Step 0] Prerequisites Check" -ForegroundColor Yellow
Write-Host "---------------------------------------------"

# Check if services are running
try {
    $javaStatus = (Invoke-WebRequest -Uri "$JavaUrl/v1/$TestUser" -Method GET -TimeoutSec 2 -ErrorAction SilentlyContinue).StatusCode
    Write-Host "[OK] Java SMS Sender is running on port 8081" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Java SMS Sender is NOT running on port 8081" -ForegroundColor Red
    Write-Host "        Please start the Java service first" -ForegroundColor Red
    exit 1
}

try {
    $goStatus = (Invoke-WebRequest -Uri "$GoUrl/v1/user/test/messages" -Method GET -TimeoutSec 2 -ErrorAction SilentlyContinue).StatusCode
    Write-Host "[OK] Go SMS Store is running on port 8082" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Go SMS Store is NOT running on port 8082" -ForegroundColor Red
    Write-Host "        Please start the Go service first" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "[Step 1] Send SMS via Java Service" -ForegroundColor Yellow
Write-Host "---------------------------------------------"

$payload = @{
    userId = $TestUser
    phoneNumber = "+1234567890"
    message = "Hello from demonstration script!"
} | ConvertTo-Json

Write-Host "Request: POST $JavaUrl/v1/sms/send" -ForegroundColor Gray
Write-Host "Payload: $payload" -ForegroundColor Gray
Write-Host ""

try {
    $response = Invoke-RestMethod -Uri "$JavaUrl/v1/sms/send" `
                                   -Method POST `
                                   -ContentType "application/json" `
                                   -Body $payload `
                                   -TimeoutSec 10

    Write-Host "Response: $response" -ForegroundColor Green
    Write-Host ""
    Write-Host "[SUCCESS] SMS sent successfully via Java service" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Failed to send SMS: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "[Step 2] Check Go Service Logs" -ForegroundColor Yellow
Write-Host "---------------------------------------------"
Write-Host ""
Write-Host "Check the Go terminal window for log output like:" -ForegroundColor Gray
Write-Host "  - 'Published to Kafka: SmsEvent{...}'" -ForegroundColor Gray
Write-Host "  - 'Stored SMS for user $TestUser'" -ForegroundColor Gray
Write-Host ""
Write-Host "Press any key to continue to retrieve the record..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

Write-Host ""
Write-Host "[Step 3] Retrieve SMS History via Go Service" -ForegroundColor Yellow
Write-Host "---------------------------------------------"

Write-Host "Request: GET $GoUrl/v1/user/$TestUser/messages" -ForegroundColor Gray
Write-Host ""

try {
    $history = Invoke-RestMethod -Uri "$GoUrl/v1/user/$TestUser/messages" `
                                  -Method GET `
                                  -TimeoutSec 10

    if ($history.Count -gt 0) {
        Write-Host "Retrieved $($history.Count) message(s):" -ForegroundColor Green
        Write-Host ""
        $history | ForEach-Object {
            Write-Host "  User ID:       $($_.user_id)" -ForegroundColor Cyan
            Write-Host "  Phone:         $($_.phone_number)" -ForegroundColor Cyan
            Write-Host "  Message:       $($_.message)" -ForegroundColor Cyan
            Write-Host "  Status:        $($_.status)" -ForegroundColor Cyan
            Write-Host "  Timestamp:     $($_.timestamp)" -ForegroundColor Cyan
            Write-Host "  --------------------------------" -ForegroundColor Gray
        }
        Write-Host ""
        Write-Host "[SUCCESS] Record retrieved from MongoDB via Go service" -ForegroundColor Green
    } else {
        Write-Host "[WARNING] No messages found for user $TestUser" -ForegroundColor Yellow
    }
} catch {
    Write-Host "[ERROR] Failed to retrieve history: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "Demonstration Complete!" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "  1. Java service received and processed the SMS" -ForegroundColor Gray
Write-Host "  2. Mock 3rd party vendor returned SUCCESS/FAIL" -ForegroundColor Gray
Write-Host "  3. Java service produced event to Kafka" -ForegroundColor Gray
Write-Host "  4. Go service consumed event from Kafka" -ForegroundColor Gray
Write-Host "  5. Go service stored record in MongoDB" -ForegroundColor Gray
Write-Host "  6. History API returned stored records" -ForegroundColor Gray
Write-Host ""