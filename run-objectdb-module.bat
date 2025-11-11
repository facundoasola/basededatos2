@echo off
REM ════════════════════════════════════════════════════════════
REM   SCRIPT DE EJECUCIÓN - MÓDULO OBJECTDB
REM   Persistencia Orientada a Objetos con JPA y ObjectDB
REM ════════════════════════════════════════════════════════════

echo.
echo ════════════════════════════════════════════════════════════
echo    EJECUTANDO MÓDULO OBJECTDB
echo ════════════════════════════════════════════════════════════
echo.

REM Verificar si ObjectDB está instalado
echo [1/2] Verificando instalación de ObjectDB...
if not exist "%USERPROFILE%\.m2\repository\com\objectdb\objectdb\2.9.4" (
    echo.
    echo ✗ ERROR: ObjectDB no está instalado en Maven local
    echo.
    echo Por favor, ejecuta primero: install-objectdb.bat
    echo.
    pause
    exit /b 1
)
echo ✓ ObjectDB 2.9.4 encontrado
echo.

REM Crear directorio para la base de datos si no existe
echo [2/2] Preparando directorio de base de datos...
if not exist "data\objectdb" mkdir data\objectdb
echo ✓ Directorio data\objectdb listo
echo.

echo ════════════════════════════════════════════════════════════
echo    COMPILANDO Y EJECUTANDO...
echo ════════════════════════════════════════════════════════════
echo.

REM Compilar y ejecutar
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.MainObjectDB"

echo.
echo ════════════════════════════════════════════════════════════
echo    EJECUCIÓN FINALIZADA
echo ════════════════════════════════════════════════════════════
echo.

REM Mostrar información del archivo de base de datos
if exist "data\objectdb\procesos.odb" (
    echo ✓ Archivo de base de datos: data\objectdb\procesos.odb
    for %%I in ("data\objectdb\procesos.odb") do echo   Tamaño: %%~zI bytes
    echo.
)

pause
