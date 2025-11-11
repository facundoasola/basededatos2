@echo off
echo ========================================
echo    Sistema Poliglota - Demo Completa
echo ========================================
echo.

REM Compilar el proyecto
echo [1/2] Compilando proyecto...
call mvn clean compile -q

if %ERRORLEVEL% neq 0 (
    echo ERROR: Fallo en la compilacion
    pause
    exit /b 1
)

echo [2/2] Ejecutando MainPoliglota...
echo.

REM Ejecutar MainPoliglota
java -cp "target/classes;libs/objectdb.jar;libs/mysql-connector-java-8.0.33.jar;libs/bson-4.11.0.jar;libs/mongodb-driver-core-4.11.0.jar;libs/mongodb-driver-sync-4.11.0.jar;libs/jedis-5.1.0.jar;libs/slf4j-api-1.7.36.jar;libs/slf4j-simple-1.7.36.jar;libs/commons-pool2-2.11.1.jar;libs/json-20231013.jar;libs/jackson-databind-2.15.2.jar;libs/jackson-core-2.15.2.jar;libs/jackson-annotations-2.15.2.jar;libs/jackson-datatype-jsr310-2.15.2.jar" com.dbtest.MainPoliglota

pause
