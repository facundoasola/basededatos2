package com.dbtest.model.mongo;

/**
 * Clase que representa los valores medidos por un sensor.
 * Incluye temperatura y humedad.
 */
public class Valores {
    private Double temperatura;
    private Double humedad;

    // Constructores
    public Valores() {
    }

    public Valores(Double temperatura, Double humedad) {
        this.temperatura = temperatura;
        this.humedad = humedad;
    }

    // Getters y Setters
    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    public Double getHumedad() {
        return humedad;
    }

    public void setHumedad(Double humedad) {
        this.humedad = humedad;
    }

    @Override
    public String toString() {
        return "Valores{" +
                "temperatura=" + temperatura +
                "°C, humedad=" + humedad +
                "%}";
    }
}
