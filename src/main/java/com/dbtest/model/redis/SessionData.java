package com.dbtest.model.redis;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Representa una sesión activa de usuario almacenada en Redis.
 * Se guarda como Hash en Redis con TTL de 30 minutos.
 * 
 * Key pattern: session:{userId}
 */
public class SessionData {
    private String userId;
    private String username;
    private String role;
    private LocalDateTime loginTime;
    private LocalDateTime lastAccess;
    private String ipAddress;

    // Constructores
    public SessionData() {
    }

    public SessionData(String userId, String username, String role, 
                       LocalDateTime loginTime, LocalDateTime lastAccess, String ipAddress) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.loginTime = loginTime;
        this.lastAccess = lastAccess;
        this.ipAddress = ipAddress;
    }

    // Getters y Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public LocalDateTime getLastAccess() {
        return lastAccess;
    }

    public void setLastAccess(LocalDateTime lastAccess) {
        this.lastAccess = lastAccess;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * Convierte el objeto SessionData a un Map para almacenar en Redis Hash.
     */
    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("userId", userId);
        map.put("username", username);
        map.put("role", role);
        map.put("loginTime", loginTime != null ? loginTime.toString() : "");
        map.put("lastAccess", lastAccess != null ? lastAccess.toString() : "");
        map.put("ipAddress", ipAddress != null ? ipAddress : "");
        return map;
    }

    /**
     * Crea un objeto SessionData desde un Map de Redis Hash.
     */
    public static SessionData fromMap(Map<String, String> map) {
        SessionData session = new SessionData();
        session.setUserId(map.get("userId"));
        session.setUsername(map.get("username"));
        session.setRole(map.get("role"));
        
        String loginTimeStr = map.get("loginTime");
        if (loginTimeStr != null && !loginTimeStr.isEmpty()) {
            session.setLoginTime(LocalDateTime.parse(loginTimeStr));
        }
        
        String lastAccessStr = map.get("lastAccess");
        if (lastAccessStr != null && !lastAccessStr.isEmpty()) {
            session.setLastAccess(LocalDateTime.parse(lastAccessStr));
        }
        
        session.setIpAddress(map.get("ipAddress"));
        return session;
    }

    @Override
    public String toString() {
        return "SessionData{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", loginTime=" + loginTime +
                ", lastAccess=" + lastAccess +
                ", ipAddress='" + ipAddress + '\'' +
                '}';
    }
}
