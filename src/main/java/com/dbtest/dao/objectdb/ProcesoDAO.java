package com.dbtest.dao.objectdb;

import com.dbtest.db.ObjectDBConnectionManager;
import com.dbtest.model.objectdb.Proceso;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * DAO para la entidad Proceso en ObjectDB
 * Proporciona operaciones CRUD y consultas específicas
 */
public class ProcesoDAO {
    
    private final ObjectDBConnectionManager connectionManager;
    
    public ProcesoDAO() {
        this.connectionManager = ObjectDBConnectionManager.getInstance();
    }
    
    /**
     * Crear un nuevo proceso
     */
    public Proceso create(Proceso proceso) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(proceso);
            em.getTransaction().commit();
            System.out.println("✓ Proceso creado: " + proceso.getNombre());
            return proceso;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al crear proceso: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener un proceso por ID
     */
    public Proceso findById(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return em.find(Proceso.class, id);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener todos los procesos
     */
    public List<Proceso> findAll() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Proceso> query = em.createQuery(
                "SELECT p FROM Proceso p ORDER BY p.nombre", 
                Proceso.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar procesos por tipo
     */
    public List<Proceso> findByTipo(String tipoProceso) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Proceso> query = em.createQuery(
                "SELECT p FROM Proceso p WHERE p.tipoProceso = :tipo ORDER BY p.nombre", 
                Proceso.class
            );
            query.setParameter("tipo", tipoProceso);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar procesos activos
     */
    public List<Proceso> findActivos() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Proceso> query = em.createQuery(
                "SELECT p FROM Proceso p WHERE p.activo = true ORDER BY p.nombre", 
                Proceso.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar procesos con más de N ejecuciones
     * Nota: Carga todas las ejecuciones y filtra en Java debido a limitación de SIZE en ObjectDB
     */
    public List<Proceso> findConMinimoEjecuciones(int minimo) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Proceso> query = em.createQuery(
                "SELECT p FROM Proceso p", 
                Proceso.class
            );
            List<Proceso> todos = query.getResultList();
            // Filtrar en Java
            return todos.stream()
                    .filter(p -> p.getTotalEjecuciones() >= minimo)
                    .sorted((p1, p2) -> Integer.compare(p2.getTotalEjecuciones(), p1.getTotalEjecuciones()))
                    .collect(java.util.stream.Collectors.toList());
        } finally {
            em.close();
        }
    }
    
    /**
     * Actualizar un proceso
     */
    public Proceso update(Proceso proceso) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Proceso updated = em.merge(proceso);
            em.getTransaction().commit();
            System.out.println("✓ Proceso actualizado: " + updated.getNombre());
            return updated;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al actualizar proceso: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Eliminar un proceso por ID
     */
    public void delete(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Proceso proceso = em.find(Proceso.class, id);
            if (proceso != null) {
                em.remove(proceso);
                System.out.println("✓ Proceso eliminado: " + proceso.getNombre());
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al eliminar proceso: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Contar total de procesos
     */
    public long count() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return (Long) em.createQuery("SELECT COUNT(p) FROM Proceso p").getSingleResult();
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener estadísticas de procesos
     */
    public String getEstadisticas() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            Long total = (Long) em.createQuery("SELECT COUNT(p) FROM Proceso p").getSingleResult();
            Long activos = (Long) em.createQuery("SELECT COUNT(p) FROM Proceso p WHERE p.activo = true").getSingleResult();
            
            return String.format(
                "Estadísticas de Procesos:\n" +
                "  - Total: %d\n" +
                "  - Activos: %d\n" +
                "  - Inactivos: %d",
                total, activos, total - activos
            );
        } finally {
            em.close();
        }
    }
}
