package com.dbtest.model.redis;

/**
 * Representa una métrica de proceso para el ranking en Redis.
 * Se almacena en un Sorted Set (ZSET) donde el score es el número de ejecuciones.
 * 
 * Key: processRanking
 */
public class ProcessMetric {
    private String processType;
    private double executionCount;

    // Constructores
    public ProcessMetric() {
    }

    public ProcessMetric(String processType, double executionCount) {
        this.processType = processType;
        this.executionCount = executionCount;
    }

    // Getters y Setters
    public String getProcessType() {
        return processType;
    }

    public void setProcessType(String processType) {
        this.processType = processType;
    }

    public double getExecutionCount() {
        return executionCount;
    }

    public void setExecutionCount(double executionCount) {
        this.executionCount = executionCount;
    }

    @Override
    public String toString() {
        return "ProcessMetric{" +
                "processType='" + processType + '\'' +
                ", executionCount=" + (int)executionCount +
                '}';
    }
}
