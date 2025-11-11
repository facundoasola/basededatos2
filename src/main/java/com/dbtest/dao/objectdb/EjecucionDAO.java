package com.dbtest.dao.objectdb;

import com.dbtest.db.ObjectDBConnectionManager;
import com.dbtest.model.objectdb.Ejecucion;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO para la entidad Ejecucion en ObjectDB
 * Proporciona operaciones CRUD y consultas específicas
 */
public class EjecucionDAO {
    
    private final ObjectDBConnectionManager connectionManager;
    
    public EjecucionDAO() {
        this.connectionManager = ObjectDBConnectionManager.getInstance();
    }
    
    /**
     * Crear una nueva ejecución
     */
    public Ejecucion create(Ejecucion ejecucion) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(ejecucion);
            em.getTransaction().commit();
            System.out.println("✓ Ejecución creada: ID=" + ejecucion.getIdEjecucion());
            return ejecucion;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al crear ejecución: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener una ejecución por ID
     */
    public Ejecucion findById(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return em.find(Ejecucion.class, id);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener todas las ejecuciones
     */
    public List<Ejecucion> findAll() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT e FROM Ejecucion e ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar ejecuciones por estado
     */
    public List<Ejecucion> findByEstado(String estado) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT e FROM Ejecucion e WHERE e.estado = :estado ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            query.setParameter("estado", estado);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar ejecuciones por usuario
     */
    public List<Ejecucion> findByUsuario(String usuario) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT e FROM Ejecucion e WHERE e.usuarioEjecutor = :usuario ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            query.setParameter("usuario", usuario);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar ejecuciones por rango de fechas
     */
    public List<Ejecucion> findByFechaRange(LocalDateTime inicio, LocalDateTime fin) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT e FROM Ejecucion e WHERE e.fechaEjecucion BETWEEN :inicio AND :fin ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            query.setParameter("inicio", inicio);
            query.setParameter("fin", fin);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar ejecuciones con alertas críticas
     */
    public List<Ejecucion> findConAlertasCriticas() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT DISTINCT e FROM Ejecucion e JOIN e.alertasGeneradas a WHERE a.nivel = 'CRITICA' ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener últimas N ejecuciones
     */
    public List<Ejecucion> findUltimas(int limite) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Ejecucion> query = em.createQuery(
                "SELECT e FROM Ejecucion e ORDER BY e.fechaEjecucion DESC", 
                Ejecucion.class
            );
            query.setMaxResults(limite);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Actualizar una ejecución
     */
    public Ejecucion update(Ejecucion ejecucion) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Ejecucion updated = em.merge(ejecucion);
            em.getTransaction().commit();
            System.out.println("✓ Ejecución actualizada: ID=" + updated.getIdEjecucion());
            return updated;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al actualizar ejecución: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Eliminar una ejecución por ID
     */
    public void delete(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Ejecucion ejecucion = em.find(Ejecucion.class, id);
            if (ejecucion != null) {
                em.remove(ejecucion);
                System.out.println("✓ Ejecución eliminada: ID=" + id);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al eliminar ejecución: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Contar total de ejecuciones
     */
    public long count() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e").getSingleResult();
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener estadísticas de ejecuciones
     */
    public String getEstadisticas() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            Long total = (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e").getSingleResult();
            Long completadas = (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e WHERE e.estado = 'COMPLETADO'").getSingleResult();
            Long errores = (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e WHERE e.estado = 'ERROR'").getSingleResult();
            Long pendientes = (Long) em.createQuery("SELECT COUNT(e) FROM Ejecucion e WHERE e.estado = 'PENDIENTE'").getSingleResult();
            
            return String.format(
                "Estadísticas de Ejecuciones:\n" +
                "  - Total: %d\n" +
                "  - Completadas: %d (%.1f%%)\n" +
                "  - Con errores: %d (%.1f%%)\n" +
                "  - Pendientes: %d",
                total, 
                completadas, (completadas * 100.0 / total),
                errores, (errores * 100.0 / total),
                pendientes
            );
        } finally {
            em.close();
        }
    }
}
