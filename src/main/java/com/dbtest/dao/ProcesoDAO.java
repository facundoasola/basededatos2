package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.Proceso;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar procesos en MySQL.
 */
public class ProcesoDAO {

    /**
     * Busca un proceso por su nombre.
     */
    public Proceso findByNombre(String nombre) {
        String sql = "SELECT * FROM Proceso WHERE nombre = ? AND activo = TRUE";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nombre);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProceso(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar proceso: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * Busca un proceso por su ID.
     */
    public Proceso findById(int id) {
        String sql = "SELECT * FROM Proceso WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProceso(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar proceso por ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * Lista todos los procesos activos.
     */
    public List<Proceso> findAllActivos() {
        String sql = "SELECT * FROM Proceso WHERE activo = TRUE ORDER BY costo ASC";
        List<Proceso> procesos = new ArrayList<>();
        
        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                procesos.add(mapResultSetToProceso(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar procesos: " + e.getMessage());
            e.printStackTrace();
        }
        
        return procesos;
    }

    /**
     * Lista procesos pagos (costo > 0).
     */
    public List<Proceso> findProcesosPagos() {
        String sql = "SELECT * FROM Proceso WHERE activo = TRUE AND costo > 0 ORDER BY costo ASC";
        List<Proceso> procesos = new ArrayList<>();
        
        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                procesos.add(mapResultSetToProceso(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al listar procesos pagos: " + e.getMessage());
            e.printStackTrace();
        }
        
        return procesos;
    }

    /**
     * Mapea ResultSet a objeto Proceso.
     */
    private Proceso mapResultSetToProceso(ResultSet rs) throws SQLException {
        Proceso proceso = new Proceso();
        proceso.setId(rs.getInt("id"));
        proceso.setNombre(rs.getString("nombre"));
        proceso.setDescripcion(rs.getString("descripcion"));
        proceso.setTipo(rs.getString("tipo"));
        proceso.setCosto(rs.getBigDecimal("costo"));
        proceso.setComando(rs.getString("comando"));
        proceso.setParametrosDefecto(rs.getString("parametros_defecto"));
        proceso.setTiempoEstimadoMinutos(rs.getInt("tiempo_estimado_minutos"));
        proceso.setActivo(rs.getBoolean("activo"));
        proceso.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        return proceso;
    }
}
