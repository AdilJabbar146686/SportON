@echo off
echo ========================================
echo   Adding Test Images to Emulator
echo ========================================
echo.
echo Make sure emulator is running!
echo.
pause

REM Check if adb is available
adb devices

echo.
echo Creating test images folder...
mkdir test_images 2>nul

echo.
echo Downloading sample images...
echo (You can also copy your own images to test_images folder)
echo.

REM Push any images from test_images folder to emulator
for %%f in (test_images\*.*) do (
    echo Pushing %%f to emulator...
    adb push "%%f" /sdcard/Download/
)

echo.
echo ========================================
echo   Images Added!
echo ========================================
echo.
echo Open Gallery app in emulator to see them.
echo.
pause
