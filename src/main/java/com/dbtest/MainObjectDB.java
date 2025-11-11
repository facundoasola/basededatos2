package com.dbtest;

import com.dbtest.dao.objectdb.AlertaDAO;
import com.dbtest.dao.objectdb.EjecucionDAO;
import com.dbtest.dao.objectdb.ProcesoDAO;
import com.dbtest.db.ObjectDBConnectionManager;
import com.dbtest.model.objectdb.Alerta;
import com.dbtest.model.objectdb.Ejecucion;
import com.dbtest.model.objectdb.Proceso;
import com.dbtest.model.objectdb.SolicitudProceso;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MainObjectDB - Programa principal del módulo ObjectDB
 * Demuestra persistencia orientada a objetos con JPA y ObjectDB
 */
public class MainObjectDB {
    
    public static void main(String[] args) {
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("   MÓDULO OBJECTDB - PERSISTENCIA ORIENTADA A OBJETOS");
        System.out.println("════════════════════════════════════════════════════════════\n");
        
        ObjectDBConnectionManager connectionManager = ObjectDBConnectionManager.getInstance();
        ProcesoDAO procesoDAO = new ProcesoDAO();
        EjecucionDAO ejecucionDAO = new EjecucionDAO();
        AlertaDAO alertaDAO = new AlertaDAO();
        
        try {
            // ==================================================
            // FASE 1: VERIFICAR CONEXIÓN
            // ==================================================
            System.out.println("━━━ FASE 1: VERIFICACIÓN DE CONEXIÓN ━━━");
            if (connectionManager.testConnection()) {
                System.out.println("✓ Conexión a ObjectDB establecida correctamente\n");
            } else {
                System.err.println("✗ Error en la conexión a ObjectDB");
                return;
            }
            
            // ==================================================
            // FASE 2: LIMPIAR DATOS ANTERIORES
            // ==================================================
            System.out.println("━━━ FASE 2: LIMPIEZA DE DATOS ANTERIORES ━━━");
            connectionManager.clearDatabase();
            System.out.println();
            
            // ==================================================
            // FASE 3: INSERTAR DATOS DE MUESTRA
            // ==================================================
            System.out.println("━━━ FASE 3: INSERCIÓN DE DATOS DE MUESTRA ━━━\n");
            
            // --- Crear Procesos ---
            System.out.println("→ Creando procesos...");
            
            Proceso p1 = new Proceso("Informe Mensual de Temperatura", "REPORTE", 150.0);
            p1.setDescripcion("Genera informe consolidado de temperatura de todos los sensores");
            
            Proceso p2 = new Proceso("Exportación de Datos a CSV", "EXPORTACION", 75.0);
            p2.setDescripcion("Exporta lecturas históricas a formato CSV para análisis externo");
            
            Proceso p3 = new Proceso("Limpieza de Cache", "LIMPIEZA", 25.0);
            p3.setDescripcion("Elimina entradas antiguas del cache de Redis");
            
            Proceso p4 = new Proceso("Backup Diario", "BACKUP", 200.0);
            p4.setDescripcion("Respalda todas las bases de datos del sistema");
            
            procesoDAO.create(p1);
            procesoDAO.create(p2);
            procesoDAO.create(p3);
            procesoDAO.create(p4);
            System.out.println();
            
            // --- Crear Solicitudes ---
            System.out.println("→ Creando solicitudes de proceso...");
            
            SolicitudProceso s1 = new SolicitudProceso("admin", p1);
            s1.setPrioridad("ALTA");
            s1.setComentarios("Solicitud para informe de fin de mes");
            
            SolicitudProceso s2 = new SolicitudProceso("operador", p2);
            s2.setPrioridad("NORMAL");
            s2.setComentarios("Exportar datos del último trimestre");
            
            SolicitudProceso s3 = new SolicitudProceso("admin", p4);
            s3.setPrioridad("URGENTE");
            s3.setComentarios("Backup antes del mantenimiento programado");
            
            // IMPORTANTE: Las solicitudes se guardarán automáticamente con las ejecuciones (cascade)
            System.out.println("  ✓ 3 solicitudes creadas\n");
            
            // --- Crear Ejecuciones con Alertas ---
            System.out.println("→ Creando ejecuciones y alertas...");
            
            // Ejecución 1: Informe mensual (COMPLETADO con alertas)
            Ejecucion e1 = new Ejecucion(p1, "admin");
            e1.setSolicitud(s1);
            e1.marcarInicio();
            
            Alerta a1 = new Alerta("climatica", "Temperatura crítica detectada en Madrid: 42.5°C", "CRITICA");
            a1.setSensorId("SENSOR-001");
            a1.setEstado("RESUELTA");
            
            Alerta a2 = new Alerta("climatica", "Temperatura elevada en Buenos Aires: 43.0°C", "ALTA");
            a2.setSensorId("SENSOR-006");
            a2.setEstado("EN_REVISION");
            
            e1.addAlerta(a1);
            e1.addAlerta(a2);
            
            // Simular finalización después de 120 segundos
            e1.setFechaEjecucion(LocalDateTime.now().minusMinutes(3));
            e1.marcarCompletado("Informe generado exitosamente. 8 sensores procesados.");
            
            p1.addEjecucion(e1);
            
            // Ejecución 2: Exportación CSV (COMPLETADO sin alertas)
            Ejecucion e2 = new Ejecucion(p2, "operador");
            e2.setSolicitud(s2);
            e2.setFechaEjecucion(LocalDateTime.now().minusHours(2));
            e2.marcarCompletado("25 documentos exportados a /exports/sensores_2025-11-11.csv");
            
            p2.addEjecucion(e2);
            
            // Ejecución 3: Limpieza de cache (COMPLETADO)
            Ejecucion e3 = new Ejecucion(p3, "system");
            e3.setFechaEjecucion(LocalDateTime.now().minusHours(6));
            e3.marcarCompletado("67 entradas eliminadas del cache Redis");
            
            p3.addEjecucion(e3);
            
            // Ejecución 4: Backup (ERROR con alerta)
            Ejecucion e4 = new Ejecucion(p4, "admin");
            e4.setSolicitud(s3);
            e4.setFechaEjecucion(LocalDateTime.now().minusHours(1));
            
            Alerta a3 = new Alerta("sistema", "Espacio insuficiente en disco: solo 2% libre", "CRITICA");
            a3.setEstado("PENDIENTE");
            
            e4.addAlerta(a3);
            e4.marcarError("Error: Espacio insuficiente en disco para realizar backup completo");
            
            p4.addEjecucion(e4);
            
            // Ejecución 5: Segundo informe (EN_PROCESO)
            Ejecucion e5 = new Ejecucion(p1, "admin");
            e5.marcarInicio();
            
            Alerta a4 = new Alerta("sensor", "Sensor SENSOR-004 no responde", "MEDIA");
            a4.setSensorId("SENSOR-004");
            a4.setEstado("PENDIENTE");
            
            e5.addAlerta(a4);
            
            p1.addEjecucion(e5);
            
            // Guardar procesos (las ejecuciones se persisten en cascada)
            procesoDAO.update(p1);
            procesoDAO.update(p2);
            procesoDAO.update(p3);
            procesoDAO.update(p4);
            
            System.out.println("  ✓ 5 ejecuciones creadas");
            System.out.println("  ✓ 4 alertas generadas\n");
            
            // ==================================================
            // FASE 4: CONSULTAS Y REPORTES
            // ==================================================
            System.out.println("━━━ FASE 4: CONSULTAS Y REPORTES ━━━\n");
            
            // --- Consulta 1: Todos los procesos ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 1: Todos los Procesos");
            System.out.println("└─────────────────────────────────────────────────");
            List<Proceso> procesos = procesoDAO.findAll();
            for (Proceso p : procesos) {
                System.out.printf("  → %s\n", p);
                System.out.printf("     Ejecuciones: %d | Exitosas: %d | Con error: %d\n",
                        p.getTotalEjecuciones(), p.getEjecucionesExitosas(), p.getEjecucionesConError());
            }
            System.out.println();
            
            // --- Consulta 2: Procesos de tipo REPORTE ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 2: Procesos tipo REPORTE");
            System.out.println("└─────────────────────────────────────────────────");
            List<Proceso> reportes = procesoDAO.findByTipo("REPORTE");
            reportes.forEach(p -> System.out.println("  → " + p.getNombre() + " (costo: $" + p.getCosto() + ")"));
            System.out.println();
            
            // --- Consulta 3: Procesos con más de 1 ejecución ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 3: Procesos con más de 1 ejecución");
            System.out.println("└─────────────────────────────────────────────────");
            List<Proceso> procesosActivos = procesoDAO.findConMinimoEjecuciones(2);
            procesosActivos.forEach(p -> System.out.println("  → " + p.getNombre() + " (" + p.getTotalEjecuciones() + " ejecuciones)"));
            System.out.println();
            
            // --- Consulta 4: Todas las ejecuciones ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 4: Todas las Ejecuciones");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> ejecuciones = ejecucionDAO.findAll();
            for (Ejecucion e : ejecuciones) {
                System.out.printf("  → %s\n", e);
            }
            System.out.println();
            
            // --- Consulta 5: Ejecuciones completadas ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 5: Ejecuciones COMPLETADAS");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> completadas = ejecucionDAO.findByEstado("COMPLETADO");
            for (Ejecucion e : completadas) {
                System.out.printf("  → %s | %s\n", e.getProceso().getNombre(), e.getResultado());
            }
            System.out.println();
            
            // --- Consulta 6: Ejecuciones con error ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 6: Ejecuciones con ERROR");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> errores = ejecucionDAO.findByEstado("ERROR");
            for (Ejecucion e : errores) {
                System.out.printf("  → %s | %s\n", e.getProceso().getNombre(), e.getResultado());
            }
            System.out.println();
            
            // --- Consulta 7: Ejecuciones por usuario ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 7: Ejecuciones del usuario 'admin'");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> adminEjecuciones = ejecucionDAO.findByUsuario("admin");
            adminEjecuciones.forEach(e -> System.out.println("  → " + e.getProceso().getNombre() + " (" + e.getEstado() + ")"));
            System.out.println();
            
            // --- Consulta 8: Últimas 3 ejecuciones ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 8: Últimas 3 Ejecuciones");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> ultimas = ejecucionDAO.findUltimas(3);
            ultimas.forEach(e -> System.out.println("  → " + e.getProceso().getNombre() + " | " + e.getFechaEjecucion()));
            System.out.println();
            
            // --- Consulta 9: Ejecuciones con alertas críticas ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 9: Ejecuciones con Alertas CRÍTICAS");
            System.out.println("└─────────────────────────────────────────────────");
            List<Ejecucion> conCriticas = ejecucionDAO.findConAlertasCriticas();
            for (Ejecucion e : conCriticas) {
                System.out.printf("  → %s | %d alertas críticas\n", e.getProceso().getNombre(), e.getAlertasCriticas());
            }
            System.out.println();
            
            // --- Consulta 10: Alertas críticas pendientes ---
            System.out.println("┌─────────────────────────────────────────────────");
            System.out.println("│ CONSULTA 10: Alertas CRÍTICAS PENDIENTES");
            System.out.println("└─────────────────────────────────────────────────");
            List<Alerta> criticasPendientes = alertaDAO.findCriticasPendientes();
            for (Alerta a : criticasPendientes) {
                System.out.printf("  → [%s] %s | %s\n", a.getNivel(), a.getTipo(), a.getDescripcion());
            }
            System.out.println();
            
            // ==================================================
            // FASE 5: ESTADÍSTICAS GENERALES
            // ==================================================
            System.out.println("━━━ FASE 5: ESTADÍSTICAS GENERALES ━━━\n");
            
            System.out.println(connectionManager.getDatabaseInfo());
            System.out.println();
            System.out.println(procesoDAO.getEstadisticas());
            System.out.println();
            System.out.println(ejecucionDAO.getEstadisticas());
            System.out.println();
            System.out.println(alertaDAO.getEstadisticas());
            System.out.println();
            
            System.out.println("════════════════════════════════════════════════════════════");
            System.out.println("   ✓ MÓDULO OBJECTDB EJECUTADO EXITOSAMENTE");
            System.out.println("════════════════════════════════════════════════════════════");
            
        } catch (Exception e) {
            System.err.println("\n✗ Error durante la ejecución: " + e.getMessage());
            e.printStackTrace();
        } finally {
            connectionManager.close();
        }
    }
}
