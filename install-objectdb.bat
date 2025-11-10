@echo off
REM Script para instalar ObjectDB en el repositorio local de Maven

echo ========================================
echo Instalador de ObjectDB para Maven
echo ========================================
echo.

REM Verificar si existe el archivo objectdb JAR
if not exist "libs\objectdb-2.9.4.jar" (
    echo ERROR: No se encuentra libs\objectdb-2.9.4.jar
    echo.
    echo Por favor:
    echo 1. Descarga ObjectDB desde: https://www.objectdb.com/object/db/database/download
    echo 2. Extrae el archivo y ubica objectdb-2.9.4.jar
    echo 3. Copia objectdb-2.9.4.jar a la carpeta libs\ en este proyecto
    echo.
    pause
    exit /b 1
)

echo Instalando ObjectDB en el repositorio Maven local...
echo.

mvn install:install-file -Dfile=libs\objectdb-2.9.4.jar -DgroupId=com.objectdb -DartifactId=objectdb -Dversion=2.9.4 -Dpackaging=jar

if %ERRORLEVEL% equ 0 (
    echo.
    echo ========================================
    echo ObjectDB instalado correctamente!
    echo ========================================
    echo.
    echo Ahora puedes ejecutar:
    echo   mvn clean install
    echo   mvn exec:java -Dexec.mainClass="com.dbtest.Main"
    echo.
) else (
    echo.
    echo ERROR: La instalacion fallo.
    echo Verifica que Maven este correctamente instalado y en el PATH.
    echo.
)

pause
