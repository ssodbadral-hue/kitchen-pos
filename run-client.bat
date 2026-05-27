@echo off
cd /d "%~dp0"

echo ================================================
echo   Kitchen POS - CLIENT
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

if not exist "pos-client\out\production\pos-client" mkdir "pos-client\out\production\pos-client"

echo [1/2] Compiling client...
javac -encoding UTF-8 -cp "lib\*" -d "pos-client\out\production\pos-client" pos-client\src\pos\client\*.java pos-client\src\pos\client\net\*.java pos-client\src\pos\client\ui\shared\*.java pos-client\src\pos\client\ui\user\*.java pos-client\src\pos\client\ui\staff\*.java pos-client\src\pos\client\ui\admin\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed!
    pause & exit /b 1
)
echo Done.
echo.

echo [2/2] Launching client...
echo ================================================
echo.
java -cp "pos-client\out\production\pos-client;lib\*" pos.client.PosClient
pause
