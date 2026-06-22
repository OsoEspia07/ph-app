@echo off
REM Inicia FrontEnd (React + Vite)
REM Este batch abre una nueva ventana de PowerShell y ejecuta el frontend

echo Starting Frontend (React + Vite)...
start powershell -NoExit -Command "cd 'C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend'; npm run dev"

echo Frontend iniciado en http://localhost:5173
pause
