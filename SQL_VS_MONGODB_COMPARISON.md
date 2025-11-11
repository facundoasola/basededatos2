# 🔄 Comparación: Módulo SQL vs Módulo MongoDB

## 📊 Visión General

Este documento compara los dos módulos principales del proyecto Poliglota, mostrando cómo diferentes tipos de bases de datos resuelven diferentes tipos de problemas.

---

## 🎯 Casos de Uso

### 🐬 Módulo SQL (DolphinDB MySQL)
**Propósito**: Gestión de datos estructurados y transaccionales

**Casos de uso:**
- Sistema de usuarios y roles (autenticación/autorización)
- Gestión de facturas y pagos (contabilidad)
- Control de cuentas corrientes (finanzas)
- Seguimiento de procesos y solicitudes (workflow)

**Por qué SQL:**
- ✅ Relaciones complejas entre entidades (Foreign Keys)
- ✅ Integridad referencial (CASCADE, RESTRICT)
- ✅ Transacciones ACID
- ✅ Consultas con JOINs complejos
- ✅ Esquema fijo y bien definido

---

### 🍃 Módulo MongoDB
**Propósito**: Gestión de datos semi-estructurados y dinámicos

**Casos de uso:**
- Sensores meteorológicos con lecturas variables
- Alertas y logs con estructura flexible
- Mensajería interna (privada/grupal)
- Logs de procesos con parámetros dinámicos

**Por qué MongoDB:**
- ✅ Estructura flexible (sin esquema rígido)
- ✅ Subdocumentos embebidos (ubicación, valores)
- ✅ Arrays de subdocumentos (alertas[])
- ✅ Campos dinámicos (Map<String, Object>)
- ✅ Escalabilidad horizontal

---

## 🏗️ Arquitectura de Datos

### SQL: Modelo Relacional Normalizado

```
┌─────────┐      ┌─────────┐      ┌──────────┐
│   Rol   │──┐   │ Usuario │──┬──►│  Sesion  │
└─────────┘  │   └─────────┘  │   └──────────┘
             │        │        │
             └────────┤        ├──►┌──────────────────┐
                      │        │   │    Factura       │
                      │        │   └──────────────────┘
                      │        │            │
                      │        └──►┌────────▼─────────┐
                      │            │      Pago        │
                      │            └──────────────────┘
                      │
                      └──►┌──────────────────┐
                          │ CuentaCorriente  │
                          └──────────────────┘
```

**Características:**
- **9 tablas relacionadas** con Foreign Keys
- **Normalización**: Sin duplicación de datos
- **JOINs**: Consultas que cruzan múltiples tablas
- **Integridad**: Constraints y validaciones a nivel DB

**Ejemplo de consulta SQL:**
```sql
SELECT f.*, u.nombre AS usuario_nombre
FROM Factura f
INNER JOIN Usuario u ON f.usuario_id = u.id
WHERE f.estado = 'pendiente';
```

---

### MongoDB: Modelo de Documentos con Embebidos

```
┌─────────────────────────────────────────────┐
│              SensorData                     │
│  {                                          │
│    _id: ObjectId,                           │
│    sensorId: "SENSOR-001",                  │
│    ubicacion: {           ← Embebido        │
│      latitud: 40.4168,                      │
│      ciudad: "Madrid"                       │
│    },                                       │
│    valores: {             ← Embebido        │
│      temperatura: 42.5,                     │
│      humedad: 15.0                          │
│    },                                       │
│    alertas: [             ← Array embebido  │
│      {                                      │
│        tipo: "temperatura_alta",            │
│        nivel: "crítica"                     │
│      }                                      │
│    ]                                        │
│  }                                          │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│              AlertLog                       │
│  (Colección separada para historial)        │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│              ProcessLog                     │
│  {                                          │
│    parametros: { ... },   ← Map flexible    │
│    resultado: { ... }     ← Map flexible    │
│  }                                          │
└─────────────────────────────────────────────┘
```

**Características:**
- **4 colecciones independientes**
- **Subdocumentos embebidos** (ubicacion, valores, alerta)
- **Arrays de subdocumentos** (alertas[])
- **Estructura flexible**: Map<String, Object>
- **Sin JOINs**: Datos relacionados embebidos

**Ejemplo de consulta MongoDB:**
```javascript
// Query en subdocumento embebido
db.sensordata.find({ "alertas.nivel": "crítica" })

// Aggregation pipeline
db.sensordata.aggregate([
  { $group: { 
      _id: "$ubicacion.ciudad",
      avgTemp: { $avg: "$valores.temperatura" }
  }}
])
```

---

## 📝 Comparación de Código

### Ejemplo 1: Definición de Entidades

#### SQL: Factura.java
```java
public class Factura {
    private Integer id;            // Primary Key
    private Integer usuarioId;     // Foreign Key
    private Date fechaEmision;
    private Double montoTotal;
    private String estado;         // pendiente, pagada, anulada
    
    // Relación: pertenece a Usuario
    // En SQL: JOIN con tabla Usuario
}
```

#### MongoDB: SensorData.java
```java
public class SensorData {
    private ObjectId id;
    private String sensorId;
    private Ubicacion ubicacion;   // Subdocumento embebido
    private Valores valores;       // Subdocumento embebido
    private List<Alerta> alertas;  // Array de subdocumentos
    
    // No hay Foreign Keys
    // Todos los datos relacionados están embebidos
}
```

---

### Ejemplo 2: Inserción de Datos

#### SQL: FacturaDAO.java
```java
public void insert(Factura factura) {
    String sql = "INSERT INTO Factura (usuario_id, fecha_emision, " +
                 "monto_total, estado) VALUES (?, ?, ?, ?)";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, factura.getUsuarioId());
        stmt.setDate(2, new java.sql.Date(factura.getFechaEmision().getTime()));
        stmt.setDouble(3, factura.getMontoTotal());
        stmt.setString(4, factura.getEstado());
        stmt.executeUpdate();
    }
}
```

#### MongoDB: SensorDataDAO.java
```java
public void insert(SensorData sensorData) {
    // Conversión POJO → Document (incluye subdocumentos)
    Document doc = new Document("_id", sensorData.getId())
        .append("sensorId", sensorData.getSensorId())
        .append("ubicacion", new Document()
            .append("latitud", sensorData.getUbicacion().getLatitud())
            .append("ciudad", sensorData.getUbicacion().getCiudad()))
        .append("valores", new Document()
            .append("temperatura", sensorData.getValores().getTemperatura())
            .append("humedad", sensorData.getValores().getHumedad()));
    
    collection.insertOne(doc);
}
```

---

### Ejemplo 3: Consultas Complejas

#### SQL: JOIN entre Facturas y Usuarios
```java
String sql = "SELECT f.*, u.nombre, u.email " +
             "FROM Factura f " +
             "INNER JOIN Usuario u ON f.usuario_id = u.id " +
             "WHERE f.estado = ?";

PreparedStatement stmt = connection.prepareStatement(sql);
stmt.setString(1, "pendiente");
ResultSet rs = stmt.executeQuery();
```

**Ventaja SQL**: Datos normalizados, sin duplicación

---

#### MongoDB: Aggregation Pipeline
```java
List<Document> pipeline = Arrays.asList(
    new Document("$group", new Document("_id", "$ubicacion.ciudad")
        .append("avgTemp", new Document("$avg", "$valores.temperatura")))
);

for (Document doc : collection.aggregate(pipeline)) {
    String ciudad = doc.getString("_id");
    Double avgTemp = doc.getDouble("avgTemp");
    System.out.println(ciudad + ": " + avgTemp + "°C");
}
```

**Ventaja MongoDB**: Consultas en subdocumentos sin JOINs

---

## ⚖️ Comparación de Características

| Característica | SQL (MySQL) | MongoDB |
|----------------|-------------|---------|
| **Modelo de datos** | Relacional (tablas) | Documentos (JSON-like) |
| **Esquema** | Rígido (DDL requerido) | Flexible (schema-less) |
| **Relaciones** | Foreign Keys + JOINs | Embebidos o referencias |
| **Transacciones** | ACID completo | ACID (desde v4.0) |
| **Consultas** | SQL (SELECT, JOIN) | MongoDB Query Language |
| **Indexación** | B-Tree indexes | B-Tree + índices complejos |
| **Escalabilidad** | Vertical (principalmente) | Horizontal (sharding) |
| **Integridad** | Constraints a nivel DB | Validación a nivel app |
| **Subdocumentos** | ❌ No soportado | ✅ Nativo |
| **Arrays** | ❌ Requiere tabla JOIN | ✅ Nativo |
| **Campos dinámicos** | ❌ Esquema fijo | ✅ Map/Document flexible |

---

## 📊 Comparación de Rendimiento

### SQL: Cuándo es más rápido
✅ **Consultas con JOINs complejos** (optimizer SQL optimiza bien)  
✅ **Agregaciones en grandes volúmenes** (índices B-Tree)  
✅ **Actualizaciones atómicas** (row-level locking)  
✅ **Conteo rápido** (COUNT(*) optimizado)  

**Ejemplo**: Contar facturas por usuario
```sql
SELECT usuario_id, COUNT(*) 
FROM Factura 
GROUP BY usuario_id;
```

---

### MongoDB: Cuándo es más rápido
✅ **Lecturas de documentos completos** (sin JOINs)  
✅ **Inserciones masivas** (sin validación de FK)  
✅ **Consultas en arrays embebidos** (índices en arrays)  
✅ **Escalabilidad horizontal** (sharding automático)  

**Ejemplo**: Sensores con alertas críticas
```javascript
db.sensordata.find({ "alertas.nivel": "crítica" })
```

---

## 🎨 Diseño de Datos: Cuándo usar cada uno

### Usa SQL cuando:
- ✅ Los datos tienen **relaciones claras y consistentes**
- ✅ Necesitas **integridad referencial estricta**
- ✅ Las transacciones **ACID son críticas** (banca, finanzas)
- ✅ Requieres **JOINs frecuentes entre múltiples tablas**
- ✅ El esquema es **estable y bien definido**
- ✅ Necesitas **reportes complejos con agregaciones**

**Ejemplos**: Sistemas ERP, CRM, contabilidad, inventarios

---

### Usa MongoDB cuando:
- ✅ Los datos son **semi-estructurados o variables**
- ✅ Necesitas **flexibilidad de esquema**
- ✅ Los datos se leen **como un todo** (sin JOINs)
- ✅ Requieres **escalabilidad horizontal**
- ✅ Tienes **arrays o subdocumentos naturales**
- ✅ Logs, eventos, o datos de **series temporales**

**Ejemplos**: IoT, logs, sensores, catálogos, perfiles de usuario

---

## 🔄 Persistencia Políglota en Acción

**El proyecto Poliglota demuestra que ambas tecnologías son complementarias:**

```
┌──────────────────────────────────────────────────────┐
│         Aplicación Poliglota Persistence             │
├──────────────────────────────────────────────────────┤
│                                                      │
│  ┌─────────────────┐         ┌──────────────────┐  │
│  │   SQL Module    │         │  MongoDB Module  │  │
│  ├─────────────────┤         ├──────────────────┤  │
│  │ • Usuarios      │         │ • Sensores       │  │
│  │ • Roles         │         │ • Alertas        │  │
│  │ • Facturas      │         │ • Logs           │  │
│  │ • Pagos         │         │ • Mensajes       │  │
│  │ • Procesos      │         │ • Datos IoT      │  │
│  └─────────────────┘         └──────────────────┘  │
│         ▲                             ▲             │
│         │                             │             │
│         └─────────┬───────────────────┘             │
│                   │                                 │
│            ┌──────▼──────┐                          │
│            │   Capa de   │                          │
│            │  Aplicación │                          │
│            └─────────────┘                          │
└──────────────────────────────────────────────────────┘
```

**Estrategia:**
- **SQL**: Datos críticos, transaccionales, con relaciones estrictas
- **MongoDB**: Datos dinámicos, logs, métricas, datos semi-estructurados
- **Redis**: Caché, sesiones, datos efímeros (próximo módulo)
- **ObjectDB**: Persistencia de objetos Java (próximo módulo)

---

## 📈 Resumen de Diferencias Clave

| Aspecto | SQL Module | MongoDB Module |
|---------|------------|----------------|
| **Líneas de código** | ~1,700 líneas | ~1,800 líneas |
| **Clases de modelo** | 9 clases | 8 clases (4 subdocumentos + 4 docs) |
| **DAOs** | 3 DAOs | 4 DAOs |
| **Tablas/Colecciones** | 9 tablas | 4 colecciones |
| **Relaciones** | Foreign Keys | Embebidos + referencias |
| **Script SQL** | init_sql.sql (240 líneas) | No requiere script |
| **Datos de muestra** | 20+ registros | 25 documentos |
| **Aggregations** | GROUP BY en SQL | Aggregation Pipeline |
| **Subdocumentos** | No aplicable | 3 tipos (Ubicacion, Valores, Alerta) |

---

## 🎯 Conclusión

**Ambos módulos son igualmente robustos**, pero resuelven problemas diferentes:

### 🐬 SQL Excel en:
- Integridad de datos
- Transacciones complejas
- Consultas relacionales

### 🍃 MongoDB Excel en:
- Flexibilidad de esquema
- Subdocumentos embebidos
- Escalabilidad horizontal

**La verdadera potencia está en usar ambas** según el caso de uso específico, que es precisamente lo que demuestra este proyecto de **Persistencia Políglota**.

---

**Proyecto**: Poliglota Persistence - Base de Datos 2  
**Autor**: Asistente IA  
**Fecha**: Noviembre 2025
