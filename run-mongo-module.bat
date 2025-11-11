@echo off
REM =====================================================
REM  Script para ejecutar el módulo MongoDB
REM  Proyecto: Poliglota Persistence
REM =====================================================

echo.
echo ==============================================
echo    EJECUTANDO MÓDULO MONGODB
echo ==============================================
echo.

REM Verificar que MongoDB esté corriendo
echo [1/2] Verificando estado de MongoDB...
netstat -an | find ":27017" >nul
if errorlevel 1 (
    echo.
    echo [ERROR] MongoDB no está ejecutándose en el puerto 27017.
    echo Por favor inicia el servicio MongoDB antes de continuar.
    echo.
    pause
    exit /b 1
)
echo ✓ MongoDB está activo en el puerto 27017.
echo.

REM Compilar y ejecutar con Maven
echo [2/2] Compilando y ejecutando MainMongo.java...
echo.
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.MainMongo"

echo.
echo ==============================================
echo    EJECUCIÓN FINALIZADA
echo ==============================================
echo.

pause
