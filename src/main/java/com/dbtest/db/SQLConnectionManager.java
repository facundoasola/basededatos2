package com.dbtest.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase para gestionar las conexiones a la base de datos MySQL.
 * Lee la configuración desde application.properties y proporciona conexiones JDBC.
 */
public class SQLConnectionManager {
    
    private static String url;
    private static String user;
    private static String password;
    private static boolean initialized = false;

    /**
     * Inicializa la configuración leyendo desde application.properties
     */
    private static void initialize() {
        if (initialized) {
            return;
        }

        Properties config = new Properties();
        try {
            // Intentar cargar desde el classpath
            InputStream input = SQLConnectionManager.class.getClassLoader()
                    .getResourceAsStream("application.properties");
            
            if (input == null) {
                throw new IOException("No se pudo encontrar application.properties");
            }

            config.load(input);
            input.close();

            // Leer configuración SQL
            url = getConfigValue(config, "sql.url");
            user = getConfigValue(config, "sql.user");
            password = getConfigValue(config, "sql.password");

            // Verificar que se cargaron los valores
            if (url == null || user == null || password == null) {
                throw new IOException("Faltan parámetros de configuración SQL");
            }

            initialized = true;
            System.out.println("✓ Configuración SQL cargada correctamente");

        } catch (IOException e) {
            System.err.println("ERROR: No se pudo cargar la configuración de la base de datos");
            e.printStackTrace();
            throw new RuntimeException("Error al inicializar SQLConnectionManager", e);
        }
    }

    /**
     * Obtiene un valor de configuración, primero intenta desde variables de entorno,
     * luego desde el archivo properties.
     */
    private static String getConfigValue(Properties config, String key) {
        // Primero intentar desde variable de entorno
        String envKey = key.toUpperCase().replace('.', '_');
        String value = System.getenv(envKey);
        
        if (value != null && !value.isEmpty()) {
            return value;
        }
        
        // Si no, tomar desde properties
        return config.getProperty(key);
    }

    /**
     * Obtiene una conexión a la base de datos MySQL.
     * @return Connection objeto de conexión JDBC
     * @throws SQLException si hay un error al conectar
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initialize();
        }

        try {
            // Cargar el driver de MySQL (necesario para algunas versiones de Java)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Cierra una conexión de forma segura.
     * @param connection la conexión a cerrar
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Prueba la conexión a la base de datos.
     * @return true si la conexión es exitosa, false en caso contrario
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Error al probar la conexión: " + e.getMessage());
            return false;
        }
    }

    // Getters para información de conexión (sin exponer la contraseña)
    public static String getUrl() {
        if (!initialized) {
            initialize();
        }
        return url;
    }

    public static String getUser() {
        if (!initialized) {
            initialize();
        }
        return user;
    }
}
