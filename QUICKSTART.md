# Quick Start - Test de Conexiones DB

## Pasos rápidos para ejecutar

### 1. Descargar e instalar ObjectDB

```cmd
REM Crea la carpeta libs si no existe
mkdir libs

REM Descarga ObjectDB desde https://www.objectdb.com/object/db/database/download
REM Extrae y copia objectdb.jar a la carpeta libs\

REM Ejecuta el script de instalación
install-objectdb.bat
```

### 2. Configurar conexiones

Edita `src\main\resources\application.properties` con tus credenciales:
- URL, usuario y contraseña de DolphinDB MySQL (verifica el puerto correcto)
- URI de MongoDB si es diferente
- Host/puerto de Redis si es diferente

### 3. Asegurarte que los servicios estén corriendo

- DolphinDB MySQL (verifica el puerto en tu configuración, ej: 3306)
- MongoDB en puerto 27017  
- Redis/Memurai en puerto 6379

### 4. Crear la base de datos SQL

```sql
CREATE DATABASE poliglota;
```

### 5. Ejecutar el test

```cmd
run-test.bat
```

O manualmente:

```cmd
mvn clean compile
mvn exec:java -Dexec.mainClass="com.dbtest.Main"
```

## Resultado esperado

```
=== Database Connection Test ===

SQL: OK
MongoDB: OK
ObjectDB: OK
Redis: OK

=== Test Completed ===
✓ All connections successful!
```

## Si algo falla

Ver **README.md** para troubleshooting detallado.
