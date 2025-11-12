-- ============================================
-- Script de inicialización para módulo SQL
-- Proyecto: Persistencia Poliglota
-- Base de datos: MySQL 8
-- ============================================

-- Deshabilitar verificación de foreign keys temporalmente
SET FOREIGN_KEY_CHECKS = 0;

-- Eliminar tablas si existen (en orden inverso por dependencias)
DROP TABLE IF EXISTS HistorialEjecucion;
DROP TABLE IF EXISTS SolicitudProceso;
DROP TABLE IF EXISTS Proceso;
DROP TABLE IF EXISTS Pago;
DROP TABLE IF EXISTS movimiento_cuenta;
DROP TABLE IF EXISTS MovimientoCuenta;
DROP TABLE IF EXISTS Factura;
DROP TABLE IF EXISTS cuenta_corriente;
DROP TABLE IF EXISTS CuentaCorriente;
DROP TABLE IF EXISTS Sesion;
DROP TABLE IF EXISTS Usuario;
DROP TABLE IF EXISTS Rol;

-- Rehabilitar verificación de foreign keys
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- Crear tabla Rol
-- ============================================
CREATE TABLE Rol (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla Usuario
-- ============================================
CREATE TABLE Usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    rol_id INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso TIMESTAMP NULL,
    FOREIGN KEY (rol_id) REFERENCES Rol(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla Sesion
-- ============================================
CREATE TABLE Sesion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    fecha_inicio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion TIMESTAMP NOT NULL,
    activa BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla CuentaCorriente
-- ============================================
CREATE TABLE cuenta_corriente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL UNIQUE,
    saldo DECIMAL(10,2) DEFAULT 0.00,
    limite_credito DECIMAL(10,2) DEFAULT 0.00,
    fecha_apertura TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla Factura
-- ============================================
CREATE TABLE Factura (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    numero_factura VARCHAR(50) NOT NULL UNIQUE,
    concepto VARCHAR(255) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_emision TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_vencimiento DATE NOT NULL,
    estado ENUM('PENDIENTE', 'PAGADA', 'VENCIDA', 'CANCELADA') DEFAULT 'PENDIENTE',
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla MovimientoCuenta
-- ============================================
CREATE TABLE movimiento_cuenta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cuenta_corriente_id INT NOT NULL,
    tipo ENUM('ACREDITACION', 'DEBITO', 'TRANSFERENCIA') NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    saldo_anterior DECIMAL(10,2),
    saldo_nuevo DECIMAL(10,2),
    factura_id INT NULL,
    FOREIGN KEY (cuenta_corriente_id) REFERENCES cuenta_corriente(id),
    FOREIGN KEY (factura_id) REFERENCES Factura(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla Pago
-- ============================================
CREATE TABLE Pago (
    id INT AUTO_INCREMENT PRIMARY KEY,
    factura_id INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'CUENTA_CORRIENTE') NOT NULL,
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    comprobante VARCHAR(100),
    observaciones TEXT,
    FOREIGN KEY (factura_id) REFERENCES Factura(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla Proceso
-- ============================================
CREATE TABLE Proceso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    tipo ENUM('BATCH', 'REAL_TIME', 'SCHEDULED') NOT NULL,
    costo DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Costo de ejecución del proceso (0 = gratis)',
    comando VARCHAR(255) NOT NULL,
    parametros_defecto TEXT,
    tiempo_estimado_minutos INT DEFAULT 0,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla SolicitudProceso
-- ============================================
CREATE TABLE SolicitudProceso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    proceso_id INT NOT NULL,
    usuario_id INT NOT NULL,
    parametros TEXT,
    prioridad ENUM('BAJA', 'NORMAL', 'ALTA', 'CRITICA') DEFAULT 'NORMAL',
    estado ENUM('PENDIENTE', 'EN_PROCESO', 'COMPLETADO', 'ERROR', 'CANCELADO') DEFAULT 'PENDIENTE',
    fecha_solicitud TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_inicio TIMESTAMP NULL,
    fecha_fin TIMESTAMP NULL,
    FOREIGN KEY (proceso_id) REFERENCES Proceso(id),
    FOREIGN KEY (usuario_id) REFERENCES Usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Crear tabla HistorialEjecucion
-- ============================================
CREATE TABLE HistorialEjecucion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    solicitud_id INT NOT NULL,
    mensaje TEXT,
    tipo_log ENUM('INFO', 'WARNING', 'ERROR', 'DEBUG') DEFAULT 'INFO',
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (solicitud_id) REFERENCES SolicitudProceso(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Insertar datos de ejemplo
-- ============================================

-- Insertar roles
INSERT INTO Rol (nombre, descripcion) VALUES
('ADMIN', 'Administrador del sistema con acceso completo'),
('USUARIO', 'Usuario regular con permisos básicos'),
('OPERADOR', 'Operador de procesos y tareas'),
('CLIENT', 'Cliente externo que paga por consultas');

-- Insertar usuarios
INSERT INTO Usuario (username, email, password_hash, nombre_completo, rol_id, activo) VALUES
('admin', 'admin@poliglota.com', 'hash_admin_123', 'Administrador Sistema', 1, TRUE),
('jperez', 'jperez@email.com', 'hash_jperez_456', 'Juan Pérez', 2, TRUE),
('mgarcia', 'mgarcia@email.com', 'hash_mgarcia_789', 'María García', 3, TRUE),
('lrodriguez', 'lrodriguez@email.com', 'hash_lrodriguez_012', 'Luis Rodríguez', 4, TRUE),
('asanchez', 'asanchez@email.com', 'hash_asanchez_345', 'Ana Sánchez', 2, FALSE),
('cliente_rico', 'rico@clientes.com', 'hash_cliente_rico_rico123', 'Cliente Rico Test', 4, TRUE),
('cliente_credito', 'credito@clientes.com', 'hash_cliente_credito_credito123', 'Cliente Crédito Test', 4, TRUE),
('cliente', 'cliente@clientes.com', 'hash_cliente_cliente123', 'Cliente Básico Test', 4, TRUE);

-- Insertar sesiones
INSERT INTO Sesion (usuario_id, token, ip_address, user_agent, fecha_expiracion, activa) VALUES
(1, 'token_admin_abc123', '192.168.1.100', 'Mozilla/5.0', DATE_ADD(NOW(), INTERVAL 24 HOUR), TRUE),
(2, 'token_jperez_def456', '192.168.1.101', 'Chrome/120.0', DATE_ADD(NOW(), INTERVAL 12 HOUR), TRUE),
(3, 'token_mgarcia_ghi789', '192.168.1.102', 'Firefox/119.0', DATE_ADD(NOW(), INTERVAL 6 HOUR), FALSE);

-- Insertar cuentas corrientes
-- jperez (USUARIO normal): saldo positivo, no se le cobra
INSERT INTO cuenta_corriente (usuario_id, saldo, limite_credito) VALUES
(2, 5000.00, 10000.00),
-- mgarcia (OPERADOR): saldo positivo, no se le cobra
(3, 2500.00, 5000.00),
-- lrodriguez (CLIENTE normal): saldo medio
(4, 1000.00, 2000.00),
-- CLIENTE 1: RICO - Saldo $15,000 (puede pagar cualquier consulta sin problema)
(6, 15000.00, 20000.00),
-- CLIENTE 2: CON CRÉDITO - Saldo $300, límite $5,000 (necesita usar crédito para consultas caras)
(7, 300.00, 5000.00),
-- CLIENTE 3: BÁSICO - Saldo $50, límite $100 (será rechazado en consultas >$150)
(8, 50.00, 100.00);

-- Insertar facturas
INSERT INTO Factura (usuario_id, numero_factura, concepto, monto, fecha_vencimiento, estado) VALUES
(2, 'FACT-2025-001', 'Servicio mensual de hosting', 1500.00, '2025-12-15', 'PENDIENTE'),
(2, 'FACT-2025-002', 'Licencia de software anual', 5000.00, '2025-11-30', 'PAGADA');

-- Insertar pagos
INSERT INTO Pago (factura_id, monto, metodo_pago, comprobante, observaciones) VALUES
(2, 5000.00, 'TRANSFERENCIA', 'COMP-001-2025', 'Pago completo por transferencia bancaria'),
(1, 750.00, 'TARJETA', 'COMP-002-2025', 'Pago parcial con tarjeta de crédito');

-- Insertar procesos
-- Procesos GRATUITOS (para todos los usuarios)
INSERT INTO Proceso (nombre, descripcion, tipo, costo, comando, parametros_defecto, tiempo_estimado_minutos, activo) VALUES
('VerEstadisticasSensores', 'Consulta estadísticas básicas de sensores', 'REAL_TIME', 0.00, 'consulta_basica', '{}', 2, TRUE),
('ConsultarCacheRedis', 'Consulta datos en caché Redis', 'REAL_TIME', 0.00, 'redis_query', '{}', 1, TRUE),
('VerAlertasMongoDB', 'Visualiza alertas registradas en MongoDB', 'REAL_TIME', 0.00, 'mongo_alerts', '{}', 2, TRUE),

-- Procesos PAGOS (solo para clientes CLIENT con cobro automático)
('InformeMaxMinSensores', 'Genera informe de máximos y mínimos por sensor', 'BATCH', 500.00, 'report_maxmin', '{}', 10, TRUE),
('ConsultaRangoFechas', 'Consulta avanzada por rango de fechas', 'BATCH', 750.00, 'query_daterange', '{}', 15, TRUE),
('ReporteMensualizado', 'Reporte agregado por mes con análisis estadístico', 'BATCH', 1200.00, 'report_monthly', '{}', 30, TRUE),
('ReporteAnualizado', 'Reporte agregado anual con tendencias', 'BATCH', 1500.00, 'report_yearly', '{}', 45, TRUE),
('EstadisticasPaisZona', 'Estadísticas avanzadas por país y zona geográfica', 'BATCH', 1000.00, 'stats_geo', '{}', 20, TRUE),

-- Procesos ADMINISTRATIVOS (ejemplos adicionales)
('BackupDiario', 'Realiza backup completo de la base de datos', 'SCHEDULED', 0.00, 'mysqldump poliglota', '{"compress":"true"}', 45, TRUE),
('SincronizarDatos', 'Sincroniza datos entre bases de datos', 'REAL_TIME', 0.00, 'java -jar sync.jar', '{"target":"all"}', 5, TRUE);

-- Insertar solicitudes de proceso de ejemplo
INSERT INTO SolicitudProceso (proceso_id, usuario_id, parametros, prioridad, estado, fecha_inicio, fecha_fin) VALUES
-- Consultas gratuitas de usuarios internos
(1, 2, '{}', 'NORMAL', 'COMPLETADO', DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(2, 3, '{}', 'NORMAL', 'COMPLETADO', DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR)),
-- Proceso administrativo
(9, 1, '{"compress":"true","destination":"/backup"}', 'ALTA', 'COMPLETADO', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- Insertar historial de ejecución
INSERT INTO HistorialEjecucion (solicitud_id, mensaje, tipo_log) VALUES
(1, 'Proceso iniciado correctamente', 'INFO'),
(1, 'Procesando datos del mes 11/2025', 'INFO'),
(1, 'Reporte generado: reporte_2025_11.pdf', 'INFO'),
(1, 'Proceso completado exitosamente', 'INFO'),
(2, 'Proceso de facturas iniciado', 'INFO'),
(2, 'Procesando factura FACT-2025-001', 'INFO'),
(2, 'Advertencia: Factura próxima a vencer', 'WARNING'),
(3, 'Sincronización iniciada con MongoDB', 'INFO'),
(3, 'Error temporal de conexión, reintentando...', 'WARNING'),
(3, 'Conexión restablecida', 'INFO'),
(3, 'Sincronización completada: 1500 registros', 'INFO');

-- ============================================
-- Consultas de prueba
-- ============================================

-- Consulta 1: Listar facturas con usuario asociado
SELECT 
    f.numero_factura,
    f.concepto,
    f.monto,
    f.estado,
    f.fecha_vencimiento,
    u.nombre_completo AS usuario,
    u.email
FROM Factura f
INNER JOIN Usuario u ON f.usuario_id = u.id
ORDER BY f.fecha_emision DESC;

-- Consulta 2: Sesiones activas con información del usuario
SELECT 
    s.token,
    u.username,
    u.nombre_completo,
    r.nombre AS rol,
    s.ip_address,
    s.fecha_inicio,
    s.fecha_expiracion,
    TIMESTAMPDIFF(MINUTE, NOW(), s.fecha_expiracion) AS minutos_restantes
FROM Sesion s
INNER JOIN Usuario u ON s.usuario_id = u.id
INNER JOIN Rol r ON u.rol_id = r.id
WHERE s.activa = TRUE
ORDER BY s.fecha_inicio DESC;

-- Consulta 3: Estado de cuentas corrientes
SELECT 
    u.nombre_completo,
    u.email,
    cc.saldo,
    cc.limite_credito,
    (cc.limite_credito - cc.saldo) AS credito_disponible,
    CASE 
        WHEN cc.saldo < 0 THEN 'DEUDOR'
        WHEN cc.saldo = 0 THEN 'NEUTRAL'
        ELSE 'ACREEDOR'
    END AS estado_cuenta
FROM cuenta_corriente cc
INNER JOIN Usuario u ON cc.usuario_id = u.id
ORDER BY cc.saldo DESC;

-- Consulta 4: Resumen de procesos solicitados por usuario
SELECT 
    u.nombre_completo,
    p.nombre AS proceso,
    sp.estado,
    sp.prioridad,
    sp.fecha_solicitud,
    TIMESTAMPDIFF(MINUTE, sp.fecha_inicio, sp.fecha_fin) AS duracion_minutos
FROM SolicitudProceso sp
INNER JOIN Usuario u ON sp.usuario_id = u.id
INNER JOIN Proceso p ON sp.proceso_id = p.id
ORDER BY sp.fecha_solicitud DESC;
