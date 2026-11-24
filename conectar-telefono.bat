@echo off
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse tcp:8081 tcp:8081
echo Puerto 8081 conectado con éxito al teléfono.
pause
