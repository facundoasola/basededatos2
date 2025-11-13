package com.dbtest;

// DAOs
import com.dbtest.dao.UsuarioDAO;
import com.dbtest.dao.FacturaDAO;
import com.dbtest.dao.CuentaCorrienteDAO;
import com.dbtest.dao.MovimientoCuentaDAO;
import com.dbtest.dao.PermissionManager;
import com.dbtest.dao.mongo.*;
import com.dbtest.dao.objectdb.*;
import com.dbtest.dao.redis.RedisManager;

// DB Managers
import com.dbtest.db.*;

// Models
import com.dbtest.model.*;
import com.dbtest.model.mongo.*;
import com.dbtest.model.redis.*;

// MongoDB & Redis
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import redis.clients.jedis.Jedis;

// Standard Java
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Terminal Interactiva - Sistema Poliglota
 * Demuestra integración de MySQL, MongoDB, Redis y ObjectDB
 * Incluye sistema de autenticación y control de permisos por rol
 */
public class MainPoliglota {
    
    private static Scanner scanner = new Scanner(System.in);
    
    // ========== CONTROL DE SESIÓN ==========
    private static Usuario usuarioActual = null;
    private static String rolActual = null;
    
    // ========== ARQUITECTURA POLIGLOTA ==========
    
    // DAOs SQL (Transacciones ACID)
    private static UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static FacturaDAO facturaDAO = new FacturaDAO();
    private static CuentaCorrienteDAO cuentaCorrienteDAO = new CuentaCorrienteDAO();
    private static MovimientoCuentaDAO movimientoCuentaDAO = new MovimientoCuentaDAO();
    
    // DAOs MongoDB (Datos masivos)
    private static SensorDataDAO sensorDataDAO = new SensorDataDAO();
    private static AlertLogDAO alertLogDAO = new AlertLogDAO();
    private static MessageDAO messageDAO = new MessageDAO();
    
    // DAOs MySQL para Procesos
    private static com.dbtest.dao.ProcesoDAO procesoDAOMySQL = new com.dbtest.dao.ProcesoDAO();
    private static com.dbtest.dao.SolicitudProcesoDAO solicitudProcesoDAO = new com.dbtest.dao.SolicitudProcesoDAO();
    
    // DAOs ObjectDB (Grafo de objetos)
    private static com.dbtest.dao.objectdb.ProcesoDAO procesoDAOObjectDB = new com.dbtest.dao.objectdb.ProcesoDAO();
    private static EjecucionDAO ejecucionDAO = new EjecucionDAO();

    public static void main(String[] args) {
        mostrarBanner();
        
        boolean continuar = true;
        while (continuar) {
            try {
                continuar = menuPrincipal();
            } catch (Exception e) {
                System.err.println("\n[X] Error: " + e.getMessage());
                System.out.println("\nPresione ENTER para continuar...");
                scanner.nextLine();
            }
        }
        
        System.out.println("\n>> Hasta luego!");
        scanner.close();
    }
    
    private static void mostrarBanner() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║   ▓▓  SISTEMA DE GESTIÓN DE SENSORES - POLIGLOTA  ▓▓         ║");
        System.out.println("║                                                               ║");
        System.out.println("║   MySQL (ACID) | MongoDB (Masivo) | Redis (Cache) | ObjectDB ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝\n");
    }
    
    private static boolean menuPrincipal() {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│           MENÚ PRINCIPAL - DEMO POLIGLOTA           │");
        
        // Mostrar usuario actual si hay sesión activa
        if (usuarioActual != null) {
            System.out.println("│   [#] Usuario: " + usuarioActual.getUsername() + " | [*] Rol: " + rolActual);
        } else {
            System.out.println("│   [!] Sin sesión activa - Use opción 1 para login  │");
        }
        
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("══ GESTIÓN DE SESIÓN");
        System.out.println("  [1]  Iniciar Sesión");
        System.out.println("  [2]  Ver Mi Sesión Actual");
        System.out.println("  [3]  Ver Sesiones Activas (ADMIN)");
        System.out.println("  [4]  Cerrar Sesión");
        System.out.println();
        System.out.println("══ SISTEMA");
        System.out.println("  [5]  Ver Estado de las 4 Bases de Datos");
        System.out.println("  [6]  Registrar Medición de Sensor (OPERADOR+)");
        System.out.println("  [7]  Ver Estadísticas de Sensores (USUARIO+)");
        System.out.println("  [8]  Consultar Caché de Redis (OPERADOR+)");
        System.out.println("  [9]  Ver Usuarios del Sistema (ADMIN)");
        System.out.println("  [10] Ver Facturas (ADMIN/CLIENTE)");
        System.out.println("  [11] Ver Mensajes (USUARIO+)");
        System.out.println("  [12] Ver Alertas (USUARIO+)");
        System.out.println("  [13] Enviar Mensaje (USUARIO+)");
        System.out.println("  [14] Informe Max/Min Sensores (USUARIO+)");
        System.out.println();
        System.out.println("══ CONSULTAS Y REPORTES AVANZADOS");
        System.out.println("  [15] Consultar Sensores por Rango de Fechas ($750)");
        System.out.println("  [16] Reporte Mensualizado por Ciudad ($1,200)");
        System.out.println("  [17] Reporte Anualizado por Ciudad ($1,500)");
        System.out.println("  [18] Estadísticas por País ($1,000)");
        System.out.println();
        System.out.println("══ HISTORIAL DE PROCESOS");
        System.out.println("  [19] Ver Mis Procesos Ejecutados (CLIENT)");
        System.out.println("  [20] Historial Global de Procesos (ADMIN)");
        System.out.println();
        System.out.println("══ GESTIÓN FINANCIERA");
        System.out.println("  [21] Saldos - Agregar/Consultar (CLIENT)");
        System.out.println("  [0]  Salir");
        System.out.println();
        System.out.print("Seleccione una opción (0-21): ");
        
        int opcion = leerEntero();
        
        switch (opcion) {
            case 1:
                iniciarSesion();
                break;
            case 2:
                verSesionActual();
                break;
            case 3:
                verSesionesActivas();
                break;
            case 4:
                cerrarSesion();
                break;
            case 5:
                ejecutarConPermiso(PermissionManager.VER_ESTADO_SISTEMA, MainPoliglota::verEstadoSistema);
                break;
            case 6:
                ejecutarConPermiso(PermissionManager.REGISTRAR_MEDICION, MainPoliglota::registrarMedicion);
                break;
            case 7:
                ejecutarConPermiso(PermissionManager.VER_ESTADISTICAS_SENSORES, MainPoliglota::verEstadisticasSensores);
                break;
            case 8:
                ejecutarConPermiso(PermissionManager.CONSULTAR_CACHE_REDIS, MainPoliglota::consultarCacheRedis);
                break;
            case 9:
                ejecutarConPermiso(PermissionManager.VER_USUARIOS, MainPoliglota::verUsuariosMySQL);
                break;
            case 10:
                ejecutarConPermiso(PermissionManager.VER_FACTURAS, MainPoliglota::verFacturasMySQL);
                break;
            case 11:
                ejecutarConPermiso(PermissionManager.VER_MENSAJES, MainPoliglota::verMensajesMongoDB);
                break;
            case 12:
                ejecutarConPermiso(PermissionManager.VER_ALERTAS, MainPoliglota::verAlertasMongoDB);
                break;
            case 13:
                ejecutarConPermiso(PermissionManager.ENVIAR_MENSAJE, MainPoliglota::enviarMensaje);
                break;
            case 14:
                ejecutarConPermiso(PermissionManager.VER_ESTADISTICAS_SENSORES, MainPoliglota::informeMaxMinSensores);
                break;
            case 15:
                consultarSensoresPorRangoFechas();
                break;
            case 16:
                reporteMensualizado();
                break;
            case 17:
                reporteAnualizado();
                break;
            case 18:
                estadisticasPorPais();
                break;
            case 19:
                verMisProcesos();
                break;
            case 20:
                ejecutarConPermiso(PermissionManager.VER_USUARIOS, MainPoliglota::verHistorialGlobalProcesos);
                break;
            case 21:
                gestionarSaldos();
                break;
            case 0:
                return false;
            default:
                System.out.println("[X] Opción inválida");
        }
        
        pausa();
        return true;
    }
    
    // ========== 1. ESTADO DEL SISTEMA ==========
    
    private static void verEstadoSistema() {
        System.out.println("\n┌──────────── ESTADO DEL SISTEMA ────────────┐");
        System.out.println();
        
        // Test MySQL
        System.out.print("[DB] MySQL (DolphinDB)...... ");
        try {
            boolean ok = SQLConnectionManager.testConnection();
            System.out.println(ok ? "[OK] CONECTADO" : "[X] ERROR");
            if (ok) {
                int numUsuarios = usuarioDAO.getAll().size();
                int numFacturas = facturaDAO.getAll().size();
                System.out.println("   └─ Usuarios: " + numUsuarios);
                System.out.println("   └─ Facturas: " + numFacturas);
            }
        } catch (Exception e) {
            System.out.println("[X] ERROR: " + e.getMessage());
        }
        
        // Test MongoDB
        System.out.print("\n[DB] MongoDB................ ");
        try {
            MongoDatabase db = MongoConnectionManager.getDatabase();
            db.runCommand(new Document("ping", 1));
            System.out.println("[OK] CONECTADO");
            
            int numSensores = sensorDataDAO.findAll().size();
            int numAlertas = alertLogDAO.findAll().size();
            int numMensajes = messageDAO.findAll().size();
            
            System.out.println("   └─ Mediciones: " + numSensores);
            System.out.println("   └─ Alertas: " + numAlertas);
            System.out.println("   └─ Mensajes: " + numMensajes);
        } catch (Exception e) {
            System.out.println("[X] ERROR: " + e.getMessage());
        }
        
        // Test Redis
        System.out.print("\n[DB] Redis (Memurai)........ ");
        try {
            Jedis jedis = RedisConnectionManager.getJedis();
            String pong = jedis.ping();
            System.out.println("PONG".equals(pong) ? "[OK] CONECTADO" : "[X] ERROR");
            System.out.println("   └─ Keys en caché: " + jedis.dbSize());
            jedis.close();
        } catch (Exception e) {
            System.out.println("[X] ERROR: " + e.getMessage());
        }
        
        // Test ObjectDB
        System.out.print("\n[DB] ObjectDB............... ");
        try {
            List<com.dbtest.model.objectdb.Proceso> procesos = procesoDAOObjectDB.findAll();
            int numEjecuciones = ejecucionDAO.findAll().size();
            System.out.println("[OK] CONECTADO");
            System.out.println("   └─ Procesos: " + procesos.size());
            System.out.println("   └─ Ejecuciones: " + numEjecuciones);
        } catch (Exception e) {
            System.out.println("[X] ERROR: " + e.getMessage());
        }
        
        System.out.println("\n>> ARQUITECTURA POLIGLOTA FUNCIONANDO <<");
    }
    
    // ========== 2. REGISTRAR MEDICIÓN (MongoDB + Redis) ==========
    
    private static void registrarMedicion() {
        System.out.println("\n┌──────────── REGISTRAR MEDICIÓN ────────────┐");
        System.out.println("[+] MongoDB (persistencia) + Redis (caché)");
        System.out.println();
        
        System.out.print("ID Sensor: ");
        String sensorId = scanner.nextLine().trim();
        
        System.out.print("Ciudad: ");
        String ciudad = scanner.nextLine().trim();
        
        System.out.print("País: ");
        String pais = scanner.nextLine().trim();
        
        System.out.print("Temperatura (°C): ");
        double temperatura = leerDouble();
        
        System.out.print("Humedad (%): ");
        double humedad = leerDouble();
        
        try {
            // 1. Guardar en MongoDB
            Ubicacion ubicacion = new Ubicacion();
            ubicacion.setLongitud(0.0);
            ubicacion.setLatitud(0.0);
            ubicacion.setCiudad(ciudad);
            ubicacion.setPais(pais);
            
            Valores valores = new Valores();
            valores.setTemperatura(temperatura);
            valores.setHumedad(humedad);
            
            SensorData sensorData = new SensorData();
            sensorData.setId(new ObjectId());
            sensorData.setSensorId(sensorId);
            sensorData.setUbicacion(ubicacion);
            sensorData.setValores(valores);
            sensorData.setFechaHora(new Date());
            sensorData.setEstadoSensor("operativo");
            sensorData.setTipo("temperatura_exterior");
            
            // Generar alertas automáticas según umbrales
            List<com.dbtest.model.mongo.Alerta> alertas = new ArrayList<>();
            Date now = new Date();
            
            // Alertas de temperatura
            if (temperatura > 50) {
                com.dbtest.model.mongo.Alerta alerta = new com.dbtest.model.mongo.Alerta();
                alerta.setTipo("temperatura_extrema");
                alerta.setNivel("crítica");
                alerta.setDescripcion("⚠️ CRÍTICO: Temperatura peligrosa: " + temperatura + "°C - Riesgo de daño a equipos");
                alerta.setFecha(now);
                alertas.add(alerta);
                
                // Registrar también en AlertLog de MongoDB para historial
                AlertLog alertLog = new AlertLog();
                alertLog.setId(new org.bson.types.ObjectId());
                alertLog.setSensorId(sensorId);
                alertLog.setTipo("temperatura_extrema");
                alertLog.setDescripcion("Temperatura peligrosa: " + temperatura + "°C en " + ciudad + ", " + pais);
                alertLog.setFechaHora(now);
                alertLogDAO.insert(alertLog);
                
            } else if (temperatura < -10) {
                com.dbtest.model.mongo.Alerta alerta = new com.dbtest.model.mongo.Alerta();
                alerta.setTipo("congelamiento");
                alerta.setNivel("crítica");
                alerta.setDescripcion("❄️ CRÍTICO: Temperatura de congelamiento: " + temperatura + "°C - Riesgo de hielo");
                alerta.setFecha(now);
                alertas.add(alerta);
                
                // Registrar en AlertLog
                AlertLog alertLog = new AlertLog();
                alertLog.setId(new org.bson.types.ObjectId());
                alertLog.setSensorId(sensorId);
                alertLog.setTipo("congelamiento");
                alertLog.setDescripcion("Congelamiento: " + temperatura + "°C en " + ciudad + ", " + pais);
                alertLog.setFechaHora(now);
                alertLogDAO.insert(alertLog);
            }
            
            // Alertas de humedad
            if (humedad > 90) {
                com.dbtest.model.mongo.Alerta alerta = new com.dbtest.model.mongo.Alerta();
                alerta.setTipo("humedad_alta");
                alerta.setNivel("advertencia");
                alerta.setDescripcion("☔ Humedad elevada: " + humedad + "% - Posible lluvia próximamente");
                alerta.setFecha(now);
                alertas.add(alerta);
                
                // Registrar en AlertLog
                AlertLog alertLog = new AlertLog();
                alertLog.setId(new org.bson.types.ObjectId());
                alertLog.setSensorId(sensorId);
                alertLog.setTipo("humedad_alta");
                alertLog.setDescripcion("Humedad elevada: " + humedad + "% en " + ciudad + ", " + pais);
                alertLog.setFechaHora(now);
                alertLogDAO.insert(alertLog);
            }
            
            sensorData.setAlertas(alertas);
            
            sensorDataDAO.insert(sensorData);
            System.out.println("\n[OK] [MongoDB] Medición guardada con ID: " + sensorData.getId());
            
            // 2. Cachear en Redis
            LocalDateTime nowLocal = LocalDateTime.now();
            SensorReading reading = new SensorReading();
            reading.setSensorId(sensorId);
            reading.setTemperatura(temperatura);
            reading.setHumedad(humedad);
            reading.setCiudad(ciudad);
            reading.setTimestamp(nowLocal);
            reading.setEstadoSensor("operativo");
            RedisManager.cacheSensorReading(reading);
            
            System.out.println("[OK] [Redis] Medición cacheada (TTL: 5 min)");
            
            if (!alertas.isEmpty()) {
                System.out.println("[!]  " + alertas.size() + " alerta(s) generada(s)");
            }
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 3. ESTADÍSTICAS DE SENSORES (MongoDB) ==========
    
    private static void verEstadisticasSensores() {
        System.out.println("\n┌──────────── ESTADÍSTICAS DE SENSORES ────────────┐");
        System.out.println("[STATS] Análisis desde MongoDB");
        System.out.println();
        
        System.out.print("ID Sensor (o 'all' para todos): ");
        String sensorId = scanner.nextLine().trim();
        
        try {
            List<SensorData> datos;
            
            if ("all".equalsIgnoreCase(sensorId)) {
                datos = sensorDataDAO.findAll();
                System.out.println("\n[CHART] Estadísticas Globales:");
            } else {
                datos = sensorDataDAO.findBySensorId(sensorId);
                System.out.println("\n[CHART] Estadísticas para sensor: " + sensorId);
            }
            
            if (datos.isEmpty()) {
                System.out.println("[!]  No hay datos disponibles");
                return;
            }
            
            double tempMax = Double.MIN_VALUE;
            double tempMin = Double.MAX_VALUE;
            double tempSum = 0;
            double humMax = Double.MIN_VALUE;
            double humMin = Double.MAX_VALUE;
            double humSum = 0;
            int alertasTotal = 0;
            
            for (SensorData dato : datos) {
                if (dato.getValores() == null) continue;
                
                double temp = dato.getValores().getTemperatura();
                double hum = dato.getValores().getHumedad();
                
                if (temp > tempMax) tempMax = temp;
                if (temp < tempMin) tempMin = temp;
                tempSum += temp;
                
                if (hum > humMax) humMax = hum;
                if (hum < humMin) humMin = hum;
                humSum += hum;
                
                if (dato.getAlertas() != null) {
                    alertasTotal += dato.getAlertas().size();
                }
            }
            
            int count = datos.size();
            
            System.out.println("   Total de mediciones: " + count);
            System.out.println();
            System.out.println("   [TEMP]  TEMPERATURA:");
            System.out.println("      Máxima: " + String.format("%.2f", tempMax) + "°C");
            System.out.println("      Mínima: " + String.format("%.2f", tempMin) + "°C");
            System.out.println("      Promedio: " + String.format("%.2f", tempSum / count) + "°C");
            System.out.println();
            System.out.println("    HUMEDAD:");
            System.out.println("      Máxima: " + String.format("%.2f", humMax) + "%");
            System.out.println("      Mínima: " + String.format("%.2f", humMin) + "%");
            System.out.println("      Promedio: " + String.format("%.2f", humSum / count) + "%");
            System.out.println();
            System.out.println("   [!]  Alertas generadas: " + alertasTotal);
            
            // Mostrar promedio por ciudad
            Map<String, Double> promedios = sensorDataDAO.getPromedioTemperaturaPorCiudad();
            if (!promedios.isEmpty()) {
                System.out.println("\n   PROMEDIO POR CIUDAD:");
                for (Map.Entry<String, Double> entry : promedios.entrySet()) {
                    System.out.printf("      %s: %.2f°C\n", entry.getKey(), entry.getValue());
                }
            }
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 4. CACHÉ DE REDIS ==========
    
    private static void consultarCacheRedis() {
        System.out.println("\n┌──────────── CACHÉ DE REDIS ────────────┐");
        System.out.println("[CACHE] Todas las lecturas cacheadas (consulta ultra-rápida < 1ms)");
        System.out.println();
        
        try {
            List<SensorReading> cachedReadings = RedisManager.getAllCachedReadings();
            
            if (cachedReadings.isEmpty()) {
                System.out.println("[!]  No hay datos en caché");
                System.out.println("[IDEA] Tip: Registre una medición primero (opción 6)");
                return;
            }
            
            System.out.println(" Total de lecturas cacheadas: " + cachedReadings.size());
            System.out.println("─".repeat(120));
            System.out.printf("%-15s │ %-20s │ %12s │ %12s │ %-15s │ %-20s │\n",
                "SENSOR ID", "CIUDAD", "TEMP (°C)", "HUMEDAD (%)", "ESTADO", "TIMESTAMP");
            System.out.println("─".repeat(120));
            
            for (SensorReading cached : cachedReadings) {
                System.out.printf("%-15s │ %-20s │ %12.1f │ %12.1f │ %-15s │ %-20s │\n",
                    cached.getSensorId(),
                    cached.getCiudad(),
                    cached.getTemperatura(),
                    cached.getHumedad(),
                    cached.getEstadoSensor(),
                    cached.getTimestamp()
                );
            }
            
            System.out.println("─".repeat(120));
            System.out.println("\n[OK] Latencia: < 1ms (datos desde Redis)");
            System.out.println("[INFO] TTL de cada lectura: 5 minutos");
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 5. PROCESOS OBJECTDB ==========
    
    private static void verProcesosObjectDB() {
        System.out.println("\n┌──────────── PROCESOS DISPONIBLES (ObjectDB) ────────────┐");
        System.out.println("  Grafo de objetos con relaciones bidireccionales");
        System.out.println();
        
        try {
            List<com.dbtest.model.objectdb.Proceso> procesos = procesoDAOObjectDB.findAll();
            
            System.out.println(" Total: " + procesos.size() + " procesos");
            System.out.println("─".repeat(80));
            
            for (com.dbtest.model.objectdb.Proceso p : procesos) {
                int numEjecuciones = p.getTotalEjecuciones();
                System.out.printf("│ ID: %d │ %s │ Tipo: %s │ Costo: $%.2f │ Ejecuciones: %d │\n",
                    p.getIdProceso(),
                    p.getNombre(),
                    p.getTipoProceso(),
                    p.getCosto(),
                    numEjecuciones
                );
            }
            
            System.out.println("─".repeat(80));
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void crearProcesoObjectDB() {
        System.out.println("\n┌──────────── CREAR NUEVO PROCESO (ObjectDB) ────────────┐");
        System.out.println("│         Wizard Interactivo de Creación               │");
        System.out.println("└─────────────────────────────────────────────────────────┘");
        System.out.println();
        
        try {
            // Paso 1: Nombre del proceso
            System.out.println("[+] PASO 1/5: Nombre del Proceso");
            System.out.println("   Ingrese un nombre descriptivo (ej: 'Reporte Mensual de Ventas')");
            System.out.print("   Nombre: ");
            String nombre = scanner.nextLine().trim();
            
            if (nombre.isEmpty()) {
                System.out.println("[X] El nombre no puede estar vacío. Operación cancelada.");
                return;
            }
            
            // Paso 2: Descripción
            System.out.println("\n[+] PASO 2/5: Descripción");
            System.out.println("   Describa el propósito y funcionamiento del proceso");
            System.out.print("   Descripción: ");
            String descripcion = scanner.nextLine().trim();
            
            if (descripcion.isEmpty()) {
                descripcion = "Sin descripción";
            }
            
            // Paso 3: Tipo de proceso
            System.out.println("\n[+] PASO 3/5: Tipo de Proceso");
            System.out.println("   Seleccione el tipo:");
            System.out.println("   1  REPORTE      - Genera reportes y estadísticas");
            System.out.println("   2  EXPORTACION  - Exporta datos a archivos externos");
            System.out.println("   3  LIMPIEZA     - Limpia y optimiza datos");
            System.out.println("   4  BACKUP       - Respalda información crítica");
            System.out.println("   5  ANALISIS     - Análisis de datos avanzado");
            System.out.print("   Opción (1-5): ");
            
            int tipoOpcion = leerEntero();
            String tipoProceso;
            
            switch (tipoOpcion) {
                case 1: tipoProceso = "REPORTE"; break;
                case 2: tipoProceso = "EXPORTACION"; break;
                case 3: tipoProceso = "LIMPIEZA"; break;
                case 4: tipoProceso = "BACKUP"; break;
                case 5: tipoProceso = "ANALISIS"; break;
                default:
                    System.out.println("[X] Opción inválida. Se usará 'REPORTE' por defecto.");
                    tipoProceso = "REPORTE";
            }
            
            // Paso 4: Costo estimado
            System.out.println("\n[+] PASO 4/5: Costo Estimado");
            System.out.println("   Ingrese el costo estimado de ejecución en dólares");
            System.out.print("   Costo ($): ");
            double costo = leerDouble();
            
            if (costo < 0) {
                System.out.println("[X] El costo no puede ser negativo. Se usará $0.00");
                costo = 0.0;
            }
            
            // Paso 5: Estado inicial
            System.out.println("\n[+] PASO 5/5: Estado Inicial");
            System.out.println("   ¿El proceso debe estar activo inmediatamente?");
            System.out.print("   (S/N): ");
            String respuesta = scanner.nextLine().trim().toUpperCase();
            boolean activo = respuesta.equals("S") || respuesta.equals("SI") || respuesta.equals("Y") || respuesta.equals("YES");
            
            // Confirmación
            System.out.println("\n┌──────────── RESUMEN DEL PROCESO ────────────┐");
            System.out.println("│ Nombre:      " + nombre);
            System.out.println("│ Descripción: " + descripcion);
            System.out.println("│ Tipo:        " + tipoProceso);
            System.out.printf("│ Costo:       $%.2f\n", costo);
            System.out.println("│ Estado:      " + (activo ? "ACTIVO [OK]" : "INACTIVO [PAUSE]"));
            System.out.println("└─────────────────────────────────────────────┘");
            System.out.print("\n¿Confirma la creación? (S/N): ");
            String confirmacion = scanner.nextLine().trim().toUpperCase();
            
            if (!confirmacion.equals("S") && !confirmacion.equals("SI") && !confirmacion.equals("Y") && !confirmacion.equals("YES")) {
                System.out.println("[X] Operación cancelada por el usuario.");
                return;
            }
            
            // Crear el proceso
            com.dbtest.model.objectdb.Proceso nuevoProceso = new com.dbtest.model.objectdb.Proceso();
            nuevoProceso.setNombre(nombre);
            nuevoProceso.setDescripcion(descripcion);
            nuevoProceso.setTipoProceso(tipoProceso);
            nuevoProceso.setCosto(costo);
            nuevoProceso.setActivo(activo);
            nuevoProceso.setFechaCreacion(java.time.LocalDateTime.now());
            
            // Guardar en ObjectDB
            procesoDAOObjectDB.create(nuevoProceso);
            
            System.out.println("\n[OK] ¡Proceso creado exitosamente!");
            System.out.println("   ID asignado: " + nuevoProceso.getIdProceso());
            System.out.println("   Estado: " + (activo ? "ACTIVO y listo para ejecutar" : "INACTIVO - Active cuando esté listo"));
            
        } catch (Exception e) {
            System.err.println("[X] Error al crear proceso: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 6. HISTORIAL EJECUCIONES ==========
    
    private static void verHistorialEjecuciones() {
        System.out.println("\n┌──────────── HISTORIAL DE EJECUCIONES (ObjectDB) ────────────┐");
        System.out.println();
        
        try {
            List<com.dbtest.model.objectdb.Ejecucion> ejecuciones = ejecucionDAO.findAll();
            
            System.out.println("📜 Total: " + ejecuciones.size() + " ejecuciones");
            System.out.println("─".repeat(90));
            
            for (com.dbtest.model.objectdb.Ejecucion ej : ejecuciones) {
                String nombreProceso = ej.getProceso() != null ? ej.getProceso().getNombre() : "N/A";
                System.out.printf("│ ID: %d │ Proceso: %-20s │ Estado: %-12s │ Duración: %3ds │\n",
                    ej.getIdEjecucion(),
                    nombreProceso,
                    ej.getEstado(),
                    ej.getDuracionSegundos()
                );
            }
            
            System.out.println("─".repeat(90));
            
            // Estadísticas
            if (!ejecuciones.isEmpty()) {
                long completadas = ejecuciones.stream().filter(e -> "COMPLETADO".equals(e.getEstado())).count();
                long errores = ejecuciones.stream().filter(e -> "ERROR".equals(e.getEstado())).count();
                
                System.out.println("\n[STATS] Estadísticas:");
                System.out.println("   Completadas: " + completadas + " (" + (completadas * 100 / ejecuciones.size()) + "%)");
                System.out.println("   Errores: " + errores + " (" + (errores * 100 / ejecuciones.size()) + "%)");
            }
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 7. USUARIOS MYSQL ==========
    
    private static void verUsuariosMySQL() {
        System.out.println("\n┌──────────── USUARIOS DEL SISTEMA (MySQL) ────────────┐");
        System.out.println();
        
        try {
            List<Usuario> usuarios = usuarioDAO.getAll();
            
            System.out.println("[USERS] Total: " + usuarios.size() + " usuarios");
            System.out.println("─".repeat(80));
            
            for (Usuario u : usuarios) {
                System.out.printf("│ ID: %d │ %-15s │ %-25s │ Activo: %s │\n",
                    u.getId(),
                    u.getUsername(),
                    u.getEmail(),
                    u.getActivo() ? "Sí" : "No"
                );
            }
            
            System.out.println("─".repeat(80));
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 8. FACTURAS MYSQL ==========
    
    private static void verFacturasMySQL() {
        System.out.println("\n┌──────────── FACTURAS (MySQL) ────────────┐");
        System.out.println();
        
        if (usuarioActual == null) {
            System.out.println("[X] Debe iniciar sesión para ver facturas.");
            return;
        }
        
        try {
            List<Factura> facturas;
            
            // ADMIN ve todas las facturas, otros usuarios solo las suyas
            if (rolActual.equals("ADMIN")) {
                facturas = facturaDAO.getAll();
                System.out.println("[$] Vista ADMIN - Total: " + facturas.size() + " facturas globales");
            } else {
                facturas = facturaDAO.findByUsuarioId(usuarioActual.getId());
                System.out.println("[$] Mis facturas - Total: " + facturas.size());
            }
            
            if (facturas.isEmpty()) {
                System.out.println("[INFO] No hay facturas para mostrar.");
                return;
            }
            
            System.out.println("═".repeat(110));
            System.out.printf("%-20s %-15s %-25s %-12s %-12s %-20s\n",
                "NRO FACTURA", "USUARIO", "DESCRIPCIÓN", "MONTO", "ESTADO", "FECHA");
            System.out.println("─".repeat(110));
            
            for (Factura f : facturas) {
                // Obtener nombre de usuario si es ADMIN
                String usuarioInfo = "";
                if (rolActual.equals("ADMIN")) {
                    Usuario u = usuarioDAO.findById(f.getUsuarioId());
                    usuarioInfo = u != null ? u.getUsername() : "Usuario #" + f.getUsuarioId();
                } else {
                    usuarioInfo = usuarioActual.getUsername();
                }
                
                String concepto = f.getConcepto();
                if (concepto.length() > 25) {
                    concepto = concepto.substring(0, 22) + "...";
                }
                
                System.out.printf("%-20s %-15s %-25s $%11.2f %-12s %s\n",
                    f.getNumeroFactura(),
                    usuarioInfo,
                    concepto,
                    f.getMonto(),
                    f.getEstado(),
                    f.getFechaEmision()
                );
            }
            
            System.out.println("─".repeat(110));
            
            // Estadísticas
            double totalFacturado = facturas.stream()
                .mapToDouble(f -> f.getMonto().doubleValue())
                .sum();
            long pendientes = facturas.stream()
                .filter(f -> "PENDIENTE".equals(f.getEstado()))
                .count();
            long pagadas = facturas.stream()
                .filter(f -> "PAGADA".equals(f.getEstado()))
                .count();
            
            System.out.println("\n[STATS] Resumen:");
            System.out.printf("  • Total facturado: $%.2f\n", totalFacturado);
            System.out.printf("  • Facturas pagadas: %d\n", pagadas);
            System.out.printf("  • Facturas pendientes: %d\n", pendientes);
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 9. MENSAJES MONGODB ==========
    
    private static void verMensajesMongoDB() {
        System.out.println("\n┌──────────── MIS MENSAJES (MongoDB) ────────────┐");
        System.out.println("│   Solo mensajes donde estás involucrado       │");
        System.out.println("└────────────────────────────────────────────────┘");
        System.out.println();
        
        if (usuarioActual == null) {
            System.out.println("[X] Debe iniciar sesión primero.");
            return;
        }
        
        try {
            String usuarioActualUsername = usuarioActual.getUsername();
            
            // Obtener SOLO los mensajes donde el usuario está involucrado
            List<Message> mensajes = messageDAO.findMensajesDelUsuario(usuarioActualUsername);
            
            System.out.println("[MSG] Tienes " + mensajes.size() + " mensajes");
            System.out.println("─".repeat(90));
            
            if (mensajes.isEmpty()) {
                System.out.println("   No tienes mensajes.");
            } else {
                int limite = Math.min(15, mensajes.size());
                for (int i = 0; i < limite; i++) {
                    Message m = mensajes.get(i);
                    String preview = m.getContenido().length() > 45 
                        ? m.getContenido().substring(0, 45) + "..." 
                        : m.getContenido();
                    
                    if ("privado".equals(m.getTipo())) {
                        String otro = m.getRemitenteId().equals(usuarioActualUsername) 
                            ? m.getDestinatarioId() 
                            : m.getRemitenteId();
                        String direccion = m.getRemitenteId().equals(usuarioActualUsername) ? "→" : "←";
                        System.out.printf("│ [PRIVADO] %s %s │ %s\n", direccion, otro, preview);
                    } else {
                        String direccion = m.getRemitenteId().equals(usuarioActualUsername) ? "→" : "←";
                        System.out.printf("│ [GRUPO: %s] %s %s │ %s\n", 
                            m.getNombreGrupo(), direccion, m.getRemitenteId(), preview);
                    }
                }
                
                if (mensajes.size() > 15) {
                    System.out.println("   ... y " + (mensajes.size() - 15) + " mensajes más");
                }
            }
            
            System.out.println("─".repeat(90));
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void enviarMensaje() {
        System.out.println("\n┌──────────── ENVIAR MENSAJE ────────────┐");
        System.out.println("│         Mensajería Interna           │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.println();
        
        if (usuarioActual == null) {
            System.out.println("[X] Debe iniciar sesión primero.");
            return;
        }
        
        try {
            String usuarioActualUsername = usuarioActual.getUsername();
            
            // PASO 1: Obtener lista de usuarios (excluir el actual)
            List<Usuario> todosUsuarios = usuarioDAO.getAll();
            List<Usuario> otrosUsuarios = new ArrayList<>();
            
            for (Usuario u : todosUsuarios) {
                if (!u.getUsername().equals(usuarioActualUsername) && u.getActivo()) {
                    otrosUsuarios.add(u);
                }
            }
            
            // PASO 2: Obtener chats grupales donde participa el usuario actual
            List<String> nombresGrupos = messageDAO.findNombresGruposDelUsuario(usuarioActualUsername);
            
            // Mostrar opciones
            System.out.println(" DESTINATARIOS DISPONIBLES:");
            System.out.println();
            System.out.println("═══ USUARIOS (Mensaje Privado) ═══");
            
            if (otrosUsuarios.isEmpty()) {
                System.out.println("   No hay otros usuarios disponibles.");
            } else {
                for (int i = 0; i < otrosUsuarios.size(); i++) {
                    Usuario u = otrosUsuarios.get(i);
                    String rolNombre = usuarioDAO.obtenerNombreRol(u.getRolId());
                    System.out.printf("   %d. [USER] %s (%s) - %s\n", 
                        (i + 1), 
                        u.getUsername(), 
                        u.getNombreCompleto(),
                        rolNombre
                    );
                }
            }
            
            System.out.println();
            System.out.println("═══ CHATS GRUPALES ═══");
            
            int offsetGrupal = otrosUsuarios.size();
            
            if (nombresGrupos.isEmpty()) {
                System.out.println("   No perteneces a ningún chat grupal.");
            } else {
                for (int i = 0; i < nombresGrupos.size(); i++) {
                    String nombreGrupo = nombresGrupos.get(i);
                    
                    System.out.printf("   %d. [GRUPO] %s\n", 
                        (offsetGrupal + i + 1),
                        nombreGrupo
                    );
                }
            }
            
            System.out.println();
            System.out.println("───────────────────────────────");
            System.out.print("Seleccione destinatario (número) o 0 para cancelar: ");
            
            int seleccion = leerEntero();
            
            if (seleccion == 0) {
                System.out.println("[X] Operación cancelada.");
                return;
            }
            
            boolean esGrupal = false;
            String destinatarioId = null;
            List<String> participantesGrupo = null;
            String nombreGrupo = null;
            
            // Determinar si es privado o grupal
            if (seleccion >= 1 && seleccion <= otrosUsuarios.size()) {
                // Mensaje privado
                Usuario destinatario = otrosUsuarios.get(seleccion - 1);
                destinatarioId = destinatario.getUsername();
                esGrupal = false;
                
                System.out.println("\n📨 Enviando mensaje privado a: " + destinatario.getNombreCompleto());
                
            } else if (seleccion > otrosUsuarios.size() && 
                       seleccion <= (otrosUsuarios.size() + nombresGrupos.size())) {
                // Mensaje grupal
                int indiceGrupo = seleccion - otrosUsuarios.size() - 1;
                nombreGrupo = nombresGrupos.get(indiceGrupo);
                
                // Obtener los participantes del grupo desde un mensaje del grupo
                List<Message> mensajesDelGrupo = messageDAO.findMensajesGrupo(nombreGrupo);
                if (!mensajesDelGrupo.isEmpty()) {
                    participantesGrupo = new ArrayList<>(mensajesDelGrupo.get(0).getParticipantesGrupo());
                }
                esGrupal = true;
                
                System.out.println("\n[GRUPO] Enviando mensaje al grupo: " + nombreGrupo);
                
            } else {
                System.out.println("[X] Selección inválida.");
                return;
            }
            
            // PASO 3: Solicitar contenido del mensaje
            System.out.println();
            System.out.print("[MSG] Escriba su mensaje: ");
            String contenido = scanner.nextLine().trim();
            
            if (contenido.isEmpty()) {
                System.out.println("[X] El mensaje no puede estar vacío. Operación cancelada.");
                return;
            }
            
            // PASO 4: Confirmación
            System.out.println();
            System.out.println("┌────────── RESUMEN DEL MENSAJE ──────────┐");
            System.out.println("│ De:        " + usuarioActualUsername);
            
            if (esGrupal) {
                List<String> otros = new ArrayList<>();
                for (String p : participantesGrupo) {
                    if (!p.equals(usuarioActualUsername)) {
                        otros.add(p);
                    }
                }
                System.out.println("│ Para:      Grupo (" + String.join(", ", otros) + ")");
            } else {
                System.out.println("│ Para:      " + destinatarioId + " (privado)");
            }
            
            String preview = contenido.length() > 50 
                ? contenido.substring(0, 50) + "..." 
                : contenido;
            System.out.println("│ Mensaje:   " + preview);
            System.out.println("└──────────────────────────────────────────┘");
            System.out.print("\n¿Enviar mensaje? (S/N): ");
            
            String confirmacion = scanner.nextLine().trim().toUpperCase();
            
            if (!confirmacion.equals("S") && !confirmacion.equals("SI") && 
                !confirmacion.equals("Y") && !confirmacion.equals("YES")) {
                System.out.println("[X] Envío cancelado.");
                return;
            }
            
            // PASO 5: Crear y enviar mensaje
            Message nuevoMensaje = new Message();
            nuevoMensaje.setId(new org.bson.types.ObjectId());
            nuevoMensaje.setRemitenteId(usuarioActualUsername);
            nuevoMensaje.setContenido(contenido);
            nuevoMensaje.setFechaEnvio(new java.util.Date());
            
            if (esGrupal) {
                nuevoMensaje.setTipo("grupal");
                nuevoMensaje.setDestinatarioId(null);
                nuevoMensaje.setParticipantesGrupo(participantesGrupo);
                nuevoMensaje.setNombreGrupo(nombreGrupo);
            } else {
                nuevoMensaje.setTipo("privado");
                nuevoMensaje.setDestinatarioId(destinatarioId);
                nuevoMensaje.setParticipantesGrupo(null);
                nuevoMensaje.setNombreGrupo(null);
            }
            
            messageDAO.insert(nuevoMensaje);
            
            System.out.println("\n[OK] ¡Mensaje enviado exitosamente!");
            System.out.println("   Fecha: " + nuevoMensaje.getFechaEnvio());
            System.out.println("   ID: " + nuevoMensaje.getId().toString());
            
        } catch (Exception e) {
            System.err.println("[X] Error al enviar mensaje: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 10. ALERTAS MONGODB ==========
    
    private static void verAlertasMongoDB() {
        System.out.println("\n┌──────────── ALERTAS (MongoDB) ────────────┐");
        System.out.println();
        
        try {
            List<AlertLog> alertas = alertLogDAO.findAll();
            
            System.out.println("[!]  Total: " + alertas.size() + " alertas");
            System.out.println("─".repeat(80));
            
            for (AlertLog a : alertas) {
                System.out.printf("│ %s │ Sensor: %-12s │ %s │\n",
                    a.getTipo(),
                    a.getSensorId(),
                    a.getDescripcion()
                );
            }
            
            System.out.println("─".repeat(80));
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== CONTROL DE PERMISOS ==========
    
    /**
     * Ejecuta una acción solo si el usuario tiene el permiso requerido.
     * Si no hay sesión activa o no tiene permiso, muestra mensaje de error.
     * 
     * @param permisoRequerido el permiso necesario para ejecutar la acción
     * @param accion la acción a ejecutar (método sin parámetros)
     */
    private static void ejecutarConPermiso(String permisoRequerido, Runnable accion) {
        // Verificar si hay sesión activa
        if (usuarioActual == null) {
            System.out.println("\n[X] ACCESO DENEGADO");
            System.out.println("   Debe iniciar sesión para acceder a esta función.");
            System.out.println("   Use la opción 1 del menú principal.");
            return;
        }
        
        // Verificar si tiene el permiso
        if (!PermissionManager.tienePermiso(rolActual, permisoRequerido)) {
            System.out.println(PermissionManager.mensajeAccesoDenegado(rolActual, permisoRequerido));
            return;
        }
        
        // Ejecutar la acción
        try {
            accion.run();
        } catch (Exception e) {
            System.err.println("\n[X] Error al ejecutar la acción: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== GESTIÓN DE SESIONES Y AUTENTICACIÓN ==========
    
    /**
     * Inicia sesión de usuario.
     * Flujo:
     * 1. Solicita username y password
     * 2. Busca usuario en MySQL
     * 3. Verifica password_hash
     * 4. Valida que el usuario esté activo
     * 5. Crea sesión en Redis (TTL: 30 min)
     * 6. Actualiza ultimo_acceso en MySQL
     * 7. Guarda usuario y rol en memoria
     */
    private static void iniciarSesion() {
        System.out.println("\n┌──────────── INICIAR SESIÓN ────────────┐");
        System.out.println();
        
        if (usuarioActual != null) {
            System.out.println("[!]  Ya hay una sesión activa.");
            System.out.println("Usuario actual: " + usuarioActual.getUsername() + " (" + rolActual + ")");
            System.out.print("\n¿Desea cerrar la sesión actual? (S/N): ");
            String respuesta = scanner.nextLine().trim().toUpperCase();
            if ("S".equals(respuesta)) {
                cerrarSesion();
            } else {
                return;
            }
        }
        
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        try {
            // 1. Buscar usuario en MySQL
            Usuario usuario = usuarioDAO.findByUsername(username);
            
            if (usuario == null) {
                System.out.println("\n[X] Usuario no encontrado.");
                return;
            }
            
            // 2. Verificar password
            if (!usuarioDAO.verificarPassword(usuario, password)) {
                System.out.println("\n[X] Password incorrecto.");
                return;
            }
            
            // 3. Verificar que esté activo
            if (!usuario.getActivo()) {
                System.out.println("\n[X] Usuario inactivo. Contacte al administrador.");
                return;
            }
            
            // 4. Obtener nombre del rol
            String nombreRol = usuarioDAO.obtenerNombreRol(usuario.getRolId());
            
            // 5. Crear sesión en Redis
            SessionData sesion = new SessionData();
            sesion.setUserId(String.valueOf(usuario.getId()));
            sesion.setUsername(usuario.getUsername());
            sesion.setRole(nombreRol);
            sesion.setLoginTime(LocalDateTime.now());
            sesion.setLastAccess(LocalDateTime.now());
            sesion.setIpAddress("127.0.0.1"); // En producción: obtener IP real
            
            RedisManager.saveSession(sesion);
            
            // 6. Actualizar ultimo_acceso en MySQL
            usuarioDAO.actualizarUltimoAcceso(usuario.getId());
            
            // 7. Guardar en memoria
            usuarioActual = usuario;
            rolActual = nombreRol;
            
            System.out.println("\n[OK] Sesión iniciada exitosamente!");
            System.out.println("━".repeat(50));
            System.out.println("[USER] Usuario: " + usuario.getNombreCompleto());
            System.out.println("[KEY] Rol: " + nombreRol);
            System.out.println("📧 Email: " + usuario.getEmail());
            System.out.println("━".repeat(50));
            
            // Mostrar permisos
            System.out.println("\n[*] Permisos asignados a tu rol:");
            Set<String> permisos = PermissionManager.obtenerPermisos(nombreRol);
            for (String permiso : permisos) {
                System.out.println("   [OK] " + permiso);
            }
            
        } catch (Exception e) {
            System.err.println("\n[X] Error al iniciar sesión: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Muestra la información de la sesión actual del usuario.
     * Consulta Redis para obtener datos de la sesión activa.
     */
    private static void verSesionActual() {
        System.out.println("\n┌──────────── SESIÓN ACTUAL ────────────┐");
        System.out.println();
        
        if (usuarioActual == null) {
            System.out.println("[X] No hay sesión activa.");
            System.out.println("   Use la opción 1 para iniciar sesión.");
            return;
        }
        
        try {
            // Obtener sesión desde Redis
            SessionData sesion = RedisManager.getSession(String.valueOf(usuarioActual.getId()));
            
            if (sesion == null) {
                System.out.println("[!]  Sesión expirada. Por favor, inicie sesión nuevamente.");
                usuarioActual = null;
                rolActual = null;
                return;
            }
            
            // Actualizar último acceso
            RedisManager.updateSessionAccess(String.valueOf(usuarioActual.getId()));
            
            // Mostrar información
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            
            System.out.println("╔════════════════════════════════════════════════╗");
            System.out.println("║           INFORMACIÓN DE LA SESIÓN             ║");
            System.out.println("╚════════════════════════════════════════════════╝");
            System.out.println();
            System.out.println("[USER] Usuario ID: " + sesion.getUserId());
            System.out.println(" Username: " + sesion.getUsername());
            System.out.println("[USER] Nombre: " + usuarioActual.getNombreCompleto());
            System.out.println("[KEY] Rol: " + sesion.getRole());
            System.out.println(" Email: " + usuarioActual.getEmail());
            System.out.println();
            System.out.println("Login: " + sesion.getLoginTime().format(formatter));
            System.out.println("[SYNC] Último acceso: " + sesion.getLastAccess().format(formatter));
            System.out.println(" IP Address: " + sesion.getIpAddress());
            System.out.println();
            System.out.println(" Estado: Redis (Hash) con TTL 30 min");
            System.out.println(" Key: session:" + sesion.getUserId());
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Muestra todas las sesiones activas en Redis.
     * Solo accesible para rol ADMIN.
     */
    private static void verSesionesActivas() {
        System.out.println("\n┌──────────── SESIONES ACTIVAS (Redis) ────────────┐");
        System.out.println();
        
        // Verificar permiso
        if (usuarioActual == null) {
            System.out.println("[X] Debe iniciar sesión para acceder a esta función.");
            return;
        }
        
        if (!PermissionManager.tienePermiso(rolActual, PermissionManager.VER_SESIONES_ACTIVAS)) {
            System.out.println(PermissionManager.mensajeAccesoDenegado(rolActual, PermissionManager.VER_SESIONES_ACTIVAS));
            return;
        }
        
        try {
            List<SessionData> sesiones = RedisManager.getAllActiveSessions();
            
            System.out.println("[USERS] Total: " + sesiones.size() + " sesiones activas");
            System.out.println("─".repeat(90));
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            
            for (SessionData s : sesiones) {
                System.out.printf("│ ID: %-5s │ %-15s │ %-10s │ Login: %s │\n",
                    s.getUserId(),
                    s.getUsername(),
                    s.getRole(),
                    s.getLoginTime().format(formatter)
                );
            }
            
            System.out.println("─".repeat(90));
            
            // Estadísticas por rol
            Map<String, Long> sesionsPorRol = new HashMap<>();
            for (SessionData s : sesiones) {
                String rol = s.getRole();
                sesionsPorRol.put(rol, sesionsPorRol.getOrDefault(rol, 0L) + 1);
            }
            
            System.out.println("\n[STATS] Sesiones por rol:");
            for (Map.Entry<String, Long> entry : sesionsPorRol.entrySet()) {
                System.out.println("   " + entry.getKey() + ": " + entry.getValue());
            }
            
        } catch (Exception e) {
            System.err.println("[X] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Cierra la sesión del usuario actual.
     * Elimina la sesión de Redis y limpia las variables de memoria.
     */
    private static void cerrarSesion() {
        System.out.println("\n┌──────────── CERRAR SESIÓN ────────────┐");
        System.out.println();
        
        if (usuarioActual == null) {
            System.out.println("[X] No hay sesión activa.");
            return;
        }
        
        try {
            // Eliminar sesión de Redis
            RedisManager.deleteSession(String.valueOf(usuarioActual.getId()));
            
            System.out.println("[OK] Sesión cerrada exitosamente!");
            System.out.println("[USER] Usuario: " + usuarioActual.getUsername());
            System.out.println("[BYE] ¡Hasta pronto, " + usuarioActual.getNombreCompleto() + "!");
            
            // Limpiar memoria
            usuarioActual = null;
            rolActual = null;
            
        } catch (Exception e) {
            System.err.println("[X] Error al cerrar sesión: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== UTILIDADES ==========
    
    private static int leerEntero() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static double leerDouble() {
        try {
            String input = scanner.nextLine().trim();
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    private static void pausa() {
        System.out.println("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }

    // ========== 17. INFORME MAX/MIN TEMPERATURA Y HUMEDAD ==========

    private static void informeMaxMinSensores() {
        // BILLING: Cobrar consulta si es usuario CLIENT
        if (!cobrarConsultaAlCliente("InformeMaxMinSensores")) {
            return; // Consulta rechazada por falta de fondos
        }
        
        System.out.println("\n┌──────────── INFORME MAX/MIN TEMPERATURA Y HUMEDAD ────────────┐");
        System.out.println();
        
        try {
            Map<String, com.dbtest.model.mongo.ValorExtremo> datos = sensorDataDAO.getMaxMinCombinadoDetallado();
            
            if (datos == null || datos.isEmpty()) {
                System.out.println("[!]  No hay datos de sensores disponibles.");
                System.out.println("[INFO] Asegúrese de que MongoDB esté corriendo.");
                System.out.println("[TIP]  Ejecute 'start-mongodb.bat' como administrador.");
                return;
            }
            
            System.out.println("[STATS] Valores extremos por ciudad:");
            System.out.println("═".repeat(140));
            
            // Ordenar por ciudad para mejor visualización
            List<String> ciudades = new ArrayList<>(datos.keySet());
            Collections.sort(ciudades);
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
            
            for (String ciudad : ciudades) {
                com.dbtest.model.mongo.ValorExtremo ve = datos.get(ciudad);
                
                System.out.println("\n[LOCATION] " + ciudad + ", " + ve.getPais());
                System.out.println("─".repeat(140));
                
                // Temperatura Máxima
                System.out.printf("  [MAX TEMP]  %.1f°C  │  Sensor: %-12s  │  Fecha: %s\n",
                    ve.getMaxTemp(),
                    ve.getSensorIdMaxTemp(),
                    sdf.format(ve.getFechaMaxTemp()));
                
                // Temperatura Mínima
                System.out.printf("  [MIN TEMP]  %.1f°C  │  Sensor: %-12s  │  Fecha: %s\n",
                    ve.getMinTemp(),
                    ve.getSensorIdMinTemp(),
                    sdf.format(ve.getFechaMinTemp()));
                
                // Humedad Máxima
                System.out.printf("  [MAX HUM ]  %.1f%%   │  Sensor: %-12s  │  Fecha: %s\n",
                    ve.getMaxHumedad(),
                    ve.getSensorIdMaxHum(),
                    sdf.format(ve.getFechaMaxHum()));
                
                // Humedad Mínima
                System.out.printf("  [MIN HUM ]  %.1f%%   │  Sensor: %-12s  │  Fecha: %s\n",
                    ve.getMinHumedad(),
                    ve.getSensorIdMinHum(),
                    sdf.format(ve.getFechaMinHum()));
            }
            
            System.out.println("\n" + "═".repeat(140));
            
            // Calcular estadísticas globales
            double maxTempGlobal = datos.values().stream().mapToDouble(v -> v.getMaxTemp()).max().orElse(0);
            double minTempGlobal = datos.values().stream().mapToDouble(v -> v.getMinTemp()).min().orElse(0);
            double maxHumGlobal = datos.values().stream().mapToDouble(v -> v.getMaxHumedad()).max().orElse(0);
            double minHumGlobal = datos.values().stream().mapToDouble(v -> v.getMinHumedad()).min().orElse(0);
            
            System.out.println("\n[SUMMARY] RESUMEN GLOBAL:");
            System.out.println("   Temperatura máxima registrada: " + maxTempGlobal + " °C");
            System.out.println("   Temperatura mínima registrada: " + minTempGlobal + " °C");
            System.out.println("   Humedad máxima registrada: " + maxHumGlobal + " %");
            System.out.println("   Humedad mínima registrada: " + minHumGlobal + " %");
            System.out.println("   Total de ciudades monitoreadas: " + ciudades.size());
            
        } catch (Exception e) {
            System.err.println("[X] Error al generar el informe: " + e.getMessage());
            if (e.getMessage() != null && (e.getMessage().contains("Connection refused") || e.getMessage().contains("timeout"))) {
                System.err.println("\n[INFO] MongoDB no está disponible");
                System.err.println("[INFO] Solución:");
                System.err.println("   1. Ejecute 'start-mongodb.bat' como ADMINISTRADOR");
                System.err.println("   2. O inicie el servicio manualmente:");
                System.err.println("      - Abra CMD/PowerShell como administrador");
                System.err.println("      - Ejecute: net start MongoDB");
            }
        }
    }

    // ========== 20. CONSULTAR SENSORES POR RANGO DE FECHAS ==========

    private static void consultarSensoresPorRangoFechas() {
        // BILLING: Cobrar consulta si es usuario CLIENT
        if (!cobrarConsultaAlCliente("ConsultaRangoFechas")) {
            return; // Consulta rechazada por falta de fondos
        }
        
        System.out.println("\n┌──────────── CONSULTA DE SENSORES POR RANGO DE FECHAS ────────────┐");
        System.out.println();
        
        try {
            // Submenú
            System.out.println("[?] Tipo de consulta:");
            System.out.println("  [1] Por Ciudad");
            System.out.println("  [2] Por País");
            System.out.println("  [3] Por Zona (múltiples ciudades)");
            System.out.print("\n→ Seleccione opción: ");
            int opcion = leerEntero();
            
            scanner.nextLine(); // Consumir salto
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            
            // Leer rango de fechas
            System.out.print("\n[DATE] Fecha inicial (dd/MM/yyyy): ");
            String strFechaInicio = scanner.nextLine();
            System.out.print("[DATE] Fecha final (dd/MM/yyyy): ");
            String strFechaFin = scanner.nextLine();
            
            Date fechaInicio = sdf.parse(strFechaInicio);
            Date fechaFin = sdf.parse(strFechaFin);
            
            List<com.dbtest.model.mongo.SensorData> resultados = new ArrayList<>();
            
            switch (opcion) {
                case 1: // Por ciudad
                    System.out.print("\n[CITY] Nombre de la ciudad: ");
                    String ciudad = scanner.nextLine();
                    resultados = sensorDataDAO.findByCiudadYRangoFechas(ciudad, fechaInicio, fechaFin);
                    System.out.println("\n[SEARCH] Resultados para ciudad: " + ciudad);
                    break;
                    
                case 2: // Por país
                    System.out.print("\n[COUNTRY] Nombre del país: ");
                    String pais = scanner.nextLine();
                    resultados = sensorDataDAO.findByPaisYRangoFechas(pais, fechaInicio, fechaFin);
                    System.out.println("\n[SEARCH] Resultados para país: " + pais);
                    break;
                    
                case 3: // Por zona
                    System.out.print("\n[ZONE] Ingrese ciudades separadas por coma: ");
                    String strCiudades = scanner.nextLine();
                    List<String> ciudades = Arrays.asList(strCiudades.split("\\s*,\\s*"));
                    resultados = sensorDataDAO.findByZonaYRangoFechas(ciudades, fechaInicio, fechaFin);
                    System.out.println("\n[SEARCH] Resultados para zona: " + String.join(", ", ciudades));
                    break;
                    
                default:
                    System.out.println("[X] Opción inválida");
                    return;
            }
            
            // Mostrar resultados
            System.out.println("[PERIOD] Del " + sdf.format(fechaInicio) + " al " + sdf.format(fechaFin));
            System.out.println("═".repeat(120));
            
            if (resultados.isEmpty()) {
                System.out.println("[!] No se encontraron lecturas en el rango especificado.");
                return;
            }
            
            System.out.printf("\n%-15s %-20s %-15s %-12s %-12s %-20s\n",
                "SENSOR", "CIUDAD", "PAÍS", "TEMP (°C)", "HUM (%)", "FECHA/HORA");
            System.out.println("─".repeat(120));
            
            java.text.SimpleDateFormat sdfCompleto = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            for (com.dbtest.model.mongo.SensorData sd : resultados) {
                System.out.printf("%-15s %-20s %-15s %12.1f %12.1f %-20s\n",
                    sd.getSensorId(),
                    sd.getUbicacion().getCiudad(),
                    sd.getUbicacion().getPais(),
                    sd.getValores().getTemperatura(),
                    sd.getValores().getHumedad(),
                    sdfCompleto.format(sd.getFechaHora()));
            }
            
            System.out.println("─".repeat(120));
            System.out.println("[STATS] Total de lecturas encontradas: " + resultados.size());
            
            // Estadísticas del rango
            double tempPromedio = resultados.stream()
                .mapToDouble(sd -> sd.getValores().getTemperatura())
                .average().orElse(0);
            double humPromedio = resultados.stream()
                .mapToDouble(sd -> sd.getValores().getHumedad())
                .average().orElse(0);
            double tempMax = resultados.stream()
                .mapToDouble(sd -> sd.getValores().getTemperatura())
                .max().orElse(0);
            double tempMin = resultados.stream()
                .mapToDouble(sd -> sd.getValores().getTemperatura())
                .min().orElse(0);
            
            System.out.println("\n[SUMMARY] Estadísticas del período:");
            System.out.printf("  • Temperatura promedio: %.1f°C\n", tempPromedio);
            System.out.printf("  • Humedad promedio: %.1f%%\n", humPromedio);
            System.out.printf("  • Temperatura máxima: %.1f°C\n", tempMax);
            System.out.printf("  • Temperatura mínima: %.1f°C\n", tempMin);
            
        } catch (java.text.ParseException e) {
            System.err.println("[X] Error: Formato de fecha inválido. Use dd/MM/yyyy");
        } catch (Exception e) {
            System.err.println("[X] Error al consultar sensores: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 21. REPORTE MENSUALIZADO POR CIUDAD ==========

    private static void reporteMensualizado() {
        // BILLING: Cobrar consulta si es usuario CLIENT
        if (!cobrarConsultaAlCliente("ReporteMensualizado")) {
            return; // Consulta rechazada por falta de fondos
        }
        
        System.out.println("\n┌──────────── REPORTE MENSUALIZADO POR CIUDAD ────────────┐");
        System.out.println();
        
        try {
            // Obtener lista de ciudades disponibles
            List<String> ciudades = sensorDataDAO.getCiudadesDisponibles();
            
            if (ciudades.isEmpty()) {
                System.out.println("[!] No hay ciudades con datos disponibles.");
                return;
            }
            
            // Mostrar ciudades disponibles
            System.out.println("Ciudades disponibles:");
            for (int i = 0; i < ciudades.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + ciudades.get(i));
            }
            System.out.println();
            
            // Solicitar ciudad
            System.out.print("Ingrese el nombre de la ciudad: ");
            String ciudadSeleccionada = scanner.nextLine().trim();
            
            // Validar que la ciudad existe
            if (!ciudades.contains(ciudadSeleccionada)) {
                System.out.println("[X] La ciudad '" + ciudadSeleccionada + "' no fue encontrada.");
                System.out.println("    Asegúrese de escribir el nombre exacto (respetando mayúsculas).");
                return;
            }
            
            // Solicitar fecha
            System.out.print("Ingrese la fecha (dd/MM/yyyy): ");
            String fechaStr = scanner.nextLine().trim();
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            java.util.Date fecha = sdf.parse(fechaStr);
            
            // Extraer mes y año de la fecha
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(fecha);
            int mes = cal.get(java.util.Calendar.MONTH) + 1; // Calendar.MONTH es 0-based
            int anio = cal.get(java.util.Calendar.YEAR);
            
            String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", 
                            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
            String mesNombre = meses[mes - 1];
            
            System.out.println("\n[INFO] Buscando mediciones de " + ciudadSeleccionada + " en " + 
                             mesNombre + " " + anio + "...");
            
            // Obtener todas las mediciones del mes
            List<com.dbtest.model.mongo.SensorData> mediciones = 
                sensorDataDAO.findByCiudadMesAnio(ciudadSeleccionada, mes, anio);
            
            if (mediciones.isEmpty()) {
                System.out.println("\n[!] No se encontraron mediciones para " + ciudadSeleccionada + 
                                 " en " + mesNombre + " " + anio);
                return;
            }
            
            System.out.println("\n[REPORT] Mediciones mensuales de: " + ciudadSeleccionada + 
                             " (" + mesNombre + " " + anio + ")");
            System.out.println("═".repeat(110));
            
            System.out.printf("\n%-4s %-20s %-15s %-20s │ %12s %12s │ %8s\n",
                "#", "CIUDAD", "PAÍS", "FECHA/HORA",
                "TEMP (°C)", "HUMEDAD (%)", "SENSOR");
            System.out.println("─".repeat(110));
            
            int contador = 1;
            for (com.dbtest.model.mongo.SensorData sensor : mediciones) {
                java.text.SimpleDateFormat fechaFormat = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                String fechaFormateada = fechaFormat.format(sensor.getFechaHora());
                
                System.out.printf("%-4d %-20s %-15s %-20s │ %12.1f %12.1f │ %8s\n",
                    contador++,
                    sensor.getUbicacion().getCiudad(),
                    sensor.getUbicacion().getPais(),
                    fechaFormateada,
                    sensor.getValores().getTemperatura(),
                    sensor.getValores().getHumedad(),
                    sensor.getSensorId());
            }
            
            System.out.println("─".repeat(110));
            System.out.println("[INFO] Total de mediciones encontradas: " + mediciones.size());
            
        } catch (java.text.ParseException e) {
            System.err.println("[X] Error al interpretar la fecha. Use el formato dd/MM/yyyy");
        } catch (Exception e) {
            System.err.println("[X] Error al generar reporte mensualizado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 22. REPORTE ANUALIZADO POR CIUDAD ==========

    private static void reporteAnualizado() {
        // BILLING: Cobrar consulta si es usuario CLIENT
        if (!cobrarConsultaAlCliente("ReporteAnualizado")) {
            return; // Consulta rechazada por falta de fondos
        }
        
        System.out.println("\n┌──────────── REPORTE ANUALIZADO POR CIUDAD ────────────┐");
        System.out.println();
        
        try {
            // Obtener lista de ciudades disponibles
            List<String> ciudades = sensorDataDAO.getCiudadesDisponibles();
            
            if (ciudades.isEmpty()) {
                System.out.println("[!] No hay ciudades con datos disponibles.");
                return;
            }
            
            // Mostrar ciudades disponibles
            System.out.println("Ciudades disponibles:");
            for (int i = 0; i < ciudades.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + ciudades.get(i));
            }
            System.out.println();
            
            // Solicitar ciudad
            System.out.print("Ingrese el nombre de la ciudad: ");
            String ciudadSeleccionada = scanner.nextLine().trim();
            
            // Validar que la ciudad existe
            if (!ciudades.contains(ciudadSeleccionada)) {
                System.out.println("[X] La ciudad '" + ciudadSeleccionada + "' no fue encontrada.");
                System.out.println("    Asegúrese de escribir el nombre exacto (respetando mayúsculas).");
                return;
            }
            
            // Solicitar fecha
            System.out.print("Ingrese la fecha (dd/MM/yyyy): ");
            String fechaStr = scanner.nextLine().trim();
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            java.util.Date fecha = sdf.parse(fechaStr);
            
            // Extraer año de la fecha
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(fecha);
            int anio = cal.get(java.util.Calendar.YEAR);
            
            System.out.println("\n[INFO] Buscando mediciones de " + ciudadSeleccionada + " en el año " + anio + "...");
            
            // Obtener todas las mediciones del año
            List<com.dbtest.model.mongo.SensorData> mediciones = 
                sensorDataDAO.findByCiudadAnio(ciudadSeleccionada, anio);
            
            if (mediciones.isEmpty()) {
                System.out.println("\n[!] No se encontraron mediciones para " + ciudadSeleccionada + 
                                 " en el año " + anio);
                return;
            }
            
            System.out.println("\n[REPORT] Mediciones anuales de: " + ciudadSeleccionada + " (Año " + anio + ")");
            System.out.println("═".repeat(110));
            
            System.out.printf("\n%-4s %-20s %-15s %-20s │ %12s %12s │ %8s\n",
                "#", "CIUDAD", "PAÍS", "FECHA/HORA",
                "TEMP (°C)", "HUMEDAD (%)", "SENSOR");
            System.out.println("─".repeat(110));
            
            int contador = 1;
            for (com.dbtest.model.mongo.SensorData sensor : mediciones) {
                java.text.SimpleDateFormat fechaFormat = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                String fechaFormateada = fechaFormat.format(sensor.getFechaHora());
                
                System.out.printf("%-4d %-20s %-15s %-20s │ %12.1f %12.1f │ %8s\n",
                    contador++,
                    sensor.getUbicacion().getCiudad(),
                    sensor.getUbicacion().getPais(),
                    fechaFormateada,
                    sensor.getValores().getTemperatura(),
                    sensor.getValores().getHumedad(),
                    sensor.getSensorId());
            }
            
            System.out.println("─".repeat(110));
            System.out.println("[INFO] Total de mediciones encontradas: " + mediciones.size());
            
        } catch (java.text.ParseException e) {
            System.err.println("[X] Error al interpretar la fecha. Use el formato dd/MM/yyyy");
        } catch (Exception e) {
            System.err.println("[X] Error al generar reporte anualizado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 18. ESTADÍSTICAS POR PAÍS ==========

    private static void estadisticasPorPais() {
        // BILLING: Cobrar consulta si es usuario CLIENT
        if (!cobrarConsultaAlCliente("EstadisticasPaisZona")) {
            return; // Consulta rechazada por falta de fondos
        }
        
        System.out.println("\n┌──────────── ESTADÍSTICAS POR PAÍS ────────────┐");
        System.out.println();
        
        try {
            scanner.nextLine(); // Consumir salto si es necesario
            
            System.out.print("[COUNTRY] Nombre del país: ");
            String pais = scanner.nextLine();
            
            // Preguntar por rango de fechas (opcional)
            System.out.print("\n[?] ¿Desea filtrar por rango de fechas? (S/N): ");
            String usarFechas = scanner.nextLine().toUpperCase();
            
            Date fechaInicio = null;
            Date fechaFin = null;
            
            if (usarFechas.equals("S")) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                System.out.print("[DATE] Fecha inicial (dd/MM/yyyy): ");
                String strFechaInicio = scanner.nextLine();
                System.out.print("[DATE] Fecha final (dd/MM/yyyy): ");
                String strFechaFin = scanner.nextLine();
                
                fechaInicio = sdf.parse(strFechaInicio);
                fechaFin = sdf.parse(strFechaFin);
            }
            
            org.bson.Document resultado = sensorDataDAO.getEstadisticasPorPais(pais, fechaInicio, fechaFin);
            
            if (resultado == null) {
                System.out.println("[!] No se encontraron datos para el país: " + pais);
                return;
            }
            
            System.out.println("\n[REPORT] Estadísticas para el país: " + pais);
            
            // Mostrar período si se usó filtro de fechas
            if (fechaInicio != null && fechaFin != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                System.out.println("[PERIOD] Del " + sdf.format(fechaInicio) + " al " + sdf.format(fechaFin));
            } else {
                System.out.println("[PERIOD] Todos los datos históricos");
            }
            
            System.out.println("═".repeat(100));
            
            // Extraer valores del resultado
            double tempProm = resultado.getDouble("tempPromedio");
            double tempMax = resultado.getDouble("tempMax");
            double tempMin = resultado.getDouble("tempMin");
            double humProm = resultado.getDouble("humPromedio");
            double humMax = resultado.getDouble("humMax");
            double humMin = resultado.getDouble("humMin");
            int lecturas = resultado.getInteger("cantidadLecturas");
            
            @SuppressWarnings("unchecked")
            List<String> sensores = (List<String>) resultado.get("sensoresActivos");
            
            // Mostrar estadísticas
            System.out.println("\n[STATS] TEMPERATURA:");
            System.out.printf("  • Promedio: %.1f°C\n", tempProm);
            System.out.printf("  • Máxima:   %.1f°C\n", tempMax);
            System.out.printf("  • Mínima:   %.1f°C\n", tempMin);
            
            System.out.println("\n[STATS] HUMEDAD:");
            System.out.printf("  • Promedio: %.1f%%\n", humProm);
            System.out.printf("  • Máxima:   %.1f%%\n", humMax);
            System.out.printf("  • Mínima:   %.1f%%\n", humMin);
            
            System.out.println("\n[INFO] OTROS DATOS:");
            System.out.println("  • Total de lecturas: " + lecturas);
            System.out.println("  • Sensores activos: " + sensores.size());
            System.out.println("  • IDs de sensores: " + String.join(", ", sensores));
            
            // Mostrar ciudades incluidas si están disponibles
            if (resultado.containsKey("ciudadesIncluidas")) {
                @SuppressWarnings("unchecked")
                List<String> ciudadesIncluidas = (List<String>) resultado.get("ciudadesIncluidas");
                System.out.println("  • Ciudades del país: " + String.join(", ", ciudadesIncluidas));
            }
            
            System.out.println("\n" + "═".repeat(100));
            
        } catch (java.text.ParseException e) {
            System.err.println("[X] Error: Formato de fecha inválido. Use dd/MM/yyyy");
        } catch (Exception e) {
            System.err.println("[X] Error al generar estadísticas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== SISTEMA DE COBRO AUTOMÁTICO PARA CLIENTES ==========

    /**
     * Cobra una consulta al cliente antes de ejecutarla.
     * Valida saldo, crea factura, descuenta de cuenta corriente, registra movimiento, notifica
     * y registra la solicitud del proceso en la tabla SolicitudProceso.
     * 
     * @param nombreProceso Nombre del proceso en la tabla Proceso
     * @return true si el cobro fue exitoso y puede ejecutarse la consulta, false si fue rechazado
     */
    private static boolean cobrarConsultaAlCliente(String nombreProceso) {
        // Solo cobrar si es CLIENT (cliente externo que paga)
        if (usuarioActual == null || !rolActual.equals("CLIENT")) {
            return true; // ADMIN, OPERADOR, USUARIO no pagan
        }
        
        // 1. Buscar el proceso en la base de datos
        com.dbtest.model.Proceso proceso = procesoDAOMySQL.findByNombre(nombreProceso);
        if (proceso == null) {
            System.err.println("[X] Error: Proceso no encontrado en el sistema: " + nombreProceso);
            return false;
        }
        
        double costo = proceso.getCosto().doubleValue();
        
        try {
            // 1. Obtener cuenta corriente del cliente
            int usuarioId = usuarioActual.getId();
            System.out.println("[DEBUG] Buscando cuenta para usuario_id=" + usuarioId + " (username=" + usuarioActual.getUsername() + ")");
            CuentaCorriente cuenta = cuentaCorrienteDAO.findByUsuarioId(usuarioId);
            if (cuenta == null) {
                System.err.println("[X] Error: Cliente no tiene cuenta corriente asociada");
                System.err.println("[DEBUG] No se encontró registro en cuenta_corriente para usuario_id=" + usuarioId);
                return false;
            }
            System.out.println("[DEBUG] Cuenta encontrada: ID=" + cuenta.getId() + ", Saldo=" + cuenta.getSaldo());
            
            double saldoActual = cuenta.getSaldo().doubleValue();
            double limiteCredito = cuenta.getLimiteCredito().doubleValue();
            double saldoDisponible = saldoActual + limiteCredito;
            
            // 2. Validar si tiene fondos suficientes
            if (saldoDisponible < costo) {
                System.out.println("\n┌─────────────────────────────────────────────────────────┐");
                System.out.println("│          ❌ CONSULTA RECHAZADA POR FALTA DE FONDOS     │");
                System.out.println("└─────────────────────────────────────────────────────────┘");
                System.out.printf("\n[PRICING] Costo de la consulta: $%.2f\n", costo);
                System.out.printf("[BALANCE] Su saldo actual: $%.2f\n", saldoActual);
                System.out.printf("[CREDIT]  Su límite de crédito: $%.2f\n", limiteCredito);
                System.out.printf("[AVAILABLE] Saldo disponible: $%.2f\n", saldoDisponible);
                System.out.printf("\n[INFO] Le faltan $%.2f para realizar esta consulta.\n", costo - saldoDisponible);
                System.out.println("[TIP] Contacte al administrador para aumentar su límite de crédito.");
                return false;
            }
            
            // 3. Calcular nuevo saldo
            double nuevoSaldo = saldoActual - costo;
            
            // 4. Generar número de factura único
            String numeroFactura = "CONS-" + System.currentTimeMillis();
            
            // 5. Crear factura
            Factura factura = new Factura();
            factura.setUsuarioId(usuarioActual.getId());
            factura.setNumeroFactura(numeroFactura);
            factura.setConcepto("Consulta: " + proceso.getDescripcion());
            factura.setMonto(new java.math.BigDecimal(costo));
            factura.setFechaVencimiento(new java.sql.Date(System.currentTimeMillis()));
            
            // Si tiene saldo positivo después del cobro, marcar como PAGADA
            if (nuevoSaldo >= 0) {
                factura.setEstado("PAGADA");
            } else {
                // Si queda en negativo (usó crédito), marcar como PENDIENTE
                factura.setEstado("PENDIENTE");
            }
            
            boolean facturaCreada = facturaDAO.insert(factura);
            if (!facturaCreada) {
                System.err.println("[X] Error al crear factura");
                return false;
            }
            
            // 6. Actualizar cuenta corriente
            cuenta.setSaldo(new java.math.BigDecimal(nuevoSaldo));
            boolean cuentaActualizada = cuentaCorrienteDAO.update(cuenta);
            if (!cuentaActualizada) {
                System.err.println("[X] Error al actualizar cuenta corriente");
                return false;
            }
            
            // 7. Registrar movimiento
            MovimientoCuenta movimiento = new MovimientoCuenta();
            movimiento.setCuentaCorrienteId(cuenta.getId());
            movimiento.setTipo("DEBITO");
            movimiento.setMonto(new java.math.BigDecimal(costo));
            movimiento.setDescripcion("Cobro automático: " + proceso.getDescripcion());
            movimiento.setSaldoAnterior(new java.math.BigDecimal(saldoActual));
            movimiento.setSaldoNuevo(new java.math.BigDecimal(nuevoSaldo));
            movimiento.setFacturaId(factura.getId());
            
            boolean movimientoCreado = movimientoCuentaDAO.insert(movimiento);
            if (!movimientoCreado) {
                System.err.println("[X] Error al registrar movimiento");
            }
            
            // 8. Registrar solicitud de proceso
            com.dbtest.model.SolicitudProceso solicitud = new com.dbtest.model.SolicitudProceso();
            solicitud.setProcesoId(proceso.getId());
            solicitud.setUsuarioId(usuarioActual.getId());
            solicitud.setParametros("{}");
            solicitud.setPrioridad("NORMAL");
            solicitud.setEstado("COMPLETADO");
            
            Integer solicitudId = solicitudProcesoDAO.insert(solicitud);
            if (solicitudId != null) {
                // Actualizar con fechas de inicio y fin (proceso instantáneo)
                java.sql.Timestamp ahora = new java.sql.Timestamp(System.currentTimeMillis());
                solicitudProcesoDAO.actualizarEstado(solicitudId, "COMPLETADO", ahora, ahora);
            }
            
            // 9. Enviar notificación por mensaje interno
            try {
                com.dbtest.model.mongo.Message notificacion = new com.dbtest.model.mongo.Message();
                notificacion.setId(new org.bson.types.ObjectId()); // Generar ID único
                notificacion.setRemitenteId("SISTEMA");
                notificacion.setDestinatarioId(usuarioActual.getUsername());
                notificacion.setTipo("privado");
                notificacion.setContenido(String.format(
                    "💳 Cobro automático realizado:\n" +
                    "- Consulta: %s\n" +
                    "- Monto: $%.2f\n" +
                    "- Saldo anterior: $%.2f\n" +
                    "- Saldo actual: $%.2f\n" +
                    "- Factura: %s (%s)",
                    proceso.getDescripcion(), costo, saldoActual, nuevoSaldo, numeroFactura, factura.getEstado()
                ));
                notificacion.setFechaEnvio(new Date());
                messageDAO.insert(notificacion);
            } catch (Exception e) {
                System.err.println("[WARNING] No se pudo enviar notificación: " + e.getMessage());
            }
            
            // 10. Mostrar confirmación al usuario
            System.out.println("\n┌─────────────────────────────────────────────────────────┐");
            System.out.println("│          ✅ CONSULTA AUTORIZADA - COBRO REALIZADO       │");
            System.out.println("└─────────────────────────────────────────────────────────┘");
            System.out.printf("\n[CHARGE] Consulta: %s\n", proceso.getDescripcion());
            System.out.printf("[AMOUNT] Monto cobrado: $%.2f\n", costo);
            System.out.printf("[PREVIOUS] Saldo anterior: $%.2f\n", saldoActual);
            System.out.printf("[CURRENT] Saldo actual: $%.2f\n", nuevoSaldo);
            System.out.printf("[INVOICE] Factura: %s (Estado: %s)\n", numeroFactura, factura.getEstado());
            
            if (nuevoSaldo < 0) {
                System.out.printf("[CREDIT] ⚠️  Está usando crédito: $%.2f de $%.2f disponibles\n", 
                    Math.abs(nuevoSaldo), limiteCredito);
            }
            
            System.out.println("\n[OK] Procediendo con la consulta...\n");
            pausa();
            
            return true;
            
        } catch (Exception e) {
            System.err.println("[X] Error al procesar cobro: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== HISTORIAL DE PROCESOS ==========
    
    /**
     * Muestra el historial de procesos ejecutados por el usuario actual (CLIENT).
     */
    private static void verMisProcesos() {
        if (usuarioActual == null) {
            System.err.println("[X] Debe iniciar sesión primero");
            return;
        }
        
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           MIS PROCESOS EJECUTADOS - HISTORIAL              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Usuario: " + usuarioActual.getNombreCompleto() + " (" + usuarioActual.getUsername() + ")");
        System.out.println();
        
        try {
            List<com.dbtest.model.SolicitudProceso> solicitudes = 
                solicitudProcesoDAO.findByUsuario(usuarioActual.getId());
            
            if (solicitudes.isEmpty()) {
                System.out.println("[INFO] No ha ejecutado ningún proceso aún.");
                return;
            }
            
            System.out.println("Total de procesos ejecutados: " + solicitudes.size());
            System.out.println("─".repeat(100));
            System.out.printf("%-5s %-30s %-12s %-20s %-20s%n", 
                "ID", "PROCESO", "ESTADO", "FECHA SOLICITUD", "DURACIÓN");
            System.out.println("─".repeat(100));
            
            for (com.dbtest.model.SolicitudProceso sol : solicitudes) {
                // Calcular duración
                String duracion = "-";
                if (sol.getFechaInicio() != null && sol.getFechaFin() != null) {
                    long millis = sol.getFechaFin().getTime() - sol.getFechaInicio().getTime();
                    long segundos = millis / 1000;
                    if (segundos < 60) {
                        duracion = segundos + "s";
                    } else {
                        duracion = (segundos / 60) + "m " + (segundos % 60) + "s";
                    }
                }
                
                System.out.printf("%-5d %-30s %-12s %-20s %-20s%n",
                    sol.getId(),
                    sol.getProcesoNombre() != null ? sol.getProcesoNombre() : "Proceso #" + sol.getProcesoId(),
                    sol.getEstado(),
                    sol.getFechaSolicitud(),
                    duracion
                );
            }
            
            System.out.println("─".repeat(100));
            
            // Mostrar resumen de costos
            System.out.println("\n[TIP] Para ver el detalle de costos, consulte la opción 'Ver Mis Facturas'");
            
        } catch (Exception e) {
            System.err.println("[X] Error al obtener historial: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Muestra el historial global de todos los procesos ejecutados (ADMIN).
     */
    private static void verHistorialGlobalProcesos() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║        HISTORIAL GLOBAL DE PROCESOS - TODOS LOS USUARIOS   ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        try {
            List<com.dbtest.model.SolicitudProceso> solicitudes = solicitudProcesoDAO.findAll();
            
            if (solicitudes.isEmpty()) {
                System.out.println("[INFO] No hay procesos registrados en el sistema.");
                return;
            }
            
            System.out.println("Total de procesos en el sistema: " + solicitudes.size());
            System.out.println("─".repeat(110));
            System.out.printf("%-5s %-20s %-25s %-12s %-12s %-20s%n", 
                "ID", "USUARIO", "PROCESO", "ESTADO", "PRIORIDAD", "FECHA");
            System.out.println("─".repeat(110));
            
            for (com.dbtest.model.SolicitudProceso sol : solicitudes) {
                System.out.printf("%-5d %-20s %-25s %-12s %-12s %-20s%n",
                    sol.getId(),
                    sol.getUsuarioNombre() != null ? sol.getUsuarioNombre() : "Usuario #" + sol.getUsuarioId(),
                    sol.getProcesoNombre() != null ? sol.getProcesoNombre() : "Proceso #" + sol.getProcesoId(),
                    sol.getEstado(),
                    sol.getPrioridad(),
                    sol.getFechaSolicitud()
                );
            }
            
            System.out.println("─".repeat(110));
            
            // Estadísticas
            long completados = solicitudes.stream().filter(s -> "COMPLETADO".equals(s.getEstado())).count();
            long pendientes = solicitudes.stream().filter(s -> "PENDIENTE".equals(s.getEstado())).count();
            long enProceso = solicitudes.stream().filter(s -> "EN_PROCESO".equals(s.getEstado())).count();
            long errores = solicitudes.stream().filter(s -> "ERROR".equals(s.getEstado())).count();
            
            System.out.println("\n[ESTADÍSTICAS]");
            System.out.printf("  ✓ Completados: %d (%.1f%%)%n", completados, (completados * 100.0 / solicitudes.size()));
            System.out.printf("  ⏳ Pendientes: %d%n", pendientes);
            System.out.printf("  ⚙️  En proceso: %d%n", enProceso);
            System.out.printf("  ❌ Errores: %d%n", errores);
            
        } catch (Exception e) {
            System.err.println("[X] Error al obtener historial global: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 21. GESTIÓN DE SALDOS (CLIENT) ==========
    
    /**
     * Gestión de saldos para clientes (CLIENT).
     * Permite agregar dinero a la cuenta y consultar saldo/crédito.
     */
    private static void gestionarSaldos() {
        // Verificar que sea un usuario CLIENT
        if (usuarioActual == null) {
            System.out.println("\n[X] Debe iniciar sesión para acceder a esta función.");
            return;
        }
        
        if (!rolActual.equals("CLIENT")) {
            System.out.println("\n[X] ACCESO DENEGADO");
            System.out.println("   Esta función es exclusiva para clientes (CLIENT).");
            System.out.println("   Tu rol actual: " + rolActual);
            return;
        }
        
        boolean continuar = true;
        
        while (continuar) {
            System.out.println("\n╔═══════════════════════════════════════════════════════╗");
            System.out.println("║           GESTIÓN DE SALDOS - CLIENTE                ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println();
            System.out.println("  [1] Consultar Saldo y Crédito");
            System.out.println("  [2] Agregar Dinero a mi Cuenta");
            System.out.println("  [0] Volver al Menú Principal");
            System.out.println();
            System.out.print("Seleccione una opción: ");
            
            int opcion = leerEntero();
            scanner.nextLine(); // Consumir salto de línea
            
            switch (opcion) {
                case 1:
                    consultarSaldo();
                    break;
                case 2:
                    agregarDinero();
                    break;
                case 0:
                    continuar = false;
                    break;
                default:
                    System.out.println("[X] Opción inválida");
            }
            
            if (continuar && opcion != 0) {
                pausa();
            }
        }
    }
    
    /**
     * Consulta el saldo y crédito disponible del cliente.
     */
    private static void consultarSaldo() {
        System.out.println("\n┌──────────── CONSULTA DE SALDO ────────────┐");
        System.out.println();
        
        try {
            int usuarioId = usuarioActual.getId();
            CuentaCorriente cuenta = cuentaCorrienteDAO.findByUsuarioId(usuarioId);
            
            if (cuenta == null) {
                System.out.println("[!] No se encontró cuenta corriente para este usuario.");
                System.out.println("   Contacte al administrador.");
                return;
            }
            
            double saldoActual = cuenta.getSaldo().doubleValue();
            double limiteCredito = cuenta.getLimiteCredito().doubleValue();
            
            // Calcular crédito disponible (cuánto más puede gastar usando crédito)
            double creditoDisponible;
            if (saldoActual >= 0) {
                creditoDisponible = limiteCredito; // Si tiene saldo positivo, tiene todo el crédito disponible
            } else {
                creditoDisponible = limiteCredito + saldoActual; // Si está en negativo, el crédito disponible se reduce
            }
            
            double totalDisponible = saldoActual + limiteCredito;
            
            System.out.println("╔════════════════════════════════════════════════╗");
            System.out.println("║           ESTADO DE CUENTA CORRIENTE           ║");
            System.out.println("╚════════════════════════════════════════════════╝");
            System.out.println();
            System.out.println("👤 Cliente: " + usuarioActual.getNombreCompleto());
            System.out.println("🆔 Usuario: " + usuarioActual.getUsername());
            System.out.println();
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.printf("💰 SALDO ACTUAL:         $%,.2f\n", saldoActual);
            System.out.printf("💳 CRÉDITO DISPONIBLE:   $%,.2f / $%,.2f\n", creditoDisponible, limiteCredito);
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            
            System.out.printf("\n✓ TOTAL DISPONIBLE PARA CONSULTAS: $%,.2f\n", totalDisponible);
            
            // Mostrar estado del crédito
            if (saldoActual < 0) {
                double creditoUsado = Math.abs(saldoActual);
                double porcentajeUsado = (creditoUsado / limiteCredito) * 100;
                System.out.printf("\n⚠️  Usando crédito: $%,.2f (%.1f%% del límite)\n", creditoUsado, porcentajeUsado);
                System.out.printf("    Crédito restante: $%,.2f\n", creditoDisponible);
            } else {
                System.out.println("\n✓ Saldo positivo - Crédito completo disponible");
            }
            
        } catch (Exception e) {
            System.err.println("[X] Error al consultar saldo: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Permite al cliente agregar dinero a su cuenta.
     * Si el saldo es negativo (usando crédito), primero lo restablece hasta 0.
     * Una vez que el saldo llega a 0, continúa agregando al saldo positivo.
     * El límite de crédito siempre es 5000.
     */
    private static void agregarDinero() {
        System.out.println("\n┌──────────── AGREGAR DINERO ────────────┐");
        System.out.println();
        
        try {
            int usuarioId = usuarioActual.getId();
            CuentaCorriente cuenta = cuentaCorrienteDAO.findByUsuarioId(usuarioId);
            
            if (cuenta == null) {
                System.out.println("[!] No se encontró cuenta corriente para este usuario.");
                return;
            }
            
            double saldoActual = cuenta.getSaldo().doubleValue();
            double limiteCredito = cuenta.getLimiteCredito().doubleValue();
            double creditoRestante = limiteCredito + saldoActual;
            
            // Mostrar estado actual
            System.out.println("📊 ESTADO ACTUAL:");
            System.out.printf("  💰 Saldo:          $%,.2f\n", saldoActual);
            System.out.printf("  💳 Crédito usado:  $%,.2f\n", saldoActual < 0 ? Math.abs(saldoActual) : 0.0);
            System.out.printf("  📊 Límite crédito: $%,.2f\n", limiteCredito);
            System.out.printf("  ✓ Disponible:      $%,.2f\n", creditoRestante);
            System.out.println();
            
            // Solicitar monto
            System.out.print("💵 Ingrese el monto a agregar: $");
            double montoAgregar = leerDouble();
            scanner.nextLine(); // Consumir salto de línea
            
            if (montoAgregar <= 0) {
                System.out.println("[X] El monto debe ser mayor a 0.");
                return;
            }
            
            // Calcular nuevo saldo (simplemente sumamos el monto)
            double nuevoSaldo = saldoActual + montoAgregar;
            
            // Calcular distribución para mostrar al usuario
            double deudaActual = saldoActual < 0 ? Math.abs(saldoActual) : 0;
            double montoParaPagarDeuda = Math.min(montoAgregar, deudaActual);
            double montoParaSaldo = montoAgregar - montoParaPagarDeuda;
            
            // Calcular crédito disponible después de la operación
            double creditoDisponibleNuevo;
            if (nuevoSaldo >= 0) {
                creditoDisponibleNuevo = limiteCredito;
            } else {
                creditoDisponibleNuevo = limiteCredito + nuevoSaldo;
            }
            
            // Confirmar operación
            System.out.println("\n┌────────── DISTRIBUCIÓN DEL DINERO ──────────┐");
            System.out.printf("│ Monto total a agregar:    $%,.2f\n", montoAgregar);
            System.out.println("├─────────────────────────────────────────────┤");
            
            if (montoParaPagarDeuda > 0) {
                System.out.printf("│ → Pagar deuda/crédito:   $%,.2f\n", montoParaPagarDeuda);
                double deudaRestante = deudaActual - montoParaPagarDeuda;
                if (deudaRestante > 0) {
                    System.out.printf("│   (Deuda restante: $%,.2f)\n", deudaRestante);
                } else {
                    System.out.println("│   (Deuda saldada ✓)");
                }
            }
            
            if (montoParaSaldo > 0) {
                System.out.printf("│ → Agregar a saldo:       $%,.2f\n", montoParaSaldo);
            }
            
            System.out.println("├─────────────────────────────────────────────┤");
            System.out.printf("│ Saldo actual:             $%,.2f\n", saldoActual);
            System.out.printf("│ Saldo nuevo:              $%,.2f\n", nuevoSaldo);
            System.out.printf("│ Crédito disponible:       $%,.2f / $%,.2f\n", creditoDisponibleNuevo, limiteCredito);
            System.out.println("└─────────────────────────────────────────────┘");
            System.out.print("\n¿Confirmar operación? (S/N): ");
            
            String confirmacion = scanner.nextLine().trim().toUpperCase();
            
            if (!confirmacion.equals("S") && !confirmacion.equals("SI")) {
                System.out.println("[X] Operación cancelada.");
                return;
            }
            
            // Ejecutar la operación
            cuenta.setSaldo(new java.math.BigDecimal(nuevoSaldo));
            cuenta.setUltimaActualizacion(new java.sql.Timestamp(System.currentTimeMillis()));
            cuentaCorrienteDAO.update(cuenta);
            
            // Registrar movimiento
            MovimientoCuenta movimiento = new MovimientoCuenta();
            movimiento.setCuentaCorrienteId(cuenta.getId());
            movimiento.setTipo("ACREDITACION");
            movimiento.setMonto(new java.math.BigDecimal(montoAgregar));
            
            String descripcion = "Recarga de cuenta";
            if (montoParaPagarDeuda > 0) {
                descripcion += " - Pago de deuda: $" + String.format("%.2f", montoParaPagarDeuda);
            }
            if (montoParaSaldo > 0) {
                descripcion += " - Incremento saldo: $" + String.format("%.2f", montoParaSaldo);
            }
            
            movimiento.setDescripcion(descripcion);
            movimiento.setSaldoAnterior(new java.math.BigDecimal(saldoActual));
            movimiento.setSaldoNuevo(new java.math.BigDecimal(nuevoSaldo));
            movimiento.setFechaMovimiento(new java.sql.Timestamp(System.currentTimeMillis()));
            movimientoCuentaDAO.insert(movimiento);
            
            // Si el saldo pasó de negativo a positivo o cero, marcar facturas como pagadas
            int facturasPagadas = 0;
            if (saldoActual < 0 && nuevoSaldo >= 0) {
                facturasPagadas = facturaDAO.marcarFacturasPendientesComoPagadas(usuarioId);
                if (facturasPagadas > 0) {
                    System.out.println("\n[FACTURAS] ¡Deuda saldada!");
                    System.out.printf("   ✓ %d factura(s) pendiente(s) marcada(s) como PAGADA(S)\n", facturasPagadas);
                }
            }
            
            // Calcular crédito disponible final
            double creditoDisponibleFinal;
            if (nuevoSaldo >= 0) {
                creditoDisponibleFinal = limiteCredito;
            } else {
                creditoDisponibleFinal = limiteCredito + nuevoSaldo;
            }
            
            // Confirmación
            System.out.println("\n[OK] ¡Operación exitosa!");
            System.out.println("━".repeat(50));
            System.out.printf("✓ Dinero agregado:       $%,.2f\n", montoAgregar);
            System.out.printf("✓ Saldo nuevo:           $%,.2f\n", nuevoSaldo);
            System.out.printf("✓ Crédito disponible:    $%,.2f / $%,.2f (límite fijo)\n", creditoDisponibleFinal, limiteCredito);
            if (facturasPagadas > 0) {
                System.out.printf("✓ Facturas pagadas:      %d\n", facturasPagadas);
            }
            System.out.println("━".repeat(50));
            System.out.printf("\n💰 TOTAL DISPONIBLE: $%,.2f\n", nuevoSaldo + limiteCredito);
            
        } catch (Exception e) {
            System.err.println("[X] Error al agregar dinero: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
