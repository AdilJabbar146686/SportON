@echo off
echo Starting SportON Server...
echo Server will stay running until you close this window
echo.
echo Server URL: http://192.168.1.9
echo Mobile API: http://192.168.1.9/mobile/
echo.
echo Press Ctrl+C to stop the server
echo.

:loop
echo [%date% %time%] Server is running...
ping 127.0.0.1 -n 30 > nul
goto loop



