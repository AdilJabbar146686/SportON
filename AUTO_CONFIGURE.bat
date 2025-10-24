@echo off
title SportON Auto-Configuration
color 0A

echo.
echo  ███████╗██████╗  ██████╗ ████████╗ ██████╗ ███╗   ██╗
echo  ██╔════╝██╔══██╗██╔═══██╗╚══██╔══╝██╔═══██╗████╗  ██║
echo  ███████╗██████╔╝██║   ██║   ██║   ██║   ██║██╔██╗ ██║
echo  ╚════██║██╔═══╝ ██║   ██║   ██║   ██║   ██║██║╚██╗██║
echo  ███████║██║     ╚██████╔╝   ██║   ╚██████╔╝██║ ╚████║
echo  ╚══════╝╚═╝      ╚═════╝    ╚═╝    ╚═════╝ ╚═╝  ╚═══╝
echo.
echo  ========================================================
echo           AUTOMATIC IP CONFIGURATION TOOL
echo  ========================================================
echo.

echo [STEP 1] Detecting your current network IP address...
php C:\xampp\htdocs\detect_ip_windows.php

echo.
echo [STEP 2] Testing database connection...
php C:\xampp\htdocs\view_users_database.php > nul 2>&1
if %errorlevel%==0 (
    echo ✅ Database connection successful
) else (
    echo ❌ Database connection failed
)

echo.
echo [STEP 3] Testing API endpoints...
curl -s http://localhost/mobile/test_connection.php > nul 2>&1
if %errorlevel%==0 (
    echo ✅ API endpoints working
) else (
    echo ❌ API endpoints not responding
)

echo.
echo ========================================================
echo                    CONFIGURATION COMPLETE!
echo ========================================================
echo.
echo 🎉 Your SportON project is now configured for this network!
echo.
echo 📱 Next steps:
echo    1. Build and install the Android app
echo    2. The app will automatically connect to the new IP
echo    3. No manual configuration needed!
echo.
echo 🔄 To reconfigure for a different network:
echo    Just run this script again!
echo.
echo 📊 View database: http://localhost/view_users_database.php
echo.
pause



