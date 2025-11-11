# 📦 MÓDULO MONGODB - Proyecto Poliglota

## 📋 Descripción General

El módulo MongoDB gestiona datos **semi-estructurados y dinámicos** relacionados con sensores meteorológicos, alertas, registros de procesos y mensajería interna del sistema.

### 🎯 Propósito
- Almacenar lecturas de sensores con ubicaciones geográficas
- Registrar alertas (climáticas y técnicas) embebidas y en historial
- Guardar logs de ejecución de procesos con parámetros y resultados flexibles
- Gestionar mensajería interna entre usuarios (privada y grupal)

---

## 🗂️ Estructura de Colecciones

### 1. **SensorData** (Datos de Sensores)
Almacena las lecturas de sensores meteorológicos con subdocumentos embebidos.

```json
{
  "_id": ObjectId,
  "sensorId": "SENSOR-001",
  "tipo": "temperatura_exterior",
  "ubicacion": {
    "latitud": 40.4168,
    "longitud": -3.7038,
    "ciudad": "Madrid",
    "pais": "España"
  },
  "fechaHora": ISODate("2024-01-15T10:30:00Z"),
  "valores": {
    "temperatura": 42.5,
    "humedad": 15.0
  },
  "estadoSensor": "operativo",
  "alertas": [
    {
      "tipo": "temperatura_alta",
      "descripcion": "Temperatura excede límite máximo",
      "fecha": ISODate("2024-01-15T10:30:00Z"),
      "nivel": "crítica"
    }
  ]
}
```

**Campos clave:**
- `sensorId`: Identificador único del sensor
- `ubicacion`: Subdocumento con coordenadas geográficas
- `valores`: Subdocumento con mediciones (temperatura, humedad)
- `alertas`: Array de subdocumentos de alertas embebidas

---

### 2. **AlertLog** (Historial de Alertas)
Registro histórico completo de todas las alertas generadas.

```json
{
  "_id": ObjectId,
  "sensorId": "SENSOR-001",
  "tipo": "temperatura_alta",
  "descripcion": "Temperatura de 42.5°C excede límite de seguridad",
  "fechaHora": ISODate("2024-01-15T10:30:00Z"),
  "resuelta": false
}
```

**Campos clave:**
- `resuelta`: Indica si la alerta fue resuelta (boolean)
- Permite consultas históricas independientes de los sensores

---

### 3. **ProcessLog** (Registro de Procesos)
Logs de ejecución de procesos del sistema con parámetros y resultados flexibles.

```json
{
  "_id": ObjectId,
  "procesoId": "PROC-001",
  "usuarioId": "USR-101",
  "parametros": {
    "tipo": "promedio",
    "sensores": ["SENSOR-001", "SENSOR-002", "SENSOR-003"]
  },
  "resultado": {
    "promedioTemperatura": 35.3,
    "promedioHumedad": 41.7,
    "registrosProcesados": 3
  },
  "estado": "completado",
  "fechaEjecucion": ISODate("2024-01-15T11:00:00Z")
}
```

**Campos clave:**
- `parametros`: Map<String, Object> - Parámetros de entrada (estructura flexible)
- `resultado`: Map<String, Object> - Resultados de la ejecución (estructura flexible)
- `estado`: "completado", "en_ejecucion", "error"

---

### 4. **Message** (Mensajería Interna)
Sistema de mensajes entre usuarios del sistema.

```json
{
  "_id": ObjectId,
  "remitenteId": "USR-101",
  "destinatarioId": "USR-102",
  "tipo": "privado",
  "contenido": "Hola, ¿has revisado las alertas del sensor SENSOR-001?",
  "fechaEnvio": ISODate("2024-01-15T09:00:00Z")
}
```

**Tipos de mensajes:**
- `privado`: Mensaje directo entre dos usuarios (destinatarioId presente)
- `grupal`: Mensaje broadcast (destinatarioId puede ser null)

---

## 📁 Estructura de Código

```
src/main/java/com/dbtest/
├── MainMongo.java                  # Programa principal MongoDB
├── db/
│   └── MongoConnectionManager.java # Gestión de conexión MongoDB
├── model/mongo/
│   ├── Ubicacion.java             # Subdocumento de ubicación geográfica
│   ├── Valores.java               # Subdocumento de valores medidos
│   ├── Alerta.java                # Subdocumento de alerta embebida
│   ├── SensorData.java            # Documento principal de sensor
│   ├── AlertLog.java              # Documento de historial de alertas
│   ├── ProcessLog.java            # Documento de log de procesos
│   └── Message.java               # Documento de mensaje
└── dao/mongo/
    ├── SensorDataDAO.java         # DAO para sensores
    ├── AlertLogDAO.java           # DAO para alertas
    ├── ProcessLogDAO.java         # DAO para procesos
    └── MessageDAO.java            # DAO para mensajes
```

---

## 🔧 Clases Java

### Models (package `com.dbtest.model.mongo`)

#### Ubicacion.java
Subdocumento embebido para ubicación geográfica.
```java
- Double latitud
- Double longitud
- String ciudad
- String pais
```

#### Valores.java
Subdocumento embebido para valores medidos.
```java
- Double temperatura
- Double humedad
```

#### Alerta.java
Subdocumento embebido para alertas.
```java
- String tipo
- String descripcion
- Date fecha
- String nivel // leve, media, crítica
```

#### SensorData.java
Documento principal de sensor.
```java
- ObjectId id
- String sensorId
- String tipo
- Ubicacion ubicacion
- Date fechaHora
- Valores valores
- String estadoSensor
- List<Alerta> alertas
```

#### AlertLog.java
Documento de historial de alertas.
```java
- ObjectId id
- String sensorId
- String tipo
- String descripcion
- Date fechaHora
- Boolean resuelta
```

#### ProcessLog.java
Documento de log de procesos.
```java
- ObjectId id
- String procesoId
- String usuarioId
- Map<String, Object> parametros
- Map<String, Object> resultado
- String estado
- Date fechaEjecucion
```

#### Message.java
Documento de mensaje.
```java
- ObjectId id
- String remitenteId
- String destinatarioId
- String tipo
- String contenido
- Date fechaEnvio
```

---

### DAOs (package `com.dbtest.dao.mongo`)

Cada DAO implementa los siguientes métodos base:
- `dropCollection()` - Elimina la colección
- `insert(T entity)` - Inserta un documento
- `insertSampleData()` - Inserta datos de ejemplo
- `findAll()` - Retorna todos los documentos
- `printAll()` - Imprime todos los documentos
- Métodos de consulta específicos

#### SensorDataDAO
**Consultas específicas:**
- `findBySensorId(String sensorId)` - Busca por ID de sensor
- `findAlertasCriticas()` - Sensores con alertas de nivel "crítica"
- `getPromedioTemperaturaPorCiudad()` - Promedio de temperatura agrupado por ciudad (Aggregation)

#### AlertLogDAO
**Consultas específicas:**
- `findByResuelta(boolean resuelta)` - Filtra alertas por estado de resolución
- `findBySensorId(String sensorId)` - Alertas de un sensor específico

#### ProcessLogDAO
**Consultas específicas:**
- `findByUsuarioId(String usuarioId)` - Procesos de un usuario
- `findByEstado(String estado)` - Procesos por estado (completado, error, en_ejecucion)

#### MessageDAO
**Consultas específicas:**
- `findByDestinatario(String destinatarioId)` - Mensajes recibidos por un usuario
- `findByTipo(String tipo)` - Filtra por tipo (privado/grupal)

---

## 🚀 Ejecución

### Opción 1: Script Automático (Recomendado)
```cmd
run-mongo-module.bat
```

El script:
1. Verifica que MongoDB esté ejecutándose en el puerto 27017
2. Compila el proyecto con Maven
3. Ejecuta `MainMongo.java`

### Opción 2: Maven Manual
```cmd
mvn clean compile exec:java -Dexec.mainClass="com.dbtest.MainMongo"
```

---

## 📊 Flujo de Ejecución

`MainMongo.java` ejecuta el siguiente flujo:

1. **Verificación de Conexión**
   - Test de conexión a MongoDB usando `MongoConnectionManager`

2. **Inicialización de Colecciones**
   - Drop de colecciones existentes
   - Inserción de datos de muestra en:
     * SensorData (8 sensores con ubicaciones en España y Latinoamérica)
     * AlertLog (6 alertas históricas)
     * ProcessLog (5 procesos con estados variados)
     * Message (6 mensajes privados y grupales)

3. **Consultas de Demostración**
   - **SensorData:**
     * Listar todos los sensores
     * Sensores con alertas críticas
     * Promedio de temperatura por ciudad
   
   - **AlertLog:**
     * Todas las alertas
     * Alertas no resueltas
     * Alertas resueltas
   
   - **ProcessLog:**
     * Todos los procesos
     * Procesos completados
     * Procesos con error
   
   - **Message:**
     * Todos los mensajes
     * Mensajes privados
     * Mensajes grupales

4. **Cierre de Conexión**
   - Liberación de recursos MongoDB

---

## 🔍 Consultas Destacadas

### Sensores con Alertas Críticas (embedded query)
```java
collection.find(eq("alertas.nivel", "crítica"))
```
Busca en el array embebido de alertas usando notación de punto.

### Promedio de Temperatura por Ciudad (aggregation)
```java
List<Document> pipeline = Arrays.asList(
    new Document("$group", new Document("_id", "$ubicacion.ciudad")
        .append("avgTemp", new Document("$avg", "$valores.temperatura")))
);
collection.aggregate(pipeline)
```
Pipeline de agregación que agrupa por ciudad y calcula promedio de temperatura.

---

## ⚙️ Configuración

### application.properties
```properties
# MongoDB
mongo.uri=mongodb://localhost:27017
mongo.db=poliglota
```

### Requisitos
- **MongoDB** 4.0+ corriendo en localhost:27017
- **Java** 11+
- **Maven** 3.6+

---

## 📈 Datos de Muestra

### Sensores Insertados
- **SENSOR-001** (Madrid, España) - Temp: 42.5°C - Alerta crítica
- **SENSOR-002** (Barcelona, España) - Humedad: 85% - Alerta media
- **SENSOR-003** (Sevilla, España) - Temp: 35.2°C - Sin alertas
- **SENSOR-004** (Valencia, España) - Temp: 41.0°C - 2 alertas
- **SENSOR-005** (Bilbao, España) - En mantenimiento
- **SENSOR-006** (Buenos Aires, Argentina) - Temp: 43.0°C - Alerta crítica
- **SENSOR-007** (Lima, Perú) - Humedad: 78% - Sin alertas
- **SENSOR-008** (Ciudad de México, México) - Temp: 32.5°C - Alerta leve

---

## 🔧 Gestión de Conexión

### MongoConnectionManager.java

**Características:**
- **Singleton**: Una sola instancia de MongoClient
- **Thread-safe**: Sincronización para acceso concurrente
- **Lazy initialization**: Cliente se crea al primer uso
- **Lectura de configuración**: Desde application.properties

**Métodos principales:**
```java
MongoClient getClient()           // Obtiene cliente singleton
MongoDatabase getDatabase()        // Obtiene base de datos configurada
void close()                       // Cierra conexión
boolean testConnection()           // Verifica conectividad
```

---

## 📝 Notas Técnicas

### Diseño de Documentos

1. **Subdocumentos Embebidos** (Ubicacion, Valores, Alerta)
   - Ventaja: Lectura atómica y eficiente
   - Desventaja: No se pueden consultar independientemente
   - Uso: Datos que siempre se leen juntos

2. **Colecciones Separadas** (AlertLog, ProcessLog)
   - Ventaja: Consultas históricas independientes
   - Desventaja: Más espacio en disco
   - Uso: Datos con ciclo de vida propio

3. **Campos Flexibles** (Map<String, Object>)
   - Uso en ProcessLog para parametros/resultado
   - Permite estructura dinámica según tipo de proceso
   - Se convierte a Document de MongoDB automáticamente

### Conversión Document ↔ POJO

Cada DAO implementa métodos de conversión:
- `entityToDocument(Entity)` - POJO → Document
- `documentToEntity(Document)` - Document → POJO

Manejo especial:
- Subdocumentos: Conversión recursiva
- Arrays: Conversión de List<POJO> ↔ List<Document>
- Maps: HashMap ↔ Document nativo de MongoDB

---

## 🧪 Pruebas Manuales

### Verificar MongoDB está activo
```cmd
netstat -an | find ":27017"
```

### Conectarse con mongo shell
```bash
mongosh
use poliglota
db.sensordata.find().pretty()
db.alertlog.find()
db.processlog.find()
db.message.find()
```

### Ver estadísticas de colecciones
```javascript
db.sensordata.countDocuments()
db.alertlog.countDocuments({ resuelta: false })
```

---

## 📚 Referencias

- **MongoDB Java Driver**: https://www.mongodb.com/docs/drivers/java/sync/current/
- **BSON Types**: https://www.mongodb.com/docs/manual/reference/bson-types/
- **Aggregation Pipeline**: https://www.mongodb.com/docs/manual/core/aggregation-pipeline/

---

## ✅ Checklist de Implementación

- [x] 8 Clases de modelo (Ubicacion, Valores, Alerta, SensorData, AlertLog, ProcessLog, Message)
- [x] MongoConnectionManager con singleton pattern
- [x] 4 DAOs con CRUD completo
- [x] Consultas específicas por DAO
- [x] Aggregation pipeline (promedios por ciudad)
- [x] MainMongo.java con flujo completo
- [x] Script de ejecución (run-mongo-module.bat)
- [x] Datos de muestra realistas (8 sensores, 6 alertas, 5 procesos, 6 mensajes)
- [x] Manejo de subdocumentos embebidos
- [x] Manejo de campos flexibles (Map)
- [x] Documentación completa

---

**Desarrollado para:** Proyecto Poliglota - Persistencia Políglota  
**Tecnologías:** MongoDB 4.11.0, Java 11, Maven  
**Fecha:** Enero 2025
