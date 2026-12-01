@echo off
setlocal

set "ANDROID_HOME=C:\depends\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
set "PACKAGE=com.yulearn.taskapp"

"%ADB%" wait-for-device
"%ADB%" shell am force-stop %PACKAGE%
timeout /t 1 /nobreak >nul
"%ADB%" shell monkey -p %PACKAGE% -c android.intent.category.LAUNCHER 1 >nul

echo App restarted. The SQLite tasks should still be present.
pause
