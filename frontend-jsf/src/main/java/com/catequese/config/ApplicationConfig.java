package com.catequese.config;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Logger;

/**
 * Configuração global da aplicação JSF.
 * Centraliza configurações como URLs do backend, timeouts, etc.
 */
@Named
@ApplicationScoped
public class ApplicationConfig implements Serializable {
    
    private static final Logger logger = Logger.getLogger(ApplicationConfig.class.getName());
    
    private String backendBaseUrl;
    private int requestTimeout;
    private int connectionTimeout;
    private String jwtSecret;
    private long jwtExpirationTime;
    private boolean developmentMode;
    
    @PostConstruct
    public void init() {
        logger.info("Inicializando configurações da aplicação...");
        
        // Configurações do backend
        backendBaseUrl = getProperty("backend.base.url", "http://localhost:8080/api");
        requestTimeout = Integer.parseInt(getProperty("backend.request.timeout", "30000"));
        connectionTimeout = Integer.parseInt(getProperty("backend.connection.timeout", "10000"));
        
        // Configurações de segurança
        jwtSecret = getProperty("jwt.secret", "catequese-secret-key-2024");
        jwtExpirationTime = Long.parseLong(getProperty("jwt.expiration", "3600000")); // 1 hora
        
        // Modo de desenvolvimento
        developmentMode = Boolean.parseBoolean(getProperty("app.development.mode", "true"));
        
        logger.info("Configurações carregadas - Backend: " + backendBaseUrl);
    }
    
    private String getProperty(String key, String defaultValue) {
        // Primeiro tenta variável de ambiente
        String value = System.getenv(key.replace(".", "_").toUpperCase());
        if (value != null && !value.trim().isEmpty()) {
            return value;
        }
        
        // Depois tenta propriedade do sistema
        value = System.getProperty(key);
        if (value != null && !value.trim().isEmpty()) {
            return value;
        }
        
        // Por último usa o valor padrão
        return defaultValue;
    }
    
    // Getters
    public String getBackendBaseUrl() {
        return backendBaseUrl;
    }
    
    public int getRequestTimeout() {
        return requestTimeout;
    }
    
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    public String getJwtSecret() {
        return jwtSecret;
    }
    
    public long getJwtExpirationTime() {
        return jwtExpirationTime;
    }
    
    public boolean isDevelopmentMode() {
        return developmentMode;
    }
    
    public String getApplicationVersion() {
        return "1.0.0";
    }
    
    public String getApplicationName() {
        return "Sistema de Gestão de Catequese";
    }
}