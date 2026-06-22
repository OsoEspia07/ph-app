@echo off
REM Inicia ambos: Backend Y Frontend
REM Este batch abre dos ventanas de PowerShell simultáneamente

echo ========================================
echo  Iniciando Propiedad Horizontal App
echo ========================================

echo.
echo [1] Iniciando Backend (Spring Boot)...
start powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app'; .\mvnw.cmd spring-boot:run"

timeout /t 3 /nobreak
echo.
echo [2] Iniciando Frontend (React + Vite)...
start powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend'; npm run dev"

echo.
echo ========================================
echo Espera 5 segundos para que ambos carguen
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:5173
echo ========================================
echo.

timeout /t 5

REM Abre el navegador automáticamente
start http://localhost:5173/

echo La aplicacion debe abrirse en tu navegador...
pause
