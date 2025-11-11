package com.dbtest;

// DAOs
import com.dbtest.dao.UsuarioDAO;
import com.dbtest.dao.FacturaDAO;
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
import java.util.*;

/**
 * Terminal Interactiva - Sistema Poliglota
 * Demuestra integración de MySQL, MongoDB, Redis y ObjectDB
 */
public class MainPoliglota {
    
    private static Scanner scanner = new Scanner(System.in);
    
    // ========== ARQUITECTURA POLIGLOTA ==========
    
    // DAOs SQL (Transacciones ACID)
    private static UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static FacturaDAO facturaDAO = new FacturaDAO();
    
    // DAOs MongoDB (Datos masivos)
    private static SensorDataDAO sensorDataDAO = new SensorDataDAO();
    private static AlertLogDAO alertLogDAO = new AlertLogDAO();
    private static MessageDAO messageDAO = new MessageDAO();
    
    // DAOs ObjectDB (Grafo de objetos)
    private static ProcesoDAO procesoDAO = new ProcesoDAO();
    private static EjecucionDAO ejecucionDAO = new EjecucionDAO();

    public static void main(String[] args) {
        mostrarBanner();
        
        boolean continuar = true;
        while (continuar) {
            try {
                continuar = menuPrincipal();
            } catch (Exception e) {
                System.err.println("\n❌ Error: " + e.getMessage());
                System.out.println("\nPresione ENTER para continuar...");
                scanner.nextLine();
            }
        }
        
        System.out.println("\n👋 ¡Hasta luego!");
        scanner.close();
    }
    
    private static void mostrarBanner() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║   🌡️  SISTEMA DE GESTIÓN DE SENSORES - POLIGLOTA  🌡️         ║");
        System.out.println("║                                                               ║");
        System.out.println("║   MySQL (ACID) | MongoDB (Masivo) | Redis (Cache) | ObjectDB ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝\n");
    }
    
    private static boolean menuPrincipal() {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│           MENÚ PRINCIPAL - DEMO POLIGLOTA           │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("  1️⃣  Ver Estado de las 4 Bases de Datos");
        System.out.println("  2️⃣  Registrar Medición de Sensor (MongoDB + Redis)");
        System.out.println("  3️⃣  Ver Estadísticas de Sensores (MongoDB)");
        System.out.println("  4️⃣  Consultar Caché de Redis");
        System.out.println("  5️⃣  Ver Procesos Disponibles (ObjectDB)");
        System.out.println("  6️⃣  Ver Historial de Ejecuciones (ObjectDB)");
        System.out.println("  7️⃣  Ver Usuarios del Sistema (MySQL)");
        System.out.println("  8️⃣  Ver Facturas (MySQL)");
        System.out.println("  9️⃣  Ver Mensajes (MongoDB)");
        System.out.println("  🔟  Ver Alertas (MongoDB)");
        System.out.println("  0️⃣  Salir");
        System.out.println();
        System.out.print("Seleccione una opción (0-10): ");
        
        int opcion = leerEntero();
        
        switch (opcion) {
            case 1:
                verEstadoSistema();
                break;
            case 2:
                registrarMedicion();
                break;
            case 3:
                verEstadisticasSensores();
                break;
            case 4:
                consultarCacheRedis();
                break;
            case 5:
                verProcesosObjectDB();
                break;
            case 6:
                verHistorialEjecuciones();
                break;
            case 7:
                verUsuariosMySQL();
                break;
            case 8:
                verFacturasMySQL();
                break;
            case 9:
                verMensajesMongoDB();
                break;
            case 10:
                verAlertasMongoDB();
                break;
            case 0:
                return false;
            default:
                System.out.println("❌ Opción inválida");
        }
        
        pausa();
        return true;
    }
    
    // ========== 1. ESTADO DEL SISTEMA ==========
    
    private static void verEstadoSistema() {
        System.out.println("\n┌──────────── ESTADO DEL SISTEMA ────────────┐");
        System.out.println();
        
        // Test MySQL
        System.out.print("📊 MySQL (DolphinDB)...... ");
        try {
            boolean ok = SQLConnectionManager.testConnection();
            System.out.println(ok ? "✅ CONECTADO" : "❌ ERROR");
            if (ok) {
                int numUsuarios = usuarioDAO.getAll().size();
                int numFacturas = facturaDAO.getAll().size();
                System.out.println("   └─ Usuarios: " + numUsuarios);
                System.out.println("   └─ Facturas: " + numFacturas);
            }
        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
        }
        
        // Test MongoDB
        System.out.print("\n📊 MongoDB................ ");
        try {
            MongoDatabase db = MongoConnectionManager.getDatabase();
            db.runCommand(new Document("ping", 1));
            System.out.println("✅ CONECTADO");
            
            int numSensores = sensorDataDAO.findAll().size();
            int numAlertas = alertLogDAO.findAll().size();
            int numMensajes = messageDAO.findAll().size();
            
            System.out.println("   └─ Mediciones: " + numSensores);
            System.out.println("   └─ Alertas: " + numAlertas);
            System.out.println("   └─ Mensajes: " + numMensajes);
        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
        }
        
        // Test Redis
        System.out.print("\n📊 Redis (Memurai)........ ");
        try {
            Jedis jedis = RedisConnectionManager.getJedis();
            String pong = jedis.ping();
            System.out.println("PONG".equals(pong) ? "✅ CONECTADO" : "❌ ERROR");
            System.out.println("   └─ Keys en caché: " + jedis.dbSize());
            jedis.close();
        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
        }
        
        // Test ObjectDB
        System.out.print("\n📊 ObjectDB............... ");
        try {
            List<com.dbtest.model.objectdb.Proceso> procesos = procesoDAO.findAll();
            int numEjecuciones = ejecucionDAO.findAll().size();
            System.out.println("✅ CONECTADO");
            System.out.println("   └─ Procesos: " + procesos.size());
            System.out.println("   └─ Ejecuciones: " + numEjecuciones);
        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
        }
        
        System.out.println("\n✨ ARQUITECTURA POLIGLOTA FUNCIONANDO ✨");
    }
    
    // ========== 2. REGISTRAR MEDICIÓN (MongoDB + Redis) ==========
    
    private static void registrarMedicion() {
        System.out.println("\n┌──────────── REGISTRAR MEDICIÓN ────────────┐");
        System.out.println("📝 MongoDB (persistencia) + Redis (caché)");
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
            
            // Generar alertas si es necesario
            List<com.dbtest.model.mongo.Alerta> alertas = new ArrayList<>();
            if (temperatura > 40) {
                com.dbtest.model.mongo.Alerta alerta = new com.dbtest.model.mongo.Alerta();
                alerta.setTipo("temperatura_alta");
                alerta.setNivel("crítica");
                alerta.setDescripcion("Temperatura extrema: " + temperatura + "°C");
                alerta.setFecha(new Date());
                alertas.add(alerta);
            }
            sensorData.setAlertas(alertas);
            
            sensorDataDAO.insert(sensorData);
            System.out.println("\n✅ [MongoDB] Medición guardada con ID: " + sensorData.getId());
            
            // 2. Cachear en Redis
            LocalDateTime now = LocalDateTime.now();
            SensorReading reading = new SensorReading();
            reading.setSensorId(sensorId);
            reading.setTemperatura(temperatura);
            reading.setHumedad(humedad);
            reading.setCiudad(ciudad);
            reading.setTimestamp(now);
            reading.setEstadoSensor("operativo");
            RedisManager.cacheSensorReading(reading);
            
            System.out.println("✅ [Redis] Medición cacheada (TTL: 5 min)");
            
            if (!alertas.isEmpty()) {
                System.out.println("⚠️  " + alertas.size() + " alerta(s) generada(s)");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 3. ESTADÍSTICAS DE SENSORES (MongoDB) ==========
    
    private static void verEstadisticasSensores() {
        System.out.println("\n┌──────────── ESTADÍSTICAS DE SENSORES ────────────┐");
        System.out.println("📊 Análisis desde MongoDB");
        System.out.println();
        
        System.out.print("ID Sensor (o 'all' para todos): ");
        String sensorId = scanner.nextLine().trim();
        
        try {
            List<SensorData> datos;
            
            if ("all".equalsIgnoreCase(sensorId)) {
                datos = sensorDataDAO.findAll();
                System.out.println("\n📈 Estadísticas Globales:");
            } else {
                datos = sensorDataDAO.findBySensorId(sensorId);
                System.out.println("\n📈 Estadísticas para sensor: " + sensorId);
            }
            
            if (datos.isEmpty()) {
                System.out.println("⚠️  No hay datos disponibles");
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
            System.out.println("   🌡️  TEMPERATURA:");
            System.out.println("      Máxima: " + String.format("%.2f", tempMax) + "°C");
            System.out.println("      Mínima: " + String.format("%.2f", tempMin) + "°C");
            System.out.println("      Promedio: " + String.format("%.2f", tempSum / count) + "°C");
            System.out.println();
            System.out.println("   💧 HUMEDAD:");
            System.out.println("      Máxima: " + String.format("%.2f", humMax) + "%");
            System.out.println("      Mínima: " + String.format("%.2f", humMin) + "%");
            System.out.println("      Promedio: " + String.format("%.2f", humSum / count) + "%");
            System.out.println();
            System.out.println("   ⚠️  Alertas generadas: " + alertasTotal);
            
            // Mostrar promedio por ciudad
            Map<String, Double> promedios = sensorDataDAO.getPromedioTemperaturaPorCiudad();
            if (!promedios.isEmpty()) {
                System.out.println("\n   📍 PROMEDIO POR CIUDAD:");
                for (Map.Entry<String, Double> entry : promedios.entrySet()) {
                    System.out.printf("      %s: %.2f°C\n", entry.getKey(), entry.getValue());
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 4. CACHÉ DE REDIS ==========
    
    private static void consultarCacheRedis() {
        System.out.println("\n┌──────────── CACHÉ DE REDIS ────────────┐");
        System.out.println("⚡ Consulta ultra-rápida (< 1ms)");
        System.out.println();
        
        System.out.print("ID Sensor: ");
        String sensorId = scanner.nextLine().trim();
        
        try {
            SensorReading cached = RedisManager.getCachedSensorReading(sensorId);
            
            if (cached != null) {
                System.out.println("\n✅ Datos en caché:");
                System.out.println("   Sensor ID: " + cached.getSensorId());
                System.out.println("   Temperatura: " + cached.getTemperatura() + "°C");
                System.out.println("   Humedad: " + cached.getHumedad() + "%");
                System.out.println("   Ciudad: " + cached.getCiudad());
                System.out.println("   Timestamp: " + cached.getTimestamp());
                System.out.println("   Estado: " + cached.getEstadoSensor());
                System.out.println("\n⚡ Latencia: < 1ms (desde Redis)");
            } else {
                System.out.println("\n⚠️  No hay datos en caché para este sensor");
                System.out.println("💡 Tip: Registre una medición primero (opción 2)");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 5. PROCESOS OBJECTDB ==========
    
    private static void verProcesosObjectDB() {
        System.out.println("\n┌──────────── PROCESOS DISPONIBLES (ObjectDB) ────────────┐");
        System.out.println("🗄️  Grafo de objetos con relaciones bidireccionales");
        System.out.println();
        
        try {
            List<com.dbtest.model.objectdb.Proceso> procesos = procesoDAO.findAll();
            
            System.out.println("📋 Total: " + procesos.size() + " procesos");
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
            System.err.println("❌ Error: " + e.getMessage());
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
                
                System.out.println("\n📊 Estadísticas:");
                System.out.println("   Completadas: " + completadas + " (" + (completadas * 100 / ejecuciones.size()) + "%)");
                System.out.println("   Errores: " + errores + " (" + (errores * 100 / ejecuciones.size()) + "%)");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 7. USUARIOS MYSQL ==========
    
    private static void verUsuariosMySQL() {
        System.out.println("\n┌──────────── USUARIOS DEL SISTEMA (MySQL) ────────────┐");
        System.out.println();
        
        try {
            List<Usuario> usuarios = usuarioDAO.getAll();
            
            System.out.println("👥 Total: " + usuarios.size() + " usuarios");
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
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 8. FACTURAS MYSQL ==========
    
    private static void verFacturasMySQL() {
        System.out.println("\n┌──────────── FACTURAS (MySQL) ────────────┐");
        System.out.println();
        
        try {
            List<Factura> facturas = facturaDAO.getAll();
            
            System.out.println("💰 Total: " + facturas.size() + " facturas");
            System.out.println("─".repeat(80));
            
            for (Factura f : facturas) {
                System.out.printf("│ %s │ Usuario: %d │ $%.2f │ %s │\n",
                    f.getNumeroFactura(),
                    f.getUsuarioId(),
                    f.getMonto(),
                    f.getEstado()
                );
            }
            
            System.out.println("─".repeat(80));
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 9. MENSAJES MONGODB ==========
    
    private static void verMensajesMongoDB() {
        System.out.println("\n┌──────────── MENSAJES (MongoDB) ────────────┐");
        System.out.println();
        
        try {
            List<Message> mensajes = messageDAO.findAll();
            
            System.out.println("💬 Total: " + mensajes.size() + " mensajes");
            System.out.println("─".repeat(80));
            
            int limite = Math.min(10, mensajes.size());
            for (int i = 0; i < limite; i++) {
                Message m = mensajes.get(i);
                String tipo = "privado".equals(m.getTipo()) ? "Privado" : "Grupal";
                String preview = m.getContenido().length() > 40 
                    ? m.getContenido().substring(0, 40) + "..." 
                    : m.getContenido();
                System.out.printf("│ %s │ De: %s → Para: %s │ %s │\n", tipo, m.getRemitenteId(), m.getDestinatarioId(), preview);
            }
            
            if (mensajes.size() > 10) {
                System.out.println("   ... y " + (mensajes.size() - 10) + " mensajes más");
            }
            
            System.out.println("─".repeat(80));
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ========== 10. ALERTAS MONGODB ==========
    
    private static void verAlertasMongoDB() {
        System.out.println("\n┌──────────── ALERTAS (MongoDB) ────────────┐");
        System.out.println();
        
        try {
            List<AlertLog> alertas = alertLogDAO.findAll();
            
            System.out.println("⚠️  Total: " + alertas.size() + " alertas");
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
            System.err.println("❌ Error: " + e.getMessage());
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
}
