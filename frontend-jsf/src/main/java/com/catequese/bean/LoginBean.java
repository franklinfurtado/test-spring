package com.catequese.bean;

import com.catequese.service.RestClientService;
import com.catequese.util.SecurityUtil;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Managed Bean para autenticação de usuários.
 */
@Named
@RequestScoped
public class LoginBean implements Serializable {
    
    private static final Logger logger = Logger.getLogger(LoginBean.class.getName());
    
    @Inject
    private RestClientService restClient;
    
    @Inject
    private SecurityUtil securityUtil;
    
    private String username;
    private String password;
    private boolean rememberMe;
    
    /**
     * Realiza o login do usuário.
     */
    public String login() {
        try {
            // Validações básicas
            if (username == null || username.trim().isEmpty()) {
                securityUtil.addErrorMessage("Erro", "Usuário é obrigatório.");
                return null;
            }
            
            if (password == null || password.trim().isEmpty()) {
                securityUtil.addErrorMessage("Erro", "Senha é obrigatória.");
                return null;
            }
            
            logger.info("Tentativa de login para usuário: " + username);
            
            // TODO: Implementar autenticação real via REST
            // Por enquanto, simular login bem-sucedido para desenvolvimento
            if (simulateLogin()) {
                logger.info("Login bem-sucedido para usuário: " + username);
                return "/pages/dashboard?faces-redirect=true";
            } else {
                securityUtil.addErrorMessage("Erro", "Usuário ou senha inválidos.");
                return null;
            }
            
            /*
            // Implementação real quando o backend estiver disponível:
            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("username", username.trim());
            loginRequest.put("password", password);
            
            Map<String, Object> response = restClient.post("/auth/login", loginRequest, Map.class);
            
            if (response != null && response.containsKey("token")) {
                String token = (String) response.get("token");
                String user = (String) response.get("username");
                
                securityUtil.setCurrentToken(token);
                securityUtil.setCurrentUser(user);
                
                logger.info("Login bem-sucedido para usuário: " + username);
                securityUtil.addSuccessMessage("Sucesso", "Login realizado com sucesso!");
                
                return "/pages/dashboard?faces-redirect=true";
            } else {
                securityUtil.addErrorMessage("Erro", "Usuário ou senha inválidos.");
                return null;
            }
            */
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro durante o login: " + e.getMessage(), e);
            securityUtil.addErrorMessage("Erro", "Erro interno do sistema. Tente novamente.");
            return null;
        }
    }
    
    /**
     * Simula login para desenvolvimento (remover quando backend estiver disponível).
     */
    private boolean simulateLogin() {
        // Credenciais de desenvolvimento
        Map<String, String> validUsers = new HashMap<>();
        validUsers.put("admin", "admin123");
        validUsers.put("catequista", "cat123");
        validUsers.put("secretario", "sec123");
        
        String validPassword = validUsers.get(username.toLowerCase());
        if (validPassword != null && validPassword.equals(password)) {
            // Simular token JWT
            String mockToken = "mock-jwt-token-" + System.currentTimeMillis();
            securityUtil.setCurrentToken(mockToken);
            securityUtil.setCurrentUser(username);
            
            securityUtil.addSuccessMessage("Sucesso", "Login realizado com sucesso!");
            return true;
        }
        
        return false;
    }
    
    /**
     * Realiza logout do usuário.
     */
    public String logout() {
        try {
            logger.info("Realizando logout do usuário: " + securityUtil.getCurrentUser());
            
            // TODO: Implementar logout real via REST se necessário
            // restClient.post("/auth/logout", null, String.class);
            
            return securityUtil.logout();
            
        } catch (Exception e) {
            logger.log(Level.WARNING, "Erro durante logout: " + e.getMessage(), e);
            // Mesmo com erro, fazer logout local
            return securityUtil.logout();
        }
    }
    
    /**
     * Verifica se o usuário está autenticado.
     */
    public boolean isAuthenticated() {
        return securityUtil.isAuthenticated();
    }
    
    // Getters e Setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}