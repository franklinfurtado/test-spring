package com.catequese.service;

import com.catequese.config.ApplicationConfig;
import com.catequese.util.SecurityUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import java.io.IOException;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Serviço para comunicação REST com o backend.
 * Centraliza todas as chamadas HTTP e gerencia autenticação.
 */
@ApplicationScoped
public class RestClientService implements Serializable {
    
    private static final Logger logger = Logger.getLogger(RestClientService.class.getName());
    
    @Inject
    private ApplicationConfig config;
    
    @Inject
    private SecurityUtil securityUtil;
    
    private final ObjectMapper objectMapper;
    private final CloseableHttpClient httpClient;
    
    public RestClientService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.httpClient = HttpClients.createDefault();
    }
    
    /**
     * Executa uma requisição GET.
     */
    public <T> T get(String endpoint, Class<T> responseType) throws IOException {
        String url = config.getBackendBaseUrl() + endpoint;
        HttpGet request = new HttpGet(url);
        addAuthHeaders(request);
        
        logger.info("GET: " + url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            if (response.getCode() >= 200 && response.getCode() < 300) {
                if (responseType == String.class) {
                    return (T) responseBody;
                }
                return objectMapper.readValue(responseBody, responseType);
            } else {
                handleErrorResponse(response.getCode(), responseBody);
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro na requisição GET: " + e.getMessage(), e);
            throw new IOException("Erro na comunicação com o servidor", e);
        }
    }
    
    /**
     * Executa uma requisição POST.
     */
    public <T> T post(String endpoint, Object requestBody, Class<T> responseType) throws IOException {
        String url = config.getBackendBaseUrl() + endpoint;
        HttpPost request = new HttpPost(url);
        addAuthHeaders(request);
        
        if (requestBody != null) {
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            request.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));
        }
        
        logger.info("POST: " + url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            if (response.getCode() >= 200 && response.getCode() < 300) {
                if (responseType == String.class) {
                    return (T) responseBody;
                }
                return objectMapper.readValue(responseBody, responseType);
            } else {
                handleErrorResponse(response.getCode(), responseBody);
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro na requisição POST: " + e.getMessage(), e);
            throw new IOException("Erro na comunicação com o servidor", e);
        }
    }
    
    /**
     * Executa uma requisição PUT.
     */
    public <T> T put(String endpoint, Object requestBody, Class<T> responseType) throws IOException {
        String url = config.getBackendBaseUrl() + endpoint;
        HttpPut request = new HttpPut(url);
        addAuthHeaders(request);
        
        if (requestBody != null) {
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            request.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));
        }
        
        logger.info("PUT: " + url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            if (response.getCode() >= 200 && response.getCode() < 300) {
                if (responseType == String.class) {
                    return (T) responseBody;
                }
                return objectMapper.readValue(responseBody, responseType);
            } else {
                handleErrorResponse(response.getCode(), responseBody);
                return null;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro na requisição PUT: " + e.getMessage(), e);
            throw new IOException("Erro na comunicação com o servidor", e);
        }
    }
    
    /**
     * Executa uma requisição DELETE.
     */
    public boolean delete(String endpoint) throws IOException {
        String url = config.getBackendBaseUrl() + endpoint;
        HttpDelete request = new HttpDelete(url);
        addAuthHeaders(request);
        
        logger.info("DELETE: " + url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            return response.getCode() >= 200 && response.getCode() < 300;
        }
    }
    
    /**
     * Adiciona headers de autenticação à requisição.
     */
    private void addAuthHeaders(HttpUriRequestBase request) {
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        
        String token = securityUtil.getCurrentToken();
        if (token != null && !token.isEmpty()) {
            request.setHeader("Authorization", "Bearer " + token);
        }
    }
    
    /**
     * Trata respostas de erro do backend.
     */
    private void handleErrorResponse(int statusCode, String responseBody) {
        logger.log(Level.WARNING, "Erro na requisição HTTP: " + statusCode + " - " + responseBody);
        
        switch (statusCode) {
            case 401:
                securityUtil.handleUnauthorized();
                break;
            case 403:
                throw new SecurityException("Acesso negado");
            case 404:
                throw new IllegalArgumentException("Recurso não encontrado");
            case 500:
                throw new RuntimeException("Erro interno do servidor");
            default:
                throw new RuntimeException("Erro na comunicação com o servidor: " + statusCode);
        }
    }
}