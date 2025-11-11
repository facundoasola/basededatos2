# 🚀 Checklist de Instalación

## ☑️ Pre-requisitos

- [ ] Java JDK 11+ instalado
- [ ] Maven instalado y en PATH
- [ ] DolphinDB MySQL corriendo (verifica tu puerto configurado)
- [ ] MongoDB corriendo en puerto 27017
- [ ] Redis/Memurai corriendo en puerto 6379

## 📥 Paso 1: Descargar ObjectDB

- [ ] Ir a: https://www.objectdb.com/object/db/database/download
- [ ] Descargar el archivo ZIP
- [ ] Extraer el ZIP
- [ ] Buscar `objectdb.jar` en la carpeta `bin`
- [ ] Copiar `objectdb.jar` a `libs/` del proyecto

## ⚙️ Paso 2: Instalar ObjectDB en Maven

- [ ] Abrir CMD/PowerShell en la raíz del proyecto
- [ ] Ejecutar: `install-objectdb.bat`
- [ ] Verificar mensaje: "ObjectDB instalado correctamente!"

## 🔧 Paso 3: Configurar conexiones

- [ ] Abrir `src\main\resources\application.properties`
- [ ] Actualizar URL de DolphinDB MySQL: `sql.url=jdbc:mysql://localhost:PUERTO/poliglota` (reemplaza PUERTO)
- [ ] Actualizar usuario MySQL: `sql.user=tu_usuario`
- [ ] Actualizar contraseña MySQL: `sql.password=tu_password`
- [ ] Verificar/ajustar URIs de MongoDB y Redis si es necesario

## 🗄️ Paso 4: Crear base de datos SQL

- [ ] Conectar a MySQL: `mysql -u root -p`
- [ ] Ejecutar: `CREATE DATABASE poliglota;`
- [ ] Verificar: `SHOW DATABASES;`

## ▶️ Paso 5: Ejecutar el test

- [ ] Ejecutar: `run-test.bat`
- [ ] Verificar salida: todas las líneas deben mostrar "OK"

## ✅ Resultados esperados

### Test de Conexiones (`run-test.bat`)
```
=== Database Connection Test ===

SQL: OK
MongoDB: OK
ObjectDB: OK
Redis: OK

=== Test Completed ===
✓ All connections successful!
```

### Módulo SQL (`run-sql-module.bat`)
```
==============================================
    MÓDULO SQL - POLIGLOTA PROJECT
==============================================

>>> Paso 1: Verificando conexión a DolphinDB MySQL...
✓ Conexión exitosa a MySQL.

>>> Paso 2: Creando tablas...
✓ 9 tablas creadas exitosamente.

>>> Paso 3: Insertando datos de muestra...
✓ Datos insertados: 3 roles, 5 usuarios, 3 sesiones, etc.

>>> Paso 4: Ejecutando consultas de demostración...
[Consulta 1] Todos los roles:
...
==============================================
    EJECUCIÓN COMPLETADA EXITOSAMENTE
==============================================
```

### Módulo MongoDB (`run-mongo-module.bat`)
```
==============================================
    MÓDULO MONGODB - POLIGLOTA PROJECT
==============================================

>>> Paso 1: Verificando conexión a MongoDB...
✓ Conexión a MongoDB exitosa.

>>> Paso 2: Inicializando colecciones...
✓ Colecciones inicializadas correctamente.

>>> Paso 3: Ejecutando consultas de demostración...
[Consulta 1] Todos los sensores registrados:
...
==============================================
    EJECUCIÓN COMPLETADA EXITOSAMENTE
==============================================
```

## 🆘 Si algo falla

| Error | Solución |
|-------|----------|
| `Could not load application.properties` | Verificar que el archivo exista en `src/main/resources/` |
| `Communications link failure` (SQL) | Verificar que MySQL esté corriendo y credenciales sean correctas |
| `Connection refused` (MongoDB/Redis) | Verificar que los servicios estén corriendo |
| `ObjectDB cannot be resolved` | Ejecutar nuevamente `install-objectdb.bat` |

Ver **README.md**, **README_SQL_MODULE.md** o **README_MONGO_MODULE.md** para más detalles.

---

## 🍃 Módulo MongoDB - Checklist de Verificación

### ✅ Estructura de Archivos
- [x] 8 clases de modelo creadas
  - [x] Ubicacion.java (subdocumento)
  - [x] Valores.java (subdocumento)
  - [x] Alerta.java (subdocumento)
  - [x] SensorData.java (documento principal)
  - [x] AlertLog.java
  - [x] ProcessLog.java
  - [x] Message.java
- [x] MongoConnectionManager.java (singleton)
- [x] 4 DAOs completos
  - [x] SensorDataDAO.java
  - [x] AlertLogDAO.java
  - [x] ProcessLogDAO.java
  - [x] MessageDAO.java
- [x] MainMongo.java (programa principal)
- [x] run-mongo-module.bat (script ejecución)
- [x] README_MONGO_MODULE.md (documentación)

### ✅ Funcionalidades Implementadas
- [x] Conexión singleton a MongoDB
- [x] 4 colecciones MongoDB
- [x] Subdocumentos embebidos (Ubicacion, Valores, Alerta)
- [x] Arrays de subdocumentos en SensorData
- [x] Campos flexibles (Map) en ProcessLog
- [x] CRUD completo en todos los DAOs
- [x] Consultas específicas por DAO
- [x] Aggregation pipeline (promedio por ciudad)
- [x] Query en arrays embebidos (alertas.nivel)
- [x] 25 documentos de muestra insertados

### ✅ Consultas Verificadas
- [x] SensorData: findAll, findBySensorId, findAlertasCriticas, getPromedioTemperaturaPorCiudad
- [x] AlertLog: findAll, findByResuelta, findBySensorId
- [x] ProcessLog: findAll, findByUsuarioId, findByEstado
- [x] Message: findAll, findByDestinatario, findByTipo

### ✅ Ejecución Exitosa
- [x] Conexión a MongoDB verificada
- [x] 4 colecciones inicializadas
- [x] Datos de muestra insertados (8 sensores, 6 alertas, 5 procesos, 6 mensajes)
- [x] 12 consultas ejecutadas correctamente
- [x] BUILD SUCCESS sin errores de compilación

### 📊 Datos de Muestra MongoDB

**SensorData**: 8 documentos
- Madrid, Barcelona, Sevilla, Valencia (España)
- Buenos Aires (Argentina), Lima (Perú), Ciudad de México (México), Bilbao (España)

**AlertLog**: 6 documentos
- 3 alertas resueltas
- 3 alertas pendientes

**ProcessLog**: 5 documentos
- 3 procesos completados
- 1 proceso en ejecución
- 1 proceso con error

**Message**: 6 documentos
- 4 mensajes privados
- 2 mensajes grupales

---

## 📝 Comandos útiles

### Verificar servicios en Windows

```cmd
REM MySQL
netstat -ano | findstr :3306

REM MongoDB
netstat -ano | findstr :27017

REM Redis
netstat -ano | findstr :6379
```

### Compilar sin ejecutar

```cmd
mvn clean compile
```

### Ejecutar módulos específicos

```cmd
REM Test de conexiones
mvn exec:java -Dexec.mainClass="com.dbtest.Main"

REM Módulo SQL
mvn exec:java -Dexec.mainClass="com.dbtest.MainSQL"

REM Módulo MongoDB
mvn exec:java -Dexec.mainClass="com.dbtest.MainMongo"
```

### Limpiar y reinstalar dependencias

```cmd
mvn clean install
```
