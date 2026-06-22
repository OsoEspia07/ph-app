@echo off
REM ============================================
REM Script para iniciar ph-app (Backend + Frontend)
REM Configura JAVA_HOME y abre ambas aplicaciones
REM ============================================

echo ========================================
echo  Iniciando Propiedad Horizontal App
echo ========================================

REM Configurar JAVA_HOME localmente para este script
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%

echo.
echo [✓] JAVA_HOME configurado: %JAVA_HOME%
echo [✓] Java version:
java -version

REM Matar procesos npm/node que puedan estar ocupando puerto 5173
echo.
echo [*] Limpiando puertos...
netstat -ano | findstr :5173 > nul
if %errorlevel% equ 0 (
    echo [!] Puerto 5173 está en uso, intentando liberar...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr :5173') do taskkill /PID %%a /F 2>nul
    timeout /t 2 /nobreak
)

echo.
echo [1] Iniciando Backend (Spring Boot en puerto 8080)...
start "Backend - Spring Boot" powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app'; $env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'; $env:Path='$env:JAVA_HOME\bin;' + $env:Path; .\mvnw.cmd spring-boot:run"

timeout /t 5 /nobreak

echo.
echo [2] Iniciando Frontend (React + Vite en puerto 5173)...
start "Frontend - React" powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend'; npm run dev"

echo.
echo ========================================
echo Espera a que ambos servicios carguen
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:5173 (o siguiente puerto disponible)
echo.
echo Abriendo navegador en 10 segundos...
echo.

timeout /t 10 /nobreak

REM Abre el navegador
start http://localhost:5173/

echo.
echo La aplicacion debe abrirse en tu navegador...
echo.
pause
