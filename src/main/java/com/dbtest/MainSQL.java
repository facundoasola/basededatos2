package com.dbtest;

import com.dbtest.dao.RolDAO;
import com.dbtest.dao.UsuarioDAO;
import com.dbtest.dao.FacturaDAO;
import com.dbtest.db.SQLConnectionManager;

/**
 * Clase principal para probar el módulo SQL del proyecto de persistencia poliglota.
 * 
 * Este programa:
 * 1. Crea las tablas de la base de datos (eliminando las existentes)
 * 2. Inserta datos de ejemplo
 * 3. Ejecuta consultas y muestra los resultados
 * 
 * Requisitos:
 * - MySQL/DolphinDB corriendo en el puerto configurado
 * - Base de datos 'poliglota' creada
 * - Credenciales correctas en application.properties
 */
public class MainSQL {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║    MÓDULO SQL - PROYECTO PERSISTENCIA POLIGLOTA          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        try {
            // Paso 1: Verificar conexión
            System.out.println(">>> PASO 1: Verificando conexión a la base de datos...");
            if (!SQLConnectionManager.testConnection()) {
                System.err.println("ERROR: No se pudo conectar a la base de datos.");
                System.err.println("Verifica que MySQL esté corriendo y las credenciales sean correctas.");
                System.exit(1);
            }
            System.out.println("✓ Conexión exitosa a: " + SQLConnectionManager.getUrl());
            System.out.println("✓ Usuario: " + SQLConnectionManager.getUser());
            System.out.println();

            // Paso 2: Crear tablas
            System.out.println(">>> PASO 2: Creando estructura de tablas...");
            RolDAO rolDAO = new RolDAO();
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            FacturaDAO facturaDAO = new FacturaDAO();

            rolDAO.createTable();
            usuarioDAO.createTable();
            facturaDAO.createTable();
            System.out.println();

            // Paso 3: Insertar datos de ejemplo
            System.out.println(">>> PASO 3: Insertando datos de ejemplo...");
            rolDAO.insertSampleData();
            usuarioDAO.insertSampleData();
            facturaDAO.insertSampleData();
            System.out.println();

            // Paso 4: Ejecutar consultas y mostrar resultados
            System.out.println(">>> PASO 4: Ejecutando consultas y mostrando resultados...\n");
            
            // Mostrar roles
            rolDAO.printAll();

            // Mostrar usuarios
            usuarioDAO.printAll();

            // Mostrar facturas
            facturaDAO.printAll();

            // Mostrar consulta con JOIN: Facturas con Usuario
            facturaDAO.printFacturasConUsuario();

            // Resumen final
            System.out.println("╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║              ✓ PROCESO COMPLETADO EXITOSAMENTE           ║");
            System.out.println("╚═══════════════════════════════════════════════════════════╝");
            System.out.println("\nTablas creadas:");
            System.out.println("  • Rol");
            System.out.println("  • Usuario");
            System.out.println("  • Factura");
            System.out.println("\nDatos de ejemplo insertados:");
            System.out.println("  • 4 roles");
            System.out.println("  • 5 usuarios");
            System.out.println("  • 5 facturas");
            System.out.println("\nConsultas ejecutadas:");
            System.out.println("  • Listado de roles");
            System.out.println("  • Listado de usuarios");
            System.out.println("  • Listado de facturas");
            System.out.println("  • Facturas con usuario asociado (JOIN)");
            System.out.println("\nEl módulo SQL está funcionando correctamente. ✓");

        } catch (Exception e) {
            System.err.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.err.println("║                    ERROR CRÍTICO                          ║");
            System.err.println("╚═══════════════════════════════════════════════════════════╝");
            System.err.println("Ocurrió un error durante la ejecución:");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
