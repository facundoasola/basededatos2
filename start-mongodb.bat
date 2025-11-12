@echo off
echo Iniciando MongoDB...
net start MongoDB
if %errorlevel% == 0 (
    echo.
    echo [OK] MongoDB iniciado correctamente
) else (
    echo.
    echo [X] Error al iniciar MongoDB
    echo.
    echo Causas posibles:
    echo   1. El servicio ya esta corriendo
    echo   2. MongoDB no esta instalado como servicio
    echo   3. Necesitas ejecutar este script como Administrador
    echo.
    echo Soluciones:
    echo   - Click derecho en este archivo ^> Ejecutar como administrador
    echo   - O inicia mongod.exe manualmente desde la carpeta de instalacion
)
echo.
pause
