package com.dbtest.dao.objectdb;

import com.dbtest.db.ObjectDBConnectionManager;
import com.dbtest.model.objectdb.Alerta;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO para la entidad Alerta en ObjectDB
 * Proporciona operaciones CRUD y consultas específicas
 */
public class AlertaDAO {
    
    private final ObjectDBConnectionManager connectionManager;
    
    public AlertaDAO() {
        this.connectionManager = ObjectDBConnectionManager.getInstance();
    }
    
    /**
     * Crear una nueva alerta
     */
    public Alerta create(Alerta alerta) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(alerta);
            em.getTransaction().commit();
            System.out.println("✓ Alerta creada: " + alerta.getTipo());
            return alerta;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al crear alerta: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener una alerta por ID
     */
    public Alerta findById(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return em.find(Alerta.class, id);
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener todas las alertas
     */
    public List<Alerta> findAll() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a ORDER BY a.fecha DESC", 
                Alerta.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas por tipo
     */
    public List<Alerta> findByTipo(String tipo) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.tipo = :tipo ORDER BY a.fecha DESC", 
                Alerta.class
            );
            query.setParameter("tipo", tipo);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas por nivel
     */
    public List<Alerta> findByNivel(String nivel) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.nivel = :nivel ORDER BY a.fecha DESC", 
                Alerta.class
            );
            query.setParameter("nivel", nivel);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas por estado
     */
    public List<Alerta> findByEstado(String estado) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.estado = :estado ORDER BY a.fecha DESC", 
                Alerta.class
            );
            query.setParameter("estado", estado);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas críticas pendientes
     */
    public List<Alerta> findCriticasPendientes() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.nivel = 'CRITICA' AND a.estado = 'PENDIENTE' ORDER BY a.fecha DESC", 
                Alerta.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas por rango de fechas
     */
    public List<Alerta> findByFechaRange(LocalDateTime inicio, LocalDateTime fin) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.fecha BETWEEN :inicio AND :fin ORDER BY a.fecha DESC", 
                Alerta.class
            );
            query.setParameter("inicio", inicio);
            query.setParameter("fin", fin);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Buscar alertas por sensor
     */
    public List<Alerta> findBySensor(String sensorId) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            TypedQuery<Alerta> query = em.createQuery(
                "SELECT a FROM Alerta a WHERE a.sensorId = :sensorId ORDER BY a.fecha DESC", 
                Alerta.class
            );
            query.setParameter("sensorId", sensorId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
    
    /**
     * Actualizar una alerta
     */
    public Alerta update(Alerta alerta) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Alerta updated = em.merge(alerta);
            em.getTransaction().commit();
            System.out.println("✓ Alerta actualizada: " + updated.getTipo());
            return updated;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al actualizar alerta: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Eliminar una alerta por ID
     */
    public void delete(Long id) {
        EntityManager em = connectionManager.getEntityManager();
        try {
            em.getTransaction().begin();
            Alerta alerta = em.find(Alerta.class, id);
            if (alerta != null) {
                em.remove(alerta);
                System.out.println("✓ Alerta eliminada: ID=" + id);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("✗ Error al eliminar alerta: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }
    
    /**
     * Contar total de alertas
     */
    public long count() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            return (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a").getSingleResult();
        } finally {
            em.close();
        }
    }
    
    /**
     * Obtener estadísticas de alertas
     */
    public String getEstadisticas() {
        EntityManager em = connectionManager.getEntityManager();
        try {
            Long total = (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a").getSingleResult();
            Long criticas = (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a WHERE a.nivel = 'CRITICA'").getSingleResult();
            Long pendientes = (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a WHERE a.estado = 'PENDIENTE'").getSingleResult();
            Long resueltas = (Long) em.createQuery("SELECT COUNT(a) FROM Alerta a WHERE a.estado = 'RESUELTA'").getSingleResult();
            
            return String.format(
                "Estadísticas de Alertas:\n" +
                "  - Total: %d\n" +
                "  - Críticas: %d\n" +
                "  - Pendientes: %d\n" +
                "  - Resueltas: %d",
                total, criticas, pendientes, resueltas
            );
        } finally {
            em.close();
        }
    }
}
