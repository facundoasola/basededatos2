@echo off
REM Script para generar datos históricos de sensores (2000-2025)

echo.
echo ============================================================
echo   GENERADOR DE DATOS HISTORICOS - SENSORES (2000-2025)
echo ============================================================
echo.

cd /d "%~dp0"

REM Compilar el proyecto si es necesario
echo [1/2] Compilando proyecto...
call mvn compile -q

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [X] Error al compilar el proyecto
    pause
    exit /b 1
)

echo [OK] Proyecto compilado exitosamente
echo.

REM Ejecutar generador de datos
echo [2/2] Ejecutando generador de datos...
echo.

mvn exec:java -Dexec.mainClass="com.dbtest.GenerarDatosHistoricos" -q

echo.
echo ============================================================
echo   PROCESO COMPLETADO
echo ============================================================
echo.
pause
