@echo off
echo ========================================
echo   SportON Backend Server
echo ========================================
echo.
echo Starting PHP server on port 8000...
echo Android emulator will connect to: http://10.0.2.2:8000/
echo Local browser test: http://localhost:8000/
echo.
echo Press Ctrl+C to stop the server
echo ========================================
echo.
cd /d D:\sporton-project
php -S 0.0.0.0:8000
pause
