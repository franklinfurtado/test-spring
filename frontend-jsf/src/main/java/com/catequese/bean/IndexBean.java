package com.catequese.bean;

import com.catequese.util.SecurityUtil;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.IOException;
import java.io.Serializable;
import java.util.logging.Logger;

/**
 * Managed Bean para a página inicial.
 */
@Named
@RequestScoped
public class IndexBean implements Serializable {
    
    private static final Logger logger = Logger.getLogger(IndexBean.class.getName());
    
    @Inject
    private SecurityUtil securityUtil;
    
    /**
     * Verifica autenticação e redireciona adequadamente.
     */
    public void checkAuthentication() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            
            if (securityUtil.isAuthenticated()) {
                logger.info("Usuário autenticado, redirecionando para dashboard");
                context.getExternalContext().redirect(
                    context.getExternalContext().getRequestContextPath() + "/pages/dashboard.xhtml"
                );
            } else {
                logger.info("Usuário não autenticado, redirecionando para login");
                context.getExternalContext().redirect(
                    context.getExternalContext().getRequestContextPath() + "/pages/auth/login.xhtml"
                );
            }
        } catch (IOException e) {
            logger.severe("Erro ao redirecionar: " + e.getMessage());
        }
    }
}