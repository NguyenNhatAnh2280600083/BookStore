try {
    # 1. Check current status
    $statusUrl = "http://localhost:8081/orders/status/24"
    $status = Invoke-RestMethod -Uri $statusUrl -Method Get
    Write-Host "Current Status of Order 24: '$status'"

    if ($status -ne "PAID") {
        # 2. Force update if not PAID
        Write-Host "Order is not PAID. Attempting to force update..."
        $confirmUrl = "http://localhost:8081/orders/confirm-payment/24"
        $response = Invoke-RestMethod -Uri $confirmUrl -Method Post
        Write-Host "Force Update Response: $response"
        
        # 3. Check status again
        $status = Invoke-RestMethod -Uri $statusUrl -Method Get
        Write-Host "New Status of Order 24: '$status'"
    } else {
        Write-Host "Order is already PAID. Frontend should update automatically."
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}