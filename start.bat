@echo off
setlocal
cd /d "%~dp0"
echo ==============================================
echo  web-front :: autodeploy
echo ==============================================
echo Requisito: WildFly debe estar corriendo desde el backend.
echo   ..\web-back\src\main\java\org\utp\web\back\wildfly-39.0.1.Final\bin\standalone.bat
echo.
powershell -ExecutionPolicy Bypass -NoProfile -File "%~dp0watch_deploy.ps1"
endlocal
