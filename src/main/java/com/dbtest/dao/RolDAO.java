package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.Rol;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la entidad Rol.
 * Maneja las operaciones CRUD y de consulta sobre la tabla Rol.
 */
public class RolDAO {

    /**
     * Crea la tabla Rol en la base de datos.
     * Primero elimina la tabla si existe.
     */
    public void createTable() {
        String dropTable = "DROP TABLE IF EXISTS Rol";
        String createTable = "CREATE TABLE Rol (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nombre VARCHAR(50) NOT NULL UNIQUE, " +
                "descripcion VARCHAR(255), " +
                "fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(dropTable);
            stmt.executeUpdate(createTable);
            System.out.println("✓ Tabla Rol creada correctamente");

        } catch (SQLException e) {
            System.err.println("Error al crear tabla Rol: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inserta datos de ejemplo en la tabla Rol.
     */
    public void insertSampleData() {
        String sql = "INSERT INTO Rol (nombre, descripcion) VALUES (?, ?)";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Rol ADMIN
            pstmt.setString(1, "ADMIN");
            pstmt.setString(2, "Administrador del sistema con acceso completo");
            pstmt.executeUpdate();

            // Rol USUARIO
            pstmt.setString(1, "USUARIO");
            pstmt.setString(2, "Usuario regular con permisos básicos");
            pstmt.executeUpdate();

            // Rol OPERADOR
            pstmt.setString(1, "OPERADOR");
            pstmt.setString(2, "Operador de procesos y tareas");
            pstmt.executeUpdate();

            // Rol CLIENTE
            pstmt.setString(1, "CLIENTE");
            pstmt.setString(2, "Cliente con acceso limitado");
            pstmt.executeUpdate();

            System.out.println("✓ Datos de ejemplo insertados en Rol");

        } catch (SQLException e) {
            System.err.println("Error al insertar datos en Rol: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene todos los roles de la base de datos.
     * @return Lista de objetos Rol
     */
    public List<Rol> getAll() {
        List<Rol> roles = new ArrayList<>();
        String sql = "SELECT * FROM Rol ORDER BY id";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Rol rol = new Rol();
                rol.setId(rs.getInt("id"));
                rol.setNombre(rs.getString("nombre"));
                rol.setDescripcion(rs.getString("descripcion"));
                rol.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
                
                roles.add(rol);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener roles: " + e.getMessage());
            e.printStackTrace();
        }

        return roles;
    }

    /**
     * Imprime todos los roles por consola.
     */
    public void printAll() {
        List<Rol> roles = getAll();
        System.out.println("\n========== LISTADO DE ROLES ==========");
        if (roles.isEmpty()) {
            System.out.println("No hay roles registrados.");
        } else {
            for (Rol rol : roles) {
                System.out.println(rol);
            }
        }
        System.out.println("======================================\n");
    }
}
