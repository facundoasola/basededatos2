package com.dbtest.dao;

import com.dbtest.db.SQLConnectionManager;
import com.dbtest.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la entidad Usuario.
 * Maneja las operaciones CRUD y de consulta sobre la tabla Usuario.
 */
public class UsuarioDAO {

    /**
     * Crea la tabla Usuario en la base de datos.
     * Primero elimina la tabla si existe.
     */
    public void createTable() {
        String dropTable = "DROP TABLE IF EXISTS Usuario";
        String createTable = "CREATE TABLE Usuario (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "email VARCHAR(100) NOT NULL UNIQUE, " +
                "password_hash VARCHAR(255) NOT NULL, " +
                "nombre_completo VARCHAR(100) NOT NULL, " +
                "rol_id INT NOT NULL, " +
                "activo BOOLEAN DEFAULT TRUE, " +
                "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "ultimo_acceso TIMESTAMP NULL, " +
                "FOREIGN KEY (rol_id) REFERENCES Rol(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(dropTable);
            stmt.executeUpdate(createTable);
            System.out.println("✓ Tabla Usuario creada correctamente");

        } catch (SQLException e) {
            System.err.println("Error al crear tabla Usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inserta datos de ejemplo en la tabla Usuario.
     */
    public void insertSampleData() {
        String sql = "INSERT INTO Usuario (username, email, password_hash, nombre_completo, rol_id, activo) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Usuario 1
            pstmt.setString(1, "admin");
            pstmt.setString(2, "admin@poliglota.com");
            pstmt.setString(3, "hash_admin_123");
            pstmt.setString(4, "Administrador Sistema");
            pstmt.setInt(5, 1);
            pstmt.setBoolean(6, true);
            pstmt.executeUpdate();

            // Usuario 2
            pstmt.setString(1, "jperez");
            pstmt.setString(2, "jperez@email.com");
            pstmt.setString(3, "hash_jperez_456");
            pstmt.setString(4, "Juan Pérez");
            pstmt.setInt(5, 2);
            pstmt.setBoolean(6, true);
            pstmt.executeUpdate();

            // Usuario 3
            pstmt.setString(1, "mgarcia");
            pstmt.setString(2, "mgarcia@email.com");
            pstmt.setString(3, "hash_mgarcia_789");
            pstmt.setString(4, "María García");
            pstmt.setInt(5, 3);
            pstmt.setBoolean(6, true);
            pstmt.executeUpdate();

            // Usuario 4
            pstmt.setString(1, "lrodriguez");
            pstmt.setString(2, "lrodriguez@email.com");
            pstmt.setString(3, "hash_lrodriguez_012");
            pstmt.setString(4, "Luis Rodríguez");
            pstmt.setInt(5, 4);
            pstmt.setBoolean(6, true);
            pstmt.executeUpdate();

            // Usuario 5
            pstmt.setString(1, "asanchez");
            pstmt.setString(2, "asanchez@email.com");
            pstmt.setString(3, "hash_asanchez_345");
            pstmt.setString(4, "Ana Sánchez");
            pstmt.setInt(5, 2);
            pstmt.setBoolean(6, false);
            pstmt.executeUpdate();

            System.out.println("✓ Datos de ejemplo insertados en Usuario");

        } catch (SQLException e) {
            System.err.println("Error al insertar datos en Usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene todos los usuarios de la base de datos.
     * @return Lista de objetos Usuario
     */
    public List<Usuario> getAll() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM Usuario ORDER BY id";

        try (Connection conn = SQLConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setUsername(rs.getString("username"));
                usuario.setEmail(rs.getString("email"));
                usuario.setPasswordHash(rs.getString("password_hash"));
                usuario.setNombreCompleto(rs.getString("nombre_completo"));
                usuario.setRolId(rs.getInt("rol_id"));
                usuario.setActivo(rs.getBoolean("activo"));
                usuario.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                usuario.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
                
                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarios;
    }

    /**
     * Imprime todos los usuarios por consola.
     */
    public void printAll() {
        List<Usuario> usuarios = getAll();
        System.out.println("\n========== LISTADO DE USUARIOS ==========");
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
        } else {
            for (Usuario usuario : usuarios) {
                System.out.println(usuario);
            }
        }
        System.out.println("=========================================\n");
    }

    /**
     * Busca un usuario por su ID.
     * @param id el ID del usuario
     * @return el Usuario encontrado o null si no existe
     */
    public Usuario findById(int id) {
        String sql = "SELECT * FROM Usuario WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setUsername(rs.getString("username"));
                usuario.setEmail(rs.getString("email"));
                usuario.setPasswordHash(rs.getString("password_hash"));
                usuario.setNombreCompleto(rs.getString("nombre_completo"));
                usuario.setRolId(rs.getInt("rol_id"));
                usuario.setActivo(rs.getBoolean("activo"));
                usuario.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                usuario.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
                return usuario;
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Busca un usuario por su username.
     * @param username el nombre de usuario
     * @return el Usuario encontrado o null si no existe
     */
    public Usuario findByUsername(String username) {
        String sql = "SELECT * FROM Usuario WHERE username = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(rs.getInt("id"));
                usuario.setUsername(rs.getString("username"));
                usuario.setEmail(rs.getString("email"));
                usuario.setPasswordHash(rs.getString("password_hash"));
                usuario.setNombreCompleto(rs.getString("nombre_completo"));
                usuario.setRolId(rs.getInt("rol_id"));
                usuario.setActivo(rs.getBoolean("activo"));
                usuario.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                usuario.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
                return usuario;
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar usuario: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Verifica si el password proporcionado coincide con el hash almacenado.
     * Por simplicidad, en este demo se compara directamente con el hash almacenado.
     * En producción, se debería usar BCrypt o similar.
     * 
     * @param usuario el usuario a verificar
     * @param password el password en texto plano
     * @return true si coincide, false en caso contrario
     */
    public boolean verificarPassword(Usuario usuario, String password) {
        if (usuario == null || password == null) {
            return false;
        }
        // En este demo, el password_hash es simplemente "hash_{username}_{password}"
        // Por ejemplo: "hash_admin_123" significa password = "123"
        String expectedHash = "hash_" + usuario.getUsername() + "_" + password;
        return expectedHash.equals(usuario.getPasswordHash());
    }

    /**
     * Actualiza el campo ultimo_acceso del usuario a la fecha/hora actual.
     * @param usuarioId el ID del usuario
     */
    public void actualizarUltimoAcceso(int usuarioId) {
        String sql = "UPDATE Usuario SET ultimo_acceso = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, usuarioId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al actualizar último acceso: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtiene el nombre del rol de un usuario.
     * @param rolId el ID del rol
     * @return el nombre del rol o "DESCONOCIDO"
     */
    public String obtenerNombreRol(int rolId) {
        String sql = "SELECT nombre FROM Rol WHERE id = ?";
        
        try (Connection conn = SQLConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, rolId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("nombre");
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener nombre de rol: " + e.getMessage());
            e.printStackTrace();
        }

        return "DESCONOCIDO";
    }
}
