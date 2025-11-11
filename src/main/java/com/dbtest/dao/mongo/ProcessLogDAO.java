package com.dbtest.dao.mongo;

import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.ProcessLog;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

import static com.mongodb.client.model.Filters.*;

/**
 * DAO para la colección ProcessLog en MongoDB.
 * Maneja el registro de ejecuciones de procesos del sistema.
 */
public class ProcessLogDAO {
    private static final String COLLECTION_NAME = "processlog";
    private MongoCollection<Document> collection;

    public ProcessLogDAO() {
        MongoDatabase database = MongoConnectionManager.getDatabase();
        this.collection = database.getCollection(COLLECTION_NAME);
    }

    /**
     * Elimina la colección completa (para reinicialización).
     */
    public void dropCollection() {
        collection.drop();
        System.out.println("Colección '" + COLLECTION_NAME + "' eliminada.");
    }

    /**
     * Inserta un documento ProcessLog en la colección.
     */
    public void insert(ProcessLog processLog) {
        Document doc = processLogToDocument(processLog);
        collection.insertOne(doc);
    }

    /**
     * Inserta datos de muestra en la colección.
     */
    public void insertSampleData() {
        System.out.println("\n=== Insertando datos de muestra en ProcessLog ===");

        List<ProcessLog> processLogList = new ArrayList<>();

        // Proceso 1: Cálculo de promedios - Completado
        Map<String, Object> params1 = new HashMap<>();
        params1.put("tipo", "promedio");
        params1.put("sensores", Arrays.asList("SENSOR-001", "SENSOR-002", "SENSOR-003"));
        
        Map<String, Object> result1 = new HashMap<>();
        result1.put("promedioTemperatura", 35.3);
        result1.put("promedioHumedad", 41.7);
        result1.put("registrosProcesados", 3);
        
        processLogList.add(createProcessLog("PROC-001", "USR-101", params1, result1, "completado", new Date()));

        // Proceso 2: Detección de alertas - Completado
        Map<String, Object> params2 = new HashMap<>();
        params2.put("tipo", "deteccion_alertas");
        params2.put("umbralTemperatura", 40.0);
        
        Map<String, Object> result2 = new HashMap<>();
        result2.put("alertasGeneradas", 3);
        result2.put("sensoresAfectados", Arrays.asList("SENSOR-001", "SENSOR-004", "SENSOR-006"));
        
        processLogList.add(createProcessLog("PROC-002", "USR-102", params2, result2, "completado", new Date()));

        // Proceso 3: Exportación de datos - En ejecución
        Map<String, Object> params3 = new HashMap<>();
        params3.put("tipo", "exportacion");
        params3.put("formato", "CSV");
        params3.put("fechaDesde", "2024-01-01");
        params3.put("fechaHasta", "2024-12-31");
        
        Map<String, Object> result3 = new HashMap<>();
        result3.put("registrosExportados", 1250);
        
        processLogList.add(createProcessLog("PROC-003", "USR-101", params3, result3, "en_ejecucion", new Date()));

        // Proceso 4: Limpieza de datos - Error
        Map<String, Object> params4 = new HashMap<>();
        params4.put("tipo", "limpieza");
        params4.put("datosAntiguos", true);
        
        Map<String, Object> result4 = new HashMap<>();
        result4.put("error", "Timeout en conexión a base de datos");
        result4.put("registrosProcesados", 0);
        
        processLogList.add(createProcessLog("PROC-004", "USR-103", params4, result4, "error", new Date()));

        // Proceso 5: Generación de reportes - Completado
        Map<String, Object> params5 = new HashMap<>();
        params5.put("tipo", "reporte");
        params5.put("periodo", "mensual");
        params5.put("mes", "diciembre");
        
        Map<String, Object> result5 = new HashMap<>();
        result5.put("reporteGenerado", "reporte_diciembre_2024.pdf");
        result5.put("paginas", 12);
        
        processLogList.add(createProcessLog("PROC-005", "USR-102", params5, result5, "completado", new Date()));

        for (ProcessLog pl : processLogList) {
            insert(pl);
        }

        System.out.println("✓ " + processLogList.size() + " documentos insertados en ProcessLog.");
    }

    /**
     * Obtiene todos los documentos de la colección.
     */
    public List<ProcessLog> findAll() {
        List<ProcessLog> result = new ArrayList<>();
        for (Document doc : collection.find()) {
            result.add(documentToProcessLog(doc));
        }
        return result;
    }

    /**
     * Busca procesos por usuarioId.
     */
    public List<ProcessLog> findByUsuarioId(String usuarioId) {
        List<ProcessLog> result = new ArrayList<>();
        for (Document doc : collection.find(eq("usuarioId", usuarioId))) {
            result.add(documentToProcessLog(doc));
        }
        return result;
    }

    /**
     * Busca procesos por estado.
     */
    public List<ProcessLog> findByEstado(String estado) {
        List<ProcessLog> result = new ArrayList<>();
        for (Document doc : collection.find(eq("estado", estado))) {
            result.add(documentToProcessLog(doc));
        }
        return result;
    }

    /**
     * Imprime todos los procesos en formato legible.
     */
    public void printAll() {
        List<ProcessLog> procesos = findAll();
        System.out.println("\n=== Lista de Procesos (" + procesos.size() + " documentos) ===");
        for (ProcessLog pl : procesos) {
            System.out.println(pl);
        }
    }

    // ========== Métodos de conversión ==========

    private ProcessLog createProcessLog(String procesoId, String usuarioId, 
                                        Map<String, Object> parametros, 
                                        Map<String, Object> resultado,
                                        String estado, Date fechaEjecucion) {
        ProcessLog pl = new ProcessLog();
        pl.setId(new ObjectId());
        pl.setProcesoId(procesoId);
        pl.setUsuarioId(usuarioId);
        pl.setParametros(parametros);
        pl.setResultado(resultado);
        pl.setEstado(estado);
        pl.setFechaEjecucion(fechaEjecucion);
        return pl;
    }

    private Document processLogToDocument(ProcessLog pl) {
        Document doc = new Document("_id", pl.getId())
            .append("procesoId", pl.getProcesoId())
            .append("usuarioId", pl.getUsuarioId())
            .append("estado", pl.getEstado())
            .append("fechaEjecucion", pl.getFechaEjecucion());

        if (pl.getParametros() != null) {
            doc.append("parametros", new Document(pl.getParametros()));
        }

        if (pl.getResultado() != null) {
            doc.append("resultado", new Document(pl.getResultado()));
        }

        return doc;
    }

    private ProcessLog documentToProcessLog(Document doc) {
        ProcessLog pl = new ProcessLog();
        pl.setId(doc.getObjectId("_id"));
        pl.setProcesoId(doc.getString("procesoId"));
        pl.setUsuarioId(doc.getString("usuarioId"));
        pl.setEstado(doc.getString("estado"));
        pl.setFechaEjecucion(doc.getDate("fechaEjecucion"));

        Document parametrosDoc = doc.get("parametros", Document.class);
        if (parametrosDoc != null) {
            pl.setParametros(new HashMap<>(parametrosDoc));
        }

        Document resultadoDoc = doc.get("resultado", Document.class);
        if (resultadoDoc != null) {
            pl.setResultado(new HashMap<>(resultadoDoc));
        }

        return pl;
    }
}
