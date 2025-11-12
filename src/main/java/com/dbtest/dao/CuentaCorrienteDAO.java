package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.CuentaCorriente;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar las operaciones de CuentaCorriente en MySQL.
 */
public class CuentaCorrienteDAO {

    /**
     * Crea la tabla cuenta_corriente si no existe.
     */
    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS cuenta_corriente (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "usuario_id INT NOT NULL," +
                "saldo DECIMAL(10,2) NOT NULL DEFAULT 0.00," +
                "limite_credito DECIMAL(10,2) NOT NULL DEFAULT 0.00," +
                "fecha_apertura TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE," +
                "UNIQUE KEY (usuario_id)" +
                ")";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            System.out.println("✅ Tabla cuenta_corriente creada/verificada correctamente.");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al crear tabla cuenta_corriente: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inserta datos de ejemplo en cuenta_corriente.
     */
    public void insertSampleData() {
        String sql = "INSERT INTO cuenta_corriente (usuario_id, saldo, limite_credito) VALUES " +
                "(1, 5000.00, 10000.00)," +
                "(2, 2500.50, 5000.00)," +
                "(3, 1200.00, 3000.00)," +
                "(4, 800.75, 2000.00) " +
                "ON DUPLICATE KEY UPDATE saldo=saldo";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(sql);
            System.out.println("✅ Datos de ejemplo insertados en cuenta_corriente.");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar datos de ejemplo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene todas las cuentas corrientes.
     */
    public List<CuentaCorriente> getAll() {
        List<CuentaCorriente> cuentas = new ArrayList<>();
        String sql = "SELECT * FROM cuenta_corriente ORDER BY id";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CuentaCorriente cuenta = new CuentaCorriente(
                    rs.getInt("id"),
                    rs.getInt("usuario_id"),
                    rs.getBigDecimal("saldo"),
                    rs.getBigDecimal("limite_credito"),
                    rs.getTimestamp("fecha_apertura"),
                    rs.getTimestamp("ultima_actualizacion")
                );
                cuentas.add(cuenta);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener cuentas: " + e.getMessage());
            e.printStackTrace();
        }

        return cuentas;
    }

    /**
     * Busca una cuenta corriente por ID de usuario.
     */
    public CuentaCorriente findByUsuarioId(int usuarioId) {
        String sql = "SELECT * FROM cuenta_corriente WHERE usuario_id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, usuarioId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new CuentaCorriente(
                        rs.getInt("id"),
                        rs.getInt("usuario_id"),
                        rs.getBigDecimal("saldo"),
                        rs.getBigDecimal("limite_credito"),
                        rs.getTimestamp("fecha_apertura"),
                        rs.getTimestamp("ultima_actualizacion")
                    );
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar cuenta: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }

    /**
     * Acredita (suma) un monto al saldo de una cuenta corriente.
     */
    public boolean acreditar(int usuarioId, BigDecimal monto) {
        String sql = "UPDATE cuenta_corriente SET saldo = saldo + ? WHERE usuario_id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, monto);
            pstmt.setInt(2, usuarioId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al acreditar saldo: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    /**
     * Debita (resta) un monto del saldo de una cuenta corriente.
     */
    public boolean debitar(int usuarioId, BigDecimal monto) {
        String sql = "UPDATE cuenta_corriente SET saldo = saldo - ? WHERE usuario_id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, monto);
            pstmt.setInt(2, usuarioId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al debitar saldo: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    /**
     * Actualiza los datos de una cuenta corriente.
     */
    public boolean update(CuentaCorriente cuenta) {
        String sql = "UPDATE cuenta_corriente SET saldo = ?, limite_credito = ? WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, cuenta.getSaldo());
            pstmt.setBigDecimal(2, cuenta.getLimiteCredito());
            pstmt.setInt(3, cuenta.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar cuenta corriente: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
}
