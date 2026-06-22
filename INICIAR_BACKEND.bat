@echo off
REM Inicia BackEnd (Spring Boot)
REM Este batch abre una nueva ventana de PowerShell y ejecuta el backend

echo Starting Backend (Spring Boot)...
start powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app'; .\mvnw.cmd spring-boot:run"

echo Backend iniciado en http://localhost:8080
pause
