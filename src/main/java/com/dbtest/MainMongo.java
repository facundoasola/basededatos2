package com.dbtest;

import com.dbtest.dao.mongo.*;
import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.*;

import java.util.List;
import java.util.Map;

/**
 * Programa principal para el módulo MongoDB.
 * 
 * Ejecuta:
 * 1. Verificación de conexión a MongoDB
 * 2. Inicialización de colecciones (drop + insert datos de muestra)
 * 3. Ejecución de consultas de demostración
 * 4. Visualización de resultados
 */
public class MainMongo {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("    MÓDULO MONGODB - POLIGLOTA PROJECT");
        System.out.println("==============================================\n");

        try {
            // 1. Verificar conexión
            System.out.println(">>> Paso 1: Verificando conexión a MongoDB...");
            if (!MongoConnectionManager.testConnection()) {
                System.err.println("✗ No se pudo conectar a MongoDB. Verifica que el servicio esté activo.");
                return;
            }
            System.out.println("✓ Conexión a MongoDB exitosa.\n");

            // 2. Inicializar colecciones con datos de muestra
            System.out.println(">>> Paso 2: Inicializando colecciones...");
            initializeCollections();
            System.out.println("✓ Colecciones inicializadas correctamente.\n");

            // 3. Ejecutar consultas de demostración
            System.out.println(">>> Paso 3: Ejecutando consultas de demostración...\n");
            ejecutarConsultas();

            System.out.println("\n==============================================");
            System.out.println("    EJECUCIÓN COMPLETADA EXITOSAMENTE");
            System.out.println("==============================================");

        } catch (Exception e) {
            System.err.println("\n✗ Error durante la ejecución:");
            e.printStackTrace();
        } finally {
            // Cerrar conexión
            MongoConnectionManager.close();
            System.out.println("\n✓ Conexión a MongoDB cerrada.");
        }
    }

    /**
     * Inicializa todas las colecciones eliminando datos existentes
     * e insertando datos de muestra.
     */
    private static void initializeCollections() {
        // Inicializar SensorData
        SensorDataDAO sensorDataDAO = new SensorDataDAO();
        sensorDataDAO.dropCollection();
        sensorDataDAO.insertSampleData();

        // Inicializar AlertLog
        AlertLogDAO alertLogDAO = new AlertLogDAO();
        alertLogDAO.dropCollection();
        alertLogDAO.insertSampleData();

        // Inicializar ProcessLog
        ProcessLogDAO processLogDAO = new ProcessLogDAO();
        processLogDAO.dropCollection();
        processLogDAO.insertSampleData();

        // Inicializar Message
        MessageDAO messageDAO = new MessageDAO();
        messageDAO.dropCollection();
        messageDAO.insertSampleData();
    }

    /**
     * Ejecuta consultas de demostración sobre las colecciones MongoDB.
     */
    private static void ejecutarConsultas() {
        consultasSensorData();
        consultasAlertLog();
        consultasProcessLog();
        consultasMessage();
    }

    private static void consultasSensorData() {
        System.out.println("┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: SensorData                  │");
        System.out.println("└──────────────────────────────────────────────┘");

        SensorDataDAO sensorDataDAO = new SensorDataDAO();

        // Consulta 1: Todos los sensores
        System.out.println("\n[Consulta 1] Todos los sensores registrados:");
        sensorDataDAO.printAll();

        // Consulta 2: Sensores con alertas críticas
        System.out.println("\n[Consulta 2] Sensores con alertas críticas:");
        List<SensorData> alertasCriticas = sensorDataDAO.findAlertasCriticas();
        System.out.println("Total: " + alertasCriticas.size() + " sensores con alertas críticas.");
        for (SensorData sd : alertasCriticas) {
            System.out.println("  → " + sd.getSensorId() + " - " + sd.getUbicacion().getCiudad() 
                + " (Temp: " + sd.getValores().getTemperatura() + "°C)");
        }

        // Consulta 3: Promedio de temperatura por ciudad
        System.out.println("\n[Consulta 3] Promedio de temperatura por ciudad:");
        Map<String, Double> promedios = sensorDataDAO.getPromedioTemperaturaPorCiudad();
        for (Map.Entry<String, Double> entry : promedios.entrySet()) {
            System.out.printf("  → %s: %.2f°C%n", entry.getKey(), entry.getValue());
        }
    }

    private static void consultasAlertLog() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: AlertLog                    │");
        System.out.println("└──────────────────────────────────────────────┘");

        AlertLogDAO alertLogDAO = new AlertLogDAO();

        // Consulta 1: Todas las alertas
        System.out.println("\n[Consulta 1] Todas las alertas registradas:");
        alertLogDAO.printAll();

        // Consulta 2: Alertas no resueltas
        System.out.println("\n[Consulta 2] Alertas pendientes (no resueltas):");
        List<AlertLog> pendientes = alertLogDAO.findByResuelta(false);
        System.out.println("Total: " + pendientes.size() + " alertas pendientes.");
        for (AlertLog al : pendientes) {
            System.out.println("  → [" + al.getSensorId() + "] " + al.getTipo() + ": " + al.getDescripcion());
        }

        // Consulta 3: Alertas resueltas
        System.out.println("\n[Consulta 3] Alertas resueltas:");
        List<AlertLog> resueltas = alertLogDAO.findByResuelta(true);
        System.out.println("Total: " + resueltas.size() + " alertas resueltas.");
    }

    private static void consultasProcessLog() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: ProcessLog                  │");
        System.out.println("└──────────────────────────────────────────────┘");

        ProcessLogDAO processLogDAO = new ProcessLogDAO();

        // Consulta 1: Todos los procesos
        System.out.println("\n[Consulta 1] Todos los procesos registrados:");
        processLogDAO.printAll();

        // Consulta 2: Procesos completados
        System.out.println("\n[Consulta 2] Procesos completados:");
        List<ProcessLog> completados = processLogDAO.findByEstado("completado");
        System.out.println("Total: " + completados.size() + " procesos completados.");
        for (ProcessLog pl : completados) {
            System.out.println("  → " + pl.getProcesoId() + " (Usuario: " + pl.getUsuarioId() + ")");
        }

        // Consulta 3: Procesos con error
        System.out.println("\n[Consulta 3] Procesos con error:");
        List<ProcessLog> conError = processLogDAO.findByEstado("error");
        System.out.println("Total: " + conError.size() + " procesos con error.");
        for (ProcessLog pl : conError) {
            System.out.println("  → " + pl.getProcesoId() + " - Error: " + pl.getResultado());
        }
    }

    private static void consultasMessage() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Message                     │");
        System.out.println("└──────────────────────────────────────────────┘");

        MessageDAO messageDAO = new MessageDAO();

        // Consulta 1: Todos los mensajes
        System.out.println("\n[Consulta 1] Todos los mensajes:");
        messageDAO.printAll();

        // Consulta 2: Mensajes privados
        System.out.println("\n[Consulta 2] Mensajes privados:");
        List<Message> privados = messageDAO.findByTipo("privado");
        System.out.println("Total: " + privados.size() + " mensajes privados.");
        for (Message msg : privados) {
            System.out.println("  → De: " + msg.getRemitenteId() + " Para: " + msg.getDestinatarioId());
        }

        // Consulta 3: Mensajes grupales
        System.out.println("\n[Consulta 3] Mensajes grupales:");
        List<Message> grupales = messageDAO.findByTipo("grupal");
        System.out.println("Total: " + grupales.size() + " mensajes grupales.");
        for (Message msg : grupales) {
            System.out.println("  → De: " + msg.getRemitenteId() + " - " + msg.getContenido());
        }
    }
}
