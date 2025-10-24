@echo off
echo Starting SportON Mock Server...
echo.
echo This will start a mock server on http://localhost:8080
echo The Android app will be able to connect to this server for testing.
echo.
echo Press Ctrl+C to stop the server
echo.

node mock_server.js

pause
