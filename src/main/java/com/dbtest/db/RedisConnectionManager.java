package com.dbtest.db;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Gestiona la conexión a Redis/Memurai usando connection pooling.
 * Implementa patrón Singleton con JedisPool para eficiencia.
 */
public class RedisConnectionManager {
    private static JedisPool jedisPool;
    private static String redisHost;
    private static int redisPort;
    private static String redisPassword;

    static {
        loadProperties();
        initializePool();
    }

    /**
     * Carga las propiedades de configuración desde application.properties
     */
    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = RedisConnectionManager.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("No se pudo encontrar application.properties");
            }
            props.load(input);
            redisHost = props.getProperty("redis.host", "localhost");
            redisPort = Integer.parseInt(props.getProperty("redis.port", "6379"));
            redisPassword = props.getProperty("redis.password", "");
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar application.properties", e);
        }
    }

    /**
     * Inicializa el pool de conexiones Jedis.
     */
    private static void initializePool() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(20);           // Máximo 20 conexiones
        poolConfig.setMaxIdle(10);            // Máximo 10 idle
        poolConfig.setMinIdle(5);             // Mínimo 5 idle
        poolConfig.setTestOnBorrow(true);     // Validar al obtener
        poolConfig.setTestOnReturn(true);     // Validar al devolver
        poolConfig.setTestWhileIdle(true);    // Validar mientras está idle

        if (redisPassword != null && !redisPassword.trim().isEmpty()) {
            jedisPool = new JedisPool(poolConfig, redisHost, redisPort, 2000, redisPassword);
        } else {
            jedisPool = new JedisPool(poolConfig, redisHost, redisPort, 2000);
        }
    }

    /**
     * Obtiene una conexión Jedis del pool.
     * IMPORTANTE: Debe cerrarse después de usarse con try-with-resources.
     * 
     * @return Jedis resource
     */
    public static Jedis getJedis() {
        if (jedisPool == null) {
            throw new RuntimeException("JedisPool no inicializado");
        }
        return jedisPool.getResource();
    }

    /**
     * Verifica la conexión a Redis.
     * @return true si la conexión es exitosa, false en caso contrario
     */
    public static boolean testConnection() {
        try (Jedis jedis = getJedis()) {
            String response = jedis.ping();
            return "PONG".equals(response);
        } catch (Exception e) {
            System.err.println("Error al conectar a Redis: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cierra el pool de conexiones.
     */
    public static void close() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
        }
    }

    /**
     * Obtiene información del servidor Redis.
     * @return String con información del servidor
     */
    public static String getServerInfo() {
        try (Jedis jedis = getJedis()) {
            return jedis.info("server");
        } catch (Exception e) {
            return "Error obteniendo info: " + e.getMessage();
        }
    }
}
