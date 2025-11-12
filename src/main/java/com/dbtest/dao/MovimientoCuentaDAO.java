package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.MovimientoCuenta;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestionar movimientos de cuenta corriente.
 */
public class MovimientoCuentaDAO {

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS movimiento_cuenta (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "cuenta_corriente_id INT NOT NULL," +
                "tipo ENUM('ACREDITACION', 'DEBITO') NOT NULL," +
                "monto DECIMAL(10,2) NOT NULL," +
                "descripcion VARCHAR(500)," +
                "factura_id INT," +
                "fecha_movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (cuenta_corriente_id) REFERENCES cuenta_corriente(id) ON DELETE CASCADE," +
                "FOREIGN KEY (factura_id) REFERENCES factura(id) ON DELETE SET NULL" +
                ")";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            System.out.println("✅ Tabla movimiento_cuenta creada/verificada correctamente.");
            
        } catch (SQLException e) {
            System.err.println("❌ Error al crear tabla movimiento_cuenta: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean insert(MovimientoCuenta movimiento) {
        String sql = "INSERT INTO movimiento_cuenta " +
                "(cuenta_corriente_id, tipo, monto, descripcion, factura_id, saldo_anterior, saldo_nuevo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, movimiento.getCuentaCorrienteId());
            pstmt.setString(2, movimiento.getTipo());
            pstmt.setBigDecimal(3, movimiento.getMonto());
            pstmt.setString(4, movimiento.getDescripcion());
            if (movimiento.getFacturaId() != null) {
                pstmt.setInt(5, movimiento.getFacturaId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            if (movimiento.getSaldoAnterior() != null) {
                pstmt.setBigDecimal(6, movimiento.getSaldoAnterior());
            } else {
                pstmt.setNull(6, Types.DECIMAL);
            }
            if (movimiento.getSaldoNuevo() != null) {
                pstmt.setBigDecimal(7, movimiento.getSaldoNuevo());
            } else {
                pstmt.setNull(7, Types.DECIMAL);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar movimiento: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    public boolean registrarMovimiento(Integer cuentaId, String tipo, BigDecimal monto, 
                                       String descripcion, Integer facturaId) {
        String sql = "INSERT INTO movimiento_cuenta " +
                "(cuenta_corriente_id, tipo, monto, descripcion, factura_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, cuentaId);
            pstmt.setString(2, tipo);
            pstmt.setBigDecimal(3, monto);
            pstmt.setString(4, descripcion);
            if (facturaId != null) {
                pstmt.setInt(5, facturaId);
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al registrar movimiento: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    public List<MovimientoCuenta> findByCuentaId(int cuentaId) {
        List<MovimientoCuenta> movimientos = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_cuenta WHERE cuenta_corriente_id = ? ORDER BY fecha_movimiento DESC";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, cuentaId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MovimientoCuenta mov = new MovimientoCuenta(
                        rs.getInt("id"),
                        rs.getInt("cuenta_corriente_id"),
                        rs.getString("tipo"),
                        rs.getBigDecimal("monto"),
                        rs.getString("descripcion"),
                        (Integer) rs.getObject("factura_id"),
                        rs.getTimestamp("fecha_movimiento")
                    );
                    movimientos.add(mov);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error al buscar movimientos: " + e.getMessage());
            e.printStackTrace();
        }
        
        return movimientos;
    }
}
