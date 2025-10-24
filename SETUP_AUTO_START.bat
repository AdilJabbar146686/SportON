@echo off
echo ========================================
echo   SETUP AUTO-START FOR SPORTON
echo ========================================
echo.
echo This will configure XAMPP to start automatically
echo when you turn on your computer.
echo.
echo Press any key to continue...
pause >nul

REM Install Apache as Windows Service
echo.
echo Installing Apache service...
"C:\xampp\apache\bin\httpd.exe" -k install

REM Install MySQL as Windows Service
echo Installing MySQL service...
"C:\xampp\mysql\bin\mysqld.exe" --install

REM Start services
echo.
echo Starting services...
net start Apache2.4
net start MySQL

echo.
echo ========================================
echo   AUTO-START CONFIGURED!
echo ========================================
echo.
echo Apache and MySQL will now start automatically
echo when you turn on your computer.
echo.
echo Just run your Android app - everything works automatically!
echo.
pause
