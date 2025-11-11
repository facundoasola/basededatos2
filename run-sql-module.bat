@echo off
REM Script para ejecutar el módulo SQL

echo ========================================
echo Modulo SQL - Persistencia Poliglota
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
echo Ejecutando modulo SQL...
echo.
call mvn exec:java -Dexec.mainClass="com.dbtest.MainSQL"

echo.
pause
