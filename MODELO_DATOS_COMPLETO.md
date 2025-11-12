# MODELO DE DATOS COMPLETO - ARQUITECTURA POLIGLOTA

## 📊 Visión General del Sistema

Este sistema implementa una **arquitectura de persistencia poliglota** que utiliza 4 bases de datos diferentes, cada una optimizada para casos de uso específicos:

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        SISTEMA POLIGLOTA DB2                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  MySQL (ACID)          MongoDB (NoSQL)      Redis (Cache)    ObjectDB (OOP)│
│  ┌──────────┐          ┌──────────┐         ┌──────────┐    ┌──────────┐  │
│  │ Usuario  │          │ Sensor   │         │ Session  │    │ Proceso  │  │
│  │ Rol      │────┬────▶│ Data     │────┬───▶│ Data     │    │ Ejecucion│  │
│  │ Factura  │    │     │ AlertLog │    │    │ Sensor   │    └──────────┘  │
│  │ CuentaCte│    │     │ Message  │    │    │ Reading  │                  │
│  │ Movimto  │    │     └──────────┘    │    │ Alert    │                  │
│  └──────────┘    │                     │    │ Process  │                  │
│                  │                     │    │ Metric   │                  │
│                  └─────────────────────┘    └──────────┘                  │
│                     Conexiones Lógicas                                     │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 🗄️ BASE DE DATOS 1: MySQL (DolphinDB) - Transacciones ACID

### Propósito
Gestión de **datos transaccionales críticos** que requieren integridad referencial y consistencia ACID:
- Sistema de autenticación y autorización
- Facturación y control financiero
- Cuenta corriente y movimientos contables

---

### 📋 TABLA: `Rol`

**Descripción**: Define los roles del sistema con sus permisos asociados.

```sql
CREATE TABLE Rol (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(50) NOT NULL UNIQUE,
    descripcion         VARCHAR(255),
    fecha_creacion      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Datos de ejemplo:**
```
ID  | NOMBRE    | DESCRIPCION
----+-----------+------------------------------------------
1   | ADMIN     | Administrador del sistema con acceso completo
2   | USUARIO   | Usuario regular con permisos básicos
3   | OPERADOR  | Operador de procesos y tareas
4   | CLIENTE   | Cliente con acceso limitado
```

**Conexiones:**
- → `Usuario` (1:N) - Un rol tiene muchos usuarios

---

### 👤 TABLA: `Usuario`

**Descripción**: Información de usuarios del sistema con autenticación y datos personales.

```sql
CREATE TABLE Usuario (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    username            VARCHAR(50) NOT NULL UNIQUE,
    email               VARCHAR(100) NOT NULL,
    password_hash       VARCHAR(255) NOT NULL,
    nombre_completo     VARCHAR(100),
    rol_id              INT NOT NULL,
    activo              BOOLEAN DEFAULT TRUE,
    fecha_registro      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultima_conexion     TIMESTAMP NULL,
    FOREIGN KEY (rol_id) REFERENCES Rol(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Datos de ejemplo:**
```
ID | USERNAME | EMAIL              | ROL_ID | ACTIVO | NOMBRE
---+----------+--------------------+--------+--------+----------------------
1  | admin    | admin@system.com   | 1      | 1      | Administrador Sistema
2  | jperez   | jperez@company.com | 3      | 1      | Juan Pérez
3  | mlopez   | mlopez@company.com | 2      | 1      | María López
4  | cliente1 | cliente@test.com   | 4      | 1      | Cliente Test
```

**Conexiones:**
- ← `Rol` (N:1) - Usuario pertenece a un rol
- → `Factura` (1:N) - Un usuario tiene muchas facturas
- → `CuentaCorriente` (1:1) - Un usuario tiene una cuenta corriente
- ⟷ `Redis.SessionData` (Lógica) - Sesiones activas del usuario
- ⟷ `MongoDB.Message` (Lógica) - Mensajes enviados/recibidos

---

### 💰 TABLA: `Factura`

**Descripción**: Facturas emitidas a usuarios con control de estados y vencimientos.

```sql
CREATE TABLE Factura (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id          INT NOT NULL,
    numero_factura      VARCHAR(50) NOT NULL UNIQUE,
    concepto            VARCHAR(255) NOT NULL,
    monto               DECIMAL(10,2) NOT NULL,
    fecha_emision       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_vencimiento   DATE NOT NULL,
    estado              ENUM('PENDIENTE', 'PAGADA', 'VENCIDA', 'CANCELADA') DEFAULT 'PENDIENTE',
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Datos de ejemplo:**
```
ID | USUARIO_ID | NUMERO         | CONCEPTO                  | MONTO    | ESTADO
---+------------+----------------+---------------------------+----------+-----------
1  | 2          | FACT-2025-001  | Servicio mensual hosting  | 1500.00  | PENDIENTE
2  | 2          | FACT-2025-002  | Licencia software anual   | 5000.00  | PAGADA
3  | 3          | FACT-2025-003  | Consultoría técnica       | 3500.00  | PENDIENTE
4  | 4          | FACT-2025-004  | Mantenimiento preventivo  | 2000.00  | VENCIDA
5  | 4          | FACT-2025-005  | Soporte técnico premium   | 1800.00  | PENDIENTE
```

**Conexiones:**
- ← `Usuario` (N:1) - Factura pertenece a un usuario
- → `MovimientoCuenta` (1:N) - Una factura puede generar movimientos

---

### 🏦 TABLA: `CuentaCorriente`

**Descripción**: Cuenta corriente de cada usuario con saldo y límite de crédito.

```sql
CREATE TABLE CuentaCorriente (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id          INT NOT NULL UNIQUE,
    saldo               DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    limite_credito      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    fecha_apertura      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Datos de ejemplo:**
```
ID | USUARIO_ID | SALDO     | LIMITE_CREDITO | FECHA_APERTURA
---+------------+-----------+----------------+-------------------
1  | 1          | 5000.00   | 10000.00       | 2025-01-15 10:00:00
2  | 2          | 2500.50   | 5000.00        | 2025-02-20 14:30:00
3  | 3          | 7200.00   | 15000.00       | 2025-03-10 09:15:00
4  | 4          | 0.00      | 1000.00        | 2025-04-05 11:45:00
```

**Conexiones:**
- ← `Usuario` (1:1) - Cuenta corriente de un usuario
- → `MovimientoCuenta` (1:N) - Una cuenta tiene muchos movimientos

---

### 💸 TABLA: `MovimientoCuenta`

**Descripción**: Registro de todas las transacciones de cuenta corriente (auditoría completa).

```sql
CREATE TABLE MovimientoCuenta (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    cuenta_id           INT NOT NULL,
    tipo                ENUM('ACREDITACION', 'DEBITO', 'TRANSFERENCIA') NOT NULL,
    monto               DECIMAL(12,2) NOT NULL,
    concepto            VARCHAR(255) NOT NULL,
    fecha               TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    saldo_anterior      DECIMAL(12,2),
    saldo_nuevo         DECIMAL(12,2),
    factura_id          INT NULL,
    FOREIGN KEY (cuenta_id) REFERENCES CuentaCorriente(id),
    FOREIGN KEY (factura_id) REFERENCES Factura(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

**Ejemplo de movimientos:**
```
ID | CUENTA_ID | TIPO          | MONTO    | CONCEPTO                    | SALDO_ANTERIOR | SALDO_NUEVO
---+-----------+---------------+----------+-----------------------------+----------------+-------------
1  | 1         | ACREDITACION  | 5000.00  | Pago factura FACT-2025-002  | 0.00           | 5000.00
2  | 2         | ACREDITACION  | 1500.00  | Pago factura FACT-2025-001  | 1000.50        | 2500.50
3  | 3         | DEBITO        | 800.00   | Transferencia saliente      | 8000.00        | 7200.00
```

**Conexiones:**
- ← `CuentaCorriente` (N:1) - Movimiento pertenece a una cuenta
- ← `Factura` (N:1 opcional) - Puede estar asociado a una factura

---

## 📡 BASE DE DATOS 2: MongoDB - Datos Masivos y Flexibles

### Propósito
Gestión de **grandes volúmenes de datos** con esquema flexible:
- Lecturas de sensores IoT con ubicación geográfica
- Logs de alertas en tiempo real
- Sistema de mensajería interna

---

### 🌡️ COLECCIÓN: `sensordata`

**Descripción**: Datos de sensores meteorológicos con ubicación, valores y alertas.

```javascript
{
    _id: ObjectId("..."),
    sensorId: "SENSOR-001",
    tipo: "temperatura_exterior",
    ubicacion: {
        longitud: -3.7038,
        latitud: 40.4168,
        ciudad: "Madrid",
        pais: "España"
    },
    fechaHora: ISODate("2025-11-12T10:30:00Z"),
    valores: {
        temperatura: 42.5,
        humedad: 15.0
    },
    estadoSensor: "operativo",
    alertas: [
        {
            tipo: "temperatura_alta",
            mensaje: "Temperatura excede límite máximo",
            fecha: ISODate("2025-11-12T10:30:00Z"),
            severidad: "crítica"
        }
    ]
}
```

**Documentos de ejemplo:**
```
SENSOR_ID   | CIUDAD          | PAIS      | TEMP  | HUMEDAD | ESTADO
------------+-----------------+-----------+-------+---------+-------------
SENSOR-001  | Madrid          | España    | 42.5  | 15.0    | operativo
SENSOR-002  | Barcelona       | España    | 28.3  | 85.0    | operativo
SENSOR-003  | Sevilla         | España    | 35.2  | 25.0    | operativo
SENSOR-004  | Valencia        | España    | 41.0  | 20.0    | operativo
SENSOR-005  | Bilbao          | España    | 18.5  | 70.0    | mantenimiento
SENSOR-006  | Buenos Aires    | Argentina | 43.0  | 18.0    | operativo
SENSOR-007  | Lima            | Perú      | 22.0  | 78.0    | operativo
SENSOR-008  | Ciudad de México| México    | 32.5  | 30.0    | operativo
```

**Índices:**
```javascript
db.sensordata.createIndex({ sensorId: 1 })
db.sensordata.createIndex({ "ubicacion.ciudad": 1 })
db.sensordata.createIndex({ fechaHora: -1 })
db.sensordata.createIndex({ "alertas.severidad": 1 })
```

**Consultas agregadas implementadas:**
- `getMaxMinCombinadoDetallado()`: Valores extremos por ciudad con fecha y sensor
- `getPromedioTemperaturaPorCiudad()`: Temperatura promedio por ciudad
- `findAlertasCriticas()`: Alertas con severidad crítica

**Conexiones:**
- ⟷ `Redis.SensorReading` (Lógica) - Caché de últimas lecturas (TTL: 5min)
- ⟷ `Redis.Alert` (Lógica) - Cola de alertas en tiempo real

---

### 📋 COLECCIÓN: `alertlog`

**Descripción**: Registro histórico de alertas del sistema.

```javascript
{
    _id: ObjectId("..."),
    sensorId: "SENSOR-001",
    tipoAlerta: "temperatura_critica",
    descripcion: "Temperatura supera los 40°C",
    severidad: "alta",
    timestamp: ISODate("2025-11-12T10:30:00Z"),
    estado: "activa",
    ubicacion: {
        ciudad: "Madrid",
        pais: "España"
    }
}
```

**Conexiones:**
- ⟷ `SensorData` (Lógica) - Alertas generadas por sensores

---

### 💬 COLECCIÓN: `message`

**Descripción**: Sistema de mensajería interna entre usuarios.

```javascript
{
    _id: ObjectId("..."),
    de: "jperez",                    // username de Usuario (MySQL)
    para: "mlopez",                  // username de Usuario (MySQL)
    contenido: "Revisión de reporte mensual",
    fechaEnvio: ISODate("2025-11-12T14:20:00Z"),
    leido: false,
    prioridad: "normal"
}
```

**Conexiones:**
- ⟷ `MySQL.Usuario` (Lógica) - Los campos `de` y `para` referencian usernames

---

## ⚡ BASE DE DATOS 3: Redis - Caché y Datos Temporales

### Propósito
**Almacenamiento en memoria** para acceso ultra-rápido (<1ms):
- Sesiones de usuario activas
- Caché de lecturas recientes de sensores
- Cola de alertas en tiempo real
- Ranking de procesos más ejecutados

---

### 🔑 ESTRUCTURA: `session:{userId}` (Hash)

**Descripción**: Sesiones activas de usuarios con TTL de 30 minutos.

```
Key: session:1
Type: Hash
TTL: 1800 segundos (30 minutos)

Fields:
┌──────────────┬────────────────────────────────┐
│ Field        │ Value                          │
├──────────────┼────────────────────────────────┤
│ userId       │ 1                              │
│ username     │ admin                          │
│ rol          │ ADMIN                          │
│ loginTime    │ 2025-11-12T10:00:00            │
│ lastAccess   │ 2025-11-12T10:25:30            │
│ ipAddress    │ 192.168.1.100                  │
└──────────────┴────────────────────────────────┘
```

**Operaciones:**
- `saveSession()`: Guarda sesión con expiración
- `getSession(userId)`: Recupera sesión activa
- `updateSessionAccess()`: Renueva TTL
- `deleteSession()`: Cierre de sesión (logout)
- `getAllActiveSessions()`: Lista todas las sesiones

**Conexiones:**
- ⟷ `MySQL.Usuario` (Lógica) - userId y username referencian Usuario

---

### 🌡️ ESTRUCTURA: `sensor:{sensorId}:lastReading` (String JSON)

**Descripción**: Caché de últimas lecturas de sensores con TTL de 5 minutos.

```
Key: sensor:SENSOR-001:lastReading
Type: String (JSON)
TTL: 300 segundos (5 minutos)

Value:
{
    "sensorId": "SENSOR-001",
    "temperatura": 42.5,
    "humedad": 15.0,
    "ciudad": "Madrid",
    "timestamp": "2025-11-12T10:30:00",
    "estadoSensor": "operativo"
}
```

**Operaciones:**
- `cacheSensorReading()`: Almacena lectura
- `getCachedSensorReading()`: Recupera del caché
- `getAllCachedReadings()`: Todas las lecturas cacheadas
- `invalidateSensorCache()`: Elimina del caché

**Conexiones:**
- ⟷ `MongoDB.SensorData` (Lógica) - Caché de documentos SensorData

---

### 🚨 ESTRUCTURA: `alertsQueue` (List)

**Descripción**: Cola FIFO de alertas pendientes de procesamiento.

```
Key: alertsQueue
Type: List (LPUSH/RPOP para FIFO)

Elements:
[0] {"sensorId":"SENSOR-001","tipo":"temp_alta","severidad":"crítica","timestamp":"..."}
[1] {"sensorId":"SENSOR-004","tipo":"humedad_baja","severidad":"media","timestamp":"..."}
[2] {"sensorId":"SENSOR-006","tipo":"fallo_sensor","severidad":"alta","timestamp":"..."}
```

**Operaciones:**
- `enqueueAlert()`: Agrega alerta al inicio (LPUSH)
- `dequeueAlert()`: Extrae del final (RPOP)
- `dequeueAlertBlocking()`: Extrae con espera (BRPOP)
- `peekAllAlerts()`: Ver sin extraer
- `clearAlertsQueue()`: Limpiar cola

**Conexiones:**
- ⟷ `MongoDB.SensorData` (Lógica) - Alertas originadas de sensores

---

### 📊 ESTRUCTURA: `processRanking` (Sorted Set)

**Descripción**: Ranking de procesos por número de ejecuciones.

```
Key: processRanking
Type: Sorted Set (ZSET)

Members (score = número de ejecuciones):
┌───────────────────┬────────┐
│ Member            │ Score  │
├───────────────────┼────────┤
│ REPORTE           │ 1250   │
│ BACKUP            │ 892    │
│ EXPORTACION       │ 634    │
│ ANALISIS          │ 421    │
│ LIMPIEZA          │ 198    │
└───────────────────┴────────┘
```

**Operaciones:**
- `incrementProcessCount()`: Incrementa contador
- `getProcessRanking()`: Ranking completo descendente
- `getTopProcesses(N)`: Top N procesos
- `getProcessCount()`: Obtener contador específico

**Conexiones:**
- ⟷ `ObjectDB.Proceso` (Lógica) - Métricas de procesos ObjectDB

---

## 🎯 BASE DE DATOS 4: ObjectDB - Grafo de Objetos

### Propósito
**Persistencia orientada a objetos** con relaciones bidireccionales:
- Gestión de procesos con historial
- Relaciones complejas entre objetos
- Navegación de grafo de ejecuciones

---

### 📦 ENTIDAD: `Proceso`

**Descripción**: Definición de procesos del sistema con relación bidireccional a ejecuciones.

```java
@Entity
public class Proceso {
    @Id @GeneratedValue
    private Long idProceso;
    
    private String nombre;
    private String descripcion;
    private String tipoProceso;  // REPORTE, EXPORTACION, LIMPIEZA, BACKUP, ANALISIS
    private Double costo;
    private Boolean activo;
    private Date fechaCreacion;
    
    @OneToMany(mappedBy = "proceso", cascade = CascadeType.ALL)
    private List<Ejecucion> ejecuciones = new ArrayList<>();
    
    // Método calculado
    public int getTotalEjecuciones() {
        return ejecuciones.size();
    }
}
```

**Instancias de ejemplo:**
```
ID | NOMBRE                          | TIPO        | COSTO   | ACTIVO | EJECUCIONES
---+---------------------------------+-------------+---------+--------+-------------
1  | Reporte Mensual de Ventas       | REPORTE     | 250.00  | true   | 1250
2  | Backup Incremental Diario       | BACKUP      | 150.00  | true   | 892
3  | Exportación de Datos Masivos    | EXPORTACION | 500.00  | true   | 634
4  | Análisis de Tendencias          | ANALISIS    | 800.00  | true   | 421
5  | Limpieza de Datos Antiguos      | LIMPIEZA    | 100.00  | true   | 198
```

**Conexiones:**
- → `Ejecucion` (1:N bidireccional) - Un proceso tiene muchas ejecuciones
- ⟷ `Redis.processRanking` (Lógica) - Métricas de popularidad

---

### ⚙️ ENTIDAD: `Ejecucion`

**Descripción**: Historial de ejecuciones de procesos con resultados.

```java
@Entity
public class Ejecucion {
    @Id @GeneratedValue
    private Long idEjecucion;
    
    @ManyToOne
    private Proceso proceso;  // Relación bidireccional
    
    private Date fechaInicio;
    private Date fechaFin;
    private String estado;      // COMPLETADO, ERROR, EN_PROCESO
    private String resultado;   // Descripción del resultado
    private Integer registrosProcesados;
    private String mensajeError;
    
    // Método calculado
    public Long getDuracionMs() {
        if (fechaInicio != null && fechaFin != null) {
            return fechaFin.getTime() - fechaInicio.getTime();
        }
        return null;
    }
}
```

**Instancias de ejemplo:**
```
ID  | PROCESO_ID | FECHA_INICIO        | FECHA_FIN           | ESTADO     | REGISTROS
----+------------+---------------------+---------------------+------------+-----------
1   | 1          | 2025-11-01 08:00:00 | 2025-11-01 08:15:23 | COMPLETADO | 15000
2   | 1          | 2025-11-02 08:00:00 | 2025-11-02 08:14:58 | COMPLETADO | 14800
3   | 2          | 2025-11-12 02:00:00 | 2025-11-12 02:45:12 | COMPLETADO | 250000
4   | 3          | 2025-11-10 14:00:00 | 2025-11-10 15:20:30 | ERROR      | 0
5   | 4          | 2025-11-11 10:00:00 | 2025-11-11 12:35:45 | COMPLETADO | 50000
```

**Conexiones:**
- ← `Proceso` (N:1 bidireccional) - Ejecución pertenece a un proceso

---

## 🔗 MAPA COMPLETO DE CONEXIONES LÓGICAS

### Flujo 1: Autenticación y Sesión
```
[Usuario LOGIN] 
    ↓ (MySQL)
[Validar credenciales en Usuario]
    ↓
[Crear SessionData en Redis]
    ↓ (TTL: 30min)
[Usuario trabaja con sesión activa]
    ↓
[LOGOUT o expiración]
    ↓
[Eliminar SessionData de Redis]
```

### Flujo 2: Registro y Caché de Sensor
```
[Sensor físico envía datos]
    ↓
[Insertar en MongoDB.SensorData]
    ├─→ [Cachear en Redis.SensorReading] (TTL: 5min)
    └─→ [Si hay alerta crítica]
            ↓
        [Enqueue en Redis.alertsQueue]
            ↓
        [Insertar en MongoDB.AlertLog]
```

### Flujo 3: Facturación y Pago
```
[ADMIN crea Factura]
    ↓ (MySQL)
[INSERT en Factura con estado PENDIENTE]
    ↓
[Usuario consulta facturas pendientes]
    ↓
[Usuario registra pago]
    ↓
[UPDATE Factura.estado = 'PAGADA']
    ├─→ [Acreditar en CuentaCorriente]
    └─→ [INSERT en MovimientoCuenta (ACREDITACION)]
```

### Flujo 4: Ejecución de Proceso
```
[Usuario crea Proceso]
    ↓ (ObjectDB)
[PERSIST Proceso]
    ↓
[Ejecutar proceso]
    ↓
[PERSIST Ejecucion con relación a Proceso]
    ├─→ [Actualizar lista ejecuciones del Proceso]
    └─→ [Incrementar Redis.processRanking]
```

### Flujo 5: Mensajería Interna
```
[Usuario A envía mensaje a Usuario B]
    ↓ (MySQL: validar usuarios)
[Obtener usernames de ambos usuarios]
    ↓ (MongoDB)
[INSERT en Message]
    ↓
[Usuario B consulta mensajes]
    ↓
[FIND mensajes donde para = 'usuarioB']
    ↓
[Marcar como leído]
```

---

## 📊 DIAGRAMA DE RELACIONES INTER-BASES

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           RELACIONES ENTRE BASES DE DATOS                       │
└─────────────────────────────────────────────────────────────────────────────────┘

MySQL                         MongoDB                    Redis                ObjectDB
┌──────────┐                  ┌──────────┐              ┌──────────┐         ┌──────────┐
│ Usuario  │──username───────▶│ Message  │              │ Session  │         │ Proceso  │
│   └─id   │─────────────────▶│  de/para │◀──userId────│  Data    │         │          │
└──────────┘                  └──────────┘              └──────────┘         └──────────┘
     │                             │                          │                    │
     │                             │                          │                    │
     ├───usuario_id────┐           │                          │                    │
     │                 │           │                          │                    │
┌────▼─────┐      ┌───▼──────┐   │                          │               ┌────▼──────┐
│ Factura  │      │  Cuenta  │   │                          │               │ Ejecucion │
│          │      │ Corriente│   │                          │               │           │
└──────────┘      └──────────┘   │                          │               └───────────┘
     │                 │          │                          │                    │
     │                 │          │                          │                    │
     └────factura_id───┼──────────┼──────────────────────────┼────tipoProceso────┤
                       │          │                          │                    │
                  ┌────▼──────┐   │                     ┌────▼────────┐      ┌────▼────────┐
                  │Movimiento │   │                     │   Sensor    │      │  Process    │
                  │  Cuenta   │   │                     │  Reading    │      │  Ranking    │
                  └───────────┘   │                     │  (caché)    │      │   (ZSET)    │
                                  │                     └─────────────┘      └─────────────┘
                             ┌────▼──────┐                   ▲
                             │ Sensor    │───sensorId────────┘
                             │   Data    │
                             └───────────┘
                                  │
                                  │
                             ┌────▼──────┐
                             │ AlertLog  │
                             └───────────┘
                                  │
                                  │
                             ┌────▼──────┐
                             │  Alert    │
                             │  Queue    │
                             └───────────┘
```

---

## 🎯 CASOS DE USO Y BASES INVOLUCRADAS

| Caso de Uso                          | MySQL | MongoDB | Redis | ObjectDB | Descripción                                    |
|--------------------------------------|-------|---------|-------|----------|------------------------------------------------|
| Login de usuario                     | ✓     |         | ✓     |          | Valida en MySQL, crea sesión en Redis         |
| Registrar lectura de sensor          |       | ✓       | ✓     |          | Persiste en MongoDB, cachea en Redis           |
| Ver sesiones activas                 | ✓     |         | ✓     |          | Lista Redis, enriquece con datos MySQL         |
| Informe Max/Min sensores             |       | ✓       |       |          | Agregaciones MongoDB por ciudad                |
| Crear factura (ADMIN)                | ✓     |         |       |          | INSERT en MySQL con validación de usuario      |
| Registrar pago de factura            | ✓     |         |       |          | UPDATE Factura + CuentaCorriente + Movimiento |
| Consultar caché de sensores          |       |         | ✓     |          | Lectura ultra-rápida desde Redis               |
| Crear proceso                        |       |         |       | ✓        | Persiste en ObjectDB                           |
| Ejecutar proceso                     |       |         | ✓     | ✓        | Crea Ejecucion (ObjectDB) + ranking (Redis)    |
| Ver historial de ejecuciones         |       |         |       | ✓        | Navega grafo de objetos Proceso↔Ejecucion     |
| Enviar mensaje interno               | ✓     | ✓       |       |          | Valida usuarios MySQL, persiste en MongoDB     |
| Ver facturas pendientes              | ✓     |         |       |          | Query JOIN Usuario-Factura en MySQL           |
| Dashboard global (opción 5)          | ✓     | ✓       | ✓     | ✓        | Lee contadores de todas las bases              |
| **Consultas por rango de fechas**    |       | **✓**   |       |          | **Filtro ciudad/país/zona + fechas**           |
| **Reportes mensualizados**           |       | **✓**   |       |          | **Agregación MongoDB por mes**                 |
| **Reportes anualizados**             |       | **✓**   |       |          | **Agregación MongoDB por año**                 |
| **Estadísticas por país/zona**       |       | **✓**   |       |          | **Agregación con filtros opcionales**          |

---

## 📈 VENTAJAS DE LA ARQUITECTURA POLIGLOTA

### ✅ Por Base de Datos

**MySQL:**
- Transacciones ACID para datos financieros críticos
- Integridad referencial con FOREIGN KEYs
- Consultas JOIN complejas eficientes
- Backup y recovery estándar

**MongoDB:**
- Esquema flexible para datos IoT variables
- Indexación geoespacial (ubicación de sensores)
- Agregaciones potentes (pipelines)
- Escalabilidad horizontal para grandes volúmenes

**Redis:**
- Latencia <1ms para sesiones y caché
- TTL automático (expiración de datos)
- Estructuras de datos especializadas (Hash, List, ZSET)
- Pub/Sub para alertas en tiempo real

**ObjectDB:**
- Persistencia nativa de objetos Java
- Navegación natural de relaciones bidireccionales
- Sin impedancia objeto-relacional (ORM overhead)
- Consultas JPA estándar

---

## 🔧 CONFIGURACIÓN Y CONEXIONES

### application.properties
```properties
# MySQL
db.url=jdbc:mysql://localhost:3306/poliglota_db
db.user=root
db.password=admin

# MongoDB
mongodb.uri=mongodb://localhost:27017
mongodb.database=poliglota_mongo

# Redis/Memurai
redis.host=localhost
redis.port=6379

# ObjectDB
objectdb.procesos.path=data/objectdb/procesos.odb
```

---

## 📝 CONCLUSIÓN

Este modelo de datos poliglota optimiza cada tipo de persistencia:

1. **MySQL** → Datos transaccionales con ACID
2. **MongoDB** → Grandes volúmenes con esquema flexible  
3. **Redis** → Acceso ultra-rápido con TTL
4. **ObjectDB** → Grafos de objetos con navegación natural

Las **conexiones lógicas** entre bases permiten:
- Enriquecer datos cruzando referencias (userId, sensorId, username)
- Mantener caché sincronizado con datos persistentes
- Distribuir carga según naturaleza de operaciones
- Escalar independientemente cada componente

**Total de entidades:** 13 (5 MySQL + 3 MongoDB + 4 Redis + 2 ObjectDB)  
**Total de relaciones físicas:** 8 (en MySQL y ObjectDB)  
**Total de relaciones lógicas:** 12+ (entre todas las bases)
