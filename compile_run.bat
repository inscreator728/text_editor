@echo off
:: ╔══════════════════════════════════════════╗
:: ║   SOUL_PAD — LRD-TECH  Launcher (Win)   ║
:: ╚══════════════════════════════════════════╝
title SOUL_PAD Launcher

echo.
echo  ==========================================
echo   SOUL_PAD by LRD-TECH ^| Developer: LRD_SOUL
echo  ==========================================
echo.

where javac >nul 2>&1
if %errorlevel% NEQ 0 (
    echo  [ERROR] Java JDK not found! Please install JDK 8+ from:
    echo          https://adoptium.net
    pause
    exit /b 1
)

echo  [1/2] Compiling SoulPad.java ...
javac SoulPad.java
if %errorlevel% NEQ 0 (
    echo  [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo  [2/2] Launching SOUL_PAD ...
echo.
java -Dawt.useSystemAAFontSettings=on -Dswing.aatext=true -Dsun.java2d.d3d=true SoulPad %*

pause
