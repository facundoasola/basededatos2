# RESUMEN COMPLETO DEL SISTEMA - FLUJO DE TRABAJO

## ¿Qué es este sistema?

Este es un sistema de gestión empresarial que integra múltiples módulos: autenticación de usuarios, monitoreo de sensores IoT, facturación, cuenta corriente, mensajería interna y gestión de procesos. La característica principal es que utiliza **cuatro bases de datos diferentes** (arquitectura poliglota), donde cada una está optimizada para un tipo específico de datos.

---

## Las Cuatro Bases de Datos y Su Propósito

### MySQL - El Corazón Financiero y de Usuarios

MySQL maneja todo lo que requiere transacciones seguras y consistencia absoluta. Es donde viven los datos críticos del negocio que no pueden perderse ni corromperse.

**¿Qué guarda?**
- Los usuarios del sistema con sus credenciales de acceso
- Los roles y permisos que definen quién puede hacer qué
- Las facturas emitidas automáticamente por el sistema de billing
- Las cuentas corrientes con saldos y límites de crédito
- El historial completo de movimientos financieros (cada peso que entra o sale)
- **La tabla Proceso:** Define las consultas disponibles con sus costos (billing)
- **La tabla SolicitudProceso:** Registra cada ejecución de un proceso pago (tracking)

**¿Por qué MySQL?**
Porque cuando se trata de dinero, necesitas garantías absolutas. MySQL asegura que si algo falla durante una operación financiera (como un corte de luz), no se pierde información ni queda a medias. Es como un libro contable digital infalible. Además, las relaciones entre Usuario → CuentaCorriente → Factura → MovimientoCuenta → SolicitudProceso → Proceso están perfectamente enlazadas con foreign keys que garantizan integridad referencial.

### MongoDB - El Almacén de Datos Masivos

MongoDB es donde se acumulan grandes volúmenes de información que no tienen una estructura fija y que crecen constantemente.

**¿Qué guarda?**
- Lecturas de sensores meteorológicos (temperatura, humedad) con su ubicación geográfica
- Logs de alertas cuando los sensores detectan valores críticos
- Mensajes internos entre usuarios del sistema

**¿Por qué MongoDB?**
Porque los sensores IoT generan miles de lecturas por día, y cada sensor puede tener datos ligeramente diferentes. MongoDB permite agregar nuevos campos sin problema y hacer búsquedas complejas como "dame todas las temperaturas máximas por ciudad" de forma muy eficiente. Es flexible y escalable.

### Redis - La Memoria de Acceso Rápido

Redis es como la memoria RAM del sistema: guarda información temporal que necesita ser consultada en milisegundos.

**¿Qué guarda?**
- Las sesiones de usuarios que están conectados en este momento
- Las últimas lecturas de los sensores (caché de 5 minutos)
- Una cola de alertas pendientes de procesar
- Un ranking de los procesos más ejecutados

**¿Por qué Redis?**
Porque cuando un usuario hace click en "ver sensores", no queremos esperar a que MongoDB busque en millones de registros. Redis tiene la información más reciente lista para servirse instantáneamente. Además, las sesiones expiran automáticamente después de 30 minutos de inactividad, sin que tengamos que programar limpieza manual.

### ObjectDB - El Grafo de Objetos Java

ObjectDB guarda objetos Java tal como están en memoria, con sus relaciones intactas.

**¿Qué guarda?**
- Definiciones de procesos del sistema (reportes, backups, análisis)
- El historial de ejecuciones de cada proceso
- Las relaciones bidireccionales entre procesos y sus ejecuciones

**¿Por qué ObjectDB?**
Porque cuando trabajas con objetos complejos en Java que tienen relaciones entre sí (un proceso tiene muchas ejecuciones, una ejecución pertenece a un proceso), ObjectDB los guarda tal cual sin necesidad de convertirlos a tablas. Es como congelar el estado del programa y poder retomarlo después.

---

## El Flujo de Trabajo Completo

### 1. Inicio de Sesión (Login)

**¿Qué pasa cuando un usuario se loguea?**

El sistema busca el usuario en MySQL, valida que la contraseña sea correcta y verifica su rol (ADMIN, USUARIO, OPERADOR o CLIENTE). Si todo está bien, crea una "sesión" en Redis que dice "este usuario está conectado y tiene estos permisos". Esta sesión dura 30 minutos desde la última actividad, después expira automáticamente.

**¿Para qué sirve esto?**
Para controlar quién está dentro del sistema y qué puede hacer. Cada vez que el usuario intenta realizar una acción, el sistema consulta Redis (ultra rápido) para verificar si sigue logueado y si tiene permiso para esa operación.

### 2. Monitoreo de Sensores IoT con Datos Históricos

**¿Cómo funcionan los sensores?**

Los sensores meteorológicos (físicos o simulados) envían lecturas de temperatura y humedad junto con su ubicación. El sistema cuenta con:

**Datos Históricos Precargados:**
- 100 sensores distribuidos en 20 ciudades de Latinoamérica
- Lecturas semanales desde el año 2000 hasta la actualidad (~130,000 registros)
- Variaciones estacionales realistas según hemisferio
- Datos de Argentina, Chile, Brasil, Perú, Colombia, Uruguay, Paraguay, México, Venezuela, Ecuador, Bolivia

**Cada lectura incluye:**
- ID del sensor (ej: SENSOR-001)
- Ubicación GPS (latitud, longitud, ciudad, país)
- Valores: temperatura (°C) y humedad (%)
- Fecha/hora exacta
- Estado del sensor (operativo/mantenimiento)
- Tipo de sensor (temperatura_exterior, estacion_meteorologica, etc.)
- Alertas generadas si aplica

**¿Qué pasa con las lecturas?**

Cuando llega una lectura nueva:
1. Se guarda en MongoDB (persistencia permanente)
2. Se cachea en Redis por 5 minutos (acceso rápido)
3. **Sistema de alertas automático** evalúa umbrales:
   - **Temperatura > 50°C**: Alerta CRÍTICA "temperatura_extrema" - Riesgo de daño a equipos
   - **Temperatura < -10°C**: Alerta CRÍTICA "congelamiento" - Riesgo de hielo
   - **Humedad > 90%**: Advertencia "humedad_alta" - Posible lluvia próximamente
4. Cada alerta se guarda en dos lugares:
   - Dentro del documento SensorData (alertas array)
   - En la colección AlertLog (para consultas históricas rápidas)
5. Las alertas se encolan en Redis para procesamiento inmediato

**¿Para qué sirve esto?**
Para:
- Monitorear en tiempo real condiciones climáticas en múltiples ubicaciones
- Analizar tendencias históricas de 25 años de datos
- Generar reportes comparativos entre ciudades, países y períodos
- Detectar anomalías climáticas automáticamente
- Ofrecer consultas avanzadas como "¿Cómo fue el clima en Buenos Aires en enero de 2010?"

### 3. Sistema de Facturación Automática y Cuenta Corriente

**¿Cómo funciona el sistema de cobros?**

El sistema tiene un módulo de **facturación automática** integrado con cuenta corriente. Los clientes tienen un saldo inicial y pueden ejecutar consultas avanzadas que tienen un costo. El sistema cobra automáticamente y registra todo el movimiento.

**Componentes del Sistema:**

**1. Tabla Proceso (MySQL):**
- Define las consultas/procesos disponibles con sus costos
- Ejemplo: "InformeMaxMinSensores" cuesta $500, "ReporteMensualizado" cuesta $1,200
- Incluye procesos gratuitos (costo $0.00) y pagos (costo > $0)

**2. Cuenta Corriente:**
- Cada usuario tiene una cuenta con:
  * **Saldo actual**: Dinero disponible
  * **Límite de crédito**: Cuánto puede deber como máximo
  * **Saldo efectivo** = saldo + límite_credito
- Ejemplo: Usuario con $300 y límite $5,000 puede gastar hasta $5,300

**3. Flujo de Cobro Automático:**

Cuando un usuario ejecuta una consulta paga (opciones 18-21):

1. **Verificación de costo**: El sistema consulta la tabla Proceso para obtener el costo exacto
2. **Evaluación financiera**:
   - Si `saldo >= costo`: Pago directo con saldo disponible ✅
   - Si `saldo < costo` pero `(saldo + límite) >= costo`: Usa crédito ⚠️
   - Si `saldo + límite < costo`: Rechazado ❌ (muestra cuánto falta)
3. **Generación de factura automática**:
   - Número único: FACT-2025-XXX
   - Estado: "PAGADA" (si pagó con saldo) o "PENDIENTE" (si usó crédito)
   - Concepto: Descripción del proceso ejecutado
4. **Registro de movimiento**:
   - Tipo: "débito"
   - Monto: Costo del proceso
   - Saldo anterior → Saldo nuevo
   - Referencia: ID de la factura
5. **Registro de ejecución**:
   - Se crea un registro en `SolicitudProceso` con estado "COMPLETADO"
   - Incluye: ID del proceso, ID del usuario, fecha/hora, parámetros usados
6. **Ejecución del proceso**: Si el cobro fue exitoso, se ejecuta la consulta

**4. Ejemplo Real:**

Usuario `cliente_rico` (saldo: $15,000) ejecuta "Consulta Rango Fechas" ($750):
```
[BILLING] Costo: $750.00
[OK] Saldo suficiente: $15,000.00
[FACTURA] FACT-2025-045 | Pagada
[CUENTA] $15,000 → $14,250
[SOLICITUD] ID: 12 | Estado: COMPLETADO
[EJECUTANDO] Consulta por rango de fechas...
```

Usuario `cliente_credito` (saldo: $300, límite: $5,000) ejecuta "Reporte Mensualizado" ($1,200):
```
[BILLING] Costo: $1,200.00
[WARNING] Usará crédito. Saldo actual: $300.00
[WARNING] Saldo después: -$900.00 (dentro del límite)
[FACTURA] FACT-2025-046 | Pendiente (crédito)
[CUENTA] $300 → -$900
[SOLICITUD] ID: 13 | Estado: COMPLETADO
[EJECUTANDO] Reporte mensualizado...
```

Usuario `cliente` (saldo: $50, límite: $100) ejecuta "Reporte Anualizado" ($1,500):
```
[BILLING] Costo: $1,500.00
[X] SALDO INSUFICIENTE
    Saldo disponible: $50.00
    Límite de crédito: $100.00
    Saldo efectivo: $150.00
    Necesita: $1,500.00
    Le faltan: $1,350.00
[X] Operación cancelada. No se generó factura.
```

**¿Para qué sirve esto?**
Para tener un sistema de billing completamente automatizado donde:
- Los clientes pagan automáticamente al ejecutar consultas
- Se registra cada operación con trazabilidad completa
- Los clientes con crédito pueden operar incluso sin saldo
- Se rechaza automáticamente si no hay fondos suficientes
- Todo queda documentado: factura + movimiento + solicitud

### 4. Cuenta Corriente

**¿Qué es la cuenta corriente?**

Cada usuario tiene una cuenta corriente asociada, que es como una cuenta bancaria dentro del sistema. Tiene un saldo actual y un límite de crédito (cuánto puede deber como máximo).

**Movimientos de cuenta:**

Cada vez que hay una operación financiera (pago de factura, transferencia, acreditación), se registra un movimiento que incluye:
- Tipo de operación (acreditación, débito, transferencia)
- Monto
- Concepto
- Saldo anterior y saldo nuevo
- Opcionalmente, la factura asociada

**¿Para qué sirve esto?**
Para que tanto el usuario como los administradores puedan ver el historial completo de operaciones. Es transparencia total: "el día X a la hora Y se acreditaron $Z por concepto W, y tu saldo pasó de A a B".

### 5. Mensajería Interna

**¿Cómo se comunican los usuarios?**

El sistema tiene un módulo de mensajería donde los usuarios pueden enviarse mensajes internos. Los mensajes se guardan en MongoDB (porque pueden ser muchos y tener contenido variable).

**Flujo de un mensaje:**

1. Usuario A quiere enviar un mensaje a Usuario B
2. El sistema valida en MySQL que ambos usuarios existen
3. Se crea un documento en MongoDB.Message con: de, para, contenido, fecha, leído/no leído
4. Usuario B puede consultar sus mensajes pendientes
5. Cuando lo lee, se marca como "leído"

**¿Para qué sirve esto?**
Para comunicación interna sin necesidad de emails externos. Todo queda registrado dentro del sistema y es fácil rastrear quién dijo qué y cuándo.

### 6. Gestión de Procesos y Tracking de Ejecuciones

**¿Qué son los procesos?**

Los procesos son consultas o tareas que el sistema puede ejecutar. Están definidos en **dos lugares diferentes**:

**A) Tabla Proceso (MySQL) - Para Billing:**
- Define procesos con costos para facturación automática
- Campos: id, nombre, descripcion, tipo, **costo**, comando, activo
- Ejemplos:
  * InformeMaxMinSensores: $500
  * ConsultaRangoFechas: $750
  * ReporteMensualizado: $1,200
  * ReporteAnualizado: $1,500
  * EstadisticasPaisZona: $1,000
  * VerEstadisticasSensores: $0 (gratis)
  * ConsultarCacheRedis: $0 (gratis)

**B) Procesos ObjectDB - Para Gestión Interna:**
- Procesos administrativos del sistema (backups, mantenimiento)
- Con relaciones bidireccionales a sus ejecuciones
- Usados por OPERADOR y ADMIN

**Flujo de ejecución de un proceso pago (MySQL):**

1. Usuario ejecuta una opción del menú (18-21)
2. Sistema llama a `cobrarConsultaAlCliente(nombreProceso)`
3. Busca el proceso en MySQL: `procesoDAO.findByNombre(nombreProceso)`
4. Evalúa si el cliente puede pagar (saldo + límite >= costo)
5. Si puede pagar:
   - Genera factura automática
   - Registra movimiento en cuenta corriente
   - **Crea SolicitudProceso** (tracking de ejecución):
     * procesoId: ID del proceso ejecutado
     * usuarioId: ID del cliente
     * estado: "COMPLETADO"
     * fechaSolicitud: Fecha/hora actual
     * fechaInicio: Fecha/hora actual
     * fechaFin: Fecha/hora actual
   - Ejecuta la consulta
6. Si no puede pagar: Rechaza y no crea ningún registro

**Tabla SolicitudProceso (MySQL):**

Registra cada ejecución de un proceso pago con:
- ID único de la solicitud
- Relación al proceso ejecutado (procesoId)
- Relación al usuario que lo ejecutó (usuarioId)
- Parámetros usados (JSON, por ejemplo: `{"ciudad": "Madrid", "fechaDesde": "2025-01-01"}`)
- Estado: COMPLETADO, PENDIENTE, EN_PROCESO, ERROR
- Prioridad: Alta, Media, Baja
- Fechas: solicitud, inicio, fin
- Duración calculada

**Historial de Procesos del Cliente (Opción 22):**

Los clientes pueden ver su historial personal:
```
┌─────────────── MIS PROCESOS EJECUTADOS ────────────────┐
│ Total de procesos ejecutados: 5                        │
└────────────────────────────────────────────────────────┘

ID  | PROCESO                    | ESTADO     | FECHA               | DURACIÓN
────┼────────────────────────────┼────────────┼─────────────────────┼──────────
45  | ConsultaRangoFechas        | COMPLETADO | 2025-11-12 14:23:15 | 0s
46  | ReporteMensualizado        | COMPLETADO | 2025-11-12 14:28:42 | 0s
47  | InformeMaxMinSensores      | COMPLETADO | 2025-11-12 15:10:08 | 0s
```

**Historial Global de Procesos (Opción 23 - Solo ADMIN):**

Los administradores ven todos los procesos de todos los usuarios:
```
┌─────────────── HISTORIAL GLOBAL DE PROCESOS ────────────────┐
│ Total de procesos ejecutados: 48                            │
└──────────────────────────────────────────────────────────────┘

ID  | USUARIO        | PROCESO                    | ESTADO     | PRIORIDAD | FECHA
────┼────────────────┼────────────────────────────┼────────────┼───────────┼──────────────
45  | cliente_rico   | ConsultaRangoFechas        | COMPLETADO | MEDIA     | 2025-11-12 14:23
46  | cliente_credito| ReporteMensualizado        | COMPLETADO | ALTA      | 2025-11-12 14:28
47  | cliente_rico   | InformeMaxMinSensores      | COMPLETADO | MEDIA     | 2025-11-12 15:10
48  | cliente        | ReporteAnualizado          | ERROR      | BAJA      | 2025-11-12 15:15

[STATS] Estadísticas:
   Completados: 45 (93.75%)
   Pendientes: 1 (2.08%)
   En proceso: 0 (0.00%)
   Errores: 2 (4.17%)
```

**¿Para qué sirve esto?**
Para tener **trazabilidad completa** de:
- Qué consultas ejecutó cada cliente
- Cuánto pagó por cada una (referencia a factura)
- Cuándo las ejecutó
- Si se completaron correctamente o tuvieron errores
- Estadísticas de uso del sistema
- Auditoría completa para reportes gerenciales

### 7. Caché y Optimización

**¿Cómo se evita consultar las bases pesadas todo el tiempo?**

Redis actúa como intermediario inteligente:

- **Lecturas de sensores**: La última lectura de cada sensor está en Redis por 5 minutos. Si consultas dos veces seguidas, la segunda es instantánea.

- **Sesiones**: Verificar si un usuario está logueado no requiere ir a MySQL, Redis lo responde en microsegundos.

- **Cola de alertas**: Las alertas críticas se encolan en Redis para procesamiento inmediato sin sobrecargar MongoDB.

- **Ranking de procesos**: En lugar de contar ejecuciones en ObjectDB cada vez, Redis mantiene un contador actualizado.

**¿Para qué sirve esto?**
Para que el sistema sea rápido. Las operaciones comunes (verificar sesión, ver sensores recientes) no tocan las bases de datos lentas. Solo cuando necesitas datos históricos o hacer escrituras críticas se accede a MySQL/MongoDB/ObjectDB.

### 8. Consultas en Línea por Rango de Fechas

**¿Cómo se consultan datos históricos de sensores?**

El sistema permite consultar lecturas de sensores filtrando por ubicación geográfica y período temporal. Puedes buscar datos de tres formas:

**Por Ciudad:**
- Seleccionas una ciudad específica (ej: "Madrid")
- Defines un rango de fechas (ej: del 01/11/2025 al 12/11/2025)
- El sistema muestra todas las lecturas en ese período con estadísticas

**Por País:**
- Seleccionas un país completo (ej: "España")
- Defines el rango de fechas
- Muestra lecturas de todas las ciudades de ese país

**Por Zona:**
- Defines múltiples ciudades como una zona (ej: "Madrid, Barcelona, Valencia")
- Defines el rango de fechas
- Agrupa todas las lecturas de esas ciudades

**¿Qué información muestra?**

Cada consulta devuelve:
- Tabla con todas las lecturas: SENSOR, CIUDAD, PAÍS, TEMPERATURA, HUMEDAD, FECHA/HORA
- Estadísticas del período:
  * Temperatura promedio
  * Humedad promedio
  * Temperatura máxima y mínima
- Total de lecturas encontradas

**¿Para qué sirve esto?**
Para analizar tendencias climáticas en ubicaciones específicas durante períodos determinados. Por ejemplo: "¿Qué temperaturas hubo en Madrid durante la primera quincena de noviembre?" o "¿Cuál fue la humedad promedio en toda España el mes pasado?"

### 9. Reportes Periódicos: Mensualizados y Anualizados

**¿Cómo se generan estadísticas por períodos?**

El sistema tiene procesos automáticos de agregación que calculan estadísticas agrupadas por tiempo.

**Reportes Mensuales (Opción 16 - $1,200):**

El usuario ingresa el nombre de una ciudad (ejemplo: "Buenos Aires"), y MongoDB agrupa automáticamente todas las lecturas históricas de esa ciudad por año y mes, calculando:
- Temperatura promedio del mes
- Temperatura máxima y mínima del mes
- Humedad promedio del mes
- Humedad máxima y mínima del mes
- Cantidad de lecturas registradas

Ejemplo de salida para "Buenos Aires":
```
Buenos Aires, Argentina - 2023/01: Temp promedio 26.5°C (máx 32.1°C, mín 21.2°C), 52 lecturas
Buenos Aires, Argentina - 2023/02: Temp promedio 25.8°C (máx 30.5°C, mín 20.5°C), 48 lecturas
Buenos Aires, Argentina - 2023/03: Temp promedio 22.3°C (máx 28.2°C, mín 16.8°C), 52 lecturas
...
```

**Reportes Anuales (Opción 17 - $1,500):**

Similar a los mensuales, el usuario ingresa una ciudad y MongoDB agrupa por año completo:
- Temperatura promedio anual
- Temperatura máxima y mínima del año
- Humedad promedio anual
- Humedad máxima y mínima del año
- Total de lecturas en el año

Ejemplo de salida para "Buenos Aires":
```
Buenos Aires, Argentina - 2020: Temp promedio 18.2°C (máx 38.5°C, mín -2.1°C), 624 lecturas
Buenos Aires, Argentina - 2021: Temp promedio 18.5°C (máx 39.2°C, mín -1.8°C), 624 lecturas
Buenos Aires, Argentina - 2022: Temp promedio 18.1°C (máx 37.8°C, mín -2.5°C), 624 lecturas
...
```

**Estadísticas por País (Opción 18 - $1,000):**

El usuario ingresa el nombre de un país (ejemplo: "Argentina") y opcionalmente un rango de fechas. MongoDB agrega todas las lecturas de todas las ciudades de ese país:
- Promedios, máximos y mínimos de temperatura y humedad
- Total de lecturas
- Cantidad de sensores activos
- Lista de IDs de sensores involucrados
- Ciudades del país incluidas en el análisis

Ejemplo:
```
[REPORT] Estadísticas para el país: Argentina
[PERIOD] Todos los datos históricos (2000-2025)

[STATS] TEMPERATURA:
  • Promedio: 18.7°C
  • Máxima:   42.3°C
  • Mínima:   -5.2°C

[STATS] HUMEDAD:
  • Promedio: 64.2%
  • Máxima:   94.5%
  • Mínima:   22.1%

[STATS] DATOS:
  • Total de lecturas: 50,000
  • Sensores activos: 40
  • Ciudades del país: Buenos Aires, Córdoba, Rosario, Mendoza, La Plata, Salta, Mar del Plata, Tucumán
```

**¿Para qué sirve esto?**
Para tener una visión macro de las condiciones climáticas. Por ejemplo:
- "¿Cómo evolucionó el clima en Buenos Aires mes a mes durante 2024?"
- "¿Cuál fue la temperatura promedio anual en Córdoba en los últimos 10 años?"
- "¿Cuántos sensores están activos en toda Argentina y cuáles son las condiciones promedio?"

Estos reportes se generan automáticamente usando **MongoDB aggregation pipelines**, que son muy eficientes para procesar millones de documentos y calcular estadísticas en segundos. El usuario solo necesita especificar la ciudad o el país que desea analizar.

---

## Conexiones Lógicas Entre Bases

### ¿Cómo se relacionan las bases si son diferentes?

Aunque las bases de datos son independientes, están conectadas a nivel lógico mediante referencias:

**Usuario (MySQL) ↔ Sesión (Redis)**
- La sesión en Redis tiene el userId y username del usuario de MySQL
- Cuando expira la sesión, no afecta al usuario en MySQL

**Usuario (MySQL) ↔ Mensaje (MongoDB)**
- Los campos "de" y "para" en MongoDB contienen usernames de MySQL
- Antes de enviar un mensaje, se valida que ambos usuarios existan

**SensorData (MongoDB) ↔ SensorReading (Redis)**
- Cada documento guardado en MongoDB se cachea en Redis
- El caché expira, pero el dato permanece en MongoDB

**Proceso (ObjectDB) ↔ ProcessRanking (Redis)**
- Cada vez que se ejecuta un proceso en ObjectDB, se incrementa su contador en Redis
- Redis tiene las estadísticas en tiempo real, ObjectDB tiene el detalle histórico

**Proceso (MySQL) ↔ SolicitudProceso (MySQL) ↔ Usuario (MySQL)**
- Cuando un usuario ejecuta una consulta paga:
  1. Se busca el proceso en tabla Proceso (para obtener costo)
  2. Se verifica la cuenta corriente del usuario
  3. Se crea una Factura automática
  4. Se registra un MovimientoCuenta (débito)
  5. Se crea un registro en SolicitudProceso (tracking)
- Todo en MySQL con foreign keys y transacciones ACID

**Factura (MySQL) ↔ CuentaCorriente (MySQL) ↔ MovimientoCuenta (MySQL) ↔ SolicitudProceso (MySQL)**
- Estas cuatro tablas forman el circuito financiero completo:
  * CuentaCorriente: Estado actual del saldo
  * Factura: Documento de cobro
  * MovimientoCuenta: Cada transacción registrada
  * SolicitudProceso: Qué proceso generó el cobro
- Todo en MySQL porque son operaciones financieras que requieren transacciones ACID y trazabilidad completa

---

## El Menú Principal y Sus 23 Opciones

El sistema se controla mediante un menú numerado que agrupa las operaciones por módulo:

### Gestión de Sesión (1-4)
- **[1] Iniciar Sesión:** Login con username/password, crea sesión en Redis (TTL: 30 min)
- **[2] Ver Mi Sesión Actual:** Muestra información de la sesión activa
- **[3] Ver Sesiones Activas:** (ADMIN) Lista todos los usuarios conectados
- **[4] Cerrar Sesión:** Logout, elimina sesión de Redis

### Sistema y Estado (5-8)
- **[5] Ver Estado de las 4 Bases de Datos:** Verifica conectividad de MySQL, MongoDB, Redis, ObjectDB
- **[6] Registrar Medición de Sensor:** (OPERADOR+) Inserta lectura en MongoDB, cachea en Redis, genera alertas automáticas
- **[7] Ver Estadísticas de Sensores:** (USUARIO+) Análisis estadístico de temperatura/humedad por sensor o global
- **[8] Consultar Caché de Redis:** (OPERADOR+) Ve todas las lecturas cacheadas (< 5 min)

### Gestión de Usuarios y Datos (9-13)
- **[9] Ver Usuarios del Sistema:** (ADMIN) Lista todos los usuarios de MySQL
- **[10] Ver Facturas:** (ADMIN/CLIENT) Muestra facturas propias o de todos
- **[11] Ver Mensajes:** (USUARIO+) Lee mensajes internos de MongoDB
- **[12] Ver Alertas:** (USUARIO+) Ve alertas críticas registradas en AlertLog
- **[13] Enviar Mensaje:** (USUARIO+) Envía mensaje interno a otro usuario o grupo

### Consultas Avanzadas con Billing Automático (14-18)
- **[14] Informe Max/Min Sensores:** (USUARIO+) **GRATIS** - Muestra temperaturas y humedades extremas por ubicación
- **[15] Consultar Sensores por Rango de Fechas:** (USUARIO+) **$750** - Filtra por ciudad/país/zona y período temporal
- **[16] Reporte Mensualizado por Ciudad:** (USUARIO+) **$1,200** - Solicita ciudad, muestra estadísticas mes a mes
- **[17] Reporte Anualizado por Ciudad:** (USUARIO+) **$1,500** - Solicita ciudad, muestra estadísticas año a año
- **[18] Estadísticas por País:** (USUARIO+) **$1,000** - Solicita país, análisis agregado con filtro opcional de fechas

### Historial de Procesos y Trazabilidad (19-20)
- **[19] Ver Mis Procesos Ejecutados:** (CLIENT) Historial personal de consultas ejecutadas con costos y fechas
- **[20] Historial Global de Procesos:** (ADMIN) Todos los procesos de todos los usuarios con estadísticas

### Salir (0)
- **[0] Salir:** Cierra el programa

---

## Ventajas de Esta Arquitectura

### Especialización
Cada base de datos hace lo que mejor sabe hacer: MySQL para transacciones, MongoDB para documentos masivos, Redis para velocidad, ObjectDB para objetos complejos.

### Escalabilidad
Si los sensores crecen exponencialmente, solo escala MongoDB. Si necesitas más velocidad en sesiones, solo escala Redis. No tienes que escalar todo el sistema.

### Resiliencia
Si MongoDB se cae, el módulo de facturación sigue funcionando. Si Redis se cae, puedes seguir consultando datos históricos (solo pierdes velocidad).

### Optimización de Costos
No pagas por capacidades que no necesitas. MySQL no necesita ser NoSQL, MongoDB no necesita ser transaccional, Redis no necesita persistencia permanente.

### Flexibilidad
Agregar un nuevo tipo de sensor no requiere modificar esquemas en MySQL. Agregar un nuevo campo a las facturas no afecta a MongoDB. Cada módulo evoluciona independientemente.

---

## ¿Cómo se Mantiene la Consistencia?

### Consistencia Eventual
Los datos en Redis pueden estar ligeramente desactualizados (máximo 5 minutos para sensores), pero eso es aceptable porque son lecturas en tiempo real, no críticas.

### Validación Cruzada
Antes de crear un mensaje en MongoDB, se valida en MySQL que los usuarios existan. Las referencias lógicas se verifican en el código de la aplicación.

### TTL Automático
Redis limpia automáticamente datos viejos: sesiones después de 30 minutos, lecturas de sensores después de 5 minutos. No hay garbage manual.

### Transacciones Donde Importan
Las operaciones financieras (pago de factura → actualizar cuenta → registrar movimiento) se hacen en MySQL dentro de transacciones, garantizando atomicidad.

---

## Arquitectura de Billing: Por Qué Todo en MySQL

### ¿Por qué Proceso y SolicitudProceso están en MySQL y no en ObjectDB?

Aunque ObjectDB es excelente para objetos complejos, decidimos poner el sistema de billing completo en MySQL por las siguientes razones estratégicas:

**1. Integridad Referencial con Transacciones Financieras:**

El flujo de cobro involucra múltiples tablas que deben actualizarse atómicamente:
```sql
BEGIN TRANSACTION;
  -- 1. Verificar saldo en CuentaCorriente
  -- 2. Crear Factura
  -- 3. Registrar MovimientoCuenta
  -- 4. Actualizar saldo en CuentaCorriente
  -- 5. Crear SolicitudProceso
COMMIT;
```

Si algo falla a mitad de camino (ej: se crea la factura pero falla el movimiento), MySQL hace **ROLLBACK** automático y no queda nada a medias. ObjectDB no garantiza este nivel de consistencia transaccional entre múltiples objetos.

**2. Relaciones con Foreign Keys:**

Las tablas están enlazadas con foreign keys:
- `SolicitudProceso.proceso_id` → `Proceso.id`
- `SolicitudProceso.usuario_id` → `Usuario.id`
- `MovimientoCuenta.cuenta_corriente_id` → `CuentaCorriente.id`
- `MovimientoCuenta.factura_id` → `Factura.id`
- `Factura.usuario_id` → `Usuario.id`

Esto garantiza que:
- No puedes crear una solicitud para un proceso inexistente
- No puedes eliminar un usuario que tiene facturas pendientes
- Los reportes de auditoría con JOINs son eficientes y confiables

**3. Consultas SQL Complejas para Reportes:**

Los administradores necesitan reportes como:
```sql
SELECT u.username, COUNT(*) as total_consultas, SUM(p.costo) as gasto_total
FROM SolicitudProceso sp
JOIN Usuario u ON sp.usuario_id = u.id
JOIN Proceso p ON sp.proceso_id = p.id
WHERE sp.estado = 'COMPLETADO'
GROUP BY u.username
ORDER BY gasto_total DESC;
```

Este tipo de consultas de agregación con JOINs son triviales en MySQL pero complejas en ObjectDB.

**4. Auditoría y Compliance:**

Los datos financieros requieren trazabilidad inmutable:
- Cada registro tiene timestamps automáticos
- Los logs de transacciones de MySQL permiten auditoría forense
- Se puede replicar a bases de datos de respaldo sin perder consistencia
- Los reportes contables deben ser reproducibles exactamente

**5. Escalabilidad Horizontal:**

Si el sistema crece y necesitas sharding (dividir datos entre múltiples servidores):
- MySQL tiene estrategias maduras de sharding por usuario_id
- Los procesos y sus costos son datos de configuración (pocos cambios, muchas lecturas)
- Las solicitudes crecen linealmente con el uso, fáciles de particionar por fecha

### ¿Cuándo usamos ObjectDB entonces?

ObjectDB se reserva para:
- Procesos administrativos internos (backups, mantenimiento)
- Cuando la estructura de objetos es compleja y cambia frecuentemente
- Cuando la relación bidireccional entre objetos es fundamental (Proceso ↔ Ejecución)
- Cuando NO involucra dinero ni requiere ACID estricto

### Resultado: Lo Mejor de Dos Mundos

- **MySQL:** Maneja todo el ciclo financiero con garantías ACID
- **ObjectDB:** Maneja la gestión de procesos administrativos con flexibilidad OOP
- **MongoDB:** Almacena los resultados de las consultas (datos masivos de sensores)
- **Redis:** Cachea para velocidad

Cada base hace lo que mejor sabe hacer, y el código de aplicación coordina todo el flujo.

---

## Resumen Final

Este sistema es una demostración práctica de cómo diferentes tecnologías de bases de datos pueden trabajar juntas para crear una solución completa. No hay una "base de datos perfecta" que haga todo bien, por eso se combinan cuatro:

- **MySQL** es el guardián de los datos críticos y el motor financiero completo
- **MongoDB** es el contenedor de datos masivos y flexibles (25 años de datos históricos)
- **Redis** es el acelerador que hace todo más rápido (sesiones, caché, colas)
- **ObjectDB** es el puente natural entre Java y persistencia para gestión administrativa

Cada módulo del sistema (usuarios, sensores, facturas, procesos, mensajes) está diseñado para usar la base de datos más adecuada, y las conexiones lógicas entre ellas permiten que todo funcione como un sistema unificado a pesar de la diversidad tecnológica.

### Novedades del Sistema Actual:

1. **Sistema de Billing Automático:** Los clientes pagan automáticamente al ejecutar consultas, con soporte para crédito
2. **Tracking Completo:** Cada consulta ejecutada queda registrada en SolicitudProceso con trazabilidad total
3. **Datos Históricos:** 25 años de datos de sensores (2000-2025) en 20 ciudades de Latinoamérica (~130,000 lecturas semanales)
4. **Sistema de Alertas Inteligente:** 
   - Temperatura > 50°C: Alerta crítica de temperatura extrema
   - Temperatura < -10°C: Alerta crítica de congelamiento
   - Humedad > 90%: Advertencia de posible lluvia
   - Registro automático en AlertLog para historial
5. **Reportes Avanzados Personalizados:** 
   - Consultas por rango de fechas con filtros por ciudad/país
   - Reportes mensualizados por ciudad (solicita nombre de ciudad)
   - Reportes anualizados por ciudad (solicita nombre de ciudad)
   - Estadísticas agregadas por país (solicita nombre de país)
6. **Historial de Procesos:** Los clientes ven su historial personal, los admins ven el historial global con estadísticas
7. **Menú Simplificado:** 20 opciones optimizadas, eliminando funciones redundantes de ObjectDB

El resultado es un sistema robusto, escalable, rápido y flexible que puede crecer en cualquier dirección sin que una parte bloquee a las demás, con un módulo financiero completo, sistema de alertas automático y trazabilidad total de operaciones.
