package com.catequese.util;

import com.catequese.config.ApplicationConfig;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.Base64;
import java.util.Date;
import java.util.logging.Logger;

/**
 * Utilitário para gerenciamento de segurança e autenticação.
 */
@Named
@SessionScoped
public class SecurityUtil implements Serializable {
    
    private static final Logger logger = Logger.getLogger(SecurityUtil.class.getName());
    
    @Inject
    private ApplicationConfig config;
    
    private String currentToken;
    private String currentUser;
    private Date tokenExpiration;
    
    /**
     * Armazena o token JWT na sessão.
     */
    public void setCurrentToken(String token) {
        this.currentToken = token;
        if (token != null) {
            // Decodifica o token para extrair informações
            try {
                String[] chunks = token.split("\\.");
                Base64.Decoder decoder = Base64.getUrlDecoder();
                String payload = new String(decoder.decode(chunks[1]));
                // Aqui você pode extrair informações do payload se necessário
                logger.info("Token JWT armazenado na sessão");
            } catch (Exception e) {
                logger.warning("Erro ao decodificar token JWT: " + e.getMessage());
            }
        }
    }
    
    /**
     * Retorna o token atual da sessão.
     */
    public String getCurrentToken() {
        return currentToken;
    }
    
    /**
     * Verifica se o usuário está autenticado.
     */
    public boolean isAuthenticated() {
        return currentToken != null && !isTokenExpired();
    }
    
    /**
     * Verifica se o token está expirado.
     */
    private boolean isTokenExpired() {
        if (tokenExpiration == null) {
            return false; // Se não temos data de expiração, assumimos que não expirou
        }
        return new Date().after(tokenExpiration);
    }
    
    /**
     * Define o usuário atual.
     */
    public void setCurrentUser(String user) {
        this.currentUser = user;
    }
    
    /**
     * Retorna o usuário atual.
     */
    public String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Trata casos de não autorização (401).
     */
    public void handleUnauthorized() {
        logger.warning("Token expirado ou inválido - redirecionando para login");
        logout();
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_WARN, 
                "Sessão Expirada", "Por favor, faça login novamente."));
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("/pages/auth/login.xhtml");
        } catch (Exception e) {
            logger.severe("Erro ao redirecionar para login: " + e.getMessage());
        }
    }
    
    /**
     * Realiza logout do usuário.
     */
    public String logout() {
        currentToken = null;
        currentUser = null;
        tokenExpiration = null;
        
        // Invalida a sessão
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
            .getExternalContext().getSession(false);
        if (session != null) {
            session.invalidate();
        }
        
        logger.info("Usuário deslogado com sucesso");
        return "login?faces-redirect=true";
    }
    
    /**
     * Adiciona mensagem de sucesso.
     */
    public void addSuccessMessage(String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, summary, detail));
    }
    
    /**
     * Adiciona mensagem de erro.
     */
    public void addErrorMessage(String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
    }
    
    /**
     * Adiciona mensagem de aviso.
     */
    public void addWarningMessage(String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_WARN, summary, detail));
    }
}