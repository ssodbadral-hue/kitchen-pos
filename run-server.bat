@echo off
cd /d "%~dp0"

echo ================================================
echo   Kitchen POS - SERVER
echo ================================================
echo.

java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java not found. Install JDK 17+ from https://adoptium.net
    pause & exit /b 1
)

if not exist "lib" (
    echo [ERROR] lib folder not found. Put mysql-connector-j.jar inside lib\
    pause & exit /b 1
)

if not exist "pos-server\out\production\pos-server" mkdir "pos-server\out\production\pos-server"

echo [1/2] Compiling server...
javac -encoding UTF-8 -cp "lib\*" -d "pos-server\out\production\pos-server" pos-server\src\pos\server\*.java pos-server\src\pos\server\handler\*.java pos-server\src\pos\server\db\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed!
    pause & exit /b 1
)
echo Done.
echo.

echo [2/2] Starting server on port 9092...
echo Press Ctrl+C to stop.
echo ================================================
echo.
java -cp "pos-server\out\production\pos-server;lib\*" pos.server.PosServer
pause
