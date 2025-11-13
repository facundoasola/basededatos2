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
     * Busca sensores por ciudad.
     */
    public List<SensorData> findByCiudad(String ciudad) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(eq("ubicacion.ciudad", ciudad))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca sensores por país.
     */
    public List<SensorData> findByPais(String pais) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(eq("ubicacion.pais", pais))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca sensores por ciudad en un rango de fechas.
     * @param ciudad Ciudad a buscar
     * @param fechaInicio Fecha inicial del rango (inclusive)
     * @param fechaFin Fecha final del rango (inclusive)
     * @return Lista de lecturas de sensores en el rango especificado
     */
    public List<SensorData> findByCiudadYRangoFechas(String ciudad, Date fechaInicio, Date fechaFin) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(and(
            eq("ubicacion.ciudad", ciudad),
            gte("fechaHora", fechaInicio),
            lte("fechaHora", fechaFin)
        ))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca sensores por país en un rango de fechas.
     */
    public List<SensorData> findByPaisYRangoFechas(String pais, Date fechaInicio, Date fechaFin) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(and(
            eq("ubicacion.pais", pais),
            gte("fechaHora", fechaInicio),
            lte("fechaHora", fechaFin)
        ))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Busca sensores por zona (múltiples ciudades) en un rango de fechas.
     * @param ciudades Lista de ciudades que componen la zona
     */
    public List<SensorData> findByZonaYRangoFechas(List<String> ciudades, Date fechaInicio, Date fechaFin) {
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(and(
            in("ubicacion.ciudad", ciudades),
            gte("fechaHora", fechaInicio),
            lte("fechaHora", fechaFin)
        ))) {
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

    // ========== Métodos para informes Max/Min ==========

    /**
     * Obtiene el máximo y mínimo de temperatura agrupado por ciudad.
     * @return Map con ciudad como clave y array [maxTemp, minTemp]
     */
    public Map<String, Double[]> getMaxMinTemperaturaPorCiudad() {
        Map<String, Double[]> resultado = new HashMap<>();
        
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$ubicacion.ciudad")
                .append("maxTemp", new Document("$max", "$valores.temperatura"))
                .append("minTemp", new Document("$min", "$valores.temperatura")))
        );
        
        collection.aggregate(pipeline).forEach(doc -> {
            String ciudad = doc.getString("_id");
            Double maxTemp = doc.getDouble("maxTemp");
            Double minTemp = doc.getDouble("minTemp");
            resultado.put(ciudad, new Double[]{maxTemp, minTemp});
        });
        
        return resultado;
    }

    /**
     * Obtiene el máximo y mínimo de humedad agrupado por ciudad.
     * @return Map con ciudad como clave y array [maxHumedad, minHumedad]
     */
    public Map<String, Double[]> getMaxMinHumedadPorCiudad() {
        Map<String, Double[]> resultado = new HashMap<>();
        
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$ubicacion.ciudad")
                .append("maxHumedad", new Document("$max", "$valores.humedad"))
                .append("minHumedad", new Document("$min", "$valores.humedad")))
        );
        
        collection.aggregate(pipeline).forEach(doc -> {
            String ciudad = doc.getString("_id");
            Double maxHum = doc.getDouble("maxHumedad");
            Double minHum = doc.getDouble("minHumedad");
            resultado.put(ciudad, new Double[]{maxHum, minHum});
        });
        
        return resultado;
    }

    /**
     * Obtiene datos combinados de temperatura y humedad (max/min) por ciudad.
     * @return Map con ciudad como clave y array [maxTemp, minTemp, maxHum, minHum]
     */
    public Map<String, Double[]> getMaxMinCombinado() {
        Map<String, Double[]> resultado = new HashMap<>();
        
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$ubicacion.ciudad")
                .append("maxTemp", new Document("$max", "$valores.temperatura"))
                .append("minTemp", new Document("$min", "$valores.temperatura"))
                .append("maxHumedad", new Document("$max", "$valores.humedad"))
                .append("minHumedad", new Document("$min", "$valores.humedad")))
        );
        
        collection.aggregate(pipeline).forEach(doc -> {
            String ciudad = doc.getString("_id");
            resultado.put(ciudad, new Double[]{
                doc.getDouble("maxTemp"),
                doc.getDouble("minTemp"),
                doc.getDouble("maxHumedad"),
                doc.getDouble("minHumedad")
            });
        });
        
        return resultado;
    }
    
    /**
     * Obtiene datos detallados de valores extremos por ciudad incluyendo país y fechas.
     * @return Map con ciudad como clave y ValorExtremo con toda la información
     */
    public Map<String, ValorExtremo> getMaxMinCombinadoDetallado() {
        Map<String, ValorExtremo> resultado = new HashMap<>();
        
        // Obtener todos los documentos
        List<SensorData> allData = findAll();
        
        // Agrupar por ciudad
        Map<String, List<SensorData>> porCiudad = new HashMap<>();
        for (SensorData sd : allData) {
            String ciudad = sd.getUbicacion().getCiudad();
            porCiudad.putIfAbsent(ciudad, new ArrayList<>());
            porCiudad.get(ciudad).add(sd);
        }
        
        // Calcular extremos para cada ciudad
        for (Map.Entry<String, List<SensorData>> entry : porCiudad.entrySet()) {
            String ciudad = entry.getKey();
            List<SensorData> datos = entry.getValue();
            
            ValorExtremo ve = new ValorExtremo();
            ve.setCiudad(ciudad);
            
            // Obtener país de cualquier registro de esta ciudad
            if (!datos.isEmpty()) {
                ve.setPais(datos.get(0).getUbicacion().getPais());
            }
            
            // Inicializar valores extremos
            double maxTemp = Double.NEGATIVE_INFINITY;
            double minTemp = Double.POSITIVE_INFINITY;
            double maxHum = Double.NEGATIVE_INFINITY;
            double minHum = Double.POSITIVE_INFINITY;
            
            SensorData sdMaxTemp = null;
            SensorData sdMinTemp = null;
            SensorData sdMaxHum = null;
            SensorData sdMinHum = null;
            
            // Buscar extremos
            for (SensorData sd : datos) {
                double temp = sd.getValores().getTemperatura();
                double hum = sd.getValores().getHumedad();
                
                if (temp > maxTemp) {
                    maxTemp = temp;
                    sdMaxTemp = sd;
                }
                if (temp < minTemp) {
                    minTemp = temp;
                    sdMinTemp = sd;
                }
                if (hum > maxHum) {
                    maxHum = hum;
                    sdMaxHum = sd;
                }
                if (hum < minHum) {
                    minHum = hum;
                    sdMinHum = sd;
                }
            }
            
            // Asignar valores
            ve.setMaxTemp(maxTemp);
            ve.setMinTemp(minTemp);
            ve.setMaxHumedad(maxHum);
            ve.setMinHumedad(minHum);
            
            // Asignar información de las mediciones extremas
            if (sdMaxTemp != null) {
                ve.setSensorIdMaxTemp(sdMaxTemp.getSensorId());
                ve.setFechaMaxTemp(sdMaxTemp.getFechaHora());
            }
            if (sdMinTemp != null) {
                ve.setSensorIdMinTemp(sdMinTemp.getSensorId());
                ve.setFechaMinTemp(sdMinTemp.getFechaHora());
            }
            if (sdMaxHum != null) {
                ve.setSensorIdMaxHum(sdMaxHum.getSensorId());
                ve.setFechaMaxHum(sdMaxHum.getFechaHora());
            }
            if (sdMinHum != null) {
                ve.setSensorIdMinHum(sdMinHum.getSensorId());
                ve.setFechaMinHum(sdMinHum.getFechaHora());
            }
            
            resultado.put(ciudad, ve);
        }
        
        return resultado;
    }

    // ========== Métodos para reportes periódicos ==========

    /**
     * Calcula estadísticas mensuales (temperatura y humedad promedio) por ciudad.
     * Agrupa por ciudad, año y mes.
     * @return Lista de documentos con estadísticas mensuales
     */
    public List<Document> getEstadisticasMensualesPorCiudad() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", new Document()
                .append("ciudad", "$ubicacion.ciudad")
                .append("pais", "$ubicacion.pais")
                .append("anio", new Document("$year", "$fechaHora"))
                .append("mes", new Document("$month", "$fechaHora")))
                .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
                .append("tempMax", new Document("$max", "$valores.temperatura"))
                .append("tempMin", new Document("$min", "$valores.temperatura"))
                .append("humPromedio", new Document("$avg", "$valores.humedad"))
                .append("humMax", new Document("$max", "$valores.humedad"))
                .append("humMin", new Document("$min", "$valores.humedad"))
                .append("cantidadLecturas", new Document("$sum", 1))),
            new Document("$sort", new Document("_id.anio", -1)
                .append("_id.mes", -1)
                .append("_id.ciudad", 1))
        );
        
        List<Document> result = new ArrayList<>();
        collection.aggregate(pipeline).forEach(result::add);
        return result;
    }

    /**
     * Calcula estadísticas mensuales para una ciudad específica.
     * Agrupa por año y mes.
     * @param ciudad Ciudad a filtrar
     * @return Lista de documentos con estadísticas mensuales de la ciudad
     */
    public List<Document> getEstadisticasMensualesPorCiudad(String ciudad) {
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("ubicacion.ciudad", ciudad)),
            new Document("$group", new Document("_id", new Document()
                .append("ciudad", "$ubicacion.ciudad")
                .append("pais", "$ubicacion.pais")
                .append("anio", new Document("$year", "$fechaHora"))
                .append("mes", new Document("$month", "$fechaHora")))
                .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
                .append("tempMax", new Document("$max", "$valores.temperatura"))
                .append("tempMin", new Document("$min", "$valores.temperatura"))
                .append("humPromedio", new Document("$avg", "$valores.humedad"))
                .append("humMax", new Document("$max", "$valores.humedad"))
                .append("humMin", new Document("$min", "$valores.humedad"))
                .append("cantidadLecturas", new Document("$sum", 1))),
            new Document("$sort", new Document("_id.anio", -1)
                .append("_id.mes", -1))
        );
        
        List<Document> result = new ArrayList<>();
        collection.aggregate(pipeline).forEach(result::add);
        return result;
    }

    /**
     * Obtiene todas las mediciones de una ciudad en un mes y año específicos.
     * @param ciudad Ciudad a filtrar
     * @param mes Mes (1-12)
     * @param anio Año
     * @return Lista de mediciones del mes especificado
     */
    public List<SensorData> findByCiudadMesAnio(String ciudad, int mes, int anio) {
        // Crear rango de fechas para el mes específico
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(anio, mes - 1, 1, 0, 0, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        Date fechaInicio = cal.getTime();
        
        cal.set(java.util.Calendar.DAY_OF_MONTH, cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH));
        cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
        cal.set(java.util.Calendar.MINUTE, 59);
        cal.set(java.util.Calendar.SECOND, 59);
        Date fechaFin = cal.getTime();
        
        List<SensorData> result = new ArrayList<>();
        for (Document doc : collection.find(
                and(
                    eq("ubicacion.ciudad", ciudad),
                    gte("fechaHora", fechaInicio),
                    lte("fechaHora", fechaFin)
                )
            ).sort(new Document("fechaHora", 1))) {
            result.add(documentToSensorData(doc));
        }
        return result;
    }

    /**
     * Calcula estadísticas anuales (temperatura y humedad promedio) por ciudad.
     * Agrupa por ciudad y año.
     */
    public List<Document> getEstadisticasAnualesPorCiudad() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", new Document()
                .append("ciudad", "$ubicacion.ciudad")
                .append("pais", "$ubicacion.pais")
                .append("anio", new Document("$year", "$fechaHora")))
                .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
                .append("tempMax", new Document("$max", "$valores.temperatura"))
                .append("tempMin", new Document("$min", "$valores.temperatura"))
                .append("humPromedio", new Document("$avg", "$valores.humedad"))
                .append("humMax", new Document("$max", "$valores.humedad"))
                .append("humMin", new Document("$min", "$valores.humedad"))
                .append("cantidadLecturas", new Document("$sum", 1))),
            new Document("$sort", new Document("_id.anio", -1)
                .append("_id.ciudad", 1))
        );
        
        List<Document> result = new ArrayList<>();
        collection.aggregate(pipeline).forEach(result::add);
        return result;
    }

    /**
     * Obtiene todas las mediciones de una ciudad en un año específico.
     * @param ciudad - Nombre de la ciudad a filtrar
     * @param anio - Año para el cual se requieren las mediciones
     * @return Lista de todas las mediciones del año especificado
     */
    public List<SensorData> findByCiudadAnio(String ciudad, int anio) {
        // Crear rango de fechas para el año completo
        Calendar cal = Calendar.getInstance();
        cal.set(anio, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fechaInicio = cal.getTime();
        
        cal.set(anio, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date fechaFin = cal.getTime();
        
        // Filtrar por ciudad y rango de fechas
        Document filter = new Document("ubicacion.ciudad", ciudad)
            .append("fechaHora", new Document("$gte", fechaInicio).append("$lte", fechaFin));
        
        List<SensorData> result = new ArrayList<>();
        collection.find(filter)
                  .sort(new Document("fechaHora", 1))
                  .forEach(doc -> result.add(documentToSensorData(doc)));
        
        return result;
    }

    /**
     * Calcula estadísticas anuales para una ciudad específica.
     * Agrupa por año.
     * @param ciudad Ciudad a filtrar
     * @return Lista de documentos con estadísticas anuales de la ciudad
     */
    public List<Document> getEstadisticasAnualesPorCiudad(String ciudad) {
        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("ubicacion.ciudad", ciudad)),
            new Document("$group", new Document("_id", new Document()
                .append("ciudad", "$ubicacion.ciudad")
                .append("pais", "$ubicacion.pais")
                .append("anio", new Document("$year", "$fechaHora")))
                .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
                .append("tempMax", new Document("$max", "$valores.temperatura"))
                .append("tempMin", new Document("$min", "$valores.temperatura"))
                .append("humPromedio", new Document("$avg", "$valores.humedad"))
                .append("humMax", new Document("$max", "$valores.humedad"))
                .append("humMin", new Document("$min", "$valores.humedad"))
                .append("cantidadLecturas", new Document("$sum", 1))),
            new Document("$sort", new Document("_id.anio", -1))
        );
        
        List<Document> result = new ArrayList<>();
        collection.aggregate(pipeline).forEach(result::add);
        return result;
    }

    /**
     * Calcula estadísticas por país (todos los sensores de un país).
     * @param pais País a consultar
     * @param fechaInicio Fecha inicial (null para incluir todas)
     * @param fechaFin Fecha final (null para incluir todas)
     */
    public Document getEstadisticasPorPais(String pais, Date fechaInicio, Date fechaFin) {
        List<Document> pipeline = new ArrayList<>();
        
        // Filtro por país y rango de fechas
        Document matchStage = new Document("ubicacion.pais", pais);
        if (fechaInicio != null && fechaFin != null) {
            matchStage.append("fechaHora", new Document("$gte", fechaInicio).append("$lte", fechaFin));
        }
        pipeline.add(new Document("$match", matchStage));
        
        // Agregación de estadísticas
        pipeline.add(new Document("$group", new Document("_id", "$ubicacion.pais")
            .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
            .append("tempMax", new Document("$max", "$valores.temperatura"))
            .append("tempMin", new Document("$min", "$valores.temperatura"))
            .append("humPromedio", new Document("$avg", "$valores.humedad"))
            .append("humMax", new Document("$max", "$valores.humedad"))
            .append("humMin", new Document("$min", "$valores.humedad"))
            .append("cantidadLecturas", new Document("$sum", 1))
            .append("sensoresActivos", new Document("$addToSet", "$sensorId"))));
        
        Document result = collection.aggregate(pipeline).first();
        return result;
    }

    /**
     * Calcula estadísticas por zona (múltiples ciudades).
     */
    public Document getEstadisticasPorZona(List<String> ciudades, Date fechaInicio, Date fechaFin) {
        List<Document> pipeline = new ArrayList<>();
        
        // Filtro por ciudades y rango de fechas
        Document matchStage = new Document("ubicacion.ciudad", new Document("$in", ciudades));
        if (fechaInicio != null && fechaFin != null) {
            matchStage.append("fechaHora", new Document("$gte", fechaInicio).append("$lte", fechaFin));
        }
        pipeline.add(new Document("$match", matchStage));
        
        // Agregación
        pipeline.add(new Document("$group", new Document("_id", "zona")
            .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
            .append("tempMax", new Document("$max", "$valores.temperatura"))
            .append("tempMin", new Document("$min", "$valores.temperatura"))
            .append("humPromedio", new Document("$avg", "$valores.humedad"))
            .append("humMax", new Document("$max", "$valores.humedad"))
            .append("humMin", new Document("$min", "$valores.humedad"))
            .append("cantidadLecturas", new Document("$sum", 1))
            .append("ciudadesIncluidas", new Document("$addToSet", "$ubicacion.ciudad"))
            .append("sensoresActivos", new Document("$addToSet", "$sensorId"))));
        
        Document result = collection.aggregate(pipeline).first();
        return result;
    }

    /**
     * Obtiene top N ciudades por temperatura promedio en un rango de fechas.
     */
    public List<Document> getTopCiudadesPorTemperatura(int topN, Date fechaInicio, Date fechaFin) {
        List<Document> pipeline = new ArrayList<>();
        
        // Filtro de fechas
        if (fechaInicio != null && fechaFin != null) {
            pipeline.add(new Document("$match", 
                new Document("fechaHora", new Document("$gte", fechaInicio).append("$lte", fechaFin))));
        }
        
        // Agregación por ciudad
        pipeline.add(new Document("$group", new Document("_id", "$ubicacion.ciudad")
            .append("pais", new Document("$first", "$ubicacion.pais"))
            .append("tempPromedio", new Document("$avg", "$valores.temperatura"))
            .append("cantidadLecturas", new Document("$sum", 1))));
        
        // Ordenar descendente y limitar
        pipeline.add(new Document("$sort", new Document("tempPromedio", -1)));
        pipeline.add(new Document("$limit", topN));
        
        List<Document> result = new ArrayList<>();
        collection.aggregate(pipeline).forEach(result::add);
        return result;
    }

    /**
     * Obtiene la lista de ciudades únicas disponibles en la colección.
     * @return Lista de nombres de ciudades
     */
    public List<String> getCiudadesDisponibles() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$ubicacion.ciudad")),
            new Document("$sort", new Document("_id", 1))
        );
        
        List<String> ciudades = new ArrayList<>();
        for (Document doc : collection.aggregate(pipeline)) {
            String ciudad = doc.getString("_id");
            if (ciudad != null && !ciudad.isEmpty()) {
                ciudades.add(ciudad);
            }
        }
        return ciudades;
    }
}
