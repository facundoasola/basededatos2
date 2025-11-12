package com.dbtest;

import com.dbtest.dao.mongo.SensorDataDAO;
import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.SensorData;
import com.dbtest.model.mongo.Ubicacion;
import com.dbtest.model.mongo.Valores;
import com.dbtest.model.mongo.Alerta;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Generador de datos históricos de sensores desde el año 2000 hasta la actualidad.
 * Crea datos realistas con variaciones estacionales y geográficas.
 */
public class GenerarDatosHistoricos {
    
    private static SensorDataDAO sensorDataDAO = new SensorDataDAO();
    private static Random random = new Random();
    
    // Ciudades con sus coordenadas y temperaturas base
    private static final String[][] CIUDADES = {
        {"Buenos Aires", "Argentina", "-34.6037", "-58.3816", "18"},
        {"Córdoba", "Argentina", "-31.4201", "-64.1888", "17"},
        {"Rosario", "Argentina", "-32.9468", "-60.6393", "17.5"},
        {"Mendoza", "Argentina", "-32.8895", "-68.8458", "16"},
        {"La Plata", "Argentina", "-34.9205", "-57.9536", "16.5"},
        {"Salta", "Argentina", "-24.7859", "-65.4117", "20"},
        {"Mar del Plata", "Argentina", "-38.0055", "-57.5426", "14"},
        {"San Miguel de Tucumán", "Argentina", "-26.8083", "-65.2176", "19"},
        {"Santiago", "Chile", "-33.4489", "-70.6693", "14"},
        {"Valparaíso", "Chile", "-33.0472", "-71.6127", "14.5"},
        {"São Paulo", "Brasil", "-23.5505", "-46.6333", "19"},
        {"Rio de Janeiro", "Brasil", "-22.9068", "-43.1729", "23"},
        {"Lima", "Perú", "-12.0464", "-77.0428", "18.5"},
        {"Bogotá", "Colombia", "4.7110", "-74.0721", "14"},
        {"Montevideo", "Uruguay", "-34.9011", "-56.1645", "17"},
        {"Asunción", "Paraguay", "-25.2637", "-57.5759", "23"},
        {"Ciudad de México", "México", "19.4326", "-99.1332", "16"},
        {"Caracas", "Venezuela", "10.4806", "-66.9036", "21"},
        {"Quito", "Ecuador", "-0.1807", "-78.4678", "13"},
        {"La Paz", "Bolivia", "-16.5000", "-68.1500", "9"}
    };
    
    // Tipos de sensores
    private static final String[] TIPOS_SENSOR = {
        "temperatura_exterior",
        "temperatura_interior",
        "estacion_meteorologica",
        "sensor_industrial",
        "sensor_agricola"
    };
    
    public static void main(String[] args) {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║   GENERADOR DE DATOS HISTÓRICOS DE SENSORES (2000-2025) ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
        
        try {
            // Verificar conexión
            MongoConnectionManager.getDatabase();
            System.out.println("[OK] Conectado a MongoDB\n");
            
            // Preguntar confirmación
            Scanner scanner = new Scanner(System.in);
            try {
                System.out.println("Este proceso generará aproximadamente:");
                System.out.println("  - 25 años de datos (2000-2025)");
                System.out.println("  - 20 ciudades");
                System.out.println("  - 100 sensores");
                System.out.println("  - ~130,000 registros (1 lectura semanal por sensor)");
                System.out.println();
                System.out.print("¿Desea continuar? (S/N): ");
                String respuesta = scanner.nextLine().trim().toUpperCase();
                
                if (!respuesta.equals("S")) {
                    System.out.println("\n[X] Operación cancelada.");
                    return;
                }
            } finally {
                scanner.close();
            }
            
            System.out.println("\n[...] Iniciando generación de datos históricos...\n");
            
            long inicio = System.currentTimeMillis();
            int totalGenerados = 0;
            
            // Fecha inicial y final
            LocalDate fechaInicio = LocalDate.of(2000, 1, 1);
            LocalDate fechaFin = LocalDate.now();
            
            // Generar 5 sensores por ciudad
            int sensorCounter = 1;
            
            for (String[] ciudad : CIUDADES) {
                String nombreCiudad = ciudad[0];
                String pais = ciudad[1];
                double lat = Double.parseDouble(ciudad[2]);
                double lon = Double.parseDouble(ciudad[3]);
                double tempBase = Double.parseDouble(ciudad[4]);
                
                System.out.println("📍 Generando datos para " + nombreCiudad + ", " + pais + "...");
                
                for (int i = 0; i < 5; i++) {
                    String sensorId = "SENSOR-" + String.format("%03d", sensorCounter++);
                    String tipoSensor = TIPOS_SENSOR[random.nextInt(TIPOS_SENSOR.length)];
                    
                    // Generar lecturas semanales
                    LocalDate fechaActual = fechaInicio;
                    
                    while (fechaActual.isBefore(fechaFin) || fechaActual.isEqual(fechaFin)) {
                        SensorData lectura = generarLectura(
                            sensorId, 
                            nombreCiudad, 
                            pais, 
                            lat, 
                            lon, 
                            tempBase, 
                            tipoSensor, 
                            fechaActual
                        );
                        
                        sensorDataDAO.insert(lectura);
                        totalGenerados++;
                        
                        // Mostrar progreso cada 1000 registros
                        if (totalGenerados % 1000 == 0) {
                            System.out.print(".");
                        }
                        
                        // Avanzar a la siguiente semana (7 días)
                        fechaActual = fechaActual.plusWeeks(1);
                    }
                }
                
                System.out.println(" [OK] 5 sensores completados");
            }
            
            long fin = System.currentTimeMillis();
            double segundos = (fin - inicio) / 1000.0;
            
            System.out.println("\n╔══════════════════════════════════════════════════════════╗");
            System.out.println("║                   GENERACIÓN COMPLETADA                  ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝\n");
            System.out.println("[OK] Total de registros generados: " + totalGenerados);
            System.out.println("⏱️  Tiempo transcurrido: " + String.format("%.2f", segundos) + " segundos");
            System.out.println("⚡ Velocidad: " + String.format("%.0f", totalGenerados / segundos) + " registros/segundo");
            System.out.println("\n[INFO] Datos listos para consultas y reportes del sistema.");
            
        } catch (Exception e) {
            System.err.println("\n[X] Error durante la generación: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Genera una lectura realista de sensor con variaciones estacionales.
     */
    private static SensorData generarLectura(
        String sensorId,
        String ciudad,
        String pais,
        double lat,
        double lon,
        double tempBase,
        String tipoSensor,
        LocalDate fecha
    ) {
        // Calcular variación estacional (verano/invierno hemisferio sur)
        int mes = fecha.getMonthValue();
        double variacionEstacional = 0;
        
        // Hemisferio sur: verano en enero, invierno en julio
        if (lat < 0) {
            if (mes >= 12 || mes <= 2) {
                // Verano: diciembre, enero, febrero
                variacionEstacional = 8 + random.nextDouble() * 4;
            } else if (mes >= 6 && mes <= 8) {
                // Invierno: junio, julio, agosto
                variacionEstacional = -(8 + random.nextDouble() * 4);
            } else if (mes >= 3 && mes <= 5) {
                // Otoño
                variacionEstacional = random.nextDouble() * 2 - 4;
            } else {
                // Primavera
                variacionEstacional = random.nextDouble() * 2 + 2;
            }
        } else {
            // Hemisferio norte: invertir
            if (mes >= 6 && mes <= 8) {
                variacionEstacional = 8 + random.nextDouble() * 4;
            } else if (mes >= 12 || mes <= 2) {
                variacionEstacional = -(8 + random.nextDouble() * 4);
            }
        }
        
        // Variación diaria aleatoria
        double variacionDiaria = (random.nextDouble() - 0.5) * 6;
        
        // Calcular temperatura final
        double temperatura = tempBase + variacionEstacional + variacionDiaria;
        
        // Humedad correlacionada inversamente con temperatura
        double humedad = 65 + (random.nextDouble() - 0.5) * 30;
        if (temperatura > 30) {
            humedad -= 10;
        } else if (temperatura < 10) {
            humedad += 10;
        }
        humedad = Math.max(20, Math.min(95, humedad));
        
        // Crear ubicación
        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setLongitud(lon + (random.nextDouble() - 0.5) * 0.1);
        ubicacion.setLatitud(lat + (random.nextDouble() - 0.5) * 0.1);
        ubicacion.setCiudad(ciudad);
        ubicacion.setPais(pais);
        
        // Crear valores
        Valores valores = new Valores();
        valores.setTemperatura(Math.round(temperatura * 10) / 10.0);
        valores.setHumedad(Math.round(humedad * 10) / 10.0);
        
        // Generar alertas si es necesario
        List<Alerta> alertas = new ArrayList<>();
        
        if (temperatura > 40) {
            Alerta alerta = new Alerta();
            alerta.setTipo("temperatura_alta");
            alerta.setNivel("crítica");
            alerta.setDescripcion("Temperatura extrema: " + valores.getTemperatura() + "°C");
            alerta.setFecha(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            alertas.add(alerta);
        } else if (temperatura < 0) {
            Alerta alerta = new Alerta();
            alerta.setTipo("temperatura_baja");
            alerta.setNivel("advertencia");
            alerta.setDescripcion("Riesgo de congelamiento: " + valores.getTemperatura() + "°C");
            alerta.setFecha(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            alertas.add(alerta);
        }
        
        if (humedad > 90) {
            Alerta alerta = new Alerta();
            alerta.setTipo("humedad_alta");
            alerta.setNivel("advertencia");
            alerta.setDescripcion("Humedad elevada: " + valores.getHumedad() + "%");
            alerta.setFecha(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            alertas.add(alerta);
        }
        
        // Estado del sensor (99% operativo)
        String estadoSensor = random.nextDouble() < 0.99 ? "operativo" : "mantenimiento";
        
        // Crear sensor data
        SensorData sensorData = new SensorData();
        sensorData.setId(new ObjectId());
        sensorData.setSensorId(sensorId);
        sensorData.setUbicacion(ubicacion);
        sensorData.setValores(valores);
        sensorData.setFechaHora(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        sensorData.setEstadoSensor(estadoSensor);
        sensorData.setTipo(tipoSensor);
        sensorData.setAlertas(alertas);
        
        return sensorData;
    }
}
