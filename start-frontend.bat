@echo off
setlocal
title ENSP Frontend Dev Server

cd /d "%~dp0frontend"

echo ============================================
echo   ENSP frontend starting...
echo   Folder: %CD%
echo ============================================

rem Check Node version. Vite 7 needs Node 20.19+ / 22.12+
set "NODE_MAJOR="
for /f "delims=v. tokens=1" %%M in ('node -v 2^>nul') do set "NODE_MAJOR=%%M"
if "%NODE_MAJOR%"=="" (
    echo [ERROR] Node.js not found. Please install Node.js and add it to PATH.
    pause
    exit /b 1
)
if %NODE_MAJOR% LSS 20 (
    echo [ERROR] Current Node is v%NODE_MAJOR%, but Vite 7 needs Node 20.19+ or 22.12+.
    echo [FIX]   Run: nvm install 22.12.0   then   nvm use 22.12.0
    pause
    exit /b 1
)
echo [INFO] Node major version: v%NODE_MAJOR% (OK)

rem Auto-install dependencies on first run
if not exist "node_modules\" (
    echo [INFO] node_modules missing, installing dependencies, please wait...
    call npm install
    if errorlevel 1 (
        echo [ERROR] Dependency install failed. Check your network and retry.
        pause
        exit /b 1
    )
)

rem Start the Vite dev server
echo [INFO] After startup, open: http://127.0.0.1:5173
echo [INFO] Close this window or press Ctrl+C to stop the frontend.
echo.
call npm run dev

echo.
echo [INFO] Frontend stopped.
pause
