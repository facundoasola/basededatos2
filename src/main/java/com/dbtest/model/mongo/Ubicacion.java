package com.dbtest.model.mongo;

/**
 * Clase que representa una ubicación geográfica en MongoDB.
 * Contiene coordenadas y datos de localización del sensor.
 */
public class Ubicacion {
    private Double latitud;
    private Double longitud;
    private String ciudad;
    private String pais;

    // Constructores
    public Ubicacion() {
    }

    public Ubicacion(Double latitud, Double longitud, String ciudad, String pais) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.ciudad = ciudad;
        this.pais = pais;
    }

    // Getters y Setters
    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    @Override
    public String toString() {
        return "Ubicacion{" +
                "latitud=" + latitud +
                ", longitud=" + longitud +
                ", ciudad='" + ciudad + '\'' +
                ", pais='" + pais + '\'' +
                '}';
    }
}
