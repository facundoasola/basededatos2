@echo off
REM Script para inicializar la base de datos con los usuarios de prueba

echo ========================================
echo Inicializando Base de Datos
echo ========================================
echo.

echo Compilando proyecto...
call mvn clean compile -q

if %ERRORLEVEL% neq 0 (
    echo.
    echo ERROR: La compilacion fallo.
    pause
    exit /b 1
)

echo.
echo Ejecutando InitDatabase...
echo.
call mvn exec:java -Dexec.mainClass="com.dbtest.InitDatabase" -q

echo.
pause
