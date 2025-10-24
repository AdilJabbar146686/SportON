@echo off
echo ========================================
echo   AUTO-STARTING XAMPP FOR SPORTON
echo ========================================
echo.
echo Starting Apache and MySQL automatically...
echo.

REM Start Apache
"C:\xampp\apache_start.bat"

REM Start MySQL  
"C:\xampp\mysql_start.bat"

echo.
echo ========================================
echo   XAMPP STARTED!
echo ========================================
echo.
echo Apache is running on port 80
echo MySQL is running on port 3306
echo.
echo Your Android app will automatically connect!
echo Just run the app in Android Studio emulator.
echo.
echo ========================================
pause
