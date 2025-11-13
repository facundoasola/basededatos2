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
        System.out.println("\n┌──────────────────────────────────────────────────────────────────┐");
        System.out.println("│       CONSULTAS: Message (Filtrado por Usuario)                 │");
        System.out.println("└──────────────────────────────────────────────────────────────────┘");

        MessageDAO messageDAO = new MessageDAO();

        // Consulta 1: Mensajes del usuario "jperez"
        String usuarioEjemplo = "jperez";
        System.out.println("\n[Consulta 1] Mensajes del usuario '" + usuarioEjemplo + "':");
        System.out.println("(Solo mensajes donde jperez es remitente, destinatario o participa en grupo)");
        List<Message> mensajesUsuario = messageDAO.findMensajesDelUsuario(usuarioEjemplo);
        System.out.println("Total: " + mensajesUsuario.size() + " mensajes");
        for (Message msg : mensajesUsuario) {
            if ("privado".equals(msg.getTipo())) {
                System.out.println("  [PRIVADO] De: " + msg.getRemitenteId() + 
                                 " → Para: " + msg.getDestinatarioId() + 
                                 " | " + msg.getContenido());
            } else {
                System.out.println("  [GRUPO: " + msg.getNombreGrupo() + "] De: " + 
                                 msg.getRemitenteId() + " | " + msg.getContenido());
            }
        }

        // Consulta 2: Conversación privada entre dos usuarios
        System.out.println("\n[Consulta 2] Conversación privada entre 'admin' y 'jperez':");
        List<Message> conversacion = messageDAO.findConversacionPrivada("admin", "jperez");
        System.out.println("Total: " + conversacion.size() + " mensajes intercambiados");
        for (Message msg : conversacion) {
            System.out.println("  " + msg.getRemitenteId() + " → " + 
                             msg.getDestinatarioId() + ": " + msg.getContenido());
        }

        // Consulta 3: Grupos donde participa un usuario
        System.out.println("\n[Consulta 3] Grupos donde participa 'jperez':");
        List<String> grupos = messageDAO.findNombresGruposDelUsuario("jperez");
        System.out.println("Participa en " + grupos.size() + " grupos:");
        for (String grupo : grupos) {
            System.out.println("  ✓ " + grupo);
        }

        // Consulta 4: Mensajes de un grupo específico
        String grupoEjemplo = "Administración";
        System.out.println("\n[Consulta 4] Mensajes del grupo '" + grupoEjemplo + "':");
        List<Message> mensajesGrupo = messageDAO.findMensajesGrupo(grupoEjemplo);
        System.out.println("Total: " + mensajesGrupo.size() + " mensajes en el grupo");
        for (Message msg : mensajesGrupo) {
            System.out.println("  [" + msg.getRemitenteId() + "]: " + msg.getContenido());
            System.out.println("    Participantes: " + msg.getParticipantesGrupo());
        }

        // Consulta 5: Demostración de privacidad - usuario "lrodriguez"
        String usuario2 = "lrodriguez";
        System.out.println("\n[Consulta 5] Mensajes visibles para '" + usuario2 + "':");
        List<Message> mensajesLRodriguez = messageDAO.findMensajesDelUsuario(usuario2);
        System.out.println("Total: " + mensajesLRodriguez.size() + " mensajes (privados + grupos)");
        for (Message msg : mensajesLRodriguez) {
            if ("privado".equals(msg.getTipo())) {
                System.out.println("  [PRIVADO] " + msg.getRemitenteId() + 
                                 " ↔ " + msg.getDestinatarioId());
            } else {
                System.out.println("  [GRUPO: " + msg.getNombreGrupo() + "] " + 
                                 msg.getContenido().substring(0, Math.min(50, msg.getContenido().length())) + "...");
            }
        }

        // Consulta 6: Crear nuevo mensaje de grupo
        System.out.println("\n[Consulta 6] Enviando nuevo mensaje al grupo 'Equipo Técnico'...");
        messageDAO.enviarMensajeGrupo(
            "mgarcia", 
            "Equipo Técnico", 
            java.util.Arrays.asList("jperez", "mgarcia", "lrodriguez"),
            "He terminado las pruebas de la nueva versión. Todo funcionando correctamente."
        );
        System.out.println("  ✓ Mensaje enviado exitosamente");
        
        // Verificar que se agregó
        List<Message> mensajesActualizados = messageDAO.findMensajesGrupo("Equipo Técnico");
        System.out.println("  ✓ El grupo 'Equipo Técnico' ahora tiene " + mensajesActualizados.size() + " mensajes");
    }
}
