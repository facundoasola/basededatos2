package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.SolicitudProceso;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar solicitudes de procesos en MySQL.
 */
public class SolicitudProcesoDAO {

    /**
     * Inserta una nueva solicitud de proceso.
     */
    public Integer insert(SolicitudProceso solicitud) {
        String sql = "INSERT INTO SolicitudProceso (proceso_id, usuario_id, parametros, prioridad, estado) " +
                "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, solicitud.getProcesoId());
            pstmt.setInt(2, solicitud.getUsuarioId());
            pstmt.setString(3, solicitud.getParametros());
            pstmt.setString(4, solicitud.getPrioridad());
            pstmt.setString(5, solicitud.getEstado());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar solicitud de proceso: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * Actualiza el estado de una solicitud.
     */
    public boolean actualizarEstado(Integer solicitudId, String estado, Timestamp fechaInicio, Timestamp fechaFin) {
        String sql = "UPDATE SolicitudProceso SET estado = ?, fecha_inicio = ?, fecha_fin = ? WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, estado);
            pstmt.setTimestamp(2, fechaInicio);
            pstmt.setTimestamp(3, fechaFin);
            pstmt.setInt(4, solicitudId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar solicitud: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    /**
     * Lista solicitudes de un usuario específico.
     */
    public List<SolicitudProceso> findByUsuario(Integer usuarioId) {
        String sql = "SELECT sp.*, p.nombre AS proceso_nombre, p.descripcion " +
                "FROM SolicitudProceso sp " +
                "INNER JOIN Proceso p ON sp.proceso_id = p.id " +
                "WHERE sp.usuario_id = ? " +
                "ORDER BY sp.fecha_solicitud DESC";
        
        List<SolicitudProceso> solicitudes = new ArrayList<>();
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                SolicitudProceso solicitud = mapResultSetToSolicitud(rs);
                solicitud.setProcesoNombre(rs.getString("proceso_nombre"));
                solicitudes.add(solicitud);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar solicitudes del usuario: " + e.getMessage());
            e.printStackTrace();
        }
        
        return solicitudes;
    }

    /**
     * Lista TODAS las solicitudes (para ADMIN).
     */
    public List<SolicitudProceso> findAll() {
        String sql = "SELECT sp.*, p.nombre AS proceso_nombre, u.username AS usuario_nombre " +
                "FROM SolicitudProceso sp " +
                "INNER JOIN Proceso p ON sp.proceso_id = p.id " +
                "INNER JOIN Usuario u ON sp.usuario_id = u.id " +
                "ORDER BY sp.fecha_solicitud DESC " +
                "LIMIT 100";
        
        List<SolicitudProceso> solicitudes = new ArrayList<>();
        
        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                SolicitudProceso solicitud = mapResultSetToSolicitud(rs);
                solicitud.setProcesoNombre(rs.getString("proceso_nombre"));
                solicitud.setUsuarioNombre(rs.getString("usuario_nombre"));
                solicitudes.add(solicitud);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar todas las solicitudes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return solicitudes;
    }

    /**
     * Mapea ResultSet a SolicitudProceso.
     */
    private SolicitudProceso mapResultSetToSolicitud(ResultSet rs) throws SQLException {
        SolicitudProceso solicitud = new SolicitudProceso();
        solicitud.setId(rs.getInt("id"));
        solicitud.setProcesoId(rs.getInt("proceso_id"));
        solicitud.setUsuarioId(rs.getInt("usuario_id"));
        solicitud.setParametros(rs.getString("parametros"));
        solicitud.setPrioridad(rs.getString("prioridad"));
        solicitud.setEstado(rs.getString("estado"));
        solicitud.setFechaSolicitud(rs.getTimestamp("fecha_solicitud"));
        solicitud.setFechaInicio(rs.getTimestamp("fecha_inicio"));
        solicitud.setFechaFin(rs.getTimestamp("fecha_fin"));
        return solicitud;
    }
}
