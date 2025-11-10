# Test de Conexión a Bases de Datos

Programa Java para probar conexiones a SQL (MySQL/PostgreSQL), MongoDB, ObjectDB y Redis.

## Requisitos previos

1. **Java JDK 11 o superior** instalado
2. **Maven** instalado
3. **Servicios de bases de datos** corriendo en tu máquina Windows:
   - DolphinDB MySQL (verifica el puerto en tu instalación, típicamente 3306 u otro configurado)
   - MongoDB en puerto 27017
   - Redis/Memurai en puerto 6379

## Configuración

### 1. Instalar ObjectDB en el repositorio local de Maven

ObjectDB no está disponible en Maven Central, por lo que debes instalarlo manualmente:

**Opción A: Instalar en repositorio local Maven (RECOMENDADO)**

1. Descarga ObjectDB desde: https://www.objectdb.com/object/db/database/download
2. Extrae el archivo y ubica `objectdb-2.9.4.jar` (o la versión que descargues)
3. Copia el JAR a una carpeta `libs` en la raíz del proyecto
4. Ejecuta este comando desde la raíz del proyecto (ajusta la versión si es necesaria):

```cmd
mvn install:install-file -Dfile=libs\objectdb-2.9.4.jar -DgroupId=com.objectdb -DartifactId=objectdb -Dversion=2.9.4 -Dpackaging=jar
```

**Opción B: Usar system scope (alternativa rápida)**

Si prefieres no instalar en Maven, modifica la dependencia en `pom.xml`:

```xml
<dependency>
    <groupId>com.objectdb</groupId>
    <artifactId>objectdb</artifactId>
    <version>2.9.4</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/libs/objectdb-2.9.4.jar</systemPath>
</dependency>
```

### 2. Configurar application.properties

Edita el archivo `src/main/resources/application.properties` con tus credenciales:

```properties
# SQL Configuration
sql.url=jdbc:mysql://localhost:3306/poliglota
sql.user=root
sql.password=tu_password

# MongoDB Configuration
mongo.uri=mongodb://localhost:27017
mongo.db=poliglota

# ObjectDB Configuration
objectdb.path=./data/objectdb/poliglota.odb

# Redis Configuration
redis.host=localhost
redis.port=6379
```

**Nota:** También puedes usar variables de entorno en lugar del archivo properties. Las variables deben estar en mayúsculas con guiones bajos:
- `SQL_URL`, `SQL_USER`, `SQL_PASSWORD`
- `MONGO_URI`, `MONGO_DB`
- `OBJECTDB_PATH`
- `REDIS_HOST`, `REDIS_PORT`

## Instalación de dependencias

Ejecuta en la raíz del proyecto:

```cmd
mvn clean install
```

Esto descargará todas las dependencias necesarias:
- HikariCP (pool de conexiones SQL)
- MySQL Connector
- PostgreSQL Connector
- MongoDB Driver Sync
- Jedis (cliente Redis)
- ObjectDB (si lo instalaste en Maven local)
- SLF4J Simple (logging)

## Compilar y ejecutar

### Usando Maven:

```cmd
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.Main"
```

### Usando Java directamente:

```cmd
mvn clean package
java -cp target\db-connection-test-1.0-SNAPSHOT.jar com.dbtest.Main
```

## Salida esperada

El programa imprimirá el resultado de cada conexión:

```
=== Database Connection Test ===

SQL: OK
MongoDB: OK
ObjectDB: OK
Redis: OK

=== Test Completed ===
✓ All connections successful!
```

O en caso de error:

```
SQL: ERROR -> Communications link failure
MongoDB: OK
ObjectDB: OK
Redis: ERROR -> Connection refused

=== Test Completed ===
✗ Some connections failed.
```

## Exit codes

- **0**: Todas las conexiones exitosas
- **1**: Al menos una conexión falló

## Notas importantes

### Para DolphinDB MySQL
- Asegúrate de crear la base de datos: `CREATE DATABASE poliglota;`
- Verifica que el usuario tenga permisos
- Si DolphinDB usa un puerto diferente al 3306, actualiza `sql.url` en `application.properties`:
  ```properties
  sql.url=jdbc:mysql://localhost:PUERTO/poliglota
  ```
  Reemplaza `PUERTO` con el puerto que usa tu instalación de DolphinDB

### Para MongoDB
- No es necesario crear la base de datos manualmente, se crea automáticamente
- Si tienes autenticación habilitada, usa: `mongodb://usuario:password@localhost:27017`

### Para ObjectDB
- El archivo `.odb` se creará automáticamente en la ruta especificada
- La carpeta `data/objectdb` se creará automáticamente si no existe

### Para Redis en Windows
- Instala **Memurai** (https://www.memurai.com/) o usa **Redis for Windows** no oficial
- O usa WSL2 con Redis

## Troubleshooting

### Error: "Could not load application.properties"
- Verifica que el archivo exista en `src/main/resources/`
- Recompila el proyecto con `mvn clean compile`

### Error: "ObjectDB cannot be resolved"
- Verifica que ObjectDB esté instalado en Maven local
- O usa la opción B (system scope) en el pom.xml

### Error: "Communications link failure" (SQL)
- Verifica que MySQL/PostgreSQL esté corriendo
- Verifica host, puerto, usuario y contraseña
- Verifica que la base de datos exista

### Error: "Connection refused" (MongoDB/Redis)
- Verifica que el servicio esté corriendo
- Verifica el puerto correcto
- Verifica el firewall de Windows

## Estructura del proyecto

```
Base de datos 2/
├── pom.xml
├── README.md
├── libs/
│   └── objectdb.jar
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── dbtest/
│       │           └── Main.java
│       └── resources/
│           └── application.properties
└── data/
    └── objectdb/
        └── poliglota.odb (se crea automáticamente)
```
