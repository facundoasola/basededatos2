package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.Factura;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la entidad Factura.
 * Maneja las operaciones CRUD y de consulta sobre la tabla Factura.
 */
public class FacturaDAO {

    /**
     * Crea la tabla Factura en la base de datos.
     * Primero elimina la tabla si existe.
     */
    public void createTable() {
        String dropTable = "DROP TABLE IF EXISTS Factura";
        String createTable = "CREATE TABLE Factura (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "usuario_id INT NOT NULL, " +
                "numero_factura VARCHAR(50) NOT NULL UNIQUE, " +
                "concepto VARCHAR(255) NOT NULL, " +
                "monto DECIMAL(10,2) NOT NULL, " +
                "fecha_emision TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "fecha_vencimiento DATE NOT NULL, " +
                "estado ENUM('PENDIENTE', 'PAGADA', 'VENCIDA', 'CANCELADA') DEFAULT 'PENDIENTE', " +
                "FOREIGN KEY (usuario_id) REFERENCES Usuario(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(dropTable);
            stmt.executeUpdate(createTable);
            System.out.println("✓ Tabla Factura creada correctamente");

        } catch (SQLException e) {
            System.err.println("Error al crear tabla Factura: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inserta datos de ejemplo en la tabla Factura.
     */
    public void insertSampleData() {
        String sql = "INSERT INTO Factura (usuario_id, numero_factura, concepto, monto, fecha_vencimiento, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Factura 1
            pstmt.setInt(1, 2);
            pstmt.setString(2, "FACT-2025-001");
            pstmt.setString(3, "Servicio mensual de hosting");
            pstmt.setBigDecimal(4, new java.math.BigDecimal("1500.00"));
            pstmt.setDate(5, Date.valueOf("2025-12-15"));
            pstmt.setString(6, "PENDIENTE");
            pstmt.executeUpdate();

            // Factura 2
            pstmt.setInt(1, 2);
            pstmt.setString(2, "FACT-2025-002");
            pstmt.setString(3, "Licencia de software anual");
            pstmt.setBigDecimal(4, new java.math.BigDecimal("5000.00"));
            pstmt.setDate(5, Date.valueOf("2025-11-30"));
            pstmt.setString(6, "PAGADA");
            pstmt.executeUpdate();

            // Factura 3
            pstmt.setInt(1, 3);
            pstmt.setString(2, "FACT-2025-003");
            pstmt.setString(3, "Consultoría técnica");
            pstmt.setBigDecimal(4, new java.math.BigDecimal("3500.00"));
            pstmt.setDate(5, Date.valueOf("2025-12-20"));
            pstmt.setString(6, "PENDIENTE");
            pstmt.executeUpdate();

            // Factura 4
            pstmt.setInt(1, 4);
            pstmt.setString(2, "FACT-2025-004");
            pstmt.setString(3, "Mantenimiento preventivo");
            pstmt.setBigDecimal(4, new java.math.BigDecimal("2000.00"));
            pstmt.setDate(5, Date.valueOf("2025-11-10"));
            pstmt.setString(6, "VENCIDA");
            pstmt.executeUpdate();

            // Factura 5
            pstmt.setInt(1, 4);
            pstmt.setString(2, "FACT-2025-005");
            pstmt.setString(3, "Soporte técnico premium");
            pstmt.setBigDecimal(4, new java.math.BigDecimal("1800.00"));
            pstmt.setDate(5, Date.valueOf("2025-12-05"));
            pstmt.setString(6, "PENDIENTE");
            pstmt.executeUpdate();

            System.out.println("✓ Datos de ejemplo insertados en Factura");

        } catch (SQLException e) {
            System.err.println("Error al insertar datos en Factura: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inserta una nueva factura en la base de datos.
     * @param factura Objeto Factura a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public boolean insert(Factura factura) {
        String sql = "INSERT INTO Factura (usuario_id, numero_factura, concepto, monto, fecha_vencimiento, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, factura.getUsuarioId());
            pstmt.setString(2, factura.getNumeroFactura());
            pstmt.setString(3, factura.getConcepto());
            pstmt.setBigDecimal(4, factura.getMonto());
            pstmt.setDate(5, factura.getFechaVencimiento());
            pstmt.setString(6, factura.getEstado() != null ? factura.getEstado() : "PENDIENTE");
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Obtener el ID generado
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        factura.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.err.println("Error al insertar factura: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene todas las facturas de la base de datos.
     * @return Lista de objetos Factura
     */
    public List<Factura> getAll() {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM Factura ORDER BY fecha_emision DESC";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Factura factura = new Factura();
                factura.setId(rs.getInt("id"));
                factura.setUsuarioId(rs.getInt("usuario_id"));
                factura.setNumeroFactura(rs.getString("numero_factura"));
                factura.setConcepto(rs.getString("concepto"));
                factura.setMonto(rs.getBigDecimal("monto"));
                factura.setFechaEmision(rs.getTimestamp("fecha_emision"));
                factura.setFechaVencimiento(rs.getDate("fecha_vencimiento"));
                factura.setEstado(rs.getString("estado"));
                
                facturas.add(factura);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener facturas: " + e.getMessage());
            e.printStackTrace();
        }

        return facturas;
    }

    /**
     * Imprime todas las facturas por consola.
     */
    public void printAll() {
        List<Factura> facturas = getAll();
        System.out.println("\n========== LISTADO DE FACTURAS ==========");
        if (facturas.isEmpty()) {
            System.out.println("No hay facturas registradas.");
        } else {
            for (Factura factura : facturas) {
                System.out.println(factura);
            }
        }
        System.out.println("=========================================\n");
    }

    /**
     * Obtiene facturas con información del usuario asociado (JOIN).
     * @return Lista de strings con la información combinada
     */
    public List<String> getFacturasConUsuario() {
        List<String> resultados = new ArrayList<>();
        String sql = "SELECT f.numero_factura, f.concepto, f.monto, f.estado, f.fecha_vencimiento, " +
                     "u.nombre_completo AS usuario, u.email " +
                     "FROM Factura f " +
                     "INNER JOIN Usuario u ON f.usuario_id = u.id " +
                     "ORDER BY f.fecha_emision DESC";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String info = String.format("Factura: %s | Usuario: %s (%s) | Concepto: %s | Monto: $%.2f | Estado: %s | Vencimiento: %s",
                        rs.getString("numero_factura"),
                        rs.getString("usuario"),
                        rs.getString("email"),
                        rs.getString("concepto"),
                        rs.getBigDecimal("monto"),
                        rs.getString("estado"),
                        rs.getDate("fecha_vencimiento"));
                resultados.add(info);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener facturas con usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return resultados;
    }

    /**
     * Imprime las facturas con información del usuario.
     */
    public void printFacturasConUsuario() {
        List<String> facturas = getFacturasConUsuario();
        System.out.println("\n========== FACTURAS CON USUARIO ASOCIADO ==========");
        if (facturas.isEmpty()) {
            System.out.println("No hay facturas registradas.");
        } else {
            for (String factura : facturas) {
                System.out.println(factura);
            }
        }
        System.out.println("===================================================\n");
    }

    /**
     * Obtiene facturas pendientes de un usuario específico.
     */
    public List<Factura> getFacturasPendientesByUsuario(int usuarioId) {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM Factura WHERE usuario_id = ? AND estado = 'PENDIENTE' ORDER BY fecha_vencimiento ASC";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, usuarioId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Factura factura = new Factura();
                    factura.setId(rs.getInt("id"));
                    factura.setUsuarioId(rs.getInt("usuario_id"));
                    factura.setNumeroFactura(rs.getString("numero_factura"));
                    factura.setConcepto(rs.getString("concepto"));
                    factura.setMonto(rs.getBigDecimal("monto"));
                    factura.setFechaEmision(rs.getTimestamp("fecha_emision"));
                    factura.setFechaVencimiento(rs.getDate("fecha_vencimiento"));
                    factura.setEstado(rs.getString("estado"));
                    facturas.add(factura);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener facturas pendientes: " + e.getMessage());
            e.printStackTrace();
        }

        return facturas;
    }

    /**
     * Marca una factura como PAGADA.
     */
    public boolean marcarComoPagada(int facturaId) {
        String sql = "UPDATE Factura SET estado = 'PAGADA' WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, facturaId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al marcar factura como pagada: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    /**
     * Obtiene una factura por su ID.
     */
    public Factura getById(int id) {
        String sql = "SELECT * FROM Factura WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Factura factura = new Factura();
                    factura.setId(rs.getInt("id"));
                    factura.setUsuarioId(rs.getInt("usuario_id"));
                    factura.setNumeroFactura(rs.getString("numero_factura"));
                    factura.setConcepto(rs.getString("concepto"));
                    factura.setMonto(rs.getBigDecimal("monto"));
                    factura.setFechaEmision(rs.getTimestamp("fecha_emision"));
                    factura.setFechaVencimiento(rs.getDate("fecha_vencimiento"));
                    factura.setEstado(rs.getString("estado"));
                    return factura;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener factura: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Obtiene todas las facturas de un usuario específico.
     */
    public List<Factura> findByUsuarioId(int usuarioId) {
        List<Factura> facturas = new ArrayList<>();
        String sql = "SELECT * FROM Factura WHERE usuario_id = ? ORDER BY fecha_emision DESC";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, usuarioId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Factura factura = new Factura();
                    factura.setId(rs.getInt("id"));
                    factura.setUsuarioId(rs.getInt("usuario_id"));
                    factura.setNumeroFactura(rs.getString("numero_factura"));
                    factura.setConcepto(rs.getString("concepto"));
                    factura.setMonto(rs.getBigDecimal("monto"));
                    factura.setFechaEmision(rs.getTimestamp("fecha_emision"));
                    factura.setFechaVencimiento(rs.getDate("fecha_vencimiento"));
                    factura.setEstado(rs.getString("estado"));
                    facturas.add(factura);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener facturas del usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return facturas;
    }
    
    /**
     * Marca todas las facturas pendientes de un usuario como PAGADAS.
     * @return número de facturas actualizadas
     */
    public int marcarFacturasPendientesComoPagadas(int usuarioId) {
        String sql = "UPDATE Factura SET estado = 'PAGADA' WHERE usuario_id = ? AND estado = 'PENDIENTE'";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, usuarioId);
            return pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error al marcar facturas como pagadas: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
}
