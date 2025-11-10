@echo off
REM Script para ejecutar el test de conexiones

echo ========================================
echo Test de Conexiones a Bases de Datos
echo ========================================
echo.

echo Compilando proyecto...
call mvn clean compile

if %ERRORLEVEL% neq 0 (
    echo.
    echo ERROR: La compilacion fallo.
    pause
    exit /b 1
)

echo.
echo Ejecutando tests de conexion...
echo.
call mvn exec:java -Dexec.mainClass="com.dbtest.Main"

echo.
pause
