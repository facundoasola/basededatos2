# 🏗️ ARQUITECTURA POLIGLOTA - PROYECTO SENSORES

## 📋 Descripción del Sistema

Sistema de gestión integral para el registro de temperaturas de sensores distribuidos globalmente, con explotación comercial de datos para usuarios registrados, facturación, mensajería y control de procesos.

---

## 🎯 Distribución de Responsabilidades por Base de Datos

### 🐬 **MySQL (DolphinDB) - Datos Transaccionales y Maestros**

**Justificación:**
- ✅ **ACID Completo**: Garantiza integridad transaccional en facturación y pagos
- ✅ **Relaciones Complejas**: Foreign Keys para mantener integridad referencial
- ✅ **Consultas Transaccionales**: JOINs eficientes para reportes de facturación
- ✅ **Normalización**: Evita redundancia en datos maestros

**Entidades Almacenadas (13):**

1. **Sensor** - Registro maestro de sensores
   - ID, nombre/código, tipo (temperatura/humedad), ubicación (lat/long/ciudad/país)
   - Estado (activo/inactivo/falla), fecha inicio emisión
   
2. **Medicion** - Lecturas históricas de sensores
   - ID medición, FK sensor, fecha/hora, temperatura, humedad
   
3. **Usuario** - Datos de usuarios del sistema
   - ID, nombre, email, contraseña encriptada, estado, fecha registro
   
4. **Rol** - Roles de sistema
   - ID, descripción (usuario/técnico/administrador)
   
5. **Sesion** - Control de sesiones activas
   - ID, FK usuario, FK rol, fecha inicio/cierre, estado

6. **Grupo** - Grupos de usuarios
   - ID, nombre, descripción, creador, fecha creación

7. **GrupoMiembro** - Relación usuarios-grupos (M:N)
   - ID, FK grupo, FK usuario, rol en grupo, fecha incorporación

8. **Mensaje** - Mensajería privada y grupal
   - ID, FK remitente, FK destinatario/grupo, contenido, tipo

9. **Proceso** - Catálogo de procesos disponibles
   - ID, nombre, descripción, tipo, costo

10. **SolicitudProceso** - Solicitudes de ejecución
    - ID, FK usuario, FK proceso, fecha, estado

11. **HistorialEjecucion** - Registro de ejecuciones
    - ID, FK solicitud, fecha, resultado, estado

12. **ControlFuncionamiento** - Revisiones de sensores
    - ID, FK sensor, fecha revisión, estado, técnico responsable

13. **AlertaSensor** - Alertas del sistema
    - ID, tipo (sensor/climática), FK sensor, descripción, estado

14. **Factura** - Facturas emitidas
    - ID, FK usuario, fecha emisión, procesos facturados, estado

15. **Pago** - Pagos realizados
    - ID, FK factura, fecha, monto, método pago

16. **CuentaCorriente** - Cuentas corrientes de usuarios
    - ID, FK usuario, saldo actual, historial movimientos

**Ventajas:**
- Transacciones ACID para facturación (no se puede perder dinero)
- Integridad referencial automática (CASCADE, RESTRICT)
- Consultas complejas con JOINs para reportes contables
- Normalización evita inconsistencias

**Desventajas:**
- No escala horizontalmente (vertical scaling)
- Esquema rígido (ALTER TABLE costoso)
- No óptimo para grandes volúmenes de mediciones

---

### 🍃 **MongoDB - Datos Semi-estructurados y Masivos**

**Justificación:**
- ✅ **Escalabilidad Horizontal**: Sharding para millones de documentos
- ✅ **Schema Flexible**: Arrays, subdocumentos, campos dinámicos
- ✅ **Consultas Geoespaciales**: Índices 2dsphere para ubicaciones
- ✅ **Aggregation Pipeline**: Análisis estadísticos complejos

**Colecciones (4):**

1. **SensorData** - Lecturas de sensores con ubicación
   ```javascript
   {
     _id: ObjectId,
     sensorId: "SENSOR-001",
     ubicacion: { lat: 40.4168, lng: -3.7038, ciudad: "Madrid", pais: "España" },
     valores: { temperatura: 42.5, humedad: 15.0 },
     timestamp: ISODate("2025-11-11T06:00:00Z"),
     estadoSensor: "operativo",
     alertas: [
       { tipo: "climatica", nivel: "alta", descripcion: "Temp > 40°C" }
     ]
   }
   ```

2. **AlertLog** - Historial completo de alertas
   - Tipo, nivel, descripción, estado, timestamp, sensorId

3. **ProcessLog** - Logs de ejecución de procesos
   - Proceso, usuario, resultado, duración, metadata flexible

4. **Message** - Mensajería con soporte grupal
   - Remitente, destinatario/grupo, contenido, tipo, timestamp

**Ventajas:**
- Almacena millones de lecturas sin degradación
- Aggregation Pipeline para estadísticas ($group, $avg, $max, $min)
- Índices geoespaciales para consultas por ubicación
- Schema flexible para metadatos variables

**Desventajas:**
- No tiene transacciones multi-documento (hasta v4.0)
- Joins limitados ($lookup costoso)
- Consistencia eventual en replicación

---

### 🔴 **Redis (Memurai) - Caché y Datos en Memoria**

**Justificación:**
- ✅ **Latencia Sub-milisegundo**: Lectura/escritura < 1ms
- ✅ **Estructuras de Datos Nativas**: Hash, List, Set, Sorted Set
- ✅ **TTL Automático**: Expiración de datos temporales
- ✅ **Pub/Sub**: Notificaciones en tiempo real

**Estructuras (4):**

1. **SessionData** (Hash + TTL 30 min)
   ```
   Key: session:{userId}
   Fields: userId, username, role, loginTime, lastAccess, ipAddress
   TTL: 1800 segundos
   ```

2. **SensorReading** (String JSON + TTL 5 min)
   ```
   Key: sensor:{sensorId}:lastReading
   Value: {"sensorId":"SENSOR-001","temperatura":42.5,"humedad":15.0}
   TTL: 300 segundos
   ```

3. **Alert** (List FIFO)
   ```
   Key: alertsQueue
   Type: List
   Operations: LPUSH (encolar), RPOP (desencolar), BRPOP (bloqueo)
   ```

4. **ProcessMetric** (Sorted Set)
   ```
   Key: processRanking
   Members: {processType, executionCount}
   Operations: ZINCRBY (incrementar), ZREVRANGE (top N)
   ```

**Ventajas:**
- Reduce carga en MongoDB (lecturas frecuentes cacheadas)
- Sesiones con renovación automática de TTL
- Cola de alertas en tiempo real (FIFO)
- Ranking dinámico de procesos más usados

**Desventajas:**
- Volátil (datos se pierden si se reinicia)
- Limitado por RAM disponible
- No apto para datos críticos de largo plazo

---

### 🗃️ **ObjectDB - Persistencia Orientada a Objetos**

**Justificación:**
- ✅ **Grafo de Objetos Completo**: Relaciones bidireccionales sin mapeo
- ✅ **Trazabilidad Total**: Historial completo de ejecuciones
- ✅ **Queries JPQL**: Consultas orientadas a objetos
- ✅ **No ORM Overhead**: Persistencia directa de objetos Java

**Entidades (4):**

1. **Proceso** - Tipos de procesos con ejecuciones embebidas
   ```java
   @Entity
   class Proceso {
     Long idProceso;
     String nombre, descripcion, tipoProceso;
     double costo;
     @OneToMany List<Ejecucion> ejecuciones;
   }
   ```

2. **Ejecucion** - Historial de ejecuciones con alertas
   ```java
   @Entity
   class Ejecucion {
     Long idEjecucion;
     @ManyToOne Proceso proceso;
     @ManyToOne SolicitudProceso solicitud;
     @OneToMany List<Alerta> alertasGeneradas;
     LocalDateTime fechaEjecucion, fechaFinalizacion;
     String resultado, estado;
     long duracionSegundos;
   }
   ```

3. **SolicitudProceso** - Solicitudes de usuarios
4. **Alerta** - Alertas generadas en ejecuciones

**Ventajas:**
- Persistencia natural de objetos Java (sin ORM)
- Navegación bidireccional automática (proceso → ejecuciones)
- Ideal para auditoría y replay de procesos
- JPQL para consultas orientadas a objetos

**Desventajas:**
- Base de datos propietaria (ObjectDB)
- No escala horizontalmente
- Comunidad pequeña vs PostgreSQL/MySQL

---

## 📊 Matriz de Decisión: ¿Qué DB usa cada funcionalidad?

| Funcionalidad | MySQL | MongoDB | Redis | ObjectDB | Justificación |
|---------------|:-----:|:-------:|:-----:|:--------:|---------------|
| **Autenticación** | ✅ | ❌ | ✅ | ❌ | MySQL: usuarios/roles. Redis: sesiones activas |
| **Registro de sensores** | ✅ | ❌ | ❌ | ❌ | MySQL: maestro de sensores con integridad |
| **Mediciones masivas** | ❌ | ✅ | ✅ | ❌ | MongoDB: millones de docs. Redis: caché últimas lecturas |
| **Alertas en tiempo real** | ✅ | ✅ | ✅ | ✅ | Todas: Redis (cola FIFO), MongoDB (log), MySQL (registro), ObjectDB (asociadas a ejecuciones) |
| **Mensajería** | ✅ | ✅ | ❌ | ❌ | MySQL: mensajes privados/grupales. MongoDB: historial completo |
| **Procesos disponibles** | ✅ | ❌ | ❌ | ✅ | MySQL: catálogo. ObjectDB: ejecuciones completas |
| **Facturación** | ✅ | ❌ | ❌ | ❌ | MySQL ACID: transacciones financieras |
| **Reportes estadísticos** | ❌ | ✅ | ❌ | ❌ | MongoDB: aggregation pipeline ($group, $avg) |
| **Ranking de procesos** | ❌ | ❌ | ✅ | ❌ | Redis: Sorted Set con ZINCRBY |
| **Historial de ejecuciones** | ✅ | ✅ | ❌ | ✅ | MySQL: registro. MongoDB: logs. ObjectDB: grafo completo |
| **Control de sensores** | ✅ | ❌ | ❌ | ❌ | MySQL: revisiones técnicas con integridad |
| **Consultas geoespaciales** | ❌ | ✅ | ❌ | ❌ | MongoDB: índices 2dsphere para lat/long |

---

## 🔄 Flujos de Integración

### Flujo 1: Registro de Medición
```
1. Sensor envía lectura → MongoDB (insert SensorData)
2. Si es lectura reciente → Redis (cache 5 min)
3. Si genera alerta → MySQL (insert AlertaSensor) + Redis (LPUSH alertsQueue)
4. Actualizar sensor → MySQL (UPDATE Sensor.fechaUltimaLectura)
```

### Flujo 2: Solicitud de Proceso
```
1. Usuario solicita proceso → MySQL (INSERT SolicitudProceso)
2. Sistema ejecuta proceso → ObjectDB (CREATE Ejecucion con alertas)
3. Resultado → MySQL (INSERT HistorialEjecucion)
4. Logs → MongoDB (INSERT ProcessLog)
5. Incrementar contador → Redis (ZINCRBY processRanking)
```

### Flujo 3: Facturación
```
1. Consultar procesos del mes → MySQL (SELECT HistorialEjecucion WHERE usuario AND fechas)
2. Crear factura → MySQL (INSERT Factura con transacción ACID)
3. Registrar en cuenta corriente → MySQL (UPDATE CuentaCorriente)
4. Enviar mensaje → MySQL (INSERT Mensaje) + MongoDB (INSERT Message)
```

### Flujo 4: Sesión de Usuario
```
1. Login → MySQL (SELECT Usuario WHERE email)
2. Crear sesión → MySQL (INSERT Sesion) + Redis (HSET session:{userId})
3. Cada request → Redis (HGET + renovar TTL)
4. Logout → MySQL (UPDATE Sesion) + Redis (DEL session:{userId})
```

---

## 🎯 Patrones de Diseño Implementados

### 1. **DAO Pattern** (Data Access Object)
- `UsuarioDAO`, `FacturaDAO`, `SensorDataDAO`, etc.
- Separa lógica de negocio de acceso a datos

### 2. **Singleton Pattern**
- `SQLConnectionManager`, `MongoConnectionManager`, `RedisConnectionManager`, `ObjectDBConnectionManager`
- Una única instancia de conexión por BD

### 3. **Factory Pattern**
- `EntityManagerFactory` para ObjectDB
- `HikariDataSource` para MySQL

### 4. **Repository Pattern**
- Abstracción sobre DAOs para operaciones CRUD

### 5. **Cache-Aside Pattern**
```java
// 1. Intentar leer del caché
SensorReading cached = RedisManager.getCachedSensorReading(sensorId);
if (cached == null) {
    // 2. Leer de MongoDB
    cached = sensorDataDAO.findBySensorId(sensorId);
    // 3. Actualizar caché
    RedisManager.cacheSensorReading(cached);
}
```

### 6. **Write-Through Pattern**
```java
// Actualizar MongoDB y caché simultáneamente
sensorDataDAO.update(reading);
RedisManager.cacheSensorReading(reading);
```

---

## 📈 Escalabilidad y Performance

### MySQL
- **Escala vertical**: Más CPU/RAM
- **Índices**: B-Tree en FK, fechas, estados
- **Particionamiento**: Por rango de fechas (mediciones)

### MongoDB
- **Escala horizontal**: Sharding por sensorId
- **Replicación**: 3 réplicas (1 primaria, 2 secundarias)
- **Índices**: Compuestos en {sensorId, timestamp}, geoespaciales

### Redis
- **Cluster Mode**: 3 nodos master + 3 réplicas
- **Persistencia**: RDB snapshots + AOF
- **Eviction Policy**: allkeys-lru

### ObjectDB
- **Archivo local**: data/objectdb/procesos.odb
- **Backup periódico**: Copias diarias
- **No escala horizontalmente** (single file)

---

## ✅ Conclusión

La arquitectura poliglota aprovecha las **fortalezas específicas** de cada base de datos:

- **MySQL**: Transacciones financieras, integridad referencial
- **MongoDB**: Millones de lecturas de sensores, flexibilidad
- **Redis**: Caché sub-milisegundo, sesiones, colas en tiempo real
- **ObjectDB**: Trazabilidad completa de procesos con grafo de objetos

Este diseño garantiza:
- ✅ **Integridad** en transacciones financieras (MySQL ACID)
- ✅ **Escalabilidad** para millones de mediciones (MongoDB sharding)
- ✅ **Performance** sub-milisegundo (Redis cache)
- ✅ **Trazabilidad** completa de auditoría (ObjectDB grafo)

**Total Entidades Implementadas: 20 entidades distribuidas en 4 bases de datos**
