@echo off
REM =====================================================
REM  Script para ejecutar el módulo Redis/Memurai
REM  Proyecto: Poliglota Persistence
REM =====================================================

echo.
echo ==============================================
echo    EJECUTANDO MÓDULO REDIS
echo ==============================================
echo.

REM Verificar que Redis/Memurai esté corriendo
echo [1/2] Verificando estado de Redis/Memurai...
netstat -an | find ":6379" >nul
if errorlevel 1 (
    echo.
    echo [ERROR] Redis/Memurai no está ejecutándose en el puerto 6379.
    echo Por favor inicia el servicio antes de continuar.
    echo.
    echo Windows: Ejecuta "memurai.exe" o inicia el servicio Redis
    echo.
    pause
    exit /b 1
)
echo ✓ Redis/Memurai está activo en el puerto 6379.
echo.

REM Compilar y ejecutar con Maven
echo [2/2] Compilando y ejecutando MainRedis.java...
echo.
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.MainRedis"

echo.
echo ==============================================
echo    EJECUCIÓN FINALIZADA
echo ==============================================
echo.

pause
