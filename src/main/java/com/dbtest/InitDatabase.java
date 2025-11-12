package com.dbtest;

import com.dbtest.db.SQLConnectionManager;
import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Clase para inicializar la base de datos ejecutando el script init_sql.sql
 */
public class InitDatabase {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║        INICIALIZANDO BASE DE DATOS DESDE SQL             ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        String sqlFile = "src/main/resources/init_sql.sql";
        
        try {
            // Verificar conexión
            System.out.println(">>> Verificando conexión a MySQL...");
            if (!SQLConnectionManager.testConnection()) {
                System.err.println("✗ Error: No se pudo conectar a la base de datos.");
                System.exit(1);
            }
            System.out.println("✓ Conexión exitosa\n");

            // Leer y ejecutar el script SQL
            System.out.println(">>> Leyendo archivo: " + sqlFile);
            StringBuilder sqlScript = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new FileReader(sqlFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    // Ignorar comentarios y líneas vacías
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--")) {
                        continue;
                    }
                    sqlScript.append(line).append("\n");
                }
            }

            // Separar comandos por punto y coma
            String[] commands = sqlScript.toString().split(";");
            
            System.out.println("✓ Script cargado (" + commands.length + " comandos)\n");
            System.out.println(">>> Ejecutando comandos SQL...\n");

            int successCount = 0;
            int errorCount = 0;

            try (Connection conn = SQLConnectionManager.getConnection();
                 Statement stmt = conn.createStatement()) {

                for (String command : commands) {
                    command = command.trim();
                    if (command.isEmpty()) {
                        continue;
                    }

                    try {
                        stmt.execute(command);
                        successCount++;
                        
                        // Mostrar progreso cada 5 comandos
                        if (successCount % 5 == 0) {
                            System.out.println("  ✓ " + successCount + " comandos ejecutados...");
                        }
                    } catch (Exception e) {
                        errorCount++;
                        // Ignorar algunos errores comunes (como DROP TABLE si no existe)
                        if (!e.getMessage().contains("Unknown table") && 
                            !e.getMessage().contains("doesn't exist")) {
                            System.err.println("  ⚠ Error en comando: " + 
                                command.substring(0, Math.min(50, command.length())) + "...");
                            System.err.println("     " + e.getMessage());
                        }
                    }
                }
            }

            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║           ✓ INICIALIZACIÓN COMPLETADA                    ║");
            System.out.println("╚═══════════════════════════════════════════════════════════╝");
            System.out.println("\nResultados:");
            System.out.println("  ✓ Comandos exitosos: " + successCount);
            if (errorCount > 0) {
                System.out.println("  ⚠ Advertencias/Errores: " + errorCount);
            }
            
            System.out.println("\nUsuarios creados:");
            System.out.println("  • admin / 123");
            System.out.println("  • jperez / 456");
            System.out.println("  • mgarcia / 789");
            System.out.println("  • lrodriguez / 012");
            System.out.println("  • asanchez / 345 (INACTIVO)");
            System.out.println("  • cliente_rico / rico123       ($15,000)");
            System.out.println("  • cliente_credito / credito123 ($300)");
            System.out.println("  • cliente / cliente123         ($50)");
            
            System.out.println("\n¡Ya puedes hacer login con cualquiera de estos usuarios!");

        } catch (Exception e) {
            System.err.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.err.println("║                    ERROR CRÍTICO                          ║");
            System.err.println("╚═══════════════════════════════════════════════════════════╝");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
