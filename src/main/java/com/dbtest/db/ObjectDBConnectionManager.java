package com.dbtest.db;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.io.File;

/**
 * ObjectDBConnectionManager
 * Gestor de conexión singleton para ObjectDB
 * Maneja el EntityManagerFactory y proporciona EntityManagers
 */
public class ObjectDBConnectionManager {
    
    private static ObjectDBConnectionManager instance;
    private static EntityManagerFactory emf;
    
    private static final String DB_PATH = "data/objectdb/procesos.odb";
    private static final String PERSISTENCE_UNIT = "objectdb:data/objectdb/procesos.odb";
    
    // Constructor privado (Singleton)
    private ObjectDBConnectionManager() {
        initialize();
    }
    
    /**
     * Obtiene la instancia única del ConnectionManager
     */
    public static synchronized ObjectDBConnectionManager getInstance() {
        if (instance == null) {
            instance = new ObjectDBConnectionManager();
        }
        return instance;
    }
    
    /**
     * Inicializa el EntityManagerFactory
     */
    private void initialize() {
        try {
            // Crear directorio si no existe
            File dbFile = new File(DB_PATH);
            File dbDir = dbFile.getParentFile();
            if (!dbDir.exists()) {
                dbDir.mkdirs();
                System.out.println("✓ Directorio ObjectDB creado: " + dbDir.getAbsolutePath());
            }
            
            // Crear EntityManagerFactory
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            System.out.println("✓ EntityManagerFactory inicializado correctamente");
            
        } catch (Exception e) {
            System.err.println("✗ Error al inicializar ObjectDB: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("No se pudo inicializar ObjectDB", e);
        }
    }
    
    /**
     * Obtiene un nuevo EntityManager
     * IMPORTANTE: Debe cerrarse después de usar (try-with-resources)
     */
    public EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            initialize();
        }
        return emf.createEntityManager();
    }
    
    /**
     * Verifica si la conexión está activa
     */
    public boolean testConnection() {
        EntityManager em = null;
        try {
            em = getEntityManager();
            // Intentar una operación simple
            em.createQuery("SELECT COUNT(p) FROM Proceso p").getSingleResult();
            System.out.println("✓ Conexión a ObjectDB verificada correctamente");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Error en test de conexión: " + e.getMessage());
            return false;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
    
    /**
     * Obtiene información de la base de datos
     */
    public String getDatabaseInfo() {
        EntityManager em = null;
        try {
            em = getEntityManager();
            Long countProcesos = (Long) em.createQuery("SELECT COUNT(p) FROM Proceso p").getSingleResult();
            Long countEjecuciones = (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e").getSingleResult();
            Long countAlertas = (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a").getSingleResult();
            Long countSolicitudes = (Long) em.createQuery("SELECT COUNT(s) FROM SolicitudProceso s").getSingleResult();
            
            return String.format(
                "ObjectDB Database Info:\n" +
                "  - Procesos: %d\n" +
                "  - Ejecuciones: %d\n" +
                "  - Alertas: %d\n" +
                "  - Solicitudes: %d\n" +
                "  - Archivo: %s",
                countProcesos, countEjecuciones, countAlertas, countSolicitudes, DB_PATH
            );
        } catch (Exception e) {
            return "Error obteniendo información: " + e.getMessage();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
    
    /**
     * Cierra el EntityManagerFactory
     */
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("✓ EntityManagerFactory cerrado correctamente");
        }
    }
    
    /**
     * Limpia toda la base de datos (CUIDADO: Elimina todos los datos)
     */
    public void clearDatabase() {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            
            // Eliminar en orden por dependencias
            em.createQuery("DELETE FROM Alerta").executeUpdate();
            em.createQuery("DELETE FROM Ejecucion").executeUpdate();
            em.createQuery("DELETE FROM SolicitudProceso").executeUpdate();
            em.createQuery("DELETE FROM Proceso").executeUpdate();
            
            em.getTransaction().commit();
            System.out.println("✓ Base de datos ObjectDB limpiada correctamente");
            
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al limpiar base de datos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
    
    /**
     * Hook para cerrar la conexión al finalizar la aplicación
     */
    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (instance != null) {
                instance.close();
            }
        }));
    }
}
