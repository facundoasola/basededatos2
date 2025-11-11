package com.dbtest.dao.mongo;

import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.*;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

import static com.mongodb.client.model.Filters.*;

/**
 * DAO para la colección SensorData en MongoDB.
 * Maneja operaciones CRUD y consultas específicas para datos de sensores meteorológicos.
 */
public class SensorDataDAO {
    private static final String COLLECTION_NAME = "sensordata";
    private MongoCollection<Document> collection;

    public SensorDataDAO() {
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
     * Inserta un documento SensorData en la colección.
     */
    public void insert(SensorData sensorData) {
        Document doc = sensorDataToDocument(sensorData);
        collection.insertOne(doc);
    }

    /**
     * Inserta datos de muestra en la colección.
     */
    public void insertSampleData() {
        System.out.println("\n=== Insertando datos de muestra en SensorData ===");

        List<SensorData> sensorDataList = Arrays.asList(
            // Sensor 1: Madrid - Con alerta crítica
            createSensorData("SENSOR-001", "temperatura_exterior", 
                new Ubicacion(-3.7038, 40.4168, "Madrid", "España"),
                new Valores(42.5, 15.0),
                "operativo",
                Arrays.asList(
                    new Alerta("temperatura_alta", "Temperatura excede límite máximo", new Date(), "crítica")
                )),

            // Sensor 2: Barcelona - Con alerta media
            createSensorData("SENSOR-002", "humedad_ambiental",
                new Ubicacion(2.1734, 41.3851, "Barcelona", "España"),
                new Valores(28.3, 85.0),
                "operativo",
                Arrays.asList(
                    new Alerta("humedad_alta", "Humedad por encima del 80%", new Date(), "media")
                )),

            // Sensor 3: Sevilla - Sin alertas
            createSensorData("SENSOR-003", "temperatura_exterior",
                new Ubicacion(-5.9845, 37.3891, "Sevilla", "España"),
                new Valores(35.2, 25.0),
                "operativo",
                new ArrayList<>()),

            // Sensor 4: Valencia - Con múltiples alertas
            createSensorData("SENSOR-004", "temperatura_exterior",
                new Ubicacion(-0.3763, 39.4699, "Valencia", "España"),
                new Valores(41.0, 20.0),
                "operativo",
                Arrays.asList(
                    new Alerta("temperatura_alta", "Temperatura cerca del límite", new Date(), "media"),
                    new Alerta("mantenimiento_preventivo", "Sensor requiere calibración", new Date(), "leve")
                )),

            // Sensor 5: Bilbao - En mantenimiento
            createSensorData("SENSOR-005", "humedad_ambiental",
                new Ubicacion(-2.9253, 43.2630, "Bilbao", "España"),
                new Valores(18.5, 70.0),
                "mantenimiento",
                new ArrayList<>()),

            // Sensor 6: Buenos Aires - Con alerta crítica
            createSensorData("SENSOR-006", "temperatura_exterior",
                new Ubicacion(-58.3816, -34.6037, "Buenos Aires", "Argentina"),
                new Valores(43.0, 18.0),
                "operativo",
                Arrays.asList(
                    new Alerta("temperatura_alta", "Temperatura crítica registrada", new Date(), "crítica")
                )),

            // Sensor 7: Lima - Operativo sin alertas
            createSensorData("SENSOR-007", "humedad_ambiental",
                new Ubicacion(-77.0428, -12.0464, "Lima", "Perú"),
                new Valores(22.0, 78.0),
                "operativo",
                new ArrayList<>()),

            // Sensor 8: Ciudad de México - Con alerta leve
            createSensorData("SENSOR-008", "temperatura_exterior",
                new Ubicacion(-99.1332, 19.4326, "Ciudad de México", "México"),
                new Valores(32.5, 30.0),
                "operativo",
                Arrays.asList(
                    new Alerta("lectura_anormal", "Pequeña variación detectada", new Date(), "leve")
                ))
        );

        for (SensorData sd : sensorDataList) {
            insert(sd);
        }

        System.out.println("✓ " + sensorDataList.size() + " documentos insertados en SensorData.");
    }

    /**
     * Obtiene todos los documentos de la colección.
     */
    public List<SensorData> findAll() {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find()) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca documentos por sensorId.
     */
    public List<SensorData> findBySensorId(String sensorId) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(eq("sensorId", sensorId))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca sensores con alertas de nivel crítico.
     */
    public List<SensorData> findAlertasCriticas() {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(eq("alertas.nivel", "crítica"))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Calcula el promedio de temperatura agrupado por ciudad.
     * Retorna un mapa Ciudad -> Promedio Temperatura.
     */
    public Map<String, Double> getPromedioTemperaturaPorCiudad() {
        Map<String, Double> result = new LinkedHashMap<>();
        
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$ubicacion.ciudad")
                .append("avgTemp", new Document("$avg", "$valores.temperatura")))
        );

        for (Document doc : collection.aggregate(pipeline)) {
            String ciudad = doc.getString("_id");
            Double avgTemp = doc.getDouble("avgTemp");
            result.put(ciudad, avgTemp);
        }

        return result;
    }

    /**
     * Imprime todos los sensores en formato legible.
     */
    public void printAll() {
        List<SensorData> sensores = findAll();
        System.out.println("\n=== Lista de Sensores (" + sensores.size() + " documentos) ===");
        for (SensorData sd : sensores) {
            System.out.println(sd);
        }
    }

    // ========== Métodos de conversión ==========

    private SensorData createSensorData(String sensorId, String tipo, Ubicacion ubicacion,
                                        Valores valores, String estadoSensor, List<Alerta> alertas) {
        SensorData sd = new SensorData();
        sd.setId(new ObjectId());
        sd.setSensorId(sensorId);
        sd.setTipo(tipo);
        sd.setUbicacion(ubicacion);
        sd.setFechaHora(new Date());
        sd.setValores(valores);
        sd.setEstadoSensor(estadoSensor);
        sd.setAlertas(alertas);
        return sd;
    }

    private Document sensorDataToDocument(SensorData sd) {
        Document doc = new Document("_id", sd.getId())
            .append("sensorId", sd.getSensorId())
            .append("tipo", sd.getTipo())
            .append("fechaHora", sd.getFechaHora())
            .append("estadoSensor", sd.getEstadoSensor());

        if (sd.getUbicacion() != null) {
            Ubicacion ub = sd.getUbicacion();
            doc.append("ubicacion", new Document()
                .append("latitud", ub.getLatitud())
                .append("longitud", ub.getLongitud())
                .append("ciudad", ub.getCiudad())
                .append("pais", ub.getPais()));
        }

        if (sd.getValores() != null) {
            Valores val = sd.getValores();
            doc.append("valores", new Document()
                .append("temperatura", val.getTemperatura())
                .append("humedad", val.getHumedad()));
        }

        if (sd.getAlertas() != null && !sd.getAlertas().isEmpty()) {
            List<Document> alertasDoc = new ArrayList<>();
            for (Alerta alerta : sd.getAlertas()) {
                alertasDoc.add(new Document()
                    .append("tipo", alerta.getTipo())
                    .append("descripcion", alerta.getDescripcion())
                    .append("fecha", alerta.getFecha())
                    .append("nivel", alerta.getNivel()));
            }
            doc.append("alertas", alertasDoc);
        }

        return doc;
    }

    private SensorData documentToSensorData(Document doc) {
        SensorData sd = new SensorData();
        sd.setId(doc.getObjectId("_id"));
        sd.setSensorId(doc.getString("sensorId"));
        sd.setTipo(doc.getString("tipo"));
        sd.setFechaHora(doc.getDate("fechaHora"));
        sd.setEstadoSensor(doc.getString("estadoSensor"));

        Document ubicacionDoc = doc.get("ubicacion", Document.class);
        if (ubicacionDoc != null) {
            sd.setUbicacion(new Ubicacion(
                ubicacionDoc.getDouble("longitud"),
                ubicacionDoc.getDouble("latitud"),
                ubicacionDoc.getString("ciudad"),
                ubicacionDoc.getString("pais")
            ));
        }

        Document valoresDoc = doc.get("valores", Document.class);
        if (valoresDoc != null) {
            sd.setValores(new Valores(
                valoresDoc.getDouble("temperatura"),
                valoresDoc.getDouble("humedad")
            ));
        }

        @SuppressWarnings("unchecked")
        List<Document> alertasDoc = (List<Document>) doc.get("alertas");
        if (alertasDoc != null) {
            List<Alerta> alertas = new ArrayList<>();
            for (Document alertaDoc : alertasDoc) {
                alertas.add(new Alerta(
                    alertaDoc.getString("tipo"),
                    alertaDoc.getString("descripcion"),
                    alertaDoc.getDate("fecha"),
                    alertaDoc.getString("nivel")
                ));
            }
            sd.setAlertas(alertas);
        }

        return sd;
    }
}
