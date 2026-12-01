@echo off
setlocal

set "ANDROID_HOME=C:\depends\Android\Sdk"
set "PATH=%ANDROID_HOME%\platform-tools;%PATH%"
set "APK=%~dp0app\build\outputs\apk\debug\app-debug.apk"

if not exist "%APK%" (
    echo APK not found.
    pause
    exit /b 1
)

echo Connect an Android phone with USB debugging enabled.
adb wait-for-device
adb install -r "%APK%"
adb shell monkey -p com.yulearn.taskapp -c android.intent.category.LAUNCHER 1 >nul

echo The app has been opened on the connected phone.
pause
