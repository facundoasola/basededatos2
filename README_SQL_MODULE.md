# Módulo SQL - Persistencia Poliglota

## 📋 Descripción

Este módulo implementa la persistencia SQL del proyecto de base de datos poliglota utilizando MySQL/DolphinDB con JDBC puro (sin frameworks).

## 🗂️ Estructura del Proyecto

```
src/main/java/com/dbtest/
├── model/                      # Clases de entidades
│   ├── Rol.java
│   ├── Usuario.java
│   ├── Sesion.java
│   ├── Factura.java
│   ├── Pago.java
│   ├── CuentaCorriente.java
│   ├── Proceso.java
│   ├── SolicitudProceso.java
│   └── HistorialEjecucion.java
├── dao/                        # Data Access Objects
│   ├── RolDAO.java
│   ├── UsuarioDAO.java
│   └── FacturaDAO.java
├── db/                         # Gestión de conexiones
│   └── SQLConnectionManager.java
└── MainSQL.java               # Programa principal

src/main/resources/
├── init_sql.sql               # Script SQL completo
└── application.properties     # Configuración
```

## 📊 Modelo de Datos

### Entidades Implementadas

1. **Rol**: Roles de usuario del sistema (ADMIN, USUARIO, OPERADOR, CLIENTE)
2. **Usuario**: Información de usuarios con rol, estado y credenciales
3. **Sesion**: Sesiones activas de usuarios con tokens y expiración
4. **Factura**: Facturas emitidas con estados (PENDIENTE, PAGADA, VENCIDA, CANCELADA)
5. **Pago**: Pagos realizados a facturas con diferentes métodos
6. **CuentaCorriente**: Cuentas con saldo y límite de crédito
7. **Proceso**: Definición de procesos ejecutables (BATCH, REAL_TIME, SCHEDULED)
8. **SolicitudProceso**: Solicitudes de ejecución con prioridad y estado
9. **HistorialEjecucion**: Logs de ejecución de procesos

### Relaciones

- Usuario ➡️ Rol (N:1)
- Sesion ➡️ Usuario (N:1)
- CuentaCorriente ➡️ Usuario (1:1)
- Factura ➡️ Usuario (N:1)
- Pago ➡️ Factura (N:1)
- SolicitudProceso ➡️ Proceso (N:1)
- SolicitudProceso ➡️ Usuario (N:1)
- HistorialEjecucion ➡️ SolicitudProceso (N:1)

## 🚀 Cómo Ejecutar

### Método 1: Script Batch (Recomendado)

```cmd
run-sql-module.bat
```

### Método 2: Maven

```cmd
mvn clean compile
mvn exec:java -Dexec.mainClass="com.dbtest.MainSQL"
```

### Método 3: Desde IDE

Ejecutar la clase `com.dbtest.MainSQL`

## 📝 Funcionalidades del Programa

El programa `MainSQL` ejecuta automáticamente:

1. ✅ **Verificación de conexión** a DolphinDB MySQL
2. ✅ **Creación de tablas** (con DROP IF EXISTS)
3. ✅ **Inserción de datos de ejemplo**
4. ✅ **Consultas de prueba**:
   - Listado de roles
   - Listado de usuarios
   - Listado de facturas
   - Facturas con usuario asociado (JOIN)

## 💾 Script SQL

El archivo `init_sql.sql` contiene:

- DROP TABLE IF EXISTS para todas las tablas
- CREATE TABLE con claves primarias y foráneas
- INSERT de datos de ejemplo (4 roles, 5 usuarios, 5 facturas)
- 4 consultas de prueba complejas con JOINs

### Ejecutar el script manualmente:

```bash
mysql -u root -p poliglota < src/main/resources/init_sql.sql
```

## 🔧 Configuración

Archivo: `src/main/resources/application.properties`

```properties
# SQL Configuration (DolphinDB MySQL)
sql.url=jdbc:mysql://localhost:3306/poliglota
sql.user=root
sql.password=Ruins12
```

## 📦 DAOs Disponibles

### RolDAO
- `createTable()` - Crea la tabla Rol
- `insertSampleData()` - Inserta 4 roles de ejemplo
- `getAll()` - Obtiene todos los roles
- `printAll()` - Imprime todos los roles por consola

### UsuarioDAO
- `createTable()` - Crea la tabla Usuario
- `insertSampleData()` - Inserta 5 usuarios de ejemplo
- `getAll()` - Obtiene todos los usuarios
- `printAll()` - Imprime todos los usuarios
- `findById(int id)` - Busca un usuario por ID

### FacturaDAO
- `createTable()` - Crea la tabla Factura
- `insertSampleData()` - Inserta 5 facturas de ejemplo
- `getAll()` - Obtiene todas las facturas
- `printAll()` - Imprime todas las facturas
- `getFacturasConUsuario()` - Obtiene facturas con JOIN a Usuario
- `printFacturasConUsuario()` - Imprime la consulta con JOIN

## 📊 Ejemplo de Salida

```
╔═══════════════════════════════════════════════════════════╗
║    MÓDULO SQL - PROYECTO PERSISTENCIA POLIGLOTA          ║
╚═══════════════════════════════════════════════════════════╝

>>> PASO 1: Verificando conexión a la base de datos...
✓ Configuración SQL cargada correctamente
✓ Conexión exitosa a: jdbc:mysql://localhost:3306/poliglota
✓ Usuario: root

>>> PASO 2: Creando estructura de tablas...
✓ Tabla Rol creada correctamente
✓ Tabla Usuario creada correctamente
✓ Tabla Factura creada correctamente

>>> PASO 3: Insertando datos de ejemplo...
✓ Datos de ejemplo insertados en Rol
✓ Datos de ejemplo insertados en Usuario
✓ Datos de ejemplo insertados en Factura

>>> PASO 4: Ejecutando consultas y mostrando resultados...

========== LISTADO DE USUARIOS ==========
Usuario{id=1, username='admin', email='admin@poliglota.com', ...}
Usuario{id=2, username='jperez', email='jperez@email.com', ...}
...

========== FACTURAS CON USUARIO ASOCIADO ==========
Factura: FACT-2025-001 | Usuario: Juan Pérez (jperez@email.com) | 
  Concepto: Servicio mensual de hosting | Monto: $1500,00 | Estado: PENDIENTE
...
```

## 🎯 Características Técnicas

✅ **JDBC puro** (sin frameworks)  
✅ **Conexión mediante HikariCP** (pool de conexiones)  
✅ **try-with-resources** para manejo seguro de recursos  
✅ **PreparedStatement** para prevenir SQL injection  
✅ **Manejo de excepciones** robusto  
✅ **Configuración desde properties** y variables de entorno  
✅ **Comentarios explicativos** en todo el código  
✅ **Nomenclatura consistente** con el modelo de datos  

## 📚 Clases Modelo

Todas las clases modelo incluyen:
- Atributos privados
- Constructor vacío y completo
- Getters y Setters
- `toString()` sobrescrito

Ejemplo de uso:

```java
UsuarioDAO usuarioDAO = new UsuarioDAO();
Usuario usuario = usuarioDAO.findById(1);
System.out.println(usuario);
// Usuario{id=1, username='admin', email='admin@poliglota.com', ...}
```

## 🔍 Consultas Disponibles

### Consulta Simple
```java
List<Usuario> usuarios = usuarioDAO.getAll();
```

### Consulta con JOIN
```java
List<String> facturas = facturaDAO.getFacturasConUsuario();
```

## ⚙️ Requisitos

- Java 11+
- Maven 3.6+
- MySQL 8 o DolphinDB MySQL
- Base de datos `poliglota` creada
- Dependencias (automáticas con Maven):
  - MySQL Connector/J 8.0.33
  - HikariCP 5.0.1

## 🐛 Troubleshooting

### Error: "Could not create connection"
- Verificar que MySQL/DolphinDB esté corriendo
- Verificar usuario y contraseña en `application.properties`
- Verificar que la base de datos `poliglota` exista

### Error: "Table doesn't exist"
- Ejecutar `MainSQL` para crear las tablas automáticamente
- O ejecutar el script `init_sql.sql` manualmente

### Error: "Foreign key constraint fails"
- Las tablas deben crearse en orden (Rol → Usuario → Factura)
- El programa `MainSQL` ya lo hace en el orden correcto

## 📈 Próximos Pasos

- [ ] Implementar DAOs para las entidades restantes (Sesion, Pago, etc.)
- [ ] Agregar métodos de actualización y eliminación
- [ ] Implementar transacciones
- [ ] Agregar validaciones de negocio
- [ ] Implementar paginación en consultas

## 👥 Datos de Ejemplo

### Roles
- ADMIN - Administrador del sistema
- USUARIO - Usuario regular
- OPERADOR - Operador de procesos
- CLIENTE - Cliente con acceso limitado

### Usuarios
- admin@poliglota.com (Administrador Sistema)
- jperez@email.com (Juan Pérez)
- mgarcia@email.com (María García)
- lrodriguez@email.com (Luis Rodríguez)
- asanchez@email.com (Ana Sánchez - Inactivo)

### Facturas
- 5 facturas de ejemplo con diferentes estados
- Montos entre $1,500 y $5,000
- Estados: PENDIENTE, PAGADA, VENCIDA

---

**Proyecto desarrollado para el trabajo práctico de Persistencia Poliglota**
