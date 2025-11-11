package com.dbtest.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Gestiona la conexión a MongoDB.
 * Lee la configuración desde application.properties y proporciona
 * acceso a la base de datos MongoDB.
 */
public class MongoConnectionManager {
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static String mongoUri;
    private static String databaseName;

    static {
        loadProperties();
    }

    /**
     * Carga las propiedades de configuración desde application.properties
     */
    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = MongoConnectionManager.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("No se pudo encontrar application.properties");
            }
            props.load(input);
            mongoUri = props.getProperty("mongo.uri", "mongodb://localhost:27017");
            databaseName = props.getProperty("mongo.db", "poliglota");
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar application.properties", e);
        }
    }

    /**
     * Obtiene la conexión al cliente MongoDB (singleton).
     * @return MongoClient conectado
     */
    public static MongoClient getClient() {
        if (mongoClient == null) {
            synchronized (MongoConnectionManager.class) {
                if (mongoClient == null) {
                    mongoClient = MongoClients.create(mongoUri);
                }
            }
        }
        return mongoClient;
    }

    /**
     * Obtiene la base de datos MongoDB configurada.
     * @return MongoDatabase
     */
    public static MongoDatabase getDatabase() {
        if (database == null) {
            synchronized (MongoConnectionManager.class) {
                if (database == null) {
                    database = getClient().getDatabase(databaseName);
                }
            }
        }
        return database;
    }

    /**
     * Cierra la conexión al cliente MongoDB.
     */
    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
        }
    }

    /**
     * Verifica la conexión a MongoDB.
     * @return true si la conexión es exitosa, false en caso contrario
     */
    public static boolean testConnection() {
        try {
            MongoDatabase db = getDatabase();
            // Intenta listar las colecciones como prueba de conexión
            db.listCollectionNames().first();
            return true;
        } catch (Exception e) {
            System.err.println("Error al conectar a MongoDB: " + e.getMessage());
            return false;
        }
    }
}
