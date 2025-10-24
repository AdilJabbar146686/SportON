@echo off
echo ========================================
echo    SportON Dynamic IP Configuration
echo ========================================
echo.

echo [1/3] Detecting current IP address...
php C:\xampp\htdocs\detect_ip.php

echo.
echo [2/3] IP configuration updated!
echo.

echo [3/3] Testing connection...
curl -s http://localhost/mobile/test_connection.php

echo.
echo ========================================
echo    Configuration Complete!
echo ========================================
echo.
echo Your SportON app is now configured for this network.
echo You can now build and run the Android app.
echo.
pause



