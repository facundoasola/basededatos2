package com.dbtest.dao.mongo;

import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.AlertLog;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

/**
 * DAO para la colección AlertLog en MongoDB.
 * Maneja el registro histórico de alertas generadas por sensores.
 */
public class AlertLogDAO {
    private static final String COLLECTION_NAME = "alertlog";
    private MongoCollection<Document> collection;

    public AlertLogDAO() {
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
     * Inserta un documento AlertLog en la colección.
     */
    public void insert(AlertLog alertLog) {
        Document doc = alertLogToDocument(alertLog);
        collection.insertOne(doc);
    }

    /**
     * Inserta datos de muestra en la colección.
     */
    public void insertSampleData() {
        System.out.println("\n=== Insertando datos de muestra en AlertLog ===");

        List<AlertLog> alertLogList = new ArrayList<>();
        
        // Alerta 1: Temperatura alta en Madrid - Sin resolver
        alertLogList.add(createAlertLog("SENSOR-001", "temperatura_alta", 
            "Temperatura de 42.5°C excede límite de seguridad", new Date(), false));

        // Alerta 2: Humedad alta en Barcelona - Resuelta
        alertLogList.add(createAlertLog("SENSOR-002", "humedad_alta",
            "Humedad del 85% detectada", new Date(), true));

        // Alerta 3: Temperatura alta en Valencia - Sin resolver
        alertLogList.add(createAlertLog("SENSOR-004", "temperatura_alta",
            "Temperatura de 41.0°C cerca del límite", new Date(), false));

        // Alerta 4: Mantenimiento preventivo Valencia - Resuelta
        alertLogList.add(createAlertLog("SENSOR-004", "mantenimiento_preventivo",
            "Sensor requiere calibración periódica", new Date(), true));

        // Alerta 5: Temperatura crítica Buenos Aires - Sin resolver
        alertLogList.add(createAlertLog("SENSOR-006", "temperatura_alta",
            "Temperatura crítica de 43.0°C registrada", new Date(), false));

        // Alerta 6: Lectura anormal Ciudad de México - Resuelta
        alertLogList.add(createAlertLog("SENSOR-008", "lectura_anormal",
            "Variación no esperada en los datos del sensor", new Date(), true));

        for (AlertLog al : alertLogList) {
            insert(al);
        }

        System.out.println("✓ " + alertLogList.size() + " documentos insertados en AlertLog.");
    }

    /**
     * Obtiene todos los documentos de la colección.
     */
    public List<AlertLog> findAll() {
        List<AlertLog> result = new ArrayList<>();
        for (Document doc : collection.find()) {
            result.add(documentToAlertLog(doc));
        }
        return result;
    }

    /**
     * Busca alertas por estado de resolución.
     */
    public List<AlertLog> findByResuelta(boolean resuelta) {
        List<AlertLog> result = new ArrayList<>();
        for (Document doc : collection.find(eq("resuelta", resuelta))) {
            result.add(documentToAlertLog(doc));
        }
        return result;
    }

    /**
     * Busca alertas por sensorId.
     */
    public List<AlertLog> findBySensorId(String sensorId) {
        List<AlertLog> result = new ArrayList<>();
        for (Document doc : collection.find(eq("sensorId", sensorId))) {
            result.add(documentToAlertLog(doc));
        }
        return result;
    }

    /**
     * Imprime todas las alertas en formato legible.
     */
    public void printAll() {
        List<AlertLog> alertas = findAll();
        System.out.println("\n=== Lista de Alertas (" + alertas.size() + " documentos) ===");
        for (AlertLog al : alertas) {
            System.out.println(al);
        }
    }

    // ========== Métodos de conversión ==========

    private AlertLog createAlertLog(String sensorId, String tipo, String descripcion, 
                                    Date fechaHora, boolean resuelta) {
        AlertLog al = new AlertLog();
        al.setId(new ObjectId());
        al.setSensorId(sensorId);
        al.setTipo(tipo);
        al.setDescripcion(descripcion);
        al.setFechaHora(fechaHora);
        al.setResuelta(resuelta);
        return al;
    }

    private Document alertLogToDocument(AlertLog al) {
        return new Document("_id", al.getId())
            .append("sensorId", al.getSensorId())
            .append("tipo", al.getTipo())
            .append("descripcion", al.getDescripcion())
            .append("fechaHora", al.getFechaHora())
            .append("resuelta", al.getResuelta());
    }

    private AlertLog documentToAlertLog(Document doc) {
        AlertLog al = new AlertLog();
        al.setId(doc.getObjectId("_id"));
        al.setSensorId(doc.getString("sensorId"));
        al.setTipo(doc.getString("tipo"));
        al.setDescripcion(doc.getString("descripcion"));
        al.setFechaHora(doc.getDate("fechaHora"));
        al.setResuelta(doc.getBoolean("resuelta", false));
        return al;
    }
}
