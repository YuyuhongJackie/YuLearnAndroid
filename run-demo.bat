@echo off
setlocal

set "ANDROID_HOME=C:\depends\Android\Sdk"
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
set "ANDROID_USER_HOME=C:\depends\Android\.android"
set "ANDROID_AVD_HOME=C:\depends\Android\avd"
set "JAVA_HOME=C:\depends\Android\Java\jdk-17.0.21.1+2"
set "PATH=%ANDROID_HOME%\emulator;%ANDROID_HOME%\platform-tools;%PATH%"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"
set "AVD_NAME=YuLearn_API_35"

if not exist "%APK%" (
    echo APK not found. Run the Gradle build first.
    pause
    exit /b 1
)

"%ANDROID_HOME%\emulator\emulator-check.exe" accel >nul 2>&1
if errorlevel 1 (
    echo.
    echo The Android emulator cannot start because Windows hardware acceleration is not enabled.
    echo.
    echo Option 1: connect an Android phone and double-click install-on-phone.bat
    echo Option 2: enable Windows Hypervisor Platform in Windows Features, then restart Windows
    echo.
    pause
    exit /b 1
)

echo Starting the Android emulator...
start "" "%ANDROID_HOME%\emulator\emulator.exe" -avd "%AVD_NAME%" -netdelay none -netspeed full

echo Waiting for the emulator...
adb wait-for-device

:wait_boot
set "BOOT_COMPLETED="
for /f "delims=" %%i in ('adb shell getprop sys.boot_completed 2^>nul') do set "BOOT_COMPLETED=%%i"
if not "%BOOT_COMPLETED%"=="1" (
    timeout /t 2 /nobreak >nul
    goto wait_boot
)

echo Installing YuLearn Task App...
adb install -r "%APK%"
adb shell am force-stop com.yulearn.taskapp
adb shell monkey -p com.yulearn.taskapp -c android.intent.category.LAUNCHER 1 >nul

echo.
echo The app is ready. Open Windows Game Bar with Win+G to start screen recording.
pause
