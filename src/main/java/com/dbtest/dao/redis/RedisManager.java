package com.dbtest.dao.redis;

import com.dbtest.db.RedisConnectionManager;
import com.dbtest.model.redis.*;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.resps.Tuple;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Clase utilitaria para gestionar operaciones Redis.
 * Implementa funcionalidades de:
 * - Gestión de sesiones activas (Hash con TTL)
 * - Caché de lecturas de sensores (String JSON con TTL)
 * - Cola de alertas en tiempo real (List)
 * - Ranking de procesos ejecutados (Sorted Set)
 */
public class RedisManager {

    // ========== OPERACIONES DE SESIONES ==========

    /**
     * Guarda una sesión de usuario en Redis con expiración de 30 minutos.
     * Key: session:{userId}
     * Estructura: Hash
     */
    public static void saveSession(SessionData session) {
        String key = "session:" + session.getUserId();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.hset(key, session.toMap());
            jedis.expire(key, 1800); // 30 minutos en segundos
        }
    }

    /**
     * Obtiene una sesión de usuario desde Redis.
     * @param userId ID del usuario
     * @return SessionData o null si no existe
     */
    public static SessionData getSession(String userId) {
        String key = "session:" + userId;
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            Map<String, String> data = jedis.hgetAll(key);
            if (data == null || data.isEmpty()) {
                return null;
            }
            return SessionData.fromMap(data);
        }
    }

    /**
     * Actualiza el último acceso de una sesión.
     * @param userId ID del usuario
     */
    public static void updateSessionAccess(String userId) {
        String key = "session:" + userId;
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            if (jedis.exists(key)) {
                jedis.hset(key, "lastAccess", LocalDateTime.now().toString());
                jedis.expire(key, 1800); // Renueva expiración
            }
        }
    }

    /**
     * Elimina una sesión de usuario (logout).
     * @param userId ID del usuario
     */
    public static void deleteSession(String userId) {
        String key = "session:" + userId;
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.del(key);
        }
    }

    /**
     * Lista todas las sesiones activas.
     * @return Lista de SessionData
     */
    public static List<SessionData> getAllActiveSessions() {
        List<SessionData> sessions = new ArrayList<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            Set<String> keys = jedis.keys("session:*");
            for (String key : keys) {
                Map<String, String> data = jedis.hgetAll(key);
                if (!data.isEmpty()) {
                    sessions.add(SessionData.fromMap(data));
                }
            }
        }
        return sessions;
    }

    // ========== OPERACIONES DE CACHÉ DE SENSORES ==========

    /**
     * Guarda una lectura reciente de sensor con expiración de 5 minutos.
     * Key: sensor:{sensorId}:lastReading
     * Estructura: String (JSON)
     */
    public static void cacheSensorReading(SensorReading reading) {
        String key = "sensor:" + reading.getSensorId() + ":lastReading";
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.setex(key, 300, reading.toJson()); // 5 minutos
        }
    }

    /**
     * Obtiene la lectura más reciente de un sensor desde el caché.
     * @param sensorId ID del sensor
     * @return SensorReading o null si no está en caché
     */
    public static SensorReading getCachedSensorReading(String sensorId) {
        String key = "sensor:" + sensorId + ":lastReading";
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            String json = jedis.get(key);
            if (json == null || json.isEmpty()) {
                return null;
            }
            return SensorReading.fromJson(json);
        }
    }

    /**
     * Obtiene todas las lecturas cacheadas de sensores.
     * @return Lista de SensorReading
     */
    public static List<SensorReading> getAllCachedReadings() {
        List<SensorReading> readings = new ArrayList<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            Set<String> keys = jedis.keys("sensor:*:lastReading");
            for (String key : keys) {
                String json = jedis.get(key);
                if (json != null && !json.isEmpty()) {
                    readings.add(SensorReading.fromJson(json));
                }
            }
        }
        return readings;
    }

    /**
     * Elimina la lectura cacheada de un sensor.
     * @param sensorId ID del sensor
     */
    public static void invalidateSensorCache(String sensorId) {
        String key = "sensor:" + sensorId + ":lastReading";
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.del(key);
        }
    }

    // ========== OPERACIONES DE COLA DE ALERTAS ==========

    /**
     * Encola una alerta (inserta al inicio de la lista).
     * Key: alertsQueue
     * Estructura: List
     */
    public static void enqueueAlert(Alert alert) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.lpush("alertsQueue", alert.toJson());
        }
    }

    /**
     * Desencola una alerta (extrae del final de la lista - FIFO).
     * @return Alert o null si la cola está vacía
     */
    public static Alert dequeueAlert() {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            String json = jedis.rpop("alertsQueue");
            if (json == null || json.isEmpty()) {
                return null;
            }
            return Alert.fromJson(json);
        }
    }

    /**
     * Desencola una alerta con bloqueo (espera si no hay alertas).
     * @param timeoutSeconds Segundos a esperar (0 = infinito)
     * @return Alert o null si timeout
     */
    public static Alert dequeueAlertBlocking(int timeoutSeconds) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            List<String> result = jedis.brpop(timeoutSeconds, "alertsQueue");
            if (result == null || result.size() < 2) {
                return null;
            }
            return Alert.fromJson(result.get(1)); // índice 1 contiene el valor
        }
    }

    /**
     * Obtiene el tamaño de la cola de alertas.
     * @return Número de alertas pendientes
     */
    public static long getAlertsQueueSize() {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            return jedis.llen("alertsQueue");
        }
    }

    /**
     * Obtiene todas las alertas pendientes sin eliminarlas de la cola.
     * @return Lista de Alert
     */
    public static List<Alert> peekAllAlerts() {
        List<Alert> alerts = new ArrayList<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            List<String> jsonList = jedis.lrange("alertsQueue", 0, -1);
            for (String json : jsonList) {
                alerts.add(Alert.fromJson(json));
            }
        }
        return alerts;
    }

    /**
     * Limpia completamente la cola de alertas.
     */
    public static void clearAlertsQueue() {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.del("alertsQueue");
        }
    }

    // ========== OPERACIONES DE RANKING DE PROCESOS ==========

    /**
     * Incrementa el contador de ejecuciones de un tipo de proceso.
     * Key: processRanking
     * Estructura: Sorted Set (ZSET)
     */
    public static void incrementProcessCount(String processType, double increment) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.zincrby("processRanking", increment, processType);
        }
    }

    /**
     * Establece directamente el contador de un tipo de proceso.
     */
    public static void setProcessCount(String processType, double count) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.zadd("processRanking", count, processType);
        }
    }

    /**
     * Obtiene el ranking completo de procesos ordenado descendente.
     * @return Lista de ProcessMetric ordenada por ejecuciones
     */
    public static List<ProcessMetric> getProcessRanking() {
        List<ProcessMetric> ranking = new ArrayList<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            List<Tuple> results = jedis.zrevrangeWithScores("processRanking", 0, -1);
            for (Tuple tuple : results) {
                ranking.add(new ProcessMetric(tuple.getElement(), tuple.getScore()));
            }
        }
        return ranking;
    }

    /**
     * Obtiene el top N de procesos más ejecutados.
     * @param topN Número de procesos a retornar
     * @return Lista de ProcessMetric
     */
    public static List<ProcessMetric> getTopProcesses(int topN) {
        List<ProcessMetric> ranking = new ArrayList<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            List<Tuple> results = jedis.zrevrangeWithScores("processRanking", 0, topN - 1);
            for (Tuple tuple : results) {
                ranking.add(new ProcessMetric(tuple.getElement(), tuple.getScore()));
            }
        }
        return ranking;
    }

    /**
     * Obtiene el número de ejecuciones de un tipo de proceso.
     * @param processType Tipo de proceso
     * @return Número de ejecuciones o 0 si no existe
     */
    public static double getProcessCount(String processType) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            Double score = jedis.zscore("processRanking", processType);
            return score != null ? score : 0.0;
        }
    }

    /**
     * Elimina un tipo de proceso del ranking.
     */
    public static void removeProcessFromRanking(String processType) {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.zrem("processRanking", processType);
        }
    }

    /**
     * Limpia completamente el ranking de procesos.
     */
    public static void clearProcessRanking() {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            jedis.del("processRanking");
        }
    }

    // ========== OPERACIONES GENERALES ==========

    /**
     * Limpia todas las estructuras de datos Redis del módulo.
     */
    public static void clearAll() {
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            // Limpiar sesiones
            Set<String> sessionKeys = jedis.keys("session:*");
            if (!sessionKeys.isEmpty()) {
                jedis.del(sessionKeys.toArray(new String[0]));
            }

            // Limpiar caché de sensores
            Set<String> sensorKeys = jedis.keys("sensor:*:lastReading");
            if (!sensorKeys.isEmpty()) {
                jedis.del(sensorKeys.toArray(new String[0]));
            }

            // Limpiar cola de alertas
            jedis.del("alertsQueue");

            // Limpiar ranking de procesos
            jedis.del("processRanking");
        }
    }

    /**
     * Obtiene estadísticas generales de Redis.
     * @return Map con estadísticas
     */
    public static Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        try (Jedis jedis = RedisConnectionManager.getJedis()) {
            stats.put("activeSessions", jedis.keys("session:*").size());
            stats.put("cachedSensors", jedis.keys("sensor:*:lastReading").size());
            stats.put("pendingAlerts", jedis.llen("alertsQueue"));
            stats.put("processTypes", jedis.zcard("processRanking"));
        }
        return stats;
    }
}
