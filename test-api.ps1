# Test script for XML Parser API

Write-Host "========================================"
Write-Host "XML Parser API Test Script"
Write-Host "========================================"
Write-Host ""

Write-Host "Waiting for application to start..."
Start-Sleep -Seconds 2

# Test 1: Health check
Write-Host "Test 1: Health Check"
Write-Host "----------------------------------------"
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/xml/health" -Method Get
    Write-Host "Response:" ($response | ConvertTo-Json)
} catch {
    Write-Host "Error: $_"
}
Write-Host ""

# Test 2: Check node (lowercase)
Write-Host "Test 2: Check node (lowercase)"
Write-Host "----------------------------------------"
try {
    $body = @{
        xmlContent = "<root><alarmheader>lowercase alarm</alarmheader></root>"
        nodeName = "alarmHeader"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/xml/check-node" -Method Post -Body $body -ContentType "application/json"
    Write-Host "Response:" ($response | ConvertTo-Json)
} catch {
    Write-Host "Error: $_"
}
Write-Host ""

# Test 3: Check node (uppercase)
Write-Host "Test 3: Check node (uppercase)"
Write-Host "----------------------------------------"
try {
    $body = @{
        xmlContent = "<root><ALARMHEADER>UPPERCASE alarm</ALARMHEADER></root>"
        nodeName = "alarmHeader"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/xml/check-node" -Method Post -Body $body -ContentType "application/json"
    Write-Host "Response:" ($response | ConvertTo-Json)
} catch {
    Write-Host "Error: $_"
}
Write-Host ""

# Test 4: Get node value
Write-Host "Test 4: Get node value"
Write-Host "----------------------------------------"
try {
    $body = @{
        xmlContent = "<root><AlarmHeader>Important alarm message</AlarmHeader></root>"
        nodeName = "alarmHeader"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/xml/get-node-value" -Method Post -Body $body -ContentType "application/json"
    Write-Host "Response:" ($response | ConvertTo-Json)
} catch {
    Write-Host "Error: $_"
}
Write-Host ""

# Test 5: Compare all parsers
Write-Host "Test 5: Compare all parsers"
Write-Host "----------------------------------------"
try {
    $body = @{
        xmlContent = "<root><header>test</header><ALARMHEADER>Test alarm</ALARMHEADER><footer>end</footer></root>"
        nodeName = "alarmHeader"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/xml/check-node-all-parsers" -Method Post -Body $body -ContentType "application/json"
    Write-Host "Response:" ($response | ConvertTo-Json)
} catch {
    Write-Host "Error: $_"
}
Write-Host ""

Write-Host "========================================"
Write-Host "All tests completed!"
Write-Host "========================================"
