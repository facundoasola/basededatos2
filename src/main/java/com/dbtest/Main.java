package com.dbtest;

// DAOs SQL
import com.dbtest.dao.*;
import com.dbtest.dao.mongo.*;
import com.dbtest.dao.objectdb.*;
import com.dbtest.dao.redis.RedisManager;

// DB Managers
import com.dbtest.db.*;

// Models SQL
import com.dbtest.model.*;
import com.dbtest.model.mongo.*;
import com.dbtest.model.objectdb.*;
import com.dbtest.model.redis.*;

// MongoDB
import com.mongodb.client.*;
import org.bson.Document;

// Redis
import redis.clients.jedis.Jedis;

// ObjectDB
import javax.persistence.*;

// Standard Java
import java.io.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.Scanner;

// HikariCP
import com.zaxxer.hikari.*;

/**
 * Terminal Interactiva - Sistema de Gestión de Sensores Poliglota
 * Integra MySQL, MongoDB, Redis y ObjectDB
 */
public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Session state
    private static Usuario usuarioActual = null;
    private static Rol rolActual = null;
    
    // DAOs SQL (ACID Transactions)
    private static UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static RolDAO rolDAO = new RolDAO();
    private static FacturaDAO facturaDAO = new FacturaDAO();
    
    // DAOs MongoDB
    private static SensorDataDAO sensorDataDAO = new SensorDataDAO();
    private static AlertLogDAO alertLogDAO = new AlertLogDAO();
    private static ProcessLogDAO processLogDAO = new ProcessLogDAO();
    private static MessageDAO messageDAO = new MessageDAO();
    
    // DAOs ObjectDB
    private static ProcesoDAO procesoDAO = new ProcesoDAO();
    private static EjecucionDAO ejecucionDAO = new EjecucionDAO();
    private static AlertaDAO alertaDAO = new AlertaDAO();
    
    // Redis Manager
    // Note: RedisManager uses static methods, no instance needed
    
    private static Properties config = new Properties();
    private static boolean allOk = true;

    public static void main(String[] args) {
        System.out.println("=== Database Connection Test ===\n");
        
        // Load configuration
        loadConfiguration();
        
        // Test all connections
        testSQLConnection();
        testMongoDBConnection();
        testObjectDBConnection();
        testRedisConnection();
        
        // Final result
        System.out.println("\n=== Test Completed ===");
        if (allOk) {
            System.out.println("✓ All connections successful!");
            System.exit(0);
        } else {
            System.out.println("✗ Some connections failed.");
            System.exit(1);
        }
    }
    
    private static void loadConfiguration() {
        try {
            // Try to load from classpath (resources folder)
            InputStream input = Main.class.getClassLoader().getResourceAsStream("application.properties");
            
            if (input == null) {
                // Try to load from file system
                input = new FileInputStream("application.properties");
            }
            
            config.load(input);
            input.close();
        } catch (Exception e) {
            System.err.println("ERROR: Could not load application.properties");
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void testSQLConnection() {
        HikariDataSource dataSource = null;
        try {
            String url = getConfigValue("sql.url");
            String user = getConfigValue("sql.user");
            String password = getConfigValue("sql.password");
            
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(url);
            hikariConfig.setUsername(user);
            hikariConfig.setPassword(password);
            hikariConfig.setMaximumPoolSize(1);
            hikariConfig.setConnectionTimeout(5000);
            
            dataSource = new HikariDataSource(hikariConfig);
            
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1")) {
                
                if (rs.next()) {
                    System.out.println("SQL: OK");
                } else {
                    throw new Exception("Query returned no results");
                }
            }
        } catch (Exception e) {
            System.out.println("SQL: ERROR -> " + e.getMessage());
            allOk = false;
        } finally {
            if (dataSource != null) {
                dataSource.close();
            }
        }
    }
    
    private static void testMongoDBConnection() {
        MongoClient mongoClient = null;
        try {
            String uri = getConfigValue("mongo.uri");
            String dbName = getConfigValue("mongo.db");
            
            mongoClient = MongoClients.create(uri);
            
            // Test connection with ping command
            MongoDatabase database = mongoClient.getDatabase(dbName);
            Document ping = new Document("ping", 1);
            Document result = database.runCommand(ping);
            
            if (result.get("ok") != null && (result.get("ok").equals(1.0) || result.get("ok").equals(1))) {
                System.out.println("MongoDB: OK");
            } else {
                throw new Exception("Ping command failed");
            }
        } catch (Exception e) {
            System.out.println("MongoDB: ERROR -> " + e.getMessage());
            allOk = false;
        } finally {
            if (mongoClient != null) {
                mongoClient.close();
            }
        }
    }
    
    private static void testObjectDBConnection() {
        EntityManagerFactory emf = null;
        EntityManager em = null;
        try {
            String dbPath = getConfigValue("objectdb.path");
            
            // Create data directory if it doesn't exist
            java.io.File dbFile = new java.io.File(dbPath);
            java.io.File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // Configure ObjectDB
            Map<String, String> properties = new HashMap<>();
            properties.put("javax.persistence.jdbc.url", dbPath);
            properties.put("javax.persistence.jdbc.driver", "");
            
            emf = Persistence.createEntityManagerFactory("objectdb:" + dbPath, properties);
            em = emf.createEntityManager();
            
            // Try to persist a test entity
            em.getTransaction().begin();
            TestEntity testEntity = new TestEntity("Connection Test");
            em.persist(testEntity);
            em.getTransaction().commit();
            
            // Verify we can query
            em.clear();
            TypedQuery<TestEntity> query = em.createQuery("SELECT t FROM TestEntity t", TestEntity.class);
            query.setMaxResults(1);
            query.getResultList();
            
            System.out.println("ObjectDB: OK");
        } catch (Exception e) {
            System.out.println("ObjectDB: ERROR -> " + e.getMessage());
            allOk = false;
        } finally {
            if (em != null && em.isOpen()) {
                try { em.close(); } catch (Exception ignored) {}
            }
            if (emf != null && emf.isOpen()) {
                try { emf.close(); } catch (Exception ignored) {}
            }
        }
    }
    
    private static void testRedisConnection() {
        Jedis jedis = null;
        try {
            String host = getConfigValue("redis.host");
            int port = Integer.parseInt(getConfigValue("redis.port"));
            
            jedis = new Jedis(host, port);
            jedis.connect();
            
            String response = jedis.ping();
            if ("PONG".equals(response)) {
                System.out.println("Redis: OK");
            } else {
                throw new Exception("Ping returned unexpected response: " + response);
            }
        } catch (Exception e) {
            System.out.println("Redis: ERROR -> " + e.getMessage());
            allOk = false;
        } finally {
            if (jedis != null) {
                try { jedis.close(); } catch (Exception ignored) {}
            }
        }
    }
    
    private static String getConfigValue(String key) {
        // First try environment variable
        String envKey = key.toUpperCase().replace('.', '_');
        String value = System.getenv(envKey);
        
        if (value != null && !value.isEmpty()) {
            return value;
        }
        
        // Fall back to properties file
        return config.getProperty(key);
    }
    
    // Simple test entity for ObjectDB
    @Entity
    public static class TestEntity {
        @Id
        @GeneratedValue
        private Long id;
        
        private String name;
        
        public TestEntity() {}
        
        public TestEntity(String name) {
            this.name = name;
        }
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
    }
}
