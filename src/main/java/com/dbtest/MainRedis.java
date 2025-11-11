package com.dbtest;

import com.dbtest.dao.redis.RedisManager;
import com.dbtest.db.RedisConnectionManager;
import com.dbtest.model.redis.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Programa principal para el módulo Redis/Memurai.
 * 
 * Demuestra el uso de Redis para:
 * 1. Sesiones activas de usuario (Hash con TTL)
 * 2. Caché de lecturas de sensores (String JSON con TTL)
 * 3. Cola de alertas en tiempo real (List)
 * 4. Ranking de procesos ejecutados (Sorted Set)
 */
public class MainRedis {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("    MÓDULO REDIS - POLIGLOTA PROJECT");
        System.out.println("==============================================\n");

        try {
            // 1. Verificar conexión
            System.out.println(">>> Paso 1: Verificando conexión a Redis/Memurai...");
            if (!RedisConnectionManager.testConnection()) {
                System.err.println("✗ No se pudo conectar a Redis. Verifica que el servicio esté activo.");
                return;
            }
            System.out.println("✓ Conexión a Redis exitosa.\n");

            // 2. Limpiar datos anteriores
            System.out.println(">>> Paso 2: Limpiando datos anteriores...");
            RedisManager.clearAll();
            System.out.println("✓ Datos limpiados correctamente.\n");

            // 3. Insertar datos de prueba
            System.out.println(">>> Paso 3: Insertando datos de prueba...\n");
            insertarDatosPrueba();

            // 4. Ejecutar consultas de demostración
            System.out.println("\n>>> Paso 4: Ejecutando consultas de demostración...\n");
            ejecutarConsultas();

            System.out.println("\n==============================================");
            System.out.println("    EJECUCIÓN COMPLETADA EXITOSAMENTE");
            System.out.println("==============================================");

        } catch (Exception e) {
            System.err.println("\n✗ Error durante la ejecución:");
            e.printStackTrace();
        } finally {
            // Cerrar conexión
            RedisConnectionManager.close();
            System.out.println("\n✓ Conexión a Redis cerrada.");
        }
    }

    /**
     * Inserta datos de prueba en todas las estructuras Redis.
     */
    private static void insertarDatosPrueba() {
        // ========== SESIONES ACTIVAS ==========
        System.out.println("┌─────────────────────────────────────────────┐");
        System.out.println("│  Insertando Sesiones Activas (Hash + TTL)  │");
        System.out.println("└─────────────────────────────────────────────┘");

        SessionData session1 = new SessionData(
            "USR-101", "admin", "ADMIN",
            LocalDateTime.now().minusMinutes(10),
            LocalDateTime.now(),
            "192.168.1.100"
        );
        RedisManager.saveSession(session1);

        SessionData session2 = new SessionData(
            "USR-102", "operador", "OPERATOR",
            LocalDateTime.now().minusMinutes(5),
            LocalDateTime.now(),
            "192.168.1.101"
        );
        RedisManager.saveSession(session2);

        SessionData session3 = new SessionData(
            "USR-103", "invitado", "GUEST",
            LocalDateTime.now().minusMinutes(2),
            LocalDateTime.now(),
            "192.168.1.102"
        );
        RedisManager.saveSession(session3);

        System.out.println("✓ 3 sesiones insertadas (TTL: 30 minutos)");
        System.out.println("  - USR-101: admin (ADMIN)");
        System.out.println("  - USR-102: operador (OPERATOR)");
        System.out.println("  - USR-103: invitado (GUEST)");

        // ========== CACHÉ DE SENSORES ==========
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.println("│  Insertando Caché de Sensores (JSON + TTL) │");
        System.out.println("└─────────────────────────────────────────────┘");

        SensorReading reading1 = new SensorReading(
            "SENSOR-001", LocalDateTime.now(), 42.5, 15.0, "Madrid", "operativo"
        );
        RedisManager.cacheSensorReading(reading1);

        SensorReading reading2 = new SensorReading(
            "SENSOR-002", LocalDateTime.now(), 28.3, 85.0, "Barcelona", "operativo"
        );
        RedisManager.cacheSensorReading(reading2);

        SensorReading reading3 = new SensorReading(
            "SENSOR-006", LocalDateTime.now(), 43.0, 18.0, "Buenos Aires", "alerta"
        );
        RedisManager.cacheSensorReading(reading3);

        System.out.println("✓ 3 lecturas cacheadas (TTL: 5 minutos)");
        System.out.println("  - SENSOR-001: Madrid (42.5°C, 15% humedad)");
        System.out.println("  - SENSOR-002: Barcelona (28.3°C, 85% humedad)");
        System.out.println("  - SENSOR-006: Buenos Aires (43.0°C, 18% humedad)");

        // ========== COLA DE ALERTAS ==========
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.println("│  Insertando Cola de Alertas (List FIFO)    │");
        System.out.println("└─────────────────────────────────────────────┘");

        Alert alert1 = new Alert(
            "SENSOR-001", "climatica", "critica",
            "Temperatura > 40°C detectada en Madrid", LocalDateTime.now()
        );
        RedisManager.enqueueAlert(alert1);

        Alert alert2 = new Alert(
            "SENSOR-002", "climatica", "media",
            "Humedad > 80% detectada en Barcelona", LocalDateTime.now()
        );
        RedisManager.enqueueAlert(alert2);

        Alert alert3 = new Alert(
            "SENSOR-006", "climatica", "critica",
            "Temperatura crítica 43°C en Buenos Aires", LocalDateTime.now()
        );
        RedisManager.enqueueAlert(alert3);

        Alert alert4 = new Alert(
            "SENSOR-004", "tecnica", "leve",
            "Sensor requiere calibración", LocalDateTime.now()
        );
        RedisManager.enqueueAlert(alert4);

        System.out.println("✓ 4 alertas encoladas (FIFO)");
        System.out.println("  - [CRÍTICA] SENSOR-001: Temperatura > 40°C");
        System.out.println("  - [MEDIA] SENSOR-002: Humedad > 80%");
        System.out.println("  - [CRÍTICA] SENSOR-006: Temperatura 43°C");
        System.out.println("  - [LEVE] SENSOR-004: Calibración necesaria");

        // ========== RANKING DE PROCESOS ==========
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.println("│  Insertando Ranking de Procesos (ZSET)     │");
        System.out.println("└─────────────────────────────────────────────┘");

        RedisManager.setProcessCount("informe_temperatura", 15);
        RedisManager.setProcessCount("alerta_humedad", 8);
        RedisManager.setProcessCount("exportacion_datos", 12);
        RedisManager.setProcessCount("limpieza_cache", 5);
        RedisManager.setProcessCount("backup_diario", 3);

        System.out.println("✓ 5 tipos de procesos en ranking inicial:");
        System.out.println("  - informe_temperatura: 15 ejecuciones");
        System.out.println("  - exportacion_datos: 12 ejecuciones");
        System.out.println("  - alerta_humedad: 8 ejecuciones");
        System.out.println("  - limpieza_cache: 5 ejecuciones");
        System.out.println("  - backup_diario: 3 ejecuciones");
    }

    /**
     * Ejecuta consultas de demostración sobre las estructuras Redis.
     */
    private static void ejecutarConsultas() {
        consultasSesiones();
        consultasCacheSensores();
        consultasColaAlertas();
        consultasRankingProcesos();
        estadisticasGenerales();
    }

    private static void consultasSesiones() {
        System.out.println("┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Sesiones Activas           │");
        System.out.println("└──────────────────────────────────────────────┘");

        // Consulta 1: Todas las sesiones activas
        System.out.println("\n[Consulta 1] Todas las sesiones activas:");
        List<SessionData> sessions = RedisManager.getAllActiveSessions();
        System.out.println("Total: " + sessions.size() + " sesiones activas.");
        for (SessionData session : sessions) {
            System.out.println("  → " + session.getUsername() + " (" + session.getRole() + ") - IP: " + session.getIpAddress());
        }

        // Consulta 2: Sesión específica
        System.out.println("\n[Consulta 2] Detalles de sesión USR-101:");
        SessionData adminSession = RedisManager.getSession("USR-101");
        if (adminSession != null) {
            System.out.println("  " + adminSession);
        }

        // Operación 3: Actualizar último acceso
        System.out.println("\n[Operación 3] Actualizando último acceso de USR-102...");
        RedisManager.updateSessionAccess("USR-102");
        System.out.println("✓ Último acceso actualizado y TTL renovado.");
    }

    private static void consultasCacheSensores() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Caché de Sensores          │");
        System.out.println("└──────────────────────────────────────────────┘");

        // Consulta 1: Todas las lecturas cacheadas
        System.out.println("\n[Consulta 1] Todas las lecturas cacheadas:");
        List<SensorReading> readings = RedisManager.getAllCachedReadings();
        System.out.println("Total: " + readings.size() + " sensores en caché.");
        for (SensorReading reading : readings) {
            System.out.printf("  → %s (%s): %.1f°C, %.1f%% humedad%n",
                reading.getSensorId(), reading.getCiudad(),
                reading.getTemperatura(), reading.getHumedad());
        }

        // Consulta 2: Lectura específica
        System.out.println("\n[Consulta 2] Lectura cacheada de SENSOR-001:");
        SensorReading cached = RedisManager.getCachedSensorReading("SENSOR-001");
        if (cached != null) {
            System.out.println("  " + cached);
        } else {
            System.out.println("  ✗ No encontrado en caché (puede haber expirado).");
        }

        // Operación 3: Invalidar caché
        System.out.println("\n[Operación 3] Invalidando caché de SENSOR-002...");
        RedisManager.invalidateSensorCache("SENSOR-002");
        System.out.println("✓ Caché invalidado correctamente.");
    }

    private static void consultasColaAlertas() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Cola de Alertas            │");
        System.out.println("└──────────────────────────────────────────────┘");

        // Consulta 1: Tamaño de la cola
        System.out.println("\n[Consulta 1] Tamaño de la cola de alertas:");
        long queueSize = RedisManager.getAlertsQueueSize();
        System.out.println("  → " + queueSize + " alertas pendientes");

        // Consulta 2: Ver todas las alertas sin desencolar
        System.out.println("\n[Consulta 2] Ver todas las alertas (peek):");
        List<Alert> allAlerts = RedisManager.peekAllAlerts();
        for (int i = 0; i < allAlerts.size(); i++) {
            Alert alert = allAlerts.get(i);
            System.out.printf("  [%d] [%s] %s - %s%n",
                i + 1, alert.getNivel().toUpperCase(), alert.getSensorId(), alert.getMensaje());
        }

        // Operación 3: Desencolar 2 alertas (procesarlas)
        System.out.println("\n[Operación 3] Procesando alertas (desencolando FIFO):");
        for (int i = 1; i <= 2; i++) {
            Alert alert = RedisManager.dequeueAlert();
            if (alert != null) {
                System.out.printf("  ✓ Procesada: [%s] %s - %s%n",
                    alert.getNivel(), alert.getSensorId(), alert.getMensaje());
            }
        }

        long remainingAlerts = RedisManager.getAlertsQueueSize();
        System.out.println("  → " + remainingAlerts + " alertas restantes en cola");
    }

    private static void consultasRankingProcesos() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Ranking de Procesos        │");
        System.out.println("└──────────────────────────────────────────────┘");

        // Consulta 1: Ranking completo
        System.out.println("\n[Consulta 1] Ranking completo de procesos:");
        List<ProcessMetric> fullRanking = RedisManager.getProcessRanking();
        for (int i = 0; i < fullRanking.size(); i++) {
            ProcessMetric metric = fullRanking.get(i);
            System.out.printf("  #%d → %s: %d ejecuciones%n",
                i + 1, metric.getProcessType(), (int)metric.getExecutionCount());
        }

        // Consulta 2: Top 3 procesos
        System.out.println("\n[Consulta 2] Top 3 procesos más ejecutados:");
        List<ProcessMetric> top3 = RedisManager.getTopProcesses(3);
        for (int i = 0; i < top3.size(); i++) {
            ProcessMetric metric = top3.get(i);
            System.out.printf("  🏆 #%d → %s: %d ejecuciones%n",
                i + 1, metric.getProcessType(), (int)metric.getExecutionCount());
        }

        // Operación 3: Incrementar contador
        System.out.println("\n[Operación 3] Simulando nuevas ejecuciones:");
        RedisManager.incrementProcessCount("informe_temperatura", 3);
        RedisManager.incrementProcessCount("alerta_humedad", 2);
        System.out.println("  ✓ informe_temperatura: +3 ejecuciones");
        System.out.println("  ✓ alerta_humedad: +2 ejecuciones");

        System.out.println("\n[Consulta 4] Ranking actualizado (Top 3):");
        List<ProcessMetric> updatedTop3 = RedisManager.getTopProcesses(3);
        for (int i = 0; i < updatedTop3.size(); i++) {
            ProcessMetric metric = updatedTop3.get(i);
            System.out.printf("  🏆 #%d → %s: %d ejecuciones%n",
                i + 1, metric.getProcessType(), (int)metric.getExecutionCount());
        }
    }

    private static void estadisticasGenerales() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       ESTADÍSTICAS GENERALES                 │");
        System.out.println("└──────────────────────────────────────────────┘\n");

        Map<String, Object> stats = RedisManager.getStatistics();
        System.out.println("Resumen del estado actual de Redis:");
        System.out.println("  → Sesiones activas: " + stats.get("activeSessions"));
        System.out.println("  → Sensores cacheados: " + stats.get("cachedSensors"));
        System.out.println("  → Alertas pendientes: " + stats.get("pendingAlerts"));
        System.out.println("  → Tipos de procesos en ranking: " + stats.get("processTypes"));
    }
}
