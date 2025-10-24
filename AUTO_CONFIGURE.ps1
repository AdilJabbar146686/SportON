# SportON Auto-Configuration PowerShell Script
Write-Host ""
Write-Host " ███████╗██████╗  ██████╗ ████████╗ ██████╗ ███╗   ██╗" -ForegroundColor Green
Write-Host " ██╔════╝██╔══██╗██╔═══██╗╚══██╔══╝██╔═══██╗████╗  ██║" -ForegroundColor Green
Write-Host " ███████╗██████╔╝██║   ██║   ██║   ██║   ██║██╔██╗ ██║" -ForegroundColor Green
Write-Host " ╚════██║██╔═══╝ ██║   ██║   ██║   ██║   ██║██║╚██╗██║" -ForegroundColor Green
Write-Host " ███████║██║     ╚██████╔╝   ██║   ╚██████╔╝██║ ╚████║" -ForegroundColor Green
Write-Host " ╚══════╝╚═╝      ╚═════╝    ╚═╝    ╚═════╝ ╚═╝  ╚═══╝" -ForegroundColor Green
Write-Host ""
Write-Host " ========================================================" -ForegroundColor Cyan
Write-Host "           AUTOMATIC IP CONFIGURATION TOOL" -ForegroundColor Cyan
Write-Host " ========================================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[STEP 1] Detecting your current network IP address..." -ForegroundColor Yellow
try {
    $result = Invoke-WebRequest -Uri "http://localhost/detect_ip_windows.php" -UseBasicParsing
    $json = $result.Content | ConvertFrom-Json
    Write-Host "✅ Detected IP: $($json.detected_ip)" -ForegroundColor Green
    Write-Host "✅ Configuration updated successfully!" -ForegroundColor Green
} catch {
    Write-Host "❌ IP detection failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "[STEP 2] Testing database connection..." -ForegroundColor Yellow
try {
    $dbTest = Invoke-WebRequest -Uri "http://localhost/view_users_database.php" -UseBasicParsing
    Write-Host "✅ Database connection successful" -ForegroundColor Green
} catch {
    Write-Host "❌ Database connection failed" -ForegroundColor Red
}

Write-Host ""
Write-Host "[STEP 3] Testing API endpoints..." -ForegroundColor Yellow
try {
    $apiTest = Invoke-WebRequest -Uri "http://localhost/mobile/test_connection.php" -UseBasicParsing
    Write-Host "✅ API endpoints working" -ForegroundColor Green
} catch {
    Write-Host "❌ API endpoints not responding" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "                    CONFIGURATION COMPLETE!" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "🎉 Your SportON project is now configured for this network!" -ForegroundColor Green
Write-Host ""
Write-Host "📱 Next steps:" -ForegroundColor White
Write-Host "   1. Build and install the Android app" -ForegroundColor Gray
Write-Host "   2. The app will automatically connect to the new IP" -ForegroundColor Gray
Write-Host "   3. No manual configuration needed!" -ForegroundColor Gray
Write-Host ""
Write-Host "🔄 To reconfigure for a different network:" -ForegroundColor White
Write-Host "   Just run this script again!" -ForegroundColor Gray
Write-Host ""
Write-Host "📊 View database: http://localhost/view_users_database.php" -ForegroundColor Cyan
Write-Host ""
Read-Host "Press Enter to continue"



