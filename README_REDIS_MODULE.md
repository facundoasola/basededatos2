# 🔴 MÓDULO REDIS - Proyecto Poliglota

## 📋 Descripción General

El módulo Redis/Memurai gestiona **datos en memoria** para acceso rápido y en tiempo real, actuando como capa de caché, gestor de sesiones, cola de mensajes y métricas dinámicas.

### 🎯 Propósito
- Gestionar **sesiones activas de usuarios** con expiración automática
- **Cachear lecturas recientes** de sensores para acceso instantáneo
- Manejar **cola de alertas en tiempo real** (FIFO)
- Mantener **ranking dinámico** de procesos ejecutados

---

## 🗂️ Estructuras de Datos Redis

### 1. **Sesiones Activas** (Hash con TTL)
Almacena información de usuarios conectados con expiración automática.

```
Key: session:{userId}
Type: Hash
TTL: 1800 segundos (30 minutos)

Fields:
  - userId: "USR-101"
  - username: "admin"
  - role: "ADMIN"
  - loginTime: "2025-11-11T06:00:00"
  - lastAccess: "2025-11-11T06:15:00"
  - ipAddress: "192.168.1.100"
```

**Ventajas:**
- ✅ Expiración automática (logout automático)
- ✅ Renovación de TTL en cada acceso
- ✅ Acceso O(1) por userId
- ✅ No requiere limpieza manual

---

### 2. **Caché de Sensores** (String JSON con TTL)
Guarda las últimas lecturas de sensores para acceso rápido.

```
Key: sensor:{sensorId}:lastReading
Type: String (JSON)
TTL: 300 segundos (5 minutos)

Value (JSON):
{
  "sensorId": "SENSOR-001",
  "timestamp": "2025-11-11T06:00:00",
  "temperatura": 42.5,
  "humedad": 15.0,
  "ciudad": "Madrid",
  "estadoSensor": "operativo"
}
```

**Ventajas:**
- ✅ Reduce carga en MongoDB (lecturas frecuentes)
- ✅ Datos frescos (5 min de vigencia)
- ✅ Serialización automática con Jackson
- ✅ Invalidación manual disponible

---

### 3. **Cola de Alertas** (List FIFO)
Cola de alertas en tiempo real para procesamiento asíncrono.

```
Key: alertsQueue
Type: List
TTL: Sin expiración (permanente hasta procesarse)

Elements (JSON):
[
  {
    "sensorId": "SENSOR-001",
    "tipo": "climatica",
    "nivel": "critica",
    "mensaje": "Temperatura > 40°C detectada",
    "timestamp": "2025-11-11T06:00:00"
  },
  ...
]
```

**Operaciones:**
- `LPUSH` - Encolar alerta (al inicio)
- `RPOP` - Desencolar alerta (del final - FIFO)
- `BRPOP` - Desencolar con bloqueo (espera si vacío)
- `LLEN` - Tamaño de la cola
- `LRANGE` - Ver alertas sin desencolar

**Ventajas:**
- ✅ FIFO garantizado (First In, First Out)
- ✅ Operaciones atómicas
- ✅ Soporte para múltiples consumidores
- ✅ Bloqueo opcional (BRPOP)

---

### 4. **Ranking de Procesos** (Sorted Set - ZSET)
Ranking dinámico de procesos por número de ejecuciones.

```
Key: processRanking
Type: Sorted Set (ZSET)

Members (score = ejecuciones):
  - informe_temperatura: 18
  - exportacion_datos: 12
  - alerta_humedad: 10
  - limpieza_cache: 5
  - backup_diario: 3
```

**Operaciones:**
- `ZADD` - Establecer contador
- `ZINCRBY` - Incrementar contador
- `ZREVRANGE` - Obtener ranking descendente
- `ZSCORE` - Obtener contador específico
- `ZCARD` - Total de tipos de procesos

**Ventajas:**
- ✅ Ranking ordenado automáticamente
- ✅ Incrementos atómicos
- ✅ Consultas de rango eficientes (Top N)
- ✅ Score en punto flotante

---

## 📁 Estructura de Código

```
src/main/java/com/dbtest/
├── MainRedis.java                      # Programa principal Redis
├── db/
│   └── RedisConnectionManager.java     # Pool de conexiones Jedis
├── model/redis/
│   ├── SessionData.java               # Modelo de sesión (Hash)
│   ├── SensorReading.java             # Modelo de lectura (JSON)
│   ├── Alert.java                     # Modelo de alerta (JSON)
│   └── ProcessMetric.java             # Modelo de métrica (ZSET member)
└── dao/redis/
    └── RedisManager.java              # Operaciones Redis
```

---

## 🔧 Clases Java

### Models (package `com.dbtest.model.redis`)

#### SessionData.java
Representa una sesión de usuario en Redis Hash.
```java
- String userId
- String username
- String role
- LocalDateTime loginTime
- LocalDateTime lastAccess
- String ipAddress
- Map<String, String> toMap()          // Para Redis HSET
- static SessionData fromMap(Map)      // Desde Redis HGETALL
```

#### SensorReading.java
Representa una lectura de sensor en JSON.
```java
- String sensorId
- LocalDateTime timestamp
- Double temperatura
- Double humedad
- String ciudad
- String estadoSensor
- String toJson()                      // Serialización Jackson
- static SensorReading fromJson(json)  // Deserialización Jackson
```

#### Alert.java
Representa una alerta en la cola.
```java
- String sensorId
- String tipo        // climatica, tecnica, sistema
- String nivel       // leve, media, critica
- String mensaje
- LocalDateTime timestamp
- String toJson()
- static Alert fromJson(json)
```

#### ProcessMetric.java
Representa una métrica en el ranking.
```java
- String processType
- double executionCount
```

---

### Connection Manager (package `com.dbtest.db`)

#### RedisConnectionManager.java

**Características:**
- **Patrón Singleton** con JedisPool
- **Connection Pooling** (max 20 conexiones, min 5 idle)
- **Thread-safe** con sincronización
- **Validación automática** de conexiones (testOnBorrow/Return)
- **Configuración desde** application.properties

**Métodos principales:**
```java
static Jedis getJedis()              // Obtiene conexión del pool
static boolean testConnection()       // Verifica conectividad
static void close()                   // Cierra pool
static String getServerInfo()         // Info del servidor Redis
```

**Uso con try-with-resources:**
```java
try (Jedis jedis = RedisConnectionManager.getJedis()) {
    String value = jedis.get("key");
}
```

---

### DAO/Manager (package `com.dbtest.dao.redis`)

#### RedisManager.java

Clase utilitaria con métodos estáticos para todas las operaciones Redis.

**Sesiones:**
```java
saveSession(SessionData)              // Guarda sesión con TTL 30 min
SessionData getSession(userId)        // Obtiene sesión
updateSessionAccess(userId)           // Actualiza último acceso + renueva TTL
deleteSession(userId)                 // Elimina sesión (logout)
List<SessionData> getAllActiveSessions() // Todas las sesiones activas
```

**Caché de Sensores:**
```java
cacheSensorReading(SensorReading)     // Cachea lectura con TTL 5 min
SensorReading getCachedSensorReading(sensorId)  // Obtiene del caché
List<SensorReading> getAllCachedReadings()      // Todas las lecturas cacheadas
invalidateSensorCache(sensorId)       // Invalida caché específico
```

**Cola de Alertas:**
```java
enqueueAlert(Alert)                   // Encola alerta (LPUSH)
Alert dequeueAlert()                  // Desencola alerta (RPOP)
Alert dequeueAlertBlocking(timeout)   // Desencola con bloqueo (BRPOP)
long getAlertsQueueSize()             // Tamaño de la cola
List<Alert> peekAllAlerts()           // Ver alertas sin desencolar
clearAlertsQueue()                    // Limpiar cola completa
```

**Ranking de Procesos:**
```java
incrementProcessCount(type, increment) // Incrementa contador (ZINCRBY)
setProcessCount(type, count)          // Establece contador (ZADD)
List<ProcessMetric> getProcessRanking() // Ranking completo descendente
List<ProcessMetric> getTopProcesses(N)  // Top N procesos
double getProcessCount(type)          // Obtiene contador específico
removeProcessFromRanking(type)        // Elimina proceso del ranking
clearProcessRanking()                 // Limpiar ranking completo
```

**Operaciones Generales:**
```java
clearAll()                            // Limpia todas las estructuras
Map<String, Object> getStatistics()   // Estadísticas generales
```

---

## 🚀 Ejecución

### Opción 1: Script Automático (Recomendado)
```cmd
run-redis-module.bat
```

El script:
1. Verifica que Redis/Memurai esté ejecutándose en el puerto 6379
2. Compila el proyecto con Maven
3. Ejecuta `MainRedis.java`

### Opción 2: Maven Manual
```cmd
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.MainRedis"
```

---

## 📊 Flujo de Ejecución

`MainRedis.java` ejecuta el siguiente flujo:

1. **Verificación de Conexión**
   - Test de conexión a Redis usando `RedisConnectionManager`

2. **Limpieza de Datos Anteriores**
   - `RedisManager.clearAll()` elimina datos de ejecuciones previas

3. **Inserción de Datos de Prueba**
   - **3 sesiones activas** (admin, operador, invitado)
   - **3 lecturas de sensores** (Madrid, Barcelona, Buenos Aires)
   - **4 alertas encoladas** (2 críticas, 1 media, 1 leve)
   - **5 tipos de procesos** en ranking

4. **Consultas de Demostración**
   
   **Sesiones:**
   - Listar todas las sesiones activas
   - Detalles de sesión específica
   - Actualizar último acceso
   
   **Caché de Sensores:**
   - Todas las lecturas cacheadas
   - Lectura específica
   - Invalidar caché
   
   **Cola de Alertas:**
   - Tamaño de la cola
   - Ver alertas sin desencolar (peek)
   - Procesar 2 alertas (desencolar FIFO)
   
   **Ranking de Procesos:**
   - Ranking completo
   - Top 3 procesos
   - Incrementar contadores
   - Ranking actualizado

5. **Estadísticas Generales**
   - Resumen del estado de Redis

6. **Cierre de Conexión**
   - Liberación del pool de conexiones

---

## 🔍 Consultas Destacadas

### Sesiones con Renovación Automática de TTL
```java
// Actualiza último acceso y renueva expiración
RedisManager.updateSessionAccess("USR-101");

// Redis commands equivalentes:
HSET session:USR-101 lastAccess "2025-11-11T06:15:00"
EXPIRE session:USR-101 1800
```

### Caché con Invalidación Manual
```java
// Cachear lectura
RedisManager.cacheSensorReading(reading);  // TTL 5 min

// Invalidar caché (ej: después de actualizar en MongoDB)
RedisManager.invalidateSensorCache("SENSOR-001");

// Redis commands equivalentes:
SETEX sensor:SENSOR-001:lastReading 300 "{...json...}"
DEL sensor:SENSOR-001:lastReading
```

### Cola FIFO para Procesamiento Asíncrono
```java
// Producer: Encolar alertas
RedisManager.enqueueAlert(alert);

// Consumer: Procesar alertas (FIFO)
Alert alert = RedisManager.dequeueAlert();
if (alert != null) {
    processAlert(alert);
}

// Redis commands equivalentes:
LPUSH alertsQueue "{...json...}"
RPOP alertsQueue
```

### Ranking Dinámico con Incrementos Atómicos
```java
// Incrementar contador de forma atómica
RedisManager.incrementProcessCount("informe_temperatura", 1);

// Obtener Top 3
List<ProcessMetric> top3 = RedisManager.getTopProcesses(3);

// Redis commands equivalentes:
ZINCRBY processRanking 1 "informe_temperatura"
ZREVRANGE processRanking 0 2 WITHSCORES
```

---

## ⚙️ Configuración

### application.properties
```properties
# Redis/Memurai
redis.host=localhost
redis.port=6379
redis.password=
```

### Requisitos
- **Redis/Memurai** 5.0+ corriendo en localhost:6379
- **Java** 11+
- **Maven** 3.6+
- **Jedis** 5.1.0 (incluido en pom.xml)
- **Jackson** 2.15.2 (para serialización JSON)

---

## 📈 Datos de Muestra

### Sesiones Insertadas
```
→ USR-101: admin (ADMIN) - IP: 192.168.1.100
→ USR-102: operador (OPERATOR) - IP: 192.168.1.101
→ USR-103: invitado (GUEST) - IP: 192.168.1.102
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
TTL: 30 minutos cada una
```

### Caché de Sensores
```
→ SENSOR-001: Madrid (42.5°C, 15% humedad)
→ SENSOR-002: Barcelona (28.3°C, 85% humedad)
→ SENSOR-006: Buenos Aires (43.0°C, 18% humedad)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
TTL: 5 minutos cada una
```

### Alertas Encoladas
```
1. [CRÍTICA] SENSOR-001: Temperatura > 40°C
2. [MEDIA] SENSOR-002: Humedad > 80%
3. [CRÍTICA] SENSOR-006: Temperatura 43°C
4. [LEVE] SENSOR-004: Calibración necesaria
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Orden FIFO: Primera en entrar, primera en salir
```

### Ranking de Procesos
```
#1 → informe_temperatura: 18 ejecuciones
#2 → exportacion_datos: 12 ejecuciones
#3 → alerta_humedad: 10 ejecuciones
#4 → limpieza_cache: 5 ejecuciones
#5 → backup_diario: 3 ejecuciones
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Ordenado automáticamente por score (ejecuciones)
```

---

## 🔧 Gestión de Conexión

### RedisConnectionManager con JedisPool

**Configuración del Pool:**
```java
JedisPoolConfig poolConfig = new JedisPoolConfig();
poolConfig.setMaxTotal(20);           // Máximo 20 conexiones
poolConfig.setMaxIdle(10);            // Máximo 10 idle
poolConfig.setMinIdle(5);             // Mínimo 5 idle
poolConfig.setTestOnBorrow(true);     // Validar al obtener
poolConfig.setTestOnReturn(true);     // Validar al devolver
poolConfig.setTestWhileIdle(true);    // Validar mientras idle
```

**Métodos principales:**
```java
Jedis getJedis()                    // Obtiene conexión del pool
boolean testConnection()             // PING → PONG
void close()                         // Cierra pool completo
String getServerInfo()               // INFO server
```

**Patrón try-with-resources:**
```java
try (Jedis jedis = RedisConnectionManager.getJedis()) {
    jedis.set("key", "value");
    String value = jedis.get("key");
}
// Conexión automáticamente devuelta al pool
```

---

## 📝 Notas Técnicas

### 1. Serialización JSON con Jackson

**Por qué Jackson:**
- ✅ Soporte nativo para `LocalDateTime` (módulo jsr310)
- ✅ Configuración simple con `ObjectMapper`
- ✅ Alta performance
- ✅ Ampliamente usado en la industria

**Configuración:**
```java
private static final ObjectMapper mapper = new ObjectMapper()
    .registerModule(new JavaTimeModule());
```

### 2. TTL (Time To Live)

**Sesiones - 30 minutos:**
```java
jedis.expire("session:USR-101", 1800);  // 1800 segundos = 30 min
```

**Caché de Sensores - 5 minutos:**
```java
jedis.setex("sensor:SENSOR-001:lastReading", 300, json);  // 300 seg = 5 min
```

**Ventajas del TTL:**
- Limpieza automática de datos viejos
- No requiere cron jobs
- Renovación dinámica en cada acceso (sesiones)

### 3. Estructuras de Datos Redis

| Estructura | Tipo Redis | Uso en el Proyecto | Complejidad |
|------------|------------|-------------------|-------------|
| **Sesiones** | Hash | Múltiples campos por sesión | O(1) por campo |
| **Caché** | String | JSON serializado | O(1) get/set |
| **Alertas** | List | Cola FIFO | O(1) LPUSH/RPOP |
| **Ranking** | Sorted Set | Ordenado por score | O(log N) ZADD, O(1) ZREVRANGE |

### 4. Patrones Implementados

**Patrón Cache-Aside:**
```java
// 1. Intentar leer del caché
SensorReading cached = RedisManager.getCachedSensorReading(sensorId);

if (cached == null) {
    // 2. Si no está, leer de MongoDB
    cached = sensorDataDAO.findBySensorId(sensorId);
    
    // 3. Actualizar caché
    RedisManager.cacheSensorReading(cached);
}

return cached;
```

**Patrón Write-Through:**
```java
// 1. Actualizar MongoDB
sensorDataDAO.update(reading);

// 2. Actualizar caché simultáneamente
RedisManager.cacheSensorReading(reading);
```

**Patrón Write-Behind (Invalidación):**
```java
// 1. Actualizar MongoDB
sensorDataDAO.update(reading);

// 2. Invalidar caché (lazy reload)
RedisManager.invalidateSensorCache(sensorId);
```

---

## 🧪 Pruebas Manuales

### Verificar Redis está activo
```cmd
netstat -an | find ":6379"
```

### Conectarse con redis-cli
```bash
redis-cli
AUTH password  # si hay contraseña

# Ver todas las keys
KEYS *

# Ver sesiones
KEYS session:*
HGETALL session:USR-101

# Ver caché de sensores
KEYS sensor:*:lastReading
GET sensor:SENSOR-001:lastReading

# Ver cola de alertas
LLEN alertsQueue
LRANGE alertsQueue 0 -1

# Ver ranking
ZREVRANGE processRanking 0 -1 WITHSCORES
```

### Verificar TTL
```bash
TTL session:USR-101           # Segundos restantes
TTL sensor:SENSOR-001:lastReading
```

---

## 📚 Referencias

- **Jedis GitHub**: https://github.com/redis/jedis
- **Redis Commands**: https://redis.io/commands/
- **Redis Data Types**: https://redis.io/docs/data-types/
- **Jackson Databind**: https://github.com/FasterXML/jackson-databind

---

## ✅ Checklist de Implementación

- [x] RedisConnectionManager con JedisPool
- [x] 4 Clases de modelo (SessionData, SensorReading, Alert, ProcessMetric)
- [x] RedisManager con operaciones completas
- [x] Gestión de sesiones con TTL 30 min
- [x] Caché de sensores con TTL 5 min
- [x] Cola FIFO de alertas (List)
- [x] Ranking dinámico de procesos (Sorted Set)
- [x] Serialización JSON con Jackson
- [x] MainRedis.java con flujo completo
- [x] Script de ejecución (run-redis-module.bat)
- [x] Datos de muestra realistas
- [x] Operaciones de consulta y modificación
- [x] Estadísticas generales
- [x] Limpieza completa (clearAll)
- [x] Manejo de conexiones con try-with-resources
- [x] Documentación completa

---

**Desarrollado para:** Proyecto Poliglota - Persistencia Políglota  
**Tecnologías:** Redis/Memurai 5.0+, Jedis 5.1.0, Jackson 2.15.2, Java 11, Maven  
**Fecha:** Noviembre 2025
